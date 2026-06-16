package com.example.inventorysystem.service;

import com.example.inventorysystem.vo.DashboardVo;
import com.example.inventorysystem.vo.ProductStatVo;

import java.util.List;

public interface DashboardService {
    DashboardVo getDashboardData();

    List<ProductStatVo> getLowestSalesProducts();

    List<ProductStatVo> getTopPurchaseProducts();

    List<ProductStatVo> getLeastPurchaseProducts();
}
