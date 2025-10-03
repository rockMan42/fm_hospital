package com.hospital.wx.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.SelectMedicalDeptByIdForm;
import com.hospital.wx.controller.form.SelectMedicalDeptSubByIdForm;
import com.hospital.wx.controller.form.SelectMedicalDeptSubListForm;
import com.hospital.wx.service.MedicalDeptSubService;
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
@RequestMapping("/medical/dept/sub")
@Tag(name = "MedicalDeptSubController", description = "诊室管理接口")
@Slf4j
public class MedicalDeptSubController {

    @Autowired
    private MedicalDeptSubService medicalDeptSubService;

    @PostMapping("/selectMedicalDeptSubList")
    @SaCheckLogin
    @Operation(summary = "根据科室ID查询诊室信息")
    public CommonResult selectMedicalDeptSubList(@Valid @RequestBody SelectMedicalDeptSubListForm form) {
        Map<String, Object> map = BeanUtil.beanToMap(form);

        List<Map> list = medicalDeptSubService.selectMedicalDeptSubByDeptId(form.getDeptId());

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, list);
    }
}
