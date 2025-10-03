package com.hospital.wx.service;

import java.util.List;
import java.util.Map;

public interface MedicalDeptSubService {

    List<Map> selectMedicalDeptSubByDeptId(Integer deptId);
}
