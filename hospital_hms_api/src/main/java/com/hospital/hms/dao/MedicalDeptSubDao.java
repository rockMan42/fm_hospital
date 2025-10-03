package com.hospital.hms.dao;

import com.hospital.hms.pojo.MedicalDeptSub;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface MedicalDeptSubDao {

    List<Map> selectMedicalDeptSub(Map map);

    Long selectMedicalDeptSubCount(Map map);

    Integer insertMedicalDeptSub(MedicalDeptSub medicalDeptSub);

    Map selectMedicalDeptSubById(Integer id);

    Integer updateMedicalDeptSub(MedicalDeptSub medicalDeptSub);

    Integer deleteMedicalDeptSub(Integer[] ids);
}
