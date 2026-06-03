package com.example.carmanager.pojo.vo;

import lombok.Data;

import java.util.Date;

@Data
public class VehicleVos {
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
}
