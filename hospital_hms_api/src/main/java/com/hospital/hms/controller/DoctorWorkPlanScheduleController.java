package com.hospital.hms.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.*;
import com.hospital.hms.dao.DoctorWorkPlanScheduleDao;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.service.DoctorWorkPlanScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Select;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping("/doctor/work_plan/schedule")
@Tag(name = "DoctorWorkPlanScheduleController", description = "出诊管理接口")
@Slf4j
public class DoctorWorkPlanScheduleController {

    @Autowired
    private DoctorWorkPlanScheduleService doctorWorkPlanScheduleService;

    @PostMapping("/selectDoctorScheduleByDeptSubIdAndDate")
    @Operation(summary = "根据诊室id和医生排版日期查询医生排版计划表")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:SELECT"}, mode = SaMode.OR)
    public CommonResult selectDoctorScheduleByDeptSubIdAndDate(@Valid @RequestBody SelectDoctorScheduleByDeptSubIdAndDateForm form) {
        try {
            Map<String, Object> map = BeanUtil.beanToMap(form);

            ArrayList<Map> scheduleData = doctorWorkPlanScheduleService.selectDoctorScheduleByDeptSubIdAndDate(map);

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, scheduleData);
        } catch (Exception e) {
            log.error("查询医生排班表时出错");
            return CommonResult.failed(HMSErrorCode.SELECT_WORK_PLAN_FAILED);
        }
    }

    @PostMapping("/selectScheduleByWorkPlanId")
    @Operation(summary = "根据排班计划id查询医生信息")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:SELECT"}, mode = SaMode.OR)
    public CommonResult selectScheduleByWorkPlanId(@Valid @RequestBody SelectScheduleByWorkPlanIdForm form) {

        try {
            Map scheduleData = doctorWorkPlanScheduleService.selectDoctorScheduleByWorkPlanId(form.getWorkPlanId());

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, scheduleData);
        } catch (Exception e) {
            log.error("根据排班计划id查询医生信息时出错");
            return CommonResult.failed(HMSErrorCode.SELECT_WORK_PLAN_FAILED);
        }
    }

    @Operation(summary = "更新医生出诊计划")
    @PostMapping("/updateSchedule")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:UPDATE"}, mode = SaMode.OR)
    public CommonResult updateSchedule(@Valid @RequestBody UpdateDoctorScheduleForm form) {
        try {
            Map<String, Object> map = BeanUtil.beanToMap(form);

            doctorWorkPlanScheduleService.update(map);

            return CommonResult.ok();
        } catch (Exception e) {
            log.error("更新医生问诊时出错");
            return CommonResult.error(1007, "更新医生出诊计划时出错");
        }
    }

    @Operation(summary = "删除出诊计划")
    @PostMapping("/deleteWorkPlan")
    @SaCheckLogin
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:DELETE"}, mode = SaMode.OR)
    public CommonResult deleteWorkPlan(@Valid @RequestBody DeleteWorkPlanForm form) {

        try {
            doctorWorkPlanScheduleService.deleteWorkPlan(form.getWorkPlanId());

            return CommonResult.ok();
        } catch (Exception e) {
            log.error("删除医生出诊计划时出错");
            return CommonResult.failed(HMSErrorCode.DELETE_DOCTOR_FAILED);
        }
    }
}
