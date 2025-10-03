package com.hospital.wx.service;

import com.hospital.wx.pojo.PatientUserInfo;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@Service
public interface PatientUserInfoService {


    Integer insertPatientUserInfo(PatientUserInfo patientUserInfo);

    Map selectPatientUserInfoByUserId(Integer userId);

    Integer updatePatientUserInfo(PatientUserInfo patientUserInfo);

    Boolean checkExistPatientUser(Integer userId);



}
