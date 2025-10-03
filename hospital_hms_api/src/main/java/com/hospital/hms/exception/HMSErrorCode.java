package com.hospital.hms.exception;

public enum HMSErrorCode {
    DELETE_DOCTOR_FAILED(1001, "删除医生信息失败"),
    INVALID_DOCTOR_ID(1002, "无效的医生ID"),
    SELECT_DOCTOR_ID(1003, "基于诊室ID查询医生信息失败"),
    EXIST_DOCTOR_WORK_PLAN(1005, "该医生已存在出诊计划"),
    INSERT_DOCTOR_WORK_PLAN_FAILED(1006, "添加出诊计划时出错"),
    INSERT_SUCCESS(1007, "添加完成"),
    SELECT_WORK_PLAN_FAILED(1009, "查询医生出诊排班时出错"),
    NOT_DELETED("删除信息失败");

    // 可以继续添加其他错误类型

    ;

    private final int code;
    private final String message;

    // 构造函数
    HMSErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    //只传递message的构造方法
    HMSErrorCode(String message) {
        this.code = 0;
        this.message = message;
    }


    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

