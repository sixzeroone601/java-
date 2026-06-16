package com.example.crm.service;

import com.example.crm.dto.UsersDto;
import com.example.crm.vo.UsersVo;

import java.util.List;

public interface UsersService {
    List<UsersVo> findAll();
    UsersVo findById(Integer id);
    UsersVo findByUsername(String username);
    UsersVo create(UsersDto dto);
    UsersVo update(Integer id, UsersDto dto);
    void delete(Integer id);
    List<UsersVo> findByRole(String role);
    List<UsersVo> findByStatus(Integer status);
}
