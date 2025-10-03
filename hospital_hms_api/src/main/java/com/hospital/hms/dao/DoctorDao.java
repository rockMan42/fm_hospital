package com.hospital.hms.dao;

import com.hospital.hms.pojo.Doctor;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DoctorDao {
    List<Map> selectDoctorByCondition(Map map);

    Long selectDoctorCountByCondition(Map map);

    Map selectDoctorById(Integer id);

    Integer insertDoctor(Doctor doctor);

    Integer updatePhoto(Map map);

    Map selectInfoById(Integer id);

    Integer updateDoctor(Map map);

    Integer deleteDoctorByIds(Integer[] ids);

    List<Map> selectDoctorBySubId(Integer deptSubIds);
}
