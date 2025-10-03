package com.hospital.hms.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.LoginForm;
import com.hospital.hms.controller.form.UpdateUserPasswordForm;
import com.hospital.hms.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/user")
@Tag(name = "UserController", description = "用户管理接口")
@Slf4j
//@CrossOrigin
public class UserController {
    @Autowired
    private UserService userService;

    /**
     * 用户登录
     *
     * @param loginForm 封装前端传来的登录参数
     * @return 返回登录结果
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public CommonResult userLogin(@Valid @RequestBody LoginForm loginForm) {
        //因为传入到service层数据是HashMap,所以需要将前端传过来的数据转化成HashMap
        HashMap map = JSONUtil.parse(loginForm).toBean(HashMap.class);

        //传给service层获取结果
        Integer userId = userService.userLogin(map);

        //利用CommonResult构造响应结果,返回给前端
        CommonResult result = CommonResult.ok();

        if (userId != null) {
            //说明登录成功  设置 token tokenName 返回给客户端

            //基于Sa-Token生成登陆凭证toke保存进redis中
            StpUtil.login(userId);

            //取出token值
            String token = StpUtil.getTokenValue();

            //取出tokenName
            String tokenName = StpUtil.getTokenName();

            //查看该用户所拥有的权限集合
            Set<String> permissions = userService.selectUserPermissions(userId);

            //封装到result中 返回给前端
            result.put("result", "登录成功");
            result.put("token", token);
            result.put("tokenName", tokenName);
            result.put("permissions", permissions);

            log.info("User logged in: userId={},token={},tokenName={}", userId, token, tokenName);
        } else {
            //登录失败 返回相应的信息
            return result.put(CommonResult.RETURN_RESULT, "登录失败");
        }
        return result;
    }

    /**@SaCheckLogin 这个注解表示这个接口需要登录后才能访问 检查是否处于登录状态
     * 退出登录
     * @return
     */
    @GetMapping("/logout")
    @SaCheckLogin //检查是否登录（携带token）
    @Operation(summary = "退出登录")
    public CommonResult logoutLogin() {
        StpUtil.logout();//删除token信息
        return CommonResult.ok(); //给个标准的响应即可
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "修改密码")
    @SaCheckLogin
    public CommonResult updatePassword(@Valid @RequestBody UpdateUserPasswordForm form) {
        //取出userId 利用StpUtils.getLoginIdAsInt() StpUtils是sa-token框架提供的
        int userId = StpUtil.getLoginIdAsInt();

        Map params = BeanUtil.toBean(form, Map.class);

        params.put("userId", userId);

        Integer rows = userService.updateUserPassword(params);

        return CommonResult.ok().put(CommonResult.RETURN_RESULT, rows);
    }
    }