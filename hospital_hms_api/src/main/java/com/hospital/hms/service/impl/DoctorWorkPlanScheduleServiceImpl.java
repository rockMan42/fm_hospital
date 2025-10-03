package com.hospital.hms.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.hms.controller.form.DoctorScheduleSlotVO;
import com.hospital.hms.dao.DoctorWorkPlanDao;
import com.hospital.hms.dao.DoctorWorkPlanScheduleDao;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.pojo.DoctorWorkPlanSchedule;
import com.hospital.hms.service.DoctorWorkPlanScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/*
* 对于医生排班计划表DoctorWorkPlanScheduleServiceImpl 这个模块的插入、删除、等操作 都需要对数据库中的诊室计划表以及对应的时段表 和 redis 三块做相应的操作
* 更新只需要做插入到数据库时段表和redis
*
* */
@Service
@Slf4j
public class DoctorWorkPlanScheduleServiceImpl implements DoctorWorkPlanScheduleService {
    private String WORK_PLAN_SCHEDULE_KEY = "work_plan_schedule_";


    /**
     * 定义一个不可变的时间段映射，表示医生出诊的时间段
     * 时段 1: 08:00
     * 时段 2: 08:30
     * ...
     */
    private static final Map<String, String> APPOINTMENT_SLOT = Map.ofEntries(
            new AbstractMap.SimpleEntry<>("1", "08:00"),
            new AbstractMap.SimpleEntry<>("2", "08:30"),
            new AbstractMap.SimpleEntry<>("3", "09:00"),
            new AbstractMap.SimpleEntry<>("4", "09:30"),
            new AbstractMap.SimpleEntry<>("5", "10:00"),
            new AbstractMap.SimpleEntry<>("6", "10:30"),
            new AbstractMap.SimpleEntry<>("7", "11:00"),
            new AbstractMap.SimpleEntry<>("8", "11:30"),
            new AbstractMap.SimpleEntry<>("9", "13:00"),
            new AbstractMap.SimpleEntry<>("10", "13:30"),
            new AbstractMap.SimpleEntry<>("11", "14:00"),
            new AbstractMap.SimpleEntry<>("12", "14:30"),
            new AbstractMap.SimpleEntry<>("13", "15:00"),
            new AbstractMap.SimpleEntry<>("14", "15:30"),
            new AbstractMap.SimpleEntry<>("15", "16:00")
    );

    @Autowired
    private DoctorWorkPlanScheduleDao doctorWorkPlanScheduleDao;

    @Autowired
    private DoctorWorkPlanDao doctorWorkPlanDao;

    @Autowired
    RedisTemplate redisTemplate;


    // 插入排班计划
    public void insertDoctorWorkPlanSchedule(ArrayList<DoctorWorkPlanSchedule> arrayList) {
        //循环插入数据
        for (DoctorWorkPlanSchedule entity : arrayList) {
            doctorWorkPlanScheduleDao.insertDoctorWorkPlanSchedule(entity);
        }

    }

    @Transactional
    @Override
    public void insert(ArrayList arrayList) {
        //调用上面方法把数据循环插入到数据库中
        insertDoctorWorkPlanSchedule(arrayList);
        //把数据缓存到redis
        addDoctorWorkPlanScheduleToRedis(arrayList);
    }

    @Override
    public ArrayList<Map> selectDoctorScheduleByDeptSubIdAndDate(Map<String, Object> map) {
        // 获取查询结果
        /**
         * map => {
         *     "date": "2025-02-12",
         *     "deptSubId": 1
         * }
         * 结果如下
         * [{"workPlanId":117,"slot":1,"doctorName":"韩倩倩","doctorId":20,"maximum":3},
         * {"workPlanId":117,"slot":2,"doctorName":"韩倩倩","doctorId":20,"maximum":3},
         * {"workPlanId":117,"slot":3,"doctorName":"韩倩倩","doctorId":20,"maximum":3},
         * {"workPlanId":123,"slot":1,"doctorName":"赵六","doctorId":88,"maximum":2},
         * {"workPlanId":123,"slot":2,"doctorName":"赵六","doctorId":88,"maximum":2},
         * {"workPlanId":123,"slot":3,"doctorName":"赵六","doctorId":88,"maximum":2}]
         * */

        //查询到医生的数据
        List<Map> list = doctorWorkPlanScheduleDao.selectDoctorScheduleByDeptSubIdAndDate(map);

        //关于医生数据的映射 key:doctorId,value:医生数据对象
        LinkedHashMap<Integer, HashMap> doctorMap = new LinkedHashMap<>();

        //循环遍历医生数据并进行整理
        for (Map param : list) {
            //获取医生id
            Integer doctorId = MapUtil.getInt(param, "doctorId");
            //获取当前数据的slot时段
            Integer slot = MapUtil.getInt(param, "slot");

            //获取医生数据
            //computeIfAbsent方法:如果doctorMap里没有doctorId 则执行函数创建一个doctorId对应的HashMap对象 如果有则不执行函数 直接返回doctorMap里已有的doctorId对应的HashMap对象
            /* 放回的doctor是newDoctor 这个doctorMap里没有doctorId对应的HashMap对象 是新的doctor doctor等价于newDoctor
            * */
            HashMap doctor = doctorMap.computeIfAbsent(doctorId, key -> {
                HashMap newDoctor = new HashMap(param); //param 是上面循环遍历的每一个数据 放进去的doctor
                //创建一个slot对应的长度为15的Boolean为false的数组
                newDoctor.put("slot", new ArrayList<Boolean>(Collections.nCopies(15, Boolean.FALSE)));
                return newDoctor;
            });

            //更新slot字段
            ArrayList slotList = (ArrayList) doctor.get("slot");
            if (slot>=1&&slot<=15) {
                //slot-1是数组下标(索引:从0开始) 例如: slot=1,slotList[0] = true; slot=2,slotList[1] = true;
                slotList.set(slot - 1, Boolean.TRUE);
            }
        }


        return new ArrayList<>(doctorMap.values());
    }

    @Override
    public Map selectDoctorScheduleByWorkPlanId(Integer workPlanId) {
        //根据workPlanId查询到的所有信息
        List<Map> list = doctorWorkPlanScheduleDao.selectDoctorScheduleByWorkPlanId(workPlanId);

        //存放最后返回的结果
        HashMap result = new HashMap<>();
        //存放slots集合 用来存放所有slot
        ArrayList<HashMap> tempSlots = new ArrayList<>();

        //获取第一条记录 把相同的数据取出  maximum doctorId 先放入result中
        Map firstCord = list.get(0);
        //把数据放到result
        result.put("maximum", MapUtil.getInt(firstCord, "maximum"));
        result.put("doctorId",MapUtil.getInt(firstCord, "doctorId"));


        //循环遍历list集合取出构造slots
        for (Map map : list) {
            tempSlots.add(new HashMap(){{
                put("num", MapUtil.getInt(map, "num"));
                put("slot", MapUtil.getInt(map, "slot"));
                put("scheduleId", MapUtil.getStr(map, "scheduleId"));
            }});
        }

        //最后把slots集合放到result中
        result.put("slots", tempSlots);
        return result;
    }

    @Transactional
    @Override
    public void update(Map map) {
        //更新数据库
        ArrayList<DoctorWorkPlanSchedule> updateData = insertOrDeleteScheduleHandle(map);
        //更新redis
        addDoctorWorkPlanScheduleToRedis(updateData);

    }

    @Transactional
    @Override
    public void deleteWorkPlan(Integer workPlanId) {

        //查询该排班计划下的num人数
        Integer num = doctorWorkPlanDao.selectActualCount(workPlanId);
        if (num>0) {
            log.error("当日有挂诊患者,不允许删除");
            throw new RuntimeException("当日有挂诊患者,不允许删除");
        }

        //删除诊所计划表中所对应的时段以及删除redis缓存数据
        deleteById(workPlanId);
        //删除工作计划表中的数据
        doctorWorkPlanDao.deleteWorkPlan(workPlanId);

    }

    //删除redis缓存中的数据
    private void deleteById(Integer workPlanId) {
        //根据workPlanId查询出所有的排班计划时段数据
        ArrayList<Map> list = doctorWorkPlanScheduleDao.selectDoctorWorkPlanScheduleByWorkPlanId(workPlanId);
        //存放所有的redis所有key
        ArrayList<String> keys = new ArrayList<>();

        //遍历list
        for (Map map : list) {
            Integer scheduleId = MapUtil.getInt(map, "scheduleId");
            String key = WORK_PLAN_SCHEDULE_KEY + scheduleId;
            keys.add(key);
        }

        //删除时段数据
        doctorWorkPlanScheduleDao.deleteWorkSchedule(workPlanId);
        //删除缓存数据
        if (!keys.isEmpty()) {
            redisTemplate.delete(keys);
        }

    }

    @Transactional
    public ArrayList<DoctorWorkPlanSchedule> insertOrDeleteScheduleHandle(Map map) {
        //先对数据库中的maximum更新
        doctorWorkPlanScheduleDao.updateSchedule(map);

        //取出前端传递的slots(slots的类型 ArrayList<DoctorScheduleSlotVO>)
        ArrayList<DoctorScheduleSlotVO> slots = (ArrayList<DoctorScheduleSlotVO>) map.get("slots");
        //将插入和删除的数据分别取出来放到各自的容器里
        ArrayList<DoctorWorkPlanSchedule> insert = new ArrayList<>();
        ArrayList<Integer> removeList = new ArrayList<>();

        //遍历slots并且判断operate插入还是删除进行分类
        for (DoctorScheduleSlotVO slot : slots) {
            //如果时插入
            if ("insert".equals(slot.getOperate())) {
                DoctorWorkPlanSchedule doctorWorkPlanSchedule = new DoctorWorkPlanSchedule();
                doctorWorkPlanSchedule.setWorkPlanId(MapUtil.getInt(map,"workPlanId"));
                doctorWorkPlanSchedule.setMaximum(slot.getMaximum());
                doctorWorkPlanSchedule.setSlot(slot.getSlot());
                insert.add(doctorWorkPlanSchedule);
            }else {
                //删除则把要删除的ScheduleId添加到removeList中 根据这个id删除
                removeList.add(slot.getScheduleId());
            }
        }
        if (!removeList.isEmpty()) {
            //如果删除的scheduleId不为空
            //查询表中的num
            Integer num = doctorWorkPlanScheduleDao.selectSumNum(removeList);
            if (num>0) {
                throw new RuntimeException(HMSErrorCode.NOT_DELETED.getMessage());
            }

            //做删除操作 根据前端传来的 用foreach 遍历其中的scheduleId删除
            doctorWorkPlanScheduleDao.deleteWorkPlanSchedule(removeList);

            //将redis中缓存的scheduleId删除
            removeList.forEach(scheduleId -> {
                redisTemplate.delete(WORK_PLAN_SCHEDULE_KEY+scheduleId);
            } );
        }

        //最后做插入操作 之前在上面写了循环插入的逻辑
        insertDoctorWorkPlanSchedule(insert);
        return insert;
    }

    private void addDoctorWorkPlanScheduleToRedis(ArrayList<DoctorWorkPlanSchedule> arrayList) {
        //判断传过来的数据是否为空
        if (arrayList.isEmpty()) {
            return ;
        }

        //获取workPlanId
        Integer workPlanId = arrayList.get(0).getWorkPlanId();

        //根据workPlanId查询出所有数据
        ArrayList<Map> schedules = doctorWorkPlanScheduleDao.selectDoctorWorkPlanScheduleByWorkPlanId(workPlanId);

        //判断该workPlanId下是否有数据
        if (schedules.isEmpty()) {
            return ;
        }
        //循环遍历取到的schedules 再调用setScheduleToRedis方法 将数据存入redis中
        for (Map schedule : schedules) {
            setScheduleToRedis(schedule);
        }
    }

    private void setScheduleToRedis(Map schedule) {
        //获取scheduleId
        Integer id = (Integer)schedule.get("scheduleId");
        //获取日期
        String date = (String) schedule.get("date");
        //获取slot
        Integer slot = (Integer) schedule.get("slot");

        //获取时间段对应的起始时间
        String time = APPOINTMENT_SLOT.get(String.valueOf(slot));

        //设置key
        String key = WORK_PLAN_SCHEDULE_KEY + id;

        //存入redis中
        redisTemplate.opsForHash().putAll(key, schedule);

        //设置过期时间
        cacheScheduleEmpire(key, date,time);
    }

    //设置过期时间
    public void cacheScheduleEmpire(String key, String date, String time) {
        //解析出诊时间，设置缓存过期时间

        DateTime empireDate = DateUtil.parse(date + " " + time);
        redisTemplate.expireAt(key, empireDate);
    }
}
