package com.hospital.hms.dao;

import com.hospital.hms.pojo.MedicalDept;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface MedicalDeptDao {
    List<Map<String,Object>> selectMedicalDeptByCondition(Map map);

    Long selectMedicalDeptCountByCondition(Map map);

    Integer insertMedicalDept(MedicalDept medicalDept);

    Map selectMedicalDeptById(Integer id);

    Integer updateMedicalDept(MedicalDept medicalDept);

    Integer deleteMedicalDeptByIds(Integer[] ids);

    List<Map> selectAllDeptNameAndId();

    List<Map> selectDeptAndSub();
}
