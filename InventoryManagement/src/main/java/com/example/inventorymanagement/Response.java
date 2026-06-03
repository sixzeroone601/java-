package com.example.inventorymanagement;

import lombok.Data;

@Data
public class Response {
    private String message;
    private String code;
    private Object data;

    public static<T> Response success(String message, T data){
        Response response = new Response();
        response.setMessage(message);
        response.setData(data);
        response.setCode("200 OK");
        return response;
    }

    public static<T> Response delete_success(String message){
        Response response = new Response();
        response.setMessage(message);
        response.setCode("200 OK");
        return response;
    }
}
