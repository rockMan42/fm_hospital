package com.hospital.wx.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.SelectDoctorWorkPlanInTime;
import com.hospital.wx.controller.form.mobile.SelectCanRegisterInDateRangeForm;
import com.hospital.wx.controller.form.mobile.SelectDoctorShiftDetailsBySubIdAndDateForm;
import com.hospital.wx.controller.form.mobile.SelectDoctorWorkPlanScheduleForm;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.service.DoctorWorkPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctor/work/plan")
@Tag(name = "DoctorWorkPlanMobileController", description = "移动端出诊信息接口")
@Slf4j
public class DoctorWorkPlanController {

    @Autowired
    private DoctorWorkPlanService doctorWorkPlanService;

    /**
     * 根据诊室ID+日期查询医生出诊计划信息
     * {"deptSubId":"1","startDate":"2025-02-21","endDate":"2025-02-27"}
     */
    @PostMapping("/selectDoctorScheduleBySubIdAndDate")
    @SaCheckLogin
    @Operation(summary = "查询医生排班信息")
    public CommonResult selectDoctorScheduleBySubIdAndDate(@Valid @RequestBody SelectCanRegisterInDateRangeForm form) {

        try {
            Map<String, Object> map = BeanUtil.beanToMap(form);

            List<Map> list = doctorWorkPlanService.selectDoctorScheduleBySubIdAndDate(map);

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, list);
        } catch (Exception e) {
            log.error("查询医生排班信息时出错");
            return CommonResult.failed(WxErrorCode.DOCTOR_INFO_QUERY_FAILED);
        }
    }

    @PostMapping("/getDoctorShiftDetailsBySubIdAndDate")
    @SaCheckLogin
    @Operation(summary = "查询指定日期的出诊医生")
    public CommonResult getDoctorShiftDetailsBySubIdAndDate(@Valid @RequestBody SelectDoctorShiftDetailsBySubIdAndDateForm form) {
        try {
            Map<String, Object> map = BeanUtil.beanToMap(form);

            List<Map> result = doctorWorkPlanService.getDoctorShiftDetailsBySubIdAndDate(map);

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, result);
        } catch (Exception e) {
            log.error("根据指定日期查询医生信息出错");
            return CommonResult.failed(WxErrorCode.DOCTOR_SCHEDULE_QUERY_FAILED);
        }
    }
}