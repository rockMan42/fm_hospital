package com.hospital.hms.dao;

import com.hospital.hms.pojo.MedicalDeptSubDoctor;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

@Mapper
public interface MedicalDeptSubDoctorDao {

    //添加用户需要更新与用户关联的表
    Integer insertMedicalDeptSubDoctor(MedicalDeptSubDoctor medicalDeptSubDoctor);

    //更新用户需要更新与用户关联的表 更新所属科室
    Integer updateMedicalDeptSubDoctor(Map map);

    //删除用户需要更新与用户关联的表 删除所属科室

    Integer deleteMedicalDeptSubDoctorByIds(Integer[] ids);
}
