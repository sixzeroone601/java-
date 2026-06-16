package com.example.inventorysystem.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardVo {
    private Long purchaseCount;
    private Long salesCount;
    private Long stockCount;
    private BigDecimal totalPurchaseAmount;
    private BigDecimal totalSalesAmount;
    private List<StockVo> lowStocks;
    private List<ProductStatVo> lowestSalesProducts;
    private List<ProductStatVo> topPurchaseProducts;
    private List<ProductStatVo> leastPurchaseProducts;
}
