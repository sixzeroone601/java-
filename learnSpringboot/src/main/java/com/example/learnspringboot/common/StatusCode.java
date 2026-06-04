package com.example.learnspringboot.common;

public enum StatusCode {
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    PARAM_ERROR(400, "参数校验失败"),
    NO_LOGIN(401, "未登录，请先登录"),
    NO_PERMISSION(403, "无权限访问");

    private final int code;
    private final String msg;

    StatusCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}