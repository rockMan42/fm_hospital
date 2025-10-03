package com.hospital.hms.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public interface UserService {

    Integer userLogin(HashMap map);

    Set<String> selectUserPermissions(Integer userId);

    Integer updateUserPassword(Map map);

}
