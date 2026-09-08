package com.example.inventorysystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "sales")
public class Sales {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "商品名称不能为空")
    @Column(name = "product_name", nullable = false, length = 50)
    private String productName;

    @NotNull(message = "销售数量不能为空")
    @Positive(message = "销售数量必须大于0")
    @Column(name = "sales_num", nullable = false)
    private Integer salesNum;

    @NotNull(message = "销售价格不能为空")
    @Positive(message = "销售价格必须大于0")
    @Column(name = "sales_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal salesPrice;

    @NotNull(message = "销售日期不能为空")
    @Column(name = "sales_date", nullable = false)
    private LocalDate salesDate;
}
