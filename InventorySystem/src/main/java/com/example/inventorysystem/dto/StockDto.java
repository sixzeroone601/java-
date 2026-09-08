package com.example.inventorysystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StockDto {
    private Integer id;

    @NotBlank(message = "商品名称不能为空")
    private String productName;

    private Integer stockNum;
}
