package com.hospital.wx.service;

import java.util.Map;

public interface PatientUserService {

    Map loginOrRegister(String code, String nickName, String photo, String sex);

    Map selectUserInfo(int userId);
}
