package com.hospital.wx.service.impl;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateRange;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.wx.dao.DoctorWorkPlanDao;
import com.hospital.wx.service.DoctorWorkPlanService;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DoctorWorkPlanServiceImpl implements DoctorWorkPlanService {

    @Autowired
    private DoctorWorkPlanDao doctorWorkPlanDao;
    @Override
    public List<Map> selectDoctorScheduleBySubIdAndDate(Map map) {
        //查询日期数据
        /*list =>
       ["2025-02-21","2025-02-22","2025-02-23"]*/
        //集合内的日期是出诊日期
        List<String> list = doctorWorkPlanDao.selectDoctorScheduleBySubIdAndDate(map);

        //构造返回结果
        ArrayList<Map> result = new ArrayList<>();
        Date startDate = MapUtil.getDate(map, "startDate");
        Date endDate = MapUtil.getDate(map, "endDate");
        //利用DateUtil工具类构造日期范围
        DateRange range = DateUtil.range(startDate, endDate, DateField.DAY_OF_MONTH);

        while(range.hasNext()){
            String date = range.next().toDateStr();

            if (list.contains(date)) {
                result.add(new HashMap(){{
                    put("date", date);
                    put("status", "出诊");
                }});
            }else {
                result.add(new HashMap(){{
                    put("date", date);
                    put("status", "无号");
                }});
            }
        }
        return result;
    }

    @Override
    public List<Map> getDoctorShiftDetailsBySubIdAndDate(Map map) {
        return doctorWorkPlanDao.getDoctorShiftDetailsBySubIdAndDate(map);
    }

}
