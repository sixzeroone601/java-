package com.example.gymmanagesystem.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * 统一把各类异常转换成前端认识的格式：{ "success": false, "message": "具体原因" }
 * 并返回正确的 HTTP 状态码，而不是把 500 堆栈直接丢给用户
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 统一的响应组装 */
    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        return ResponseEntity.status(status).body(result);
    }

    /**
     * 业务异常：业务规则不满足（重复报名、卡号已存在等）
     * 用户操作问题，返回 400 + 具体提示
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException e) {
        log.warn("业务异常：{}", e.getMessage());
        return body(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * 参数类型不匹配：如 /addEnroll?subjectId=abc（字符串填进 Integer）
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型错误：{} = {}", e.getName(), e.getValue());
        return body(HttpStatus.BAD_REQUEST, "参数「" + e.getName() + "」格式不正确");
    }

    /**
     * 缺少必填参数：如 /deleteEnroll 不传 subjectId
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("缺少参数：{}", e.getParameterName());
        return body(HttpStatus.BAD_REQUEST, "缺少必填参数：「" + e.getParameterName() + "」");
    }

    /**
     * 请求体不是合法 JSON：@RequestBody 反序列化失败
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败：{}", e.getMessage());
        return body(HttpStatus.BAD_REQUEST, "请求数据格式不正确");
    }

    /**
     * 唯一键冲突：数据库唯一索引拦截（如会员卡号重复插入）
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("唯一键冲突：{}", e.getMessage());
        return body(HttpStatus.CONFLICT, "该数据已存在，请勿重复提交");
    }

    /**
     * 请求路径不存在：如把 /api/addEnroll 误写成 /api/enroll/add
     * 返回 404 + 明确提示，而不是落进兜底变成"系统繁忙"
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NoResourceFoundException e) {
        log.warn("路径不存在：{}", e.getResourcePath());
        return body(HttpStatus.NOT_FOUND, "接口不存在，请检查请求路径是否有误");
    }

    /**
     * 请求方式不支持：如用 GET 访问只接受 POST 的接口
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方式不支持：{}", e.getMessage());
        return body(HttpStatus.METHOD_NOT_ALLOWED, "请求方式不支持，请检查是否用错了 GET/POST/DELETE");
    }

    /**
     * 兜底：所有未被上面接住的异常
     * 日志里记完整堆栈方便排查，但只给用户返回一句友好提示，不泄漏内部细节
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnknown(Exception e) {
        log.error("系统未预期异常：", e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "系统繁忙，请稍后重试");
    }
}
