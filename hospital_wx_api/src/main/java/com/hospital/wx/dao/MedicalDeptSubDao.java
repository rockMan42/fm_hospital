package com.hospital.wx.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface  MedicalDeptSubDao {

    List<Map> selectMedicalDeptSubList(Integer deptId);

}
