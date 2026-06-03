package com.example.nvidiacrm.response;

import lombok.Data;

@Data
public class Response<T> {
    private int code;
    private String message;
    private Object data;

    //    返回响应信息
    public static <T> Response<T> success(T data) {
        Response<T> response = new Response<>();
        response.setCode(200);
        response.setMessage("success");
        response.setData(data);
        return response;
    }

    //    错误响应
    public static <T> Response<T> error(String  message) {
        Response<T> response = new Response<>();
        response.setCode(500);
        response.setMessage(message);
        response.setData(null);
        return response;
    }
}
