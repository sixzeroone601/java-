package com.example.jxc.common;

/**
 * 结果状态码枚举
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(400, "操作失败"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    SERVER_ERROR(500, "服务器内部错误"),
    
    VALIDATION_ERROR(600, "参数校验失败"),
    BUSINESS_ERROR(601, "业务异常"),
    DATA_CONFLICT(602, "数据冲突"),
    INVENTORY_INSUFFICIENT(603, "库存不足"),
    LOCK_FAILED(604, "锁库失败"),
    AUDIT_FAILED(605, "审核失败"),
    
    TOKEN_EXPIRED(700, "令牌已过期"),
    TOKEN_INVALID(701, "令牌无效"),
    AUTH_FAILED(702, "认证失败");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}