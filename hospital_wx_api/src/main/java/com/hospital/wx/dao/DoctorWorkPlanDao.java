package com.hospital.wx.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DoctorWorkPlanDao {

    //根据诊所id和一段日期查询医生出诊排班信息
    List<String> selectDoctorScheduleBySubIdAndDate(Map map);

    //根据诊室id和当天日期获取医生信息
    List<Map> getDoctorShiftDetailsBySubIdAndDate(Map map);

    //更新num数量 挂号人数
    Integer updateNumById(Map map);

    void releaseScheduleSlot(String outTradeNo);
}
