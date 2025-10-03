package com.hospital.wx.service.impl;

import com.hospital.wx.dao.MedicalDeptDao;
import com.hospital.wx.service.MedicalDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MedicalDeptServiceImpl implements MedicalDeptService {

    @Autowired
    private MedicalDeptDao medicalDeptDao;
    @Override
    public List<Map> selectMedicalDeptList(Map map) {
        return medicalDeptDao.selectMedicalDeptList(map);
    }
}
