package com.example.inventorysystem.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 600;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
