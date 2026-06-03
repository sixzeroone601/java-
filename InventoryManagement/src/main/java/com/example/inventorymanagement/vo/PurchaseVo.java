package com.example.inventorymanagement.vo;

import lombok.Data;

import java.util.Date;

@Data
public class PurchaseVo {
    private Long id;
    private String productName;
    private int purchaseNum;
    private double purchasePrice;
    private Date purchaseDate;
}
