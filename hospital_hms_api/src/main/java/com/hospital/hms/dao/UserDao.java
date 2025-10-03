package com.hospital.hms.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Mapper
public interface UserDao {

    Integer userLogin(HashMap map);

    Set<String> selectUserPermissions(Integer userId);

    Integer updateUserPassword(Map map);

}
