package com.hospital.wx.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface MedicalDeptDao {

    List<Map> selectMedicalDeptList(Map map);
}
