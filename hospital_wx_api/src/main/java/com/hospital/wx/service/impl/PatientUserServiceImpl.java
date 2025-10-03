package com.hospital.wx.service.impl;

import com.hospital.wx.common.WxAppUtil;
import com.hospital.wx.dao.PatientUserDao;
import com.hospital.wx.dao.PatientUserInfoDao;
import com.hospital.wx.pojo.PatientUser;
import com.hospital.wx.service.PatientUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PatientUserServiceImpl implements PatientUserService {

    @Autowired
    private WxAppUtil wxAppUtil;

    @Autowired
    private PatientUserDao patientUserDao;

    @Autowired
    private PatientUserInfoDao patientUserInfoDao;
    @Override
    public Map loginOrRegister(String code, String nickName, String photo, String sex) {

        String openId = wxAppUtil.getOpenId(code);

        // 根据openId查询 用户是否存在
        Integer id = patientUserDao.existUserByOpenId(openId);
        if (id==null) {
            //Id为空说明是第一次登录 即为注册
            //插入 返回主键id
             id = registerNewUser(openId, nickName, photo,sex);

            //构建返回结果
            return buildResultMap("注册成功", id);
        }else {
            //openId不为空说明不是第一次登录
            return buildResultMap("登陆成功", id);
        }

    }

    @Override
    public Map selectUserInfo(int userId) {
        return patientUserDao.selectUserInfo(userId);
    }

    private Map buildResultMap(String msg, Integer id) {
        HashMap<String, Object> result = new HashMap<>();
        result.put("msg", msg);
        result.put("id", id);

        //查询患者tel根据id
        String tel = patientUserInfoDao.selectTelById(id);

        if (tel!=null && tel.length() > 0){
            result.put("tel", tel);
        }
        return result;
    }

    private Integer registerNewUser(String openId, String nickName, String photo, String sex) {
        PatientUser patientUser = new PatientUser();
        patientUser.setOpenId(openId);
        patientUser.setSex(sex);
        patientUser.setNickname(nickName);
        patientUser.setPhoto(photo);
        patientUser.setStatus((byte) 1); //手动添加状态为1

        //将数据插入 返回主键id
        Integer id = patientUserDao.insertPatientUser(patientUser);
        return id;
    }
}
