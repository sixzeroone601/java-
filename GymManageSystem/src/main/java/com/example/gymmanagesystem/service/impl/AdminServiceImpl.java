package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.AdminMapper;
import com.example.gymmanagesystem.pojo.Admin;
import com.example.gymmanagesystem.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {
    @Resource
    private AdminMapper adminMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public Admin login(String username, String password) {
        Admin admin = adminMapper.login(username);
        if (admin == null) {
            return null;
        }
        // 已哈希：直接比对
        if (encoder.matches(password, admin.getPassword())) {
            return admin;
        }
        // 兼容旧明文密码：首次登录自动升级为 BCrypt 哈希
        if (password.equals(admin.getPassword())) {
            adminMapper.updatePasswordByUsername(username, encoder.encode(password));
            return admin;
        }
        return null;
    }
}
