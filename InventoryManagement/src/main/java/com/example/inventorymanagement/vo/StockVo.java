package com.example.inventorymanagement.vo;

import lombok.Data;
import java.util.Date;

@Data
public class StockVo {
    private Long id;
    private String productName;
    private Integer stockNum;
    private Date createTime;
}