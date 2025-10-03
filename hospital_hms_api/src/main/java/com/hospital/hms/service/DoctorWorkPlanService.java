package com.hospital.hms.service;

import cn.hutool.json.JSONArray;

import java.util.ArrayList;
import java.util.Map;

public interface DoctorWorkPlanService {
    String insert(Map map);

    JSONArray selectWorkPlanByTime(Map map, ArrayList<String> dateList);
}
