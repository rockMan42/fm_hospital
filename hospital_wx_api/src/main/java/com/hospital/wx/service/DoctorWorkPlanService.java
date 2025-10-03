package com.hospital.wx.service;

import java.util.List;
import java.util.Map;

public interface DoctorWorkPlanService {

    List<Map> selectDoctorScheduleBySubIdAndDate(Map map);

    List<Map> getDoctorShiftDetailsBySubIdAndDate(Map map);
}
