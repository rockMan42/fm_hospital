package com.hospital.hms.dao;

import com.hospital.hms.pojo.DoctorWorkPlanSchedule;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mapper
public interface DoctorWorkPlanScheduleDao {

    Integer insertDoctorWorkPlanSchedule(DoctorWorkPlanSchedule doctorWorkPlanSchedule);

    ArrayList<Map> selectDoctorWorkPlanScheduleByWorkPlanId(Integer workPlanId);

    //通过诊室id和日期查询医生排班信息
    List<Map> selectDoctorScheduleByDeptSubIdAndDate(Map map);

    //根据workPlanId查询医生问诊信息
    List<Map> selectDoctorScheduleByWorkPlanId(Integer workPlanId);

    //更新医生问诊信息表中的maximum
    void updateSchedule(Map params);

    //查询要删除的num是否有人
    Integer selectSumNum(ArrayList<Integer> scheduleIdList);


    //删除医生排班时间段信息
    void deleteWorkSchedule(Integer workPlanId);


    void deleteWorkPlanSchedule(ArrayList<Integer> scheduleIdList);
}
