package com.example.carmanager.pojo.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Car {
    private Long id;
    private String brand;
    private String license;
    private String model;
    private String code;
    private String displacement;
    private String type;
    private String color;
    private String batteryType;
    private Date createTime;
    private Date updateTime;
    private Long userId;
}
