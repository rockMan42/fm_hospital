package com.hospital.wx.config;
import com.hospital.wx.dao.DoctorWorkPlanDao;
import com.hospital.wx.dao.DoctorWorkPlanScheduleDao;
import com.hospital.wx.dao.PatientRegistrationDao;
import com.hospital.wx.pojo.DoctorWorkPlan;
import com.hospital.wx.pojo.PatientRegistration;
import com.hospital.wx.utils.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

//利用redis的key过期事件监听器处理"订单时间过期关闭订单"

/*
创建KeyExpiredListenerWx（名称自定义）类，然后继承KeyExpirationEventMessageListener类。
* */

@Slf4j
@Component
public class KeyExpiredListenerWx extends KeyExpirationEventMessageListener {
    private String REGISTRATION_PAYMENT = Constants.REGISTRATION_PAYMENT;
    private String WORK_PLAN_SCHEDULE_KEY = Constants.WORK_PLAN_SCHEDULE_KEY;

    @Autowired
    private DoctorWorkPlanDao doctorWorkPlanDao;

    @Autowired
    private DoctorWorkPlanScheduleDao doctorWorkPlanScheduleDao;

    @Autowired
    private PatientRegistrationDao patientRegistrationDao;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * Creates new {@link MessageListener} for {@code __keyevent@*__:expired} messages.
     *
     * @param listenerContainer must not be {@literal null}.
     */
    public KeyExpiredListenerWx(RedisMessageListenerContainer listenerContainer) { //手动配置监听器
        super(listenerContainer);
    }

    /**
     * Redis里面缓存数据过期之后会自动调用onMessage函数，在该函数进行具体的逻辑代码编写即可。
     * */
    @Override
    @Transactional
    public void onMessage(Message message, byte[] pattern) {
        //获取Redis中过期的key
        String key = message.toString();

        //判断过期数据是否为订单号
        if (!key.startsWith(REGISTRATION_PAYMENT)) {
            //如果不是则返回
            return ;
        }

        //获取订单号
        String outTradeNo = key.split("_")[2];

        //更改数据库中关于挂号表中的支付状态
        updateRegistrationPaymentStatus(outTradeNo);

        //释放数据库中关于挂号的排班预约信息数量
        releaseScheduleSlotLock(outTradeNo);

        //释放redis中关于排号的信息(占用的名额)
        //通过outTradeNo获取scheduleId
        Integer scheduleId = patientRegistrationDao.getDoctorScheduleId(outTradeNo);
        if (scheduleId!=null) {
            updateRegistrationCount(scheduleId);
        }
    }

    private void updateRegistrationCount(Integer scheduleId) {
        String key = WORK_PLAN_SCHEDULE_KEY + scheduleId;
        try {
            redisTemplate.opsForHash().increment(key, "num", -1);
        } catch (Exception e) {
            log.error("处理过期挂号订单失败 key: {}", key);
        }
    }

    private void releaseScheduleSlotLock(String outTradeNo) {
        doctorWorkPlanDao.releaseScheduleSlot(outTradeNo);
        doctorWorkPlanScheduleDao.releaseScheduleSlot(outTradeNo);
    }

    private void updateRegistrationPaymentStatus(String outTradeNo) {
        patientRegistrationDao.updateStatus(outTradeNo);
    }
}
