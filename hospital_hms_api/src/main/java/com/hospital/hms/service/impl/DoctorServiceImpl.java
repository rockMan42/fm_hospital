package com.hospital.hms.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.dao.DoctorDao;
import com.hospital.hms.dao.MedicalDeptSubDoctorDao;
import com.hospital.hms.pojo.Doctor;
import com.hospital.hms.pojo.MedicalDeptSubDoctor;
import com.hospital.hms.service.DoctorService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DoctorServiceImpl implements DoctorService {

    //从配置文件中注入minio数据
    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    @Value("${minio.bucket-name}")
    private String bucketName;

    //定义文件前后缀常量
    public static final String DOCTOR_PREFIX = "doctor-"; //文件前缀
    public static final String SUFFIX_EXTENSION = ".jpg";//后缀扩展名
    public static final Integer MAX_SIZE = 5 * 1024 * 1024;//图片最大大小

    @Autowired
    private DoctorDao doctorDao;

    @Autowired
    private MedicalDeptSubDoctorDao medicalDeptSubDoctorDao;

    @Override
    public PageUtils selectDoctorByCondition(Map map) {
        Long count = doctorDao.selectDoctorCountByCondition(map);

        Integer page = MapUtil.getInt(map, "page", 1);
        Integer length = MapUtil.getInt(map, "length", 10);
        Integer start = (page - 1) * length;
        map.put("start", start);

        if (count==0) {
            return new PageUtils(Collections.emptyList(), count, page, length);
        }

        List<Map> list = doctorDao.selectDoctorByCondition(map);
        return new PageUtils(list, count, page, length);
    }

    @Override
    public Map selectDoctorById(Integer id) {
        Map map = doctorDao.selectDoctorById(id);
        //因为从数据库中取出的是字符串 而前端需要JSONArray类型才能正常显示 所以需要转换
//        String tag = MapUtil.getStr(map, "tag");
//        JSONArray json = JSONUtil.parseArray(tag);
//        map.replace("tag", json);
        map.replace("tag", JSONUtil.parseArray(MapUtil.getStr(map, "tag"))); //是上边的简化

        return map;
    }

    @Transactional
    @Override
    public Integer insertDoctor(Map map) {
        //取出诊室id
        Integer subId = MapUtil.getInt(map, "subId");// 或者 String subId = (String) map.get("subId");

        Doctor doctor = BeanUtil.toBean(map, Doctor.class);

        doctorDao.insertDoctor(doctor);
        //在mybatis中设置了返回主键
        Integer doctorId = doctor.getId();

        //把医生和诊室插入到表中
        MedicalDeptSubDoctor medicalDeptSubDoctor = new MedicalDeptSubDoctor();
        medicalDeptSubDoctor.setDoctorId(doctorId);
        medicalDeptSubDoctor.setDeptSubId(subId);

        return medicalDeptSubDoctorDao.insertMedicalDeptSubDoctor(medicalDeptSubDoctor);

    }


    /**
     * 更新医生头像 主要两个业务 1.更新数据库中的图片地址 2.更新minio服务器中的图片
     * @param file 前端传来的图片
     * @param doctorId 前端传来的医生id
     * @return
     */
    @Transactional
    @Override
    public Integer updatePhoto(MultipartFile file, Integer doctorId) {
        //组装文件名 前缀＋doctorId+后缀
        String fileName = DOCTOR_PREFIX + doctorId + SUFFIX_EXTENSION;

        try {
            //用构造器方法 创建minioClient
            MinioClient minioClient = new MinioClient.Builder()
                    .endpoint(endpoint)
                    .credentials(accessKey, secretKey)
                    .build();

            //将文件上传到minio服务器中
            minioClient.putObject( PutObjectArgs.builder()
                            .bucket(bucketName)//指定存储的名称
                            .object("doctor/"+fileName)//设置存储的路径和文件名
                            .stream(file.getInputStream(), -1, MAX_SIZE)//设置上传流, -1 表示自动计算文件大小，最大为5M
                            .contentType("images/jpeg")
                            .build()
            );
            // 封装更新图片地址的参数，并更新数据库
            HashMap<String, Object> map = new HashMap<>();
            map.put("photo", "/doctor/" + fileName); //设置图片路径
            map.put("id", doctorId);//设置医生id
            return doctorDao.updatePhoto(map);
        } catch (Exception e) {
            log.info("图片更新失败");
            throw new RuntimeException("图片更新失败");
        }
    }

    @Override
    public Map selectInfoById(Integer id) {
        try {
            //拿到dao层传回的数据
            Map result = doctorDao.selectInfoById(id);

            //判断是否为空
            if (result!=null && !result.isEmpty()){
                //取出tag
                String tag = (String) result.get("tag");
                //判断tag是否为空
                if (tag!=null && !tag.isEmpty()) {
                    //将tag转换成JSONArray
                    JSONArray json = JSONUtil.parseArray(tag);
                    //将转换后的tag放回去
                    result.put("tag", json);
                }
            }
            return result;
        } catch (Exception e) {
            log.error("查询信息出错");
            throw new RuntimeException("查询信息出错");
        }
//        result.replace("tag",JSONUtil.parseArray(MapUtil.getStr(result,"tage"))); 简洁写法

    }

    @Transactional
    @Override
    public Integer updateDoctor(Map map) {
        doctorDao.updateDoctor(map);

        Map newMap = MapUtil.renameKey(map, "id", "doctorId");

        try {
            return medicalDeptSubDoctorDao.updateMedicalDeptSubDoctor(newMap);
        } catch (Exception e) {
            log.error("更新医生信息出错");
            throw new RuntimeException("更新用户信息出错");
        }
    }

    @Transactional
    @Override
    public Integer deleteDoctorByIds(Integer[] ids) {

        try {
            doctorDao.deleteDoctorByIds(ids);
            return medicalDeptSubDoctorDao.deleteMedicalDeptSubDoctorByIds(ids);
        } catch (Exception e) {
            log.error("删除用户时出错");
            throw new RuntimeException("删除用户时出错");
        }

    }

    @Override
    public List<Map> selectDoctorBySubId(Integer deptSubId) {
        return doctorDao.selectDoctorBySubId(deptSubId);
    }


}
