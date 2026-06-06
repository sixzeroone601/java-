package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.AdminMapper;
import com.example.gymmanagesystem.pojo.Admin;
import com.example.gymmanagesystem.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {
    @Resource
    private AdminMapper adminMapper;
    @Override
    public Admin login(String username, String password) {
        return adminMapper.login(username,password);
    }
}
