package com.example.crm.service;

import com.example.crm.dto.CustomersDto;
import com.example.crm.vo.CustomersVo;

import java.util.List;

public interface CustomersService {
    List<CustomersVo> findAll();
    CustomersVo findById(Integer id);
    CustomersVo create(CustomersDto dto);
    CustomersVo update(Integer id, CustomersDto dto);
    void delete(Integer id);
    List<CustomersVo> findByOwnerId(Integer ownerId);
    List<CustomersVo> findByStatus(Integer status);
    List<CustomersVo> findByName(String name);
}
