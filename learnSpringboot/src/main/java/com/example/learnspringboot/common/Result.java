package com.example.learnspringboot.common;

import lombok.Data;

@Data
public class Result {

    private int code;
    private String msg;
    private Object data;  // 用 Object 代替泛型

    // 私有化构造
    private Result() {}

    // ====================== 成功 ======================
    public static Result success() {
        Result result = new Result();
        result.setCode(StatusCode.SUCCESS.getCode());
        result.setMsg(StatusCode.SUCCESS.getMsg());
        return result;
    }

    public static Result success(Object data) {
        Result result = new Result();
        result.setCode(StatusCode.SUCCESS.getCode());
        result.setMsg(StatusCode.SUCCESS.getMsg());
        result.setData(data);
        return result;
    }

    public static Result success(String msg, Object data) {
        Result result = new Result();
        result.setCode(StatusCode.SUCCESS.getCode());
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    // ====================== 失败 ======================
    public static Result error() {
        Result result = new Result();
        result.setCode(StatusCode.ERROR.getCode());
        result.setMsg(StatusCode.ERROR.getMsg());
        return result;
    }

    public static Result error(String msg) {
        Result result = new Result();
        result.setCode(StatusCode.ERROR.getCode());
        result.setMsg(msg);
        return result;
    }

    public static Result error(int code, String msg) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}