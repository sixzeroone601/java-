package com.example.gymmanagesystem.exception;

import lombok.Getter;

/**
 * 业务异常：业务规则不满足时抛出（如重复报名、卡号已存在）
 * 由全局异常处理器统一捕获，返回 400 + 具体提示信息
 */
@Getter
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
