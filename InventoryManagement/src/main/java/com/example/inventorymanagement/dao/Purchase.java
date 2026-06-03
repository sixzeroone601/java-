package com.example.inventorymanagement.dao;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;


@Entity
@Data
@Table(name = "purchase")
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_name")
    private String productName;
    @Column(name = "purchase_num")
    private int purchaseNum;
    @Column(name = "purchase_price")
    private double purchasePrice;
    @Column(name = "purchase_date")
    private Date purchaseDate;
}
