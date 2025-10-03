package com.hospital.hms.controller;


import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.*;
import com.hospital.hms.pojo.MedicalDept;
import com.hospital.hms.service.MedicalDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/medical/dept")
@Tag(name = "MedicalDeptController", description = "医疗科室管理")
@Slf4j
public class MedicalController {

    @Autowired
    private MedicalDeptService medicalDeptService;

    /**
     * 查询医疗科室信息 查询接口信息 要符合权限 "MEDICAL_DEPT:SELECT","ROOT"  SaMode.OR 两者符合其一
     *
     * @param form
     * @return
     */
    @PostMapping("/selectConditionByPage")
    @Operation(summary = "查询医疗科室信息")
    @SaCheckPermission(value = {"MEDICAL_DEPT:SELECT", "ROOT"}, mode = SaMode.OR)
    public CommonResult selectConditionByPage(@Valid @RequestBody SelectMedicalDeptByPageForm form) {
        //将form转换成map 因为service层接收的参数是map
        Map map = BeanUtil.toBean(form, Map.class);

        //传入service层
        PageUtils pageUtils = medicalDeptService.selectMedicalDeptByCondition(map);

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, pageUtils);
    }


    @PostMapping("/insert")
    @Operation(summary = "增加科室")
    @SaCheckPermission(value = {"ROOT","MEDICAL_DEPT:INSERT"}, mode = SaMode.OR)
    public CommonResult insertDept(@Valid @RequestBody InsertMedicalDeptForm insertMedicalDeptForm) {
        MedicalDept medicalDept = BeanUtil.toBean(insertMedicalDeptForm, MedicalDept.class);

        medicalDeptService.insertMedicalDept(medicalDept);

        return CommonResult.ok();
    }

    @PostMapping("/selectById")
    @Operation(summary = "根据ID查找科室信息")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:SELECT"}, mode = SaMode.OR)
    public CommonResult selectMedicalDeptById(@Valid @RequestBody SelectMedicalDeptByIdForm form) {
        Map map = medicalDeptService.selectMedicalDeptById(form.getId());

        return CommonResult.ok(map);
    }

    @PostMapping("/update")
    @Operation(summary = "更新科室信息")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:UPDATE"}, mode = SaMode.OR)
    public CommonResult updateMedicalDept(@Valid @RequestBody UpdateMedicalDeptForm form) {
        MedicalDept medicalDept = BeanUtil.toBean(form, MedicalDept.class);

        medicalDeptService.updateMedicalDept(medicalDept);

        return CommonResult.ok();
    }

    @PostMapping("/deleteByIds")
    @Operation(summary = "根据IDS删除科室")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:DELETE"}, mode = SaMode.OR)
    public CommonResult deleteMedicalDeptByIds(@Valid @RequestBody DeleteMedicalDeptByIdsForm form) {
        @NotEmpty(message = "ids不能为空") Integer[] ids = form.getIds();

        medicalDeptService.deleteMedicalDeptByIds(ids);

        return CommonResult.ok();
    }

    @GetMapping("/selectAllDeptNameAndId")
    @Operation(summary = "查询所有科室名称和ID")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:SELECT"}, mode = SaMode.OR)
    public CommonResult selectAllDeptNameAndId() {
        List<Map> result = medicalDeptService.selectAllDeptNameAndId();

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, result);
    }

    @GetMapping("/selectDeptAndSub")
    @Operation(summary = "获取科室门诊信息")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:SELECT"}, mode = SaMode.OR)
    public CommonResult selectDeptAndSub() {
        Map map = medicalDeptService.selectDeptAndSub();

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, map);
    }
}
