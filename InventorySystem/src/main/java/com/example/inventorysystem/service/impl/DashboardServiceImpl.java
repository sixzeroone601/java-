package com.example.inventorysystem.service.impl;

import com.example.inventorysystem.repository.PurchaseRepository;
import com.example.inventorysystem.repository.SalesRepository;
import com.example.inventorysystem.service.DashboardService;
import com.example.inventorysystem.service.PurchaseService;
import com.example.inventorysystem.service.SalesService;
import com.example.inventorysystem.service.StockService;
import com.example.inventorysystem.vo.DashboardVo;
import com.example.inventorysystem.vo.ProductStatVo;
import com.example.inventorysystem.vo.StockVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PurchaseService purchaseService;
    private final SalesService salesService;
    private final StockService stockService;
    private final PurchaseRepository purchaseRepository;
    private final SalesRepository salesRepository;

    @Value("${inventory.threshold:50}")
    private Integer threshold;

    @Override
    public DashboardVo getDashboardData() {
        DashboardVo vo = new DashboardVo();
        vo.setPurchaseCount(purchaseService.count());
        vo.setSalesCount(salesService.count());
        vo.setStockCount(stockService.count());
        vo.setTotalPurchaseAmount(purchaseService.sumAmount());
        vo.setTotalSalesAmount(salesService.sumAmount());
        vo.setLowStocks(stockService.findLowStocks(threshold));
        vo.setLowestSalesProducts(getLowestSalesProducts());
        vo.setTopPurchaseProducts(getTopPurchaseProducts());
        vo.setLeastPurchaseProducts(getLeastPurchaseProducts());
        return vo;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ProductStatVo> getLowestSalesProducts() {
        List<Object[]> result = salesRepository.sumSalesByProductAsc();
        return result.stream()
                .limit(5)
                .map(row -> new ProductStatVo((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ProductStatVo> getTopPurchaseProducts() {
        List<Object[]> result = purchaseRepository.sumPurchaseByProduct();
        return result.stream()
                .limit(5)
                .map(row -> new ProductStatVo((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ProductStatVo> getLeastPurchaseProducts() {
        List<Object[]> result = purchaseRepository.sumPurchaseByProductAsc();
        return result.stream()
                .limit(5)
                .map(row -> new ProductStatVo((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }
}
