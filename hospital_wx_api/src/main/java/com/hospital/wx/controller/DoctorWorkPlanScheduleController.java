package com.hospital.wx.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.mobile.SelectDoctorWorkPlanScheduleForm;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.pojo.DoctorWorkPlan;
import com.hospital.wx.service.DoctorWorkPlanScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctor/work/plan")
@Tag(name = "DoctorWorkPlanScheduleController", description = "医生排班接口")
@Slf4j
public class DoctorWorkPlanScheduleController {

    @Autowired
    private DoctorWorkPlanScheduleService doctorWorkPlanScheduleService;

    @PostMapping("/selectDoctorWorkPlanSchedule")
    @SaCheckLogin
    @Operation(summary = "挂号时段列表展示接口")
    public CommonResult selectDoctorWorkPlanSchedule(@Valid @RequestBody SelectDoctorWorkPlanScheduleForm form) {

        try {
            Map<String, Object> map = BeanUtil.beanToMap(form);

            List<Map> list = doctorWorkPlanScheduleService.selectDoctorWorkPlanSchedule(map);

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, list);
        } catch (Exception e) {
            log.error("查询医生排班信息时出错");
            return CommonResult.failed(WxErrorCode.DOCTOR_REGISTRATION_SLOT_QUERY_FAILED);
        }
    }
}
