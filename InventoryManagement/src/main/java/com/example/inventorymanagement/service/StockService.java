package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.StockDto;
import com.example.inventorymanagement.vo.StockVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface StockService {
    StockVo addStock(StockDto stockDto);

    void deleteStock(Long id);

    StockVo updateStock(Long id, StockDto stockDto);

    StockVo getStock(Long id);

    List<StockVo> getAllStocks();
}