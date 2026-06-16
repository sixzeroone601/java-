package com.example.inventorysystem.service;

import com.example.inventorysystem.dto.PurchaseDto;
import com.example.inventorysystem.entity.Purchase;
import com.example.inventorysystem.vo.PurchaseVo;

import java.util.List;

public interface PurchaseService {
    List<PurchaseVo> findAll();

    PurchaseVo findById(Integer id);

    PurchaseVo create(PurchaseDto dto);

    PurchaseVo update(Integer id, PurchaseDto dto);

    void delete(Integer id);

    List<PurchaseVo> findByProductName(String productName);

    Long count();

    java.math.BigDecimal sumAmount();
}
