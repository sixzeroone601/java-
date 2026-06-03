package com.example.inventorymanagement.dto;

import lombok.Data;

@Data
public class StockDto {
    private String productName;
    private Integer stockNum;
}