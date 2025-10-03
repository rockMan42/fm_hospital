package com.hospital.wx.service.impl;

import com.hospital.wx.dao.DoctorWorkPlanScheduleDao;
import com.hospital.wx.pojo.DoctorWorkPlanSchedule;
import com.hospital.wx.service.DoctorWorkPlanScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DoctorWorkPlanScheduleServiceImpl implements DoctorWorkPlanScheduleService {


    @Autowired
    private DoctorWorkPlanScheduleDao doctorWorkPlanScheduleDao;

    @Override
    public List<Map> selectDoctorWorkPlanSchedule(Map map) {
        return doctorWorkPlanScheduleDao.selectDoctorWorkPlanSchedule(map);
    }
}
