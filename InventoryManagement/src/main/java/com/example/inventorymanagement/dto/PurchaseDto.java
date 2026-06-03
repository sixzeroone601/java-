package com.example.inventorymanagement.dto;

import lombok.Data;

@Data
public class PurchaseDto {
    private String productName;
    private int purchaseNum;
    private double purchasePrice;

}
