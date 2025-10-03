package com.hospital.hms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.*;
import com.hospital.hms.pojo.MedicalDeptSub;
import com.hospital.hms.service.MedicalDeptSubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.Map;

@RestController
@RequestMapping("/medical/dept/sub")
@Tag(name = "MedicalDeptSubController", description = "医疗诊室管理")
@Slf4j
public class MedicalDeptSubController {

    @Autowired
    private MedicalDeptSubService medicalDeptSubService;

    @PostMapping("/selectConditionByPage")
    @Operation(summary = "查询诊室分页")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:SELECT"}, mode = SaMode.OR)
    public CommonResult selectConditionByPage(@Valid @RequestBody SelectMedicalDeptSubByPageForm form) {
        Map map = BeanUtil.toBean(form, Map.class);

        PageUtils pageUtils = medicalDeptSubService.selectMedicalDeptSub(map);

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, pageUtils);
    }

    @PostMapping("/insert")
    @Operation(summary = "添加诊所信息")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:INSERT"}, mode = SaMode.OR)
    public CommonResult insertMedicalDeptSub(@Valid @RequestBody InsertMedicalDeptSubForm form) {
        MedicalDeptSub medicalDeptSub = BeanUtil.toBean(form, MedicalDeptSub.class);

        medicalDeptSubService.insertMedicalDeptSub(medicalDeptSub);

        return CommonResult.ok();
    }

    @PostMapping("/selectById")
    @Operation(summary = "根据id查询诊室信息")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:SELECT"}, mode = SaMode.OR)
    public CommonResult selectMedicalDeptSubById(@Valid @RequestBody SelectMedicalDeptSubByIdForm form) {
        Integer id = form.getId();

        Map map = medicalDeptSubService.selectMedicalDeptSubById(id);

        return CommonResult.ok(map);
    }

    @PostMapping("/update")
    @Operation(summary = "更新诊室信息")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:UPDATE"}, mode = SaMode.OR)
    public CommonResult updateMedicalDeptSub(@Valid @RequestBody UpdateMedicalDeptSubForm form) {
        MedicalDeptSub medicalDeptSub = BeanUtil.toBean(form, MedicalDeptSub.class);

        medicalDeptSubService.updateMedicalDeptSub(medicalDeptSub);

        return CommonResult.ok();
    }

    @PostMapping("/deleteByIds")
    @Operation(summary = "根据ids删除诊室信息")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:DELETE"}, mode = SaMode.OR)
    public CommonResult deleteMedicalDeptSubByIds(@Valid @RequestBody DeleteMedicalDeptSubByIdsForm form) {
        @NotEmpty(message = "ids不能为空") Integer[] ids = form.getIds();

        medicalDeptSubService.deleteMedicalDeptSub(ids);

        return CommonResult.ok();
    }
}
