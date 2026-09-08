package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Admin;
import org.apache.ibatis.annotations.Param;

public interface AdminMapper {
    Admin login(String username);

    void updatePasswordByUsername(@Param("username") String username, @Param("password") String password);
}
