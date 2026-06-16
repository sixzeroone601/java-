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
@Table(name = "purchase")
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "商品名称不能为空")
    @Column(name = "product_name", nullable = false, length = 50)
    private String productName;

    @NotNull(message = "进货数量不能为空")
    @Positive(message = "进货数量必须大于0")
    @Column(name = "purchase_num", nullable = false)
    private Integer purchaseNum;

    @NotNull(message = "进货价格不能为空")
    @Positive(message = "进货价格必须大于0")
    @Column(name = "purchase_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal purchasePrice;

    @NotNull(message = "进货日期不能为空")
    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;
}
