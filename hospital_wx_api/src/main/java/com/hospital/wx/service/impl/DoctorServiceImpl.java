package com.hospital.wx.service.impl;

import com.hospital.wx.dao.DoctorDao;
import com.hospital.wx.pojo.Doctor;
import com.hospital.wx.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorDao doctorDao;
    @Override
    public Map selectDoctorInfoById(Integer id) {
        return doctorDao.selectDoctorInfoById(id);
    }
}
