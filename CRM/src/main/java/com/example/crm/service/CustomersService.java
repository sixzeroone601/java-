package com.example.crm.service;

import com.example.crm.dto.CustomersDto;
import com.example.crm.dto.CustomersQuery;
import com.example.crm.vo.CustomersVo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

    /**
     * 多条件组合 + 分页查询（避免全表加载）。
     */
    Page<CustomersVo> search(CustomersQuery query, Pageable pageable);
}
