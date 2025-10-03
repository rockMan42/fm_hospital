package com.hospital.wx.service.impl;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hospital.wx.dao.*;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.pojo.PatientRegistration;
import com.hospital.wx.pojo.PatientUserInfo;
import com.hospital.wx.service.PatientRegistrationService;
import com.hospital.wx.service.PatientUserInfoService;
import com.hospital.wx.service.PaymentService;
import com.hospital.wx.utils.Constants;
import com.hospital.wx.utils.PageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class PatientRegistrationServiceImpl implements PatientRegistrationService {

    private String WORK_PLAN_SCHEDULE_KEY = Constants.WORK_PLAN_SCHEDULE_KEY;
    private String REGISTRATION_PAYMENT = Constants.REGISTRATION_PAYMENT;

    @Autowired
    private PatientRegistrationDao patientRegistrationDao;

    @Autowired
    private PatientUserInfoDao patientUserInfoDao;

    @Autowired
    private PatientFaceDao  patientFaceDao;
    @Qualifier("redisTemplate")
    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private PatientUserDao patientUserDao;

    @Autowired
    private PaymentService paymentService;


    @Autowired
    private DoctorWorkPlanScheduleDao doctorWorkPlanScheduleDao;

    @Autowired
    private DoctorWorkPlanDao doctorWorkPlanDao;

    @Override
    public String checkRegisterCondition(Map map) {
        map.put("today", DateUtil.today());

        //当天挂号是否达到三条以上
        if (isRegisteredLimitedReached(map)) {
            return WxErrorCode.DAILY_REGISTRATION_LIMIT_REACHED.getMessage().toString();
        }

        //检查患者当天是否挂过该门诊
        if (isPatientRegisteredToday(map)) {
            return WxErrorCode.ROOM_ALREADY_REGISTERED.getMessage().toString();
        }

        //检查患者是否录入过人脸识别数据
        if (!isRegisteredFace(map)) {
            return WxErrorCode.FACE_MODEL_NOT_FOUND.getMessage().toString();
        }

        //检查患者当天是否录入过人脸识别
        if (!isRegisteredFaceCordToday(map)) {
            return WxErrorCode.NO_FACE_VERIFICATION_RECORD.getMessage().toString();
        }


        return WxErrorCode.REGISTRATION_ELIGIBLE.getMessage().toString(); //满足挂号条件 因为是HMSErrorCode类型 需要返回的是字符串 所以转换为字符串

    }

    @Override
    public void updatePaymentStatus(Map<String, Object> paymentUpdateParams) {
        patientRegistrationDao.updatePaymentStatus(paymentUpdateParams);
    }

    private boolean isRegisteredFaceCordToday(Map map) {
        Integer id = patientFaceDao.checkExistPatientUserFaceToday(map);
        return id!=null; /*id不为空说明当天有录入*/
    }

    private boolean isRegisteredFace(Map map) {
        Integer userId = MapUtil.getInt(map, "userId");
        Boolean bool = patientUserInfoDao.checkExistPatientUserFace(userId); //返回的是0或者1
        return bool!=null && bool ; /*返回为真则录入过人脸*/
    }

    private boolean isPatientRegisteredToday(Map map) {
        Integer id = patientRegistrationDao.hasRegistrationDay(map);
        return id != null; /*id不等空说明有挂过该门诊*/
    }

    private boolean isRegisteredLimitedReached(Map map) {
        Long count = patientRegistrationDao.getRegistrationCount(map);
        return count >= 3; /*大于3条则超过上限*/
    }

    /*
    * 患者挂号业务逻辑开发
    * */
    @Override
    @Transactional
    public HashMap registerMedicalAppointment(Map<String, Object> map) {

            Integer workPlanId = MapUtil.getInt(map, "workPlanId");
            Integer scheduleId = MapUtil.getInt(map, "scheduleId");

            String key = WORK_PLAN_SCHEDULE_KEY + scheduleId;

            //判度挂号时段在缓存中是否存在
            if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                return null;
            }

            //占用 Redis 中的挂号名额 利用redis乐观锁进行占用名额
            if (!checkAndReserveScheduleSlot(key)) {
                return null;
            }

        try {
            //通过userId查询患者信息
            Map params = patientUserDao.selectOpenIdByUserId(MapUtil.getInt(map, "userId"));

            //获取患者openId(微信支付凭证)
            String openId = MapUtil.getStr(params, "openId");

            //获取患者id
            Integer patientCardId = MapUtil.getInt(params, "patientCardId");

            //获取支付金额
            String amountStr = MapUtil.getStr(map, "amount");

            //将支付金额由元转化成分 *100倍
            int total = NumberUtil.mul(amountStr, "100").intValue();

            //生成流水单号
            String outTradeNo = IdUtil.simpleUUID().toUpperCase();

            /**
             * 创建支付订单
             */
            ObjectNode objectNode = createPaymentOrder(outTradeNo, total, openId);

            //从返回的预支付订单中获取预支付订单 ID
            String prepayId = objectNode.get("prepay_id").textValue();

            //在数据库中保存挂号记录
            saveRegistrationRecord(map,outTradeNo,prepayId,patientCardId);

            // 更新医生出诊计划与时段的实际挂号人数
            updateDoctorWorkPlanSchedule(workPlanId,scheduleId);

            //向redis中缓存挂号信息
            catchPaymentInfo(outTradeNo, workPlanId, scheduleId);

            //返回信息
            return buildPaymentResponse(outTradeNo, objectNode);
        } catch (Exception e) {
            // 记录错误日志，包含异常信息和关键参数
            log.error("微信支付挂号异常,错误信息:{}", e.getMessage(), e);

            //回滚医生排班预约信息名额
            rollbackScheduleSlot(key);
            //抛出异常
            throw e;
        }
    }

    //构建返回信息
    private HashMap buildPaymentResponse(String outTradeNo, ObjectNode objectNode) {
        //Map.of的作用是创建一个不可变的Map对象，并返回。 该方法接受一个可变数量的参数，每个参数都是一个键值对，键和值之间用冒号分隔 相当于put，但是返回的是不可变的map对象
        //在redis中用的也是这个原理 redisTemplate.opsForHash().putAll(Map.of(键,值))
        //asText()方法，用于获取JSON对象中指定键对应的值，并将其转换为字符串类型。
        return new HashMap(Map.of(
                "outTradeNo", outTradeNo,
                "prepayId", objectNode.get("prepay_id").asText(),
                "timeStamp", objectNode.get("timeStamp").asText(),
                "nonceStr", objectNode.get("nonceStr").asText(),
                "package", objectNode.get("package").asText(),
                "signType", objectNode.get("signType").asText(),
                "paySign", objectNode.get("paySign").asText()
                ));
    }

    private void catchPaymentInfo(String outTradeNo, Integer workPlanId, Integer scheduleId) {
        //付款信息
        String redisKey = REGISTRATION_PAYMENT + outTradeNo;
        //缓存付款信息 利用opsForHash方法putAll方法
        redisTemplate.opsForHash().putAll(redisKey,Map.of(
                "outTradeNo", outTradeNo,
                "workPlanId", workPlanId,
                "scheduleId", scheduleId
        ));
        //实际开发
//        redisTemplate.expireAt(redisKey, new DateTime().offset(DateField.MINUTE, 6));
        //测试代码 设置过期时间为一分钟
        redisTemplate.expireAt(redisKey, new DateTime().offset(DateField.MINUTE, 1));
    }

    private void updateDoctorWorkPlanSchedule(Integer workPlanId, Integer scheduleId) {
        doctorWorkPlanDao.updateNumById(Map.of("id", workPlanId,"n",1)); // 更新医生出诊计划 workPlanId 就是医生计划表主键id
        doctorWorkPlanScheduleDao.updateNumById(Map.of("id", scheduleId,"n",1)); //更新医生时段表 scheduleId 就是医生时段表主键id
    }


    private void saveRegistrationRecord(Map<String, Object> map, String outTradeNo, String prepayId, Integer patientCardId) {
        PatientRegistration entity = new PatientRegistration();
        // 设置排班计划 ID（医院的工作计划 ID）
        entity.setWorkPlanId(MapUtil.getInt(map, "workPlanId"));
        // 设置医生的排班 ID（医生当天的排班记录）
        entity.setDoctorScheduleId(MapUtil.getInt(map, "scheduleId"));
        // 绑定患者就诊卡 ID（唯一标识患者）
        entity.setPatientCardId(patientCardId);
        // 设置医生 ID
        entity.setDoctorId(MapUtil.getInt(map, "doctorId"));
        // 设置诊室 ID
        entity.setDeptSubId(MapUtil.getInt(map, "deptSubId"));
        // 设置挂号日期（格式如 YYYY-MM-DD）
        entity.setDate(MapUtil.getStr(map, "date"));
        // 设置预约时间段（slot 表示时间段编号）
        entity.setSlot(MapUtil.getInt(map, "slot"));
        // 设置挂号费用（转换为 BigDecimal 类型）
        entity.setAmount(new BigDecimal(MapUtil.getStr(map, "amount")));
        //挂号单流水号（UUID）
        entity.setOutTradeNo(outTradeNo);
        //微信付款单预支付ID，prepay_id 用于后续支付确认
        entity.setPrepayId(prepayId);
        // 将挂号信息插入数据库
        patientRegistrationDao.insertRegistration(entity);
    }

    private boolean checkAndReserveScheduleSlot(String key) {

        //重写execute方法
        Object execute = redisTemplate.execute(new SessionCallback() {
            @Override
            public Object execute(RedisOperations operations) throws DataAccessException {
                // 监听指定的键，以检测是否被其他事务修改
                operations.watch(key);

                // 获取 Redis 哈希结构中的所有键值对
                Map entries = operations.opsForHash().entries(key);
                // 获取最大可预约数量（默认值为 0）

                Integer maximum = MapUtil.getInt(entries, "maximum");
                // 获取当前已预约数量（默认值为 0）
                Integer num = MapUtil.getInt(entries, "num");

                // 如果已预约数量达到或超过最大限制，则取消监视并返回 null
                if (num >= maximum) {
                    operations.unwatch();
                    //挂号失败
                    return null;
                }
                // 开启 Redis 事务
                operations.multi();
                // 在哈希表中将 "num" 的值加 1，表示新增一个预约
                redisTemplate.opsForHash().increment(key, "num", 1);
                // 提交事务，如果 `watch` 监视的键未被修改，则执行操作，否则事务回滚
                return operations.exec();
                // 如果事务执行成功，则返回 true，否则返回 false
            }
        });
        // 如果事务执行成功，则返回 true，否则返回 false
        return execute!=null;
    }
    /**
     * 事务失败时回滚 Redis 挂号名额
     */
    private void rollbackScheduleSlot(String key) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.opsForHash().increment(key, "num", -1);
        }
    }
    //创建支付订单
    private ObjectNode createPaymentOrder(String outTradeNo, int total, String openId) {
        return paymentService.mockCreatePaymentOrder(outTradeNo, openId,total,"挂号费","/patient/registration/handleWechatPaymentCallback",null);
    }

    @Override
    public PageUtils selectRegistrationByPage(Map param) {
        ArrayList list = null;
        long count = patientRegistrationDao.selectRegistrationCount(param);
        if (count > 0) {
            list = patientRegistrationDao.selectRegistrationByPage(param);
        } else {
            list = new ArrayList();
        }
        int page = MapUtil.getInt(param, "page");
        int length = MapUtil.getInt(param, "length");
        PageUtils pageUtils = new PageUtils(list, count, page, length);
        return pageUtils;
    }

    @Override
    public HashMap selectRegistrationInfo(Map param) {
        return patientRegistrationDao.selectRegistrationInfo(param);
    }
}
