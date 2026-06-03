package com.example.nvidiacrm.dao;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "customer")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "customer_name")
    private String customerName;
    @Column(name = "contact_person")
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    @Column(name = "create_time")
    private Date createTime;
}
