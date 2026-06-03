package com.example.demo;

import com.example.demo.vo.StudentVo;
import lombok.Data;

@Data
//添加返回响应消息的积木块
public class Response<T>{
    private int code;
    private String msg;
    private Object data;

    //    需要显示数据（查询）
    public static <T> Response<T> success(T data) {
        Response<T> response = new Response<>();
        response.setCode(200);
        response.setMsg("success!");
        response.setData(data);
        return response;
    }

    //    不需要显示数据(增加，修改，删除）
    public static <T> Response<T> success_noInfo() {
        Response<T> response = new Response<>();
        response.setCode(200);
        response.setMsg("success!");
        return response;
    }

    //    失败（以上4种操作失败了）
    public static <T> Response<T> fail() {
        Response<T> response = new Response<>();
        response.setCode(500);
        response.setMsg("fail!");
        return response;
    }

}
