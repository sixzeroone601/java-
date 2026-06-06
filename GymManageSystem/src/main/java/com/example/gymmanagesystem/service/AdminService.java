package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Admin;
import org.springframework.stereotype.Service;

@Service
public interface AdminService {
    //根据用户名和密码登录
    Admin login(String username, String password);
}
