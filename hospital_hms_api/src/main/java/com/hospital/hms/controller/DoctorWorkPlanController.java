package com.hospital.hms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateRange;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONArray;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.InsertWorkPlanForm;
import com.hospital.hms.controller.form.SelectDoctorWorkPlanInTime;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.service.DoctorWorkPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/doctor/work/plan")
@Tag(name = "DoctorWorkPlanController", description = "门诊管理接口")
@Slf4j
public class DoctorWorkPlanController {

    @Autowired
    private DoctorWorkPlanService doctorWorkPlanService;

    @Operation(summary = "添加医生出诊计划")
    @PostMapping("/insert")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:INSERT"}, mode = SaMode.OR)
    public CommonResult insert(@Valid @RequestBody InsertWorkPlanForm form) {

        try {
            //将form实体类转成map
            Map map = BeanUtil.toBean(form, Map.class);

            //将map传入service层
            String msg = doctorWorkPlanService.insert(map);
            if (msg.equals(HMSErrorCode.EXIST_DOCTOR_WORK_PLAN.getMessage())) {
                log.info("该医生已存在出诊计划");
                return CommonResult.failed(HMSErrorCode.EXIST_DOCTOR_WORK_PLAN);
            }

            //成功添加
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, HMSErrorCode.INSERT_SUCCESS.getMessage());
        } catch (Exception e) {
            log.error("添加医生当日出诊表或者出诊段时出错");
            return CommonResult.failed(HMSErrorCode.INSERT_DOCTOR_WORK_PLAN_FAILED);
        }
    }

    @PostMapping("/selectWorkPlanByTime")
    @Operation(summary = "根据时间查询医生问诊日程")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:SELECT"}, mode = SaMode.OR)
    public CommonResult selectWorkPlanByTime(@Valid @RequestBody SelectDoctorWorkPlanInTime form) {
        try {
            //把form实体类转成map
            Map<String, Object> params = BeanUtil.beanToMap(form);

            //生成日期列表
            ArrayList<String> dateList = generateDataList(form.getStartDate(), form.getEndDate(), false);

            //取出查询结果
            JSONArray workPlanByTime =  doctorWorkPlanService.selectWorkPlanByTime(params,dateList);

            //返回结果 workPlanByTime的形式是JSONArray形式返回给前端
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, workPlanByTime).put("dateList", dateList);
        } catch (Exception e) {
            log.error("查询医生问诊日程时出错", e);
            return CommonResult.failed(HMSErrorCode.EXIST_DOCTOR_WORK_PLAN);
        }

    }

    /**
     * 根据开始和结束日期生成日期列表。
     *
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @param isFormatted 是否格式化日期（true：格式化日期；false：原始日期字符串）
     * @return 日期列表
     */
    private ArrayList<String> generateDataList(@NotBlank(message = "startDate不能为空") String startDate, @NotBlank(message = "endDate不能为空") String endDate, boolean isFormatted) {
        //日期范围
        DateRange range = DateUtil.range(new DateTime(startDate), new DateTime(endDate), DateField.DAY_OF_MONTH);

        //装载日期
        ArrayList<String> dateList = new ArrayList<>();

        range.forEach(date -> {
            if (isFormatted) {
                //格式化日期 date.dayOfWeekEnum().toChinese() 例如:  01月01日(星期一)
                dateList.add(date.toString("MM月dd日")+"("+date.dayOfWeekEnum().toChinese()+")");
            }else {
                dateList.add(date.toDateStr());
            }
        });
        return dateList;
    }
}

