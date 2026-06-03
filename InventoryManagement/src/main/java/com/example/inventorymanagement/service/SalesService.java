package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.SalesDto;
import com.example.inventorymanagement.vo.SalesVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SalesService {
    SalesVo addSales(SalesDto salesDto);

    void deleteSales(Long id);

    SalesVo updateSales(Long id, SalesDto salesDto);

    SalesVo getSales(Long id);

    List<SalesVo> getAllSales();
}