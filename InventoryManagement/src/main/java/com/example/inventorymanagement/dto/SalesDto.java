package com.example.inventorymanagement.dto;

import lombok.Data;

@Data
public class SalesDto {
    private String productName;
    private int salesNum;
    private double salesPrice;
}