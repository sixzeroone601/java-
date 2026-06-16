package com.example.inventorysystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PurchaseDto {
    private Integer id;

    @NotBlank(message = "商品名称不能为空")
    private String productName;

    @NotNull(message = "进货数量不能为空")
    @Positive(message = "进货数量必须大于0")
    private Integer purchaseNum;

    @NotNull(message = "进货价格不能为空")
    @Positive(message = "进货价格必须大于0")
    private BigDecimal purchasePrice;

    @NotNull(message = "进货日期不能为空")
    private LocalDate purchaseDate;
}
