package com.hospital.wx.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.hospital.wx.dao.PatientFaceDao;
import com.hospital.wx.dao.PatientUserInfoDao;
import com.hospital.wx.pojo.FaceAuth;
import com.hospital.wx.service.PatientFaceService;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.iai.v20200303.IaiClient;
import com.tencentcloudapi.iai.v20200303.models.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class PatientFaceServiceImpl implements PatientFaceService {
    @Value("${tencent.cloud.secretId}")
    private String secretId;

    @Value("${tencent.cloud.secretKey}")
    private String secretKey;

    @Value("${tencent.cloud.face.groupName}")
    private String groupName;

    @Value("${tencent.cloud.face.region}")
    private String region;

    @Autowired
    private PatientUserInfoDao patientUserInfoDao;

    @Autowired
    private PatientFaceDao  patientFaceDao;

    @Override
    public void createFaceModel(Map<String, Object> map) {
        //取出userId和photo
        Integer userId = MapUtil.getInt(map, "userId");
        String photo = MapUtil.getStr(map, "photo");

        // 创建腾讯云身份认证凭证
        Credential cred = new Credential(secretId, secretKey);
        IaiClient client = new IaiClient(cred, region);

        //查询姓名以及性别
        Map param = patientUserInfoDao.selectPatientUserInfoById(userId);
        String sex = MapUtil.getStr(param, "sex");
        String name = MapUtil.getStr(param, "name");

        // 创建人员请求对象
        CreatePersonRequest req = new CreatePersonRequest();
        //    // 设置人员所属的分组ID，将该人员添加到指定的人员库（groupName）中
        //    // 以后可以通过这个分组来查询、管理该人员的人脸数据
        req.setGroupId(groupName);

        // 将用户ID转换为字符串格式并设置为该人员的唯一ID
        // 该ID用于唯一标识每个用户，并在以后的人脸比对或查询中使用
        req.setPersonId(String.valueOf(userId));

        // 根据用户的性别（sex）来设置该人员的性别
        // 性别用数字表示，1代表男性，2代表女性
        req.setGender(getGender(sex));

        // 设置图像质量控制参数，值的范围是 0-4，
        // 其中 0 为最低质量，4 为最高质量。这里设置为 4，表示要求较高的图像质量
        req.setQualityControl(4L);

        // 设置唯一性控制参数，用来控制人脸与其他人员的相似度
        // 值的范围是 0-4，0表示最低，4表示最严格。设置为4，要求较高的唯一性
        req.setUniquePersonControl(4L);

        // 设置人员的姓名，这里将数据库中获取的用户姓名设置到该字段
        // 用于标识该人员的名字
        req.setPersonName(name);

        // 设置人员的照片，用于创建人脸模型。照片数据通常是经过Base64编码后的图片数据
        req.setImage(photo);

        try {
            // 发起创建人员请求，调用腾讯云的人脸识别服务来创建该人员的人脸模型
            // 传递的参数是之前设置的 CreatePersonRequest（req），包含了用户的基本信息和照片
            CreatePersonResponse resp = client.CreatePerson(req);
            if (StrUtil.isNotBlank(resp.getFaceId())) {
                updateFaceModel(userId);
            }

        } catch (TencentCloudSDKException e) {
            throw new RuntimeException(e);
        }

    }

    private void updateFaceModel(Integer userId) {
        //根据userId将存在人脸模型状态更新到数据库中
        Map<String, Object> updateParams = Map.of("userId", userId, "existFaceModel", true);

        patientUserInfoDao.updateFaceModel(updateParams);
    }

    // 提取性别判断方法
    private long getGender(String sex) {
        return "男".equals(sex) ? 1L : 2L;
    }


    @Override
    public Boolean vertifyFaceModel(int userId, String photo) {

        try {
            // Step 1: 初始化腾讯云凭证和客户端（可以考虑将其移到类的成员变量中，避免每次调用都创建新的实例）
            Credential cred = new Credential(secretId, secretKey);
            IaiClient client = new IaiClient(cred, region);

            // Step 2: 验证人脸识别是否匹配
            boolean isMatch = verifyPersonIdentity(client, userId, photo);
            if (!isMatch) {
                return false; // 如果人脸识别不匹配，提前返回false
            }

            // Step 3: 执行活体检测
            boolean isLiveness = detectLiveness(client, photo);

            // Step 4: 综合人脸识别和活体检测结果
            boolean result = isMatch && isLiveness;

            // 如果验证通过，将相关信息保存到数据库
            if (result) {
                saveFaceAuthToDatabase(userId); // 只有验证通过时才保存信息
            }
            return result; // 返回最终结果
        } catch (Exception e) {
            // 捕获所有异常并记录详细的错误日志
            log.error("人脸信息验证失败，userId: {}, 错误信息: {}", userId, e.getMessage(), e);
            return false; // 发生异常时返回false
        }
    }


    // 验证人脸信息是否匹配
    private boolean verifyPersonIdentity(IaiClient client, int userId, String photo) {
        // 创建人脸识别请求对象
        VerifyPersonRequest request = new VerifyPersonRequest();
        request.setPersonId(String.valueOf(userId)); // 设置用户ID
        request.setImage(photo); // 设置照片
        request.setQualityControl(4L); // 设置质量控制参数（此处4L为较高质量，建议将该数字提取为常量）

        try {
            // 调用腾讯云API进行人脸识别
            VerifyPersonResponse response = client.VerifyPerson(request);
            return response.getIsMatch(); // 返回人脸匹配结果
        } catch (TencentCloudSDKException e) {
            // 如果人脸识别过程中发生异常，记录错误日志并返回false
            log.error("人脸识别失败，userId: {}, 错误信息: {}", userId, e.getMessage(), e);
            return false; // 如果识别失败，返回false
        }
    }

    // 执行活体检测，验证照片是否为真实的动态人脸
    private boolean detectLiveness(IaiClient client, String photo) {
        // 创建活体检测请求对象
        DetectLiveFaceRequest request = new DetectLiveFaceRequest();
        request.setImage(photo); // 设置照片

        try {
            // 调用腾讯云API进行活体检测
            DetectLiveFaceResponse response = client.DetectLiveFace(request);
            return response.getIsLiveness(); // 返回活体检测结果
        } catch (TencentCloudSDKException e) {
            // 如果活体检测过程中发生异常，记录错误日志并返回false
            log.error("活体检测失败，错误信息: {}", e.getMessage(), e);
            return false; // 如果检测失败，返回false
        }
    }

    //更新数据库中关于人脸认证的信息
    private void saveFaceAuthToDatabase(int userId) {
        //先获取患者id
        Integer patientCardId = patientUserInfoDao.selectIdByUserId(userId);

        //用户信息存在
        if (patientCardId!=null) {
            //创建封装数据对象
            FaceAuth faceAuth = new FaceAuth();
            faceAuth.setPatientCardId(patientCardId);
            faceAuth.setDate(DateUtil.today());

            //插入到数据库
            patientFaceDao.insertFaceAuth(faceAuth);
        }else {
            // 如果未找到用户信息，记录警告日志
            log.warn("未找到用户信息，userId: {}", userId); // 用户信息不存在时，记录警告
        }


    }
}
