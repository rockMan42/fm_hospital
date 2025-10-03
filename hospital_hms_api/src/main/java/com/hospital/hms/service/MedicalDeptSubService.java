package com.hospital.hms.service;

import com.hospital.common.utils.PageUtils;
import com.hospital.hms.pojo.MedicalDeptSub;

import java.util.Map;

public interface MedicalDeptSubService {
    PageUtils selectMedicalDeptSub(Map map);

    Integer insertMedicalDeptSub(MedicalDeptSub medicalDeptSub);

    Map selectMedicalDeptSubById(Integer id);

    Integer updateMedicalDeptSub(MedicalDeptSub medicalDeptSub);

    Integer deleteMedicalDeptSub(Integer[] ids);
}
