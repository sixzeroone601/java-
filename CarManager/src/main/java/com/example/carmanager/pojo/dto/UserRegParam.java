package com.example.carmanager.pojo.dto;

import lombok.Data;

@Data
public class UserRegParam {
    private String username;
    private String password;
    private String email;
    private String phone;
}
