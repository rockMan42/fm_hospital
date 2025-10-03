package com.hospital.wx.dao;

import com.hospital.wx.pojo.FaceAuth;
import com.hospital.wx.pojo.PatientUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

@Mapper
public interface PatientFaceDao {

    //当天是否存在挂号用户的人脸识别记录
    Integer checkExistPatientUserFaceToday(Map map);

    //把人脸信息保存到数据库
    void insertFaceAuth(FaceAuth faceAuth);
}
