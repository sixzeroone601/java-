package com.example.inventorysystem.service;

import com.example.inventorysystem.dto.StockDto;
import com.example.inventorysystem.entity.Stock;
import com.example.inventorysystem.vo.StockVo;

import java.util.List;

public interface StockService {
    List<StockVo> findAll();

    StockVo findById(Integer id);

    StockVo create(StockDto dto);

    StockVo update(Integer id, StockDto dto);

    void delete(Integer id);

    StockVo findByProductName(String productName);

    List<StockVo> findByProductNameLike(String productName);

    Long count();

    List<StockVo> findLowStocks(Integer threshold);

    void addStock(String productName, Integer num);

    void reduceStock(String productName, Integer num);
}
