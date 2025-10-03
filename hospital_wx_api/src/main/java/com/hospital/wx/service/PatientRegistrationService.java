package com.hospital.wx.service;

import com.hospital.wx.utils.PageUtils;

import java.util.HashMap;
import java.util.Map;

public interface PatientRegistrationService {
    String checkRegisterCondition(Map map);

    //更新付款状态以及付款单ID
    void updatePaymentStatus(Map<String, Object> paymentUpdateParams);

    HashMap registerMedicalAppointment(Map<String, Object> map);

    PageUtils selectRegistrationByPage(Map param);

    HashMap selectRegistrationInfo(Map param);
}
