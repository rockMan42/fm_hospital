package com.hospital.wx.dao;

import com.hospital.wx.pojo.PatientUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

@Mapper
public interface PatientUserDao {
    Integer existUserByOpenId(String openId);

    //返回主键id
    Integer insertPatientUser(PatientUser patientUser);

    Map selectOpenIdByUserId(Integer userId);

    Map selectUserInfo(int userId);
}
