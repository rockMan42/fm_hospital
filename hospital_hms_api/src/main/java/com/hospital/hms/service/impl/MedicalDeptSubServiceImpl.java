package com.hospital.hms.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.dao.MedicalDeptSubDao;
import com.hospital.hms.pojo.MedicalDeptSub;
import com.hospital.hms.service.MedicalDeptSubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class MedicalDeptSubServiceImpl implements MedicalDeptSubService {
    @Autowired
    private MedicalDeptSubDao  medicalDeptSubDao;
    @Override
    public PageUtils selectMedicalDeptSub(Map map) {
        Long count = medicalDeptSubDao.selectMedicalDeptSubCount(map);

        //用MapUtil获取分页参数
        Integer page = MapUtil.getInt(map, "page");
        Integer length = MapUtil.getInt(map, "length");

        Integer start = (page - 1) * length;

        map.put("start", start);

        if (count!=null) {
            List<Map> list = medicalDeptSubDao.selectMedicalDeptSub(map);
            return new PageUtils(list, count, page, length);
        }else {
            return new PageUtils(Collections.emptyList(), count, page , length);
        }
    }

    @Override
    public Integer insertMedicalDeptSub(MedicalDeptSub medicalDeptSub) {
        return medicalDeptSubDao.insertMedicalDeptSub(medicalDeptSub);
    }

    @Override
    public Map selectMedicalDeptSubById(Integer id) {
        return medicalDeptSubDao.selectMedicalDeptSubById(id);
    }

    @Override
    public Integer updateMedicalDeptSub(MedicalDeptSub medicalDeptSub) {
        return medicalDeptSubDao.updateMedicalDeptSub(medicalDeptSub);
    }

    @Override
    public Integer deleteMedicalDeptSub(Integer[] ids) {
        return medicalDeptSubDao.deleteMedicalDeptSub(ids);
    }
}
