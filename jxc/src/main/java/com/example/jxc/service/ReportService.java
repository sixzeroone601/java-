package com.example.jxc.service;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 报表服务接口
 */
public interface ReportService {

    /**
     * 获取仪表盘数据
     */
    DashboardData getDashboardData();

    /**
     * 库存周转率报表
     */
    InventoryTurnoverReport getInventoryTurnoverReport(LocalDate startDate, LocalDate endDate);

    /**
     * 商品销售趋势分析
     */
    SalesTrendReport getSalesTrendReport(LocalDate startDate, LocalDate endDate);

    /**
     * 采购分析报表
     */
    PurchaseAnalysisReport getPurchaseAnalysisReport(LocalDate startDate, LocalDate endDate);

    /**
     * 利润分析报表
     */
    ProfitAnalysisReport getProfitAnalysisReport(LocalDate startDate, LocalDate endDate);

    /**
     * 仪表盘数据
     */
    record DashboardData(
            Long totalInventory,
            BigDecimal todaySalesAmount,
            BigDecimal todayPurchaseAmount,
            Long pendingOrders,
            Long completedOrders,
            Long lowStockCount,
            BigDecimal totalProfit,
            Double orderCompletionRate
    ) {}

    /**
     * 库存周转率报表
     */
    record InventoryTurnoverReport(
            List<TurnoverItem> items,
            Double overallTurnoverRate,
            BigDecimal totalCostOfGoodsSold,
            BigDecimal averageInventoryValue
    ) {}

    /**
     * 周转项目
     */
    record TurnoverItem(
            String productName,
            String productCode,
            BigDecimal costOfGoodsSold,
            BigDecimal averageInventory,
            Double turnoverRate,
            Integer ranking
    ) {}

    /**
     * 销售趋势报表
     */
    record SalesTrendReport(
            List<TrendItem> dailyTrend,
            List<TrendItem> monthlyTrend,
            List<ProductSales> topSellingProducts
    ) {}

    /**
     * 趋势项目
     */
    record TrendItem(
            String period,
            Long orderCount,
            BigDecimal salesAmount
    ) {}

    /**
     * 商品销售排行
     */
    record ProductSales(
            String productName,
            String productCode,
            Long salesCount,
            BigDecimal salesAmount,
            Integer ranking
    ) {}

    /**
     * 采购分析报表
     */
    record PurchaseAnalysisReport(
            List<PurchaseItem> items,
            BigDecimal totalPurchaseAmount,
            Long totalPurchaseCount,
            List<SupplierPurchase> supplierRanking
    ) {}

    /**
     * 采购项目
     */
    record PurchaseItem(
            String productName,
            String productCode,
            Long purchaseCount,
            BigDecimal purchaseAmount,
            BigDecimal avgPrice
    ) {}

    /**
     * 供应商采购排行
     */
    record SupplierPurchase(
            String supplierName,
            BigDecimal purchaseAmount,
            Long purchaseCount,
            Integer ranking
    ) {}

    /**
     * 利润分析报表
     */
    record ProfitAnalysisReport(
            BigDecimal totalRevenue,
            BigDecimal totalCost,
            BigDecimal grossProfit,
            Double grossProfitMargin,
            List<ProfitItem> productProfit,
            List<ProfitItem> categoryProfit
    ) {}

    /**
     * 利润项目
     */
    record ProfitItem(
            String name,
            BigDecimal revenue,
            BigDecimal cost,
            BigDecimal profit,
            Double profitMargin,
            Integer ranking
    ) {}
}