package com.example.inventorysystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalesDto {
    private Integer id;

    @NotBlank(message = "商品名称不能为空")
    private String productName;

    @NotNull(message = "销售数量不能为空")
    @Positive(message = "销售数量必须大于0")
    private Integer salesNum;

    @NotNull(message = "销售价格不能为空")
    @Positive(message = "销售价格必须大于0")
    private BigDecimal salesPrice;

    @NotNull(message = "销售日期不能为空")
    private LocalDate salesDate;
}
