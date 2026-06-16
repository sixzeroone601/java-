package com.example.inventorysystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "stock", uniqueConstraints = @UniqueConstraint(columnNames = "product_name"))
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "商品名称不能为空")
    @Column(name = "product_name", nullable = false, length = 50, unique = true)
    private String productName;

    @Column(name = "stock_num", nullable = false, columnDefinition = "int default 0")
    private Integer stockNum = 0;

    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
}
