package com.hospital.wx.controller;

import cn.hutool.core.bean.BeanUtil;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.SelectMedicalDeptListForm;
import com.hospital.wx.service.MedicalDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/medical/dept")
@Tag(name = "MedicalDeptController", description = "科室管理接口")
@Slf4j
public class MedicalDeptController {

    @Autowired
    private MedicalDeptService medicalDeptService;

    @Operation(summary = "查询所有科室列表")
    @PostMapping("/selectMedicalDeptList")
    public CommonResult selectMedicalDeptList(@Valid @RequestBody SelectMedicalDeptListForm form) {
        Map<String, Object> map = BeanUtil.beanToMap(form);

        List<Map> list = medicalDeptService.selectMedicalDeptList(map);

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, list);
    }
}
