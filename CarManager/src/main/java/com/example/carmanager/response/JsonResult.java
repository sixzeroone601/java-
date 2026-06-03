package com.example.carmanager.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JsonResult {
    //状态码，提示消息，具体数据
    private Integer state;
    private String message;
    private Object data;

    /**
     * 1.构造方法1:针对于没有具体数据返回的控制器方法,比如:登录、注册、添加资讯;
     *   控制器方法: return new JsonResult(StatusCode.OPERATION_SUCCESS);
     */
    public JsonResult(StatusCode statusCode) {
        this.state = statusCode.getState();
        this.message = statusCode.getMessage();
    }

    /**
     * 2.构造方法2:针对有具体数据返回的控制器方法,比如:查询资讯列表、查询资讯详情;
     *   控制器方法: return new JsonResult(StatusCode.OPERATION_SUCCESS, noticeListVOS);
     */
    public JsonResult(StatusCode statusCode, Object data) {
        this.state = statusCode.getState();
        this.message = statusCode.getMessage();
        this.data = data;
    }

    /**
     * 3.静态方法1: 针对于没有具体数据返回的操作成功的控制器方法;
     *   控制器方法: return JsonResult.ok();
     */
    public static JsonResult ok() {
        return new JsonResult(StatusCode.OPERATION_SUCCESS);
    }

    /**
     * 4.静态方法2: 针对于有具体数据返回的操作成功的控制器方法;
     *   控制器方法: return JsonResult.ok(noticeListVOS);
     */
    public static JsonResult ok(Object data) {
        return new JsonResult(StatusCode.OPERATION_SUCCESS, data);
    }
}
