package com.hospital.wx.service.impl;

import com.hospital.wx.dao.MedicalDeptSubDao;
import com.hospital.wx.service.MedicalDeptSubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MedicalDeptSubServiceImpl implements MedicalDeptSubService {

    @Autowired
    private MedicalDeptSubDao medicalDeptSubDao;
    @Override
    public List<Map> selectMedicalDeptSubByDeptId(Integer deptId) {
        return medicalDeptSubDao.selectMedicalDeptSubList(deptId);
    }
}
