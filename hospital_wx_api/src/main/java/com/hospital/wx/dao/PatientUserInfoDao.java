package com.hospital.wx.dao;

import com.hospital.wx.pojo.PatientUserInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

@Mapper
public interface PatientUserInfoDao {

    String selectTelById(Integer id);

    Integer insertPatientUserInfo(PatientUserInfo patientUserInfo);

    //根据当前用户登录的id查询
    Map selectPatientUserInfoById(Integer userId);

    Integer updatePatientUserInfo(PatientUserInfo patientUserInfo);

    Integer checkExistPatientUser(Integer userId);

    //检查是否录入人脸识别数据
    Boolean checkExistPatientUserFace(Integer userId);

    //更新人脸识别数据
    void updateFaceModel(Map map);

    //patient_user_info表查询到的id就是patient-face表的patient-cared-id
    Integer selectIdByUserId(Integer userId);
}
