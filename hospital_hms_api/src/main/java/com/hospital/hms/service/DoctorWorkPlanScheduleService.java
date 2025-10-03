package com.hospital.hms.service;

import com.hospital.hms.pojo.DoctorWorkPlanSchedule;
import org.springframework.stereotype.Service;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public interface DoctorWorkPlanScheduleService {

    void insert(ArrayList arrayList);

    ArrayList<Map> selectDoctorScheduleByDeptSubIdAndDate(Map<String, Object> map);

    Map selectDoctorScheduleByWorkPlanId(Integer workPlanId);

    //更新医生问诊信息
    void update(Map map);

    void deleteWorkPlan(@NotNull(message = "workPlanId不能为空") @Min(value = 1, message = "workPlanId不能小于1") Integer workPlanId);
}
