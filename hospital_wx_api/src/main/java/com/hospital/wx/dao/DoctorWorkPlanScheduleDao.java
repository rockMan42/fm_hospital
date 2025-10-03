package com.hospital.wx.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DoctorWorkPlanScheduleDao {
    List<Map> selectDoctorWorkPlanSchedule(Map map);

    //更新num数量 挂号人数
    Integer updateNumById(Map map);

    void releaseScheduleSlot(String outTradeNo);
}
