package com.example.gymmanagesystem.response;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

public class Response {
    /**
     * 响应成功
     * @return map
     */
    public static Map<String, Object> success() {
        Map<String, Object> map = new HashMap<>(2);
        map.put("success", true);
        return map;
    }

    /**
     * 响应失败
     * @param message
     * @return map
     */
    public static ResponseEntity<Map<String, Object>> fail(String message) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("success", false);
        map.put("message", message);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body( map);
    }
}
