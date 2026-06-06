package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Admin;

public interface AdminMapper {
    Admin login(String username, String password);
}
