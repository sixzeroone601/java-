package com.example.carmanager.pojo.dto;

import lombok.Data;

import java.util.Date;

@Data
public class VehicleAddParam {

    private String brand;
    private String license;
    private String model;
    private String code;
    private String displacement;
    private String type;
    private String color;
    private String batteryType;


}
