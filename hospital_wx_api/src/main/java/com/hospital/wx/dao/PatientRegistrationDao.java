package com.hospital.wx.dao;

import com.hospital.wx.pojo.PatientRegistration;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Mapper
public interface PatientRegistrationDao {

    //查询当天患者挂号次数
    Long getRegistrationCount(Map map);

    //检查当天是否已挂过该门诊的号
    Integer hasRegistrationDay(Map map);

    void updatePaymentStatus(Map<String, Object> paymentUpdateParams);

    //保存挂号记录
    void insertRegistration(PatientRegistration patientRegistration);

    //更改数据库中关于挂号表中的支付状态
    void updateStatus(String outTradeNo);


    Integer getDoctorScheduleId(String outTradeNo);

    ArrayList<HashMap> selectRegistrationByPage(Map param);

    long selectRegistrationCount(Map param);

    HashMap selectRegistrationInfo(Map param);
}
