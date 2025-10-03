package com.hospital.hms.dao;

import com.hospital.hms.pojo.DoctorWorkPlan;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.Map;

@Mapper
public interface DoctorWorkPlanDao {

    Integer checkDoctorWorkPlanForDay(Map map);

    Integer insertDoctorWorkPlan(DoctorWorkPlan doctorWorkPlan);

    ArrayList<Map> selectWorkPlanByTime(Map map);

    //###查询当日实际挂号人数
    Integer selectActualCount(Integer workPlanId);

    //删除医生排班信息
    void deleteWorkPlan(Integer workPlanId);
}
