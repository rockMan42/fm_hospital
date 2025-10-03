package com.hospital.hms.service;

import com.hospital.common.utils.PageUtils;
import com.hospital.hms.pojo.Doctor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface DoctorService {

    PageUtils selectDoctorByCondition(Map map);

    Map selectDoctorById(Integer id);

    Integer insertDoctor(Map map);

    Integer updatePhoto(MultipartFile file, Integer doctorId);

    //更新时回显数据
    Map selectInfoById(Integer id);

    Integer updateDoctor(Map map);

    Integer deleteDoctorByIds(Integer[] ids);

    //根据诊室id查询医生信息
    List<Map> selectDoctorBySubId(Integer deptSubId);
}
