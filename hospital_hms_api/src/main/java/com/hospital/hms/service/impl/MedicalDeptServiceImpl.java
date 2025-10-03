package com.hospital.hms.service.impl;

import cn.hutool.core.map.MapUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.dao.MedicalDeptDao;
import com.hospital.hms.pojo.MedicalDept;
import com.hospital.hms.service.MedicalDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotEmpty;
import java.util.*;

@Service
public class MedicalDeptServiceImpl implements MedicalDeptService {
    @Autowired
    private MedicalDeptDao medicalDeptDao;

    @Override
    public PageUtils selectMedicalDeptByCondition(Map map) {
        //查询条数
        Long count = medicalDeptDao.selectMedicalDeptCountByCondition(map);

        //利用MapUtil取出key为page和length的value
        Integer page = MapUtil.getInt(map, "page");
        Integer length = MapUtil.getInt(map, "length");

        //起始位置
        Integer start = (page - 1) * length;
        map.put("start", start);

        if (count != null) {
            List<Map<String, Object>> list = medicalDeptDao.selectMedicalDeptByCondition(map);
            return new PageUtils(list, count, page, length);
        } else {
            return new PageUtils(Collections.emptyList(), count, page, length);
        }

    }

    @Transactional
    @Override
    public Integer insertMedicalDept(MedicalDept medicalDept) {
        return medicalDeptDao.insertMedicalDept(medicalDept);
    }

    @Override
    public Map selectMedicalDeptById(Integer id) {
        return medicalDeptDao.selectMedicalDeptById(id);
    }

    @Transactional
    @Override
    public Integer updateMedicalDept(MedicalDept medicalDept) {
        return medicalDeptDao.updateMedicalDept(medicalDept);
    }

    @Transactional
    @Override
    public Integer deleteMedicalDeptByIds(@NotEmpty(message = "ids不能为空") Integer[] ids) {
        return medicalDeptDao.deleteMedicalDeptByIds(ids);
    }

    @Override
    public List<Map> selectAllDeptNameAndId() {
        return medicalDeptDao.selectAllDeptNameAndId();
    }

    @Override
    public Map selectDeptAndSub() {
        /*
        *  list(map(string,list(map)))  首先是 一个list容器里面装了一个个map 然后 科室名称为key 值是一个list容器里面装了一个个map
    }
        * "result": {
    "口腔科": [
      {
        "subId": 1,
        "subName": "口腔颌面外科"
      },
      {
        "subId": 2,
        "subName": "口腔颌面内科"
      }
    ],
         * */

        List<Map> list = medicalDeptDao.selectDeptAndSub();

        //定义一个结果集 使结果按照查询顺序输出 存入和输出都是有序的
        //定义一个有序的map map容器中存放以科室名称为key 值是一个list容器里面装了一个个map 一个科室下有一个个诊室
        LinkedHashMap<String, ArrayList> map = new LinkedHashMap<>();

        for (Map m : list) { //遍历list结果集,然后把数据组成成为满足要求的格式 添加map 再返回
            String deptName = (String) m.get("deptName");//获取科室名称
            Integer subId = (Integer) m.get("subId");//获取诊室id
            String subName = (String) m.get("subName");//获取诊室名称

            //构造数据格式 将子部门信息添加到对应的部门列表中
            map.computeIfAbsent(deptName, k -> new ArrayList<>()).add(new HashMap() {{
                put("subId", subId);
                put("subName", subName);
            }});
        }
        return map;
    }
    /*格式:map容器中存放以科室名称为key 值是一个list容器里面装了一个个map 一个科室下有一个个诊室
    * map:
    *    key:
    *    value: new ArrayList{
    *       map:{
    *           put("subId", subId);
                put("subName", subName);
    *       }
    *        map:{
    *           put("subId", subId);
                put("subName", subName);
    *       }

    *       }
    * */
}
