package com.example.learnspringboot.handler;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.exception.NotPermissionException;
import com.example.learnspringboot.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 统一异常响应类
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 拦截权限异常
     * @param e
     * @return
     */
    @ExceptionHandler(NotPermissionException.class)
    public Result handleNotPermissionException(NotPermissionException e) {
        SaHolder.getResponse().setStatus(403);
        return Result.error(e.getMessage());
    }
}
