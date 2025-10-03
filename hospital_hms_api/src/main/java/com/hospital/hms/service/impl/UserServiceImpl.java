package com.hospital.hms.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import com.hospital.hms.dao.UserDao;
import com.hospital.hms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {
    //创建常量,用于截取加密结果的前缀6位 以及后缀3位
    public static final Integer PREFIX_LENGTH = 6;
    public static final Integer SUFFIX_LENGTH = 3;


    @Autowired
    private UserDao userDao;
    @Override
    public Integer userLogin(HashMap map) {
        //取出账号密码
        String username = (String)map.get("username");
        String password = (String)map.get("password");

        //加密密码
        password = encryptPassword(username, password);
        map.put("password", password);

        Integer userId = userDao.userLogin(map);

        return userId;
    }

    @Override
    public Set<String> selectUserPermissions(Integer userId) {
        return userDao.selectUserPermissions(userId);
    }

    @Override
    public Integer updateUserPassword(Map map) {
        return userDao.updateUserPassword(map);
    }


    private String encryptPassword(String username, String password) {
        //创建MD5实例进行加密
        MD5 md5 = MD5.create();

        //对账号进行加密
        String temp = md5.digestHex(username);

        //截取MD5加密结果前六位 用StrUtil工具下的subWithLength方法
        String tempStart = StrUtil.subWithLength(temp, 0, PREFIX_LENGTH);

        //截取MD5加密结果后三位 用StrUtil工具下的subSuf方法
        String tempEnd = StrUtil.subSuf(temp, temp.length() - SUFFIX_LENGTH);

        //返回再次加密后的结果 前缀+密码+后缀
        return md5.digestHex(tempStart + password + tempEnd);
    }



}
