package com.hospital.wx.service;

import javax.validation.constraints.NotBlank;
import java.util.Map;

public interface PatientFaceService {
    void createFaceModel(Map<String, Object> map);

    Boolean vertifyFaceModel(int userId, @NotBlank(message = "photo不能为空") String photo);
}
