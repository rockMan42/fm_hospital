package com.hospital.hms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.*;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.service.DoctorService;
import io.lettuce.core.dynamic.annotation.Param;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.web.mappings.MappingsEndpoint;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctor")
@Tag(name = "DoctorController", description = "医生管理接口")
@Slf4j
public class DoctorController {

    @Autowired
    private DoctorService doctorService;
    @Autowired
    private MappingsEndpoint mappingsEndpoint;

    @PostMapping("/selectConditionByPage")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:SELECT:CONDITION"}, mode = SaMode.OR)
    @Operation(summary = "根据条件查询医生信息")
    public CommonResult selectDoctorByCondition(@Valid @RequestBody SelectDoctorByPageForm form) {
        Map map = BeanUtil.toBean(form, Map.class);

        PageUtils pageUtils = doctorService.selectDoctorByCondition(map);

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, pageUtils);
    }

    @PostMapping("/selectDoctorDetailById")
    @Operation(summary = "根据id查询医生详细信息")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:SELECT:DETAIL"}, mode = SaMode.OR)
    public CommonResult selectDoctorById(@Valid @RequestBody SelectDoctorByIdForm form) {
        Map map = doctorService.selectDoctorById(form.getId());

        return CommonResult.ok().put(CommonResult.RETURN_DOCTOR, map);
    }

    @PostMapping("/insert")
    @Operation(summary = "添加医生信息")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:INSERT"}, mode = SaMode.OR)
    public CommonResult insertDoctor(@Valid @RequestBody InsertDoctorForm form) {
        Map map = BeanUtil.toBean(form, Map.class);
        //把封装的字符串数组转化成JSON数组 然后再转化成字符串 最后再map中替换
//        String tag = JSONUtil.parseArray(form.getTag()).toString();
//        map.put("tag", tag);

        //以上两步的简化
        map.replace("tag", JSONUtil.parseArray(MapUtil.getStr(map, "tag")).toString());

        //手动添加uuid
        map.put("uuid", IdUtil.simpleUUID().toUpperCase());

        doctorService.insertDoctor(map);
        return CommonResult.ok();
    }

    @PostMapping("/updatePhoto")
    @Operation(summary = "/根据医生id更新图片")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:UPDATE:PHOTO"}, mode = SaMode.OR)
    public CommonResult updatePhoto(@Param(value = "file") MultipartFile file, @Param(value = "doctorId") Integer doctorId) {

        doctorService.updatePhoto(file, doctorId);

        return CommonResult.ok();
    }

    @PostMapping("/selectById")
    @Operation(summary = "根据医生id查询医生信息")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:SELECT:ID"}, mode = SaMode.OR)
    public CommonResult selectInfoById(@Valid @RequestBody SelectDoctorByIdForm form) {

        Map map = doctorService.selectInfoById(form.getId());

        return CommonResult.ok(map);
    }

    @PostMapping("/update")
    @Operation(summary = "根据医生id更新医生信息")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:UPDATE:ID"}, mode = SaMode.OR)
    public CommonResult updateDoctor(@Valid @RequestBody UpdateDoctorForm form) {
        try {
            Map map = BeanUtil.toBean(form, Map.class);

            //将字符串数组转化成JSON数组 然后再转化成字符串 最后再map中替换
            String tag = JSONUtil.parseArray(map.get("tag")).toString();
            map.put("tag", tag);

            doctorService.updateDoctor(map);
            return CommonResult.ok();
        } catch (Exception e) {
            log.error("ERROR UPDATE DOCTOR FAIL");
            return CommonResult.error("更新医生信息失败，请稍后再试。");
        }
    }

    @PostMapping("/deleteDoctorByIds")
    @Operation(summary = "根据id删除用户")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:DELETE:ID"}, mode = SaMode.OR)
    public CommonResult deleteDoctorByIds(@Valid @RequestBody DeleteDoctorByIdsForm form) {

        try {
            doctorService.deleteDoctorByIds(form.getIds());
            return CommonResult.ok();
        } catch (Exception e) {
            log.error("Error occurred while deleting doctors with IDs: {}", form.getIds(), e);
            return CommonResult.failed(HMSErrorCode.DELETE_DOCTOR_FAILED); // 返回自定义错误信息 形参列表为错误码和错误信息 code msg
        }
    }

    @PostMapping("/selectDoctorsBySubId")
    @Operation(summary = "根据诊室id查询医生信息")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:SELECT:SUBID"}, mode = SaMode.OR)
    public CommonResult selectDoctorsBySubId(@Valid @RequestBody SelectDoctorsBySubIdForm form) {

        try {
            List<Map> result = doctorService.selectDoctorBySubId(form.getDeptSubId());

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, result); //空集合不代表发生错误，而是没有结果
        } catch (Exception e) {
            log.error("根据诊室id查询医生信息出错");
            return CommonResult.failed(HMSErrorCode.SELECT_DOCTOR_ID);
        }
    }
}
