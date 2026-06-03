package com.example.nvidiacrm.exception;

import com.example.nvidiacrm.response.Response;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalException {
    @ExceptionHandler(RuntimeException.class)
    public Response<String> handleRuntimeException(RuntimeException e) {
        return Response.error("运行时异常："+e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Response<String> Exception(Exception e) {
        return Response.error("系统异常："+e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Response<String> CustomException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        return Response.error("自定义异常："+message);
    }
}
