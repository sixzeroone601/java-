package com.example.inventorysystem.service;

import com.example.inventorysystem.dto.SalesDto;
import com.example.inventorysystem.entity.Sales;
import com.example.inventorysystem.vo.SalesVo;

import java.util.List;

public interface SalesService {
    List<SalesVo> findAll();

    SalesVo findById(Integer id);

    SalesVo create(SalesDto dto);

    SalesVo update(Integer id, SalesDto dto);

    void delete(Integer id);

    List<SalesVo> findByProductName(String productName);

    Long count();

    java.math.BigDecimal sumAmount();
}
