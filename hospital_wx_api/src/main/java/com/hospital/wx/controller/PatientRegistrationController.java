package com.hospital.wx.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.felord.payment.wechat.v3.model.ResponseSignVerifyParams;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.mobile.*;
import com.hospital.wx.dao.PatientRegistrationDao;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.service.PatientRegistrationService;
import com.hospital.wx.service.PaymentService;
import com.hospital.wx.utils.PageUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/patient/registration")
@Tag(name = "PatientRegistrationController", description = "患者挂号接口")
@Slf4j
public class PatientRegistrationController {
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private PatientRegistrationService patientRegistrationService;

    @PostMapping("/checkRegisterCondition")
    @SaCheckLogin
    @Operation(summary = "检查挂号条件是否满足")
    public CommonResult checkRegisterCondition(@Valid @RequestBody CheckRegisterConditionForm form) {

        try {
            //后面需要用userId所以要取出来 有SaCheckLogin这个标签才能取出
            int userId = StpUtil.getLoginIdAsInt();
            form.setUserId(userId);

            //将form转换成map
            Map<String, Object> map = BeanUtil.beanToMap(form);


            String result = patientRegistrationService.checkRegisterCondition(map);

            return CommonResult.ok().put(CommonResult.RETURN_RESULT, result);
        } catch (Exception e) {
            log.error("检查挂号条件是否满足时出现异常");
            return CommonResult.failed(WxErrorCode.CHECK_REGISTER_CONDITION_FAILED);
        }
    }


    /**
     * 患者挂号接口
     */
    @PostMapping("/registerMedicalAppointment")
    @SaCheckLogin
    @Operation(summary = "患者挂号")
    public CommonResult registerMedicalAppointment(@Valid @RequestBody PatientRegistrationAppointmentForm form) {
        try {
            int userId = StpUtil.getLoginIdAsInt();

            Map<String, Object> map = BeanUtil.beanToMap(form);

            map.put("userId", userId);

            HashMap result = patientRegistrationService.registerMedicalAppointment(map);

            //如果预约成功，则返回预约结果 如果为空，则返回空
            return CommonResult.ok(result != null ? result : new HashMap<>());
        } catch (Exception e) {
            log.error("患者挂号时出现错误");
            return CommonResult.failed(WxErrorCode.REGISTER_MEDICAL_APPOINTMENT_FAILED);
        }
    }

    /**
     *
     //微信支付后的回调URL
     private String notifyUrl = "/patient/registration/handleWechatPaymentCallback";
     * */
    @SneakyThrows
    @PostMapping("/handleWechatPaymentCallback")
    public Map handleWechatPaymentCallback(
            @RequestHeader("Wechatpay-Serial") String serial,
            @RequestHeader("Wechatpay-Signature") String signature,
            @RequestHeader("Wechatpay-Timestamp") String timestamp,
            @RequestHeader("Wechatpay-Nonce") String nonce,
            HttpServletRequest request) {

        String body = request.getReader().lines().collect(Collectors.joining());
        //创建封装对象，添加相关参数，验证请求真伪需要用到
        ResponseSignVerifyParams params = new ResponseSignVerifyParams();
        params.setWechatpaySerial(serial);
        params.setWechatpaySignature(signature);
        params.setWechatpayTimestamp(timestamp);
        params.setWechatpayNonce(nonce);
        params.setBody(body);
        //验证通知消息的真伪
        return paymentService.handleWechatPaymentCallback(params);
    }

    /**
     * 分页查询挂号记录
     * @param form
     * @return
     */
    @PostMapping("/selectRegistrationByPage")
    @SaCheckLogin
    public CommonResult selectRegistrationByPage(@RequestBody @Valid SelectRegistrationByPageForm form) {
        try {
            // 获取当前用户ID
            int userId = StpUtil.getLoginIdAsInt();
            form.setUserId(userId);
            Map param = BeanUtil.beanToMap(form);
            param.put("start", (form.getPage() - 1) * form.getLength());
            PageUtils pageUtils = patientRegistrationService.selectRegistrationByPage(param);
            return CommonResult.ok().put("result", pageUtils);
        } catch (Exception e) {
            // 记录异常日志
            log.error("查询挂号信息时出错，form: {}", form, e);
            // 返回通用失败信息
            return CommonResult.failed(WxErrorCode.REGISTRATION_QUERY_FAILED);
        }
    }

    /**
     * 查询挂号详情
     * @param form
     * @return
     */
    @PostMapping("/selectRegistrationInfo")
    @SaCheckLogin
    public CommonResult selectRegistrationInfo(@RequestBody @Valid SelectRegistrationInfoForm form) {
        try {
            int userId = StpUtil.getLoginIdAsInt();
            form.setUserId(userId);
            Map param = BeanUtil.beanToMap(form);
            HashMap map = patientRegistrationService.selectRegistrationInfo(param);
            return CommonResult.ok(map);
        } catch (Exception e) {
            // 记录异常日志
            log.error("查询挂号详情时出错，form: {}", form, e);
            return CommonResult.failed(WxErrorCode.REGISTRATION_DETAIL_QUERY_FAILED);
        }
    }

    @PostMapping("/selectPaymentResult")
    @SaCheckLogin
    public CommonResult selectPaymentResult(@RequestBody @Valid SelectPaymentResultForm form) {
        try {
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, true);
        } catch (Exception e) {
            log.error("查询支付结果时出错，form: {}", form, e);
            return CommonResult.failed(WxErrorCode.PAYMENT_SUCCESS);
        }
    }
}
