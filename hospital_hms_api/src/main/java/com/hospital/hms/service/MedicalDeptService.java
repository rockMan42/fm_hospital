package com.hospital.hms.service;


import com.hospital.common.utils.PageUtils;
import com.hospital.hms.pojo.MedicalDept;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

public interface MedicalDeptService {

    PageUtils selectMedicalDeptByCondition(Map map);

    Integer insertMedicalDept(MedicalDept medicalDept);

    Map selectMedicalDeptById(Integer id);

    Integer updateMedicalDept(MedicalDept medicalDept);

    Integer deleteMedicalDeptByIds(@NotEmpty(message = "ids不能为空") Integer[] ids);

    List<Map> selectAllDeptNameAndId();

    Map selectDeptAndSub();
}
