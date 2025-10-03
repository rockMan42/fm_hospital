package com.hospital.wx.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.InsertPatientUserInfoForm;
import com.hospital.wx.controller.form.UpdatePatientUserInfoForm;
import com.hospital.wx.controller.form.mobile.CreateFaceModelForm;
import com.hospital.wx.controller.form.mobile.VerifyFaceModelForm;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.pojo.PatientUserInfo;
import com.hospital.wx.service.PatientFaceService;
import com.hospital.wx.service.PatientUserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/patient/user/info")
@Tag(name = "PatientUserInfoController", description = "患者详细信息记录接口")
@Slf4j
public class PatientUserInfoController {

    @Autowired
    private PatientUserInfoService patientUserInfoService;

    @Autowired
    private PatientFaceService patientFaceService;
    @PostMapping("insert")
    @Operation(summary = "添加患者用户信息")
    @SaCheckLogin
    public CommonResult insertPatientUserInfo(@Valid @RequestBody InsertPatientUserInfoForm form) {
        try {
            //将表单数据转换成实体对象
            PatientUserInfo entity = BeanUtil.toBean(form, PatientUserInfo.class);

            //利用SaToken框架获取当前登录用户的Id
            int loginIdAsInt = StpUtil.getLoginIdAsInt();
            entity.setUserId(loginIdAsInt);
            //设置uuid
            entity.setUuid(IdUtil.simpleUUID());
            //将前端传来的数组形式转换成字符串形式存入数据库
            String medicalHistory = JSONUtil.parseArray(entity.getMedicalHistory()).toString();
            entity.setMedicalHistory(medicalHistory);

            //把数据传入service层
            Integer i = patientUserInfoService.insertPatientUserInfo(entity);

            return CommonResult.ok();
        } catch (Exception e) {
            log.error("就诊卡信息保存失败");
            return CommonResult.failed(WxErrorCode.SAVE_PATIENT_INFO_FAILED);
        }

    }

    //更新患者信息时之前做的回显操作
    @GetMapping("/selectPatientUserInfoByUserId")
    @Operation(summary = "根据当前用户登录的id查询信息")
    @SaCheckLogin
    public CommonResult selectPatientUserInfoByUserId() {
        try {
            //获取当前登录用户的id
            int userId = StpUtil.getLoginIdAsInt();

            Map map = patientUserInfoService.selectPatientUserInfoByUserId((userId));

            if (map!=null) {
                //将从数据库中取到的medical_history字符串转换成json数组
                JSONArray medicalHistoryjsonArray = JSONUtil.parseArray(MapUtil.getStr(map, "medicalHistory"));
                map.replace("medicalHistory", medicalHistoryjsonArray);
            }
            return CommonResult.ok(map);
        } catch (Exception e) {
            log.error("就诊卡信息查询失败");
            return CommonResult.failed(WxErrorCode.CARD_INFO_QUERY_FAILED);
        }
    }


    @PostMapping("/update")
    @SaCheckLogin
    @Operation(summary = "就诊卡信息更新")

    public CommonResult update(@RequestBody @Valid UpdatePatientUserInfoForm form) {
        try {
            //将表单数据转换成实体对象
            PatientUserInfo entity = BeanUtil.toBean(form, PatientUserInfo.class);

            //将前端传来的数组形式转换成字符串形式存入数据库
            if (entity!=null) {
                String medicalHistoryStr = JSONUtil.parseArray(entity.getMedicalHistory()).toString();
                entity.setMedicalHistory(medicalHistoryStr);
            }

            patientUserInfoService.updatePatientUserInfo(entity);

            return CommonResult.ok();
        } catch (Exception e) {
            log.error("就诊信息更新失败");
            return CommonResult.failed(WxErrorCode.UPDATE_PATIENT_INFO_FAILED);
        }

    }

    @GetMapping("/checkPatientExistsByUserId")
    @Operation(summary = "根据用户id查询是否存在")
    @SaCheckLogin
    public CommonResult checkExistPatientUser() {
        try {
            int userId = StpUtil.getLoginIdAsInt();

            Boolean result = patientUserInfoService.checkExistPatientUser(userId);

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, result);
        } catch (Exception e) {
            log.error("根据用户id查询是否存在时出错");
            return CommonResult.failed(WxErrorCode.USER_EXISTS_QUERY_FAILED);
        }
    }

}
