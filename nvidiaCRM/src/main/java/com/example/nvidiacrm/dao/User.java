package com.example.nvidiacrm.dao;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
@Data
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_name")
    private String userName;
    private String password;
    @Column(name = "create_time")
    private Date createTime;
    private boolean admin;
}
