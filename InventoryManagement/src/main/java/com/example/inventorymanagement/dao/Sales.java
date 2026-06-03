package com.example.inventorymanagement.dao;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;


@Entity
@Data
@Table(name = "sales")
public class Sales {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_name")
    private String productName;
    @Column(name = "sales_num")
    private int salesNum;
    @Column(name = "sales_price")
    private double salesPrice;
    @Column(name = "sales_date")
    private Date salesDate;

}
