package com.hospital.wx.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.LoginOrRegisterForm;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.service.PatientUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/patient/user")
@Tag(name = "PatientUserController", description = "患者登录注册管理接口")
@Slf4j
public class PatientUserController {

    @Autowired
    private PatientUserService patientUserService;

    @PostMapping("/loginOrRegister")
    @Operation(summary = "患者登录或注册")
    public CommonResult loginOrRegister(@Valid @RequestBody LoginOrRegisterForm form) {
        try {
            Map map = patientUserService.loginOrRegister(form.getCode(), form.getNickname(), form.getPhoto(), form.getSex());

            //从结果集中取出 msg 和 id
            String msg = MapUtil.getStr(map, "msg");
            Integer id = MapUtil.getInt(map, "id");

            //根据id生成token
            StpUtil.login(id);

            //取出token值
            String token = StpUtil.getTokenValue();

            //判断 msg 和 id 是否为空
            if (msg == null || id == null) {
                //返回失败
                return CommonResult.failed(WxErrorCode.LOGIN_OR_REGISTER_FAILED);
            } else {
                //返回成功登录或注册
                return CommonResult.ok(msg).put(CommonResult.RETURN_TOKEN, token);
            }
        } catch (Exception e) {
            log.error("登录或注册过程中发生异常");
            return CommonResult.failed(WxErrorCode.LOGIN_OR_REGISTER_FAILED);
        }
    }

    @GetMapping("/selectUserInfo")
    @Operation(summary = "查询用户信息")
    public CommonResult selectUserInfo() {
        try {
            int userId = StpUtil.getLoginIdAsInt();
            Map map = patientUserService.selectUserInfo(userId);
            log.info("查询用户信息成功");
            return CommonResult.ok(map);
        } catch (Exception e) {
            log.error("查询用户信息失败");
            return CommonResult.failed(WxErrorCode.FAILED_TO_SELECT_USER_INFO);
        }
    }
}
