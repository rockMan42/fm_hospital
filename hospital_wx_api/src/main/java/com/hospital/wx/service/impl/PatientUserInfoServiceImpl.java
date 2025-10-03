package com.hospital.wx.service.impl;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.hospital.wx.dao.PatientFaceDao;
import com.hospital.wx.dao.PatientUserInfoDao;
import com.hospital.wx.pojo.PatientUserInfo;
import com.hospital.wx.service.PatientUserInfoService;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;

import com.tencentcloudapi.iai.v20200303.IaiClient;


import com.tencentcloudapi.iai.v20200303.models.CreatePersonRequest;
import com.tencentcloudapi.iai.v20200303.models.CreatePersonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class PatientUserInfoServiceImpl implements PatientUserInfoService {

    @Autowired
    private PatientUserInfoDao patientUserInfoDao;


    @Transactional
    @Override
    public Integer insertPatientUserInfo(PatientUserInfo patientUserInfo) {
        return patientUserInfoDao.insertPatientUserInfo(patientUserInfo);
    }

    @Override
    public Map selectPatientUserInfoByUserId(Integer userId) {
        return patientUserInfoDao.selectPatientUserInfoById(userId);
    }

    //对于数据库中有字符串数组的数据 做插入以及更新操作时 需要把前端传来的数据转化为字符串形式存入数据库
    //对于数据库中有字符串数组的数据 做查询的时候 需要把查询到的字符串数组数据转成json数组再传给前端
    @Transactional
    @Override
    public Integer updatePatientUserInfo(PatientUserInfo patientUserInfo) {
        return patientUserInfoDao.updatePatientUserInfo(patientUserInfo);
    }

    @Override
    public Boolean checkExistPatientUser(Integer userId) {
        return patientUserInfoDao.checkExistPatientUser(userId) != null;
    }

}
