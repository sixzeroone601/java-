package com.example.learnspringboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.learnspringboot.entity.User;
import com.example.learnspringboot.mapper.UserMapper;
import com.example.learnspringboot.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
