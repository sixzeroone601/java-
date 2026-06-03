package com.example.inventorymanagement.dao;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;


@Entity
@Data
@Table(name = "stock")
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_name")
    private String productName;
    @Column(name = "stock_num")
    private Integer stockNum;
    @Column(name = "create_time")
    private Date createTime;
}
