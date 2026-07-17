package com.example.jxc.service.impl;

import com.example.jxc.entity.*;
import com.example.jxc.mapper.*;
import com.example.jxc.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报表服务实现类
 * 提供库存周转率、销售趋势、采购分析、利润分析等报表
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final InventoryMapper inventoryMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderItemMapper purchaseOrderItemMapper;
    private final ProductMapper productMapper;

    @Override
    public DashboardData getDashboardData() {
        // 实时库存量
        Long totalInventory = inventoryMapper.selectList(null).stream()
                .mapToLong(inv -> inv.getQuantity() != null ? inv.getQuantity() : 0)
                .sum();

        // 今日销售额
        LocalDate today = LocalDate.now();
        BigDecimal todaySalesAmount = salesOrderMapper.selectList(null).stream()
                .filter(order -> today.equals(order.getOrderDate()))
                .map(order -> order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 今日采购额
        BigDecimal todayPurchaseAmount = purchaseOrderMapper.selectList(null).stream()
                .filter(order -> today.equals(order.getOrderDate()))
                .map(order -> order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 待处理订单数
        Long pendingOrders = salesOrderMapper.selectList(null).stream()
                .filter(order -> order.getStatus() == 0 || order.getStatus() == 1)
                .count();

        // 已完成订单数
        Long completedOrders = salesOrderMapper.selectList(null).stream()
                .filter(order -> order.getStatus() == 4)
                .count();

        // 库存不足商品数
        Long lowStockCount = (long) productMapper.selectLowStockProducts().size();

        // 总利润（简化计算）
        BigDecimal totalProfit = BigDecimal.ZERO;
        List<SalesOrder> completedOrdersList = salesOrderMapper.selectList(null).stream()
                .filter(order -> order.getStatus() == 4)
                .collect(Collectors.toList());
        for (SalesOrder order : completedOrdersList) {
            List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(order.getId());
            for (SalesOrderItem item : items) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null) {
                    BigDecimal cost = product.getCostPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    BigDecimal revenue = item.getAmount();
                    totalProfit = totalProfit.add(revenue.subtract(cost));
                }
            }
        }

        // 订单完成率
        Double orderCompletionRate = 0.0;
        Long totalOrders = salesOrderMapper.selectList(null).stream()
                .filter(order -> order.getStatus() != 5)
                .count();
        if (totalOrders > 0) {
            orderCompletionRate = completedOrders * 100.0 / totalOrders;
        }

        return new DashboardData(
                totalInventory,
                todaySalesAmount,
                todayPurchaseAmount,
                pendingOrders,
                completedOrders,
                lowStockCount,
                totalProfit,
                orderCompletionRate
        );
    }

    @Override
    public InventoryTurnoverReport getInventoryTurnoverReport(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(3);
        if (endDate == null) endDate = LocalDate.now();

        List<TurnoverItem> items = new ArrayList<>();

        // 查询期间内的销售出库商品
        Map<Long, Long> productSales = new HashMap<>();
        List<SalesOrder> salesOrders = salesOrderMapper.selectList(null).stream()
                .filter(order -> !order.getOrderDate().isBefore(startDate) && !order.getOrderDate().isAfter(endDate))
                .collect(Collectors.toList());

        for (SalesOrder order : salesOrders) {
            List<SalesOrderItem> itemsList = salesOrderItemMapper.selectByOrderId(order.getId());
            for (SalesOrderItem item : itemsList) {
                productSales.merge(item.getProductId(), (long) item.getQuantity(), Long::sum);
            }
        }

        // 计算每个商品的周转率
        int ranking = 1;
        for (Map.Entry<Long, Long> entry : productSales.entrySet()) {
            Product product = productMapper.selectById(entry.getKey());
            if (product == null) continue;

            // 销售成本 = 销售量 * 成本价
            BigDecimal costOfGoodsSold = product.getCostPrice().multiply(BigDecimal.valueOf(entry.getValue()));

            // 平均库存价值（简化：当前库存 * 成本价）
            List<Inventory> inventories = inventoryMapper.selectByProductId(entry.getKey());
            Long totalQuantity = inventories.stream()
                    .mapToLong(inv -> inv.getQuantity() != null ? inv.getQuantity() : 0)
                    .sum();
            BigDecimal averageInventory = product.getCostPrice().multiply(BigDecimal.valueOf(totalQuantity));

            // 周转率 = 销售成本 / 平均库存
            Double turnoverRate = 0.0;
            if (averageInventory.compareTo(BigDecimal.ZERO) > 0) {
                turnoverRate = costOfGoodsSold.divide(averageInventory, 4, RoundingMode.HALF_UP).doubleValue();
            }

            items.add(new TurnoverItem(
                    product.getProductName(),
                    product.getProductCode(),
                    costOfGoodsSold,
                    averageInventory,
                    turnoverRate,
                    ranking++
            ));
        }

        // 按周转率排序
        items.sort((a, b) -> Double.compare(b.turnoverRate(), a.turnoverRate()));

        // 计算总体周转率
        BigDecimal totalCostOfGoodsSold = items.stream()
                .map(TurnoverItem::costOfGoodsSold)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAverageInventory = items.stream()
                .map(TurnoverItem::averageInventory)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Double overallTurnoverRate = 0.0;
        if (totalAverageInventory.compareTo(BigDecimal.ZERO) > 0) {
            overallTurnoverRate = totalCostOfGoodsSold.divide(totalAverageInventory, 4, RoundingMode.HALF_UP).doubleValue();
        }

        return new InventoryTurnoverReport(items, overallTurnoverRate, totalCostOfGoodsSold, totalAverageInventory);
    }

    @Override
    public SalesTrendReport getSalesTrendReport(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(3);
        if (endDate == null) endDate = LocalDate.now();

        List<TrendItem> dailyTrend = new ArrayList<>();
        List<TrendItem> monthlyTrend = new ArrayList<>();
        List<ProductSales> topSellingProducts = new ArrayList<>();

        // 按日期分组统计销售额
        Map<LocalDate, BigDecimal> dailySales = new HashMap<>();
        Map<String, BigDecimal> monthlySales = new HashMap<>();
        Map<LocalDate, Long> dailyOrders = new HashMap<>();
        Map<String, Long> monthlyOrders = new HashMap<>();

        List<SalesOrder> salesOrders = salesOrderMapper.selectList(null).stream()
                .filter(order -> !order.getOrderDate().isBefore(startDate) && !order.getOrderDate().isAfter(endDate))
                .collect(Collectors.toList());

        for (SalesOrder order : salesOrders) {
            LocalDate date = order.getOrderDate();
            String month = date.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            dailySales.merge(date, order.getTotalAmount(), BigDecimal::add);
            monthlySales.merge(month, order.getTotalAmount(), BigDecimal::add);
            dailyOrders.merge(date, 1L, Long::sum);
            monthlyOrders.merge(month, 1L, Long::sum);
        }

        // 生成每日趋势
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            dailyTrend.add(new TrendItem(
                    date.toString(),
                    dailyOrders.getOrDefault(date, 0L),
                    dailySales.getOrDefault(date, BigDecimal.ZERO)
            ));
        }

        // 生成每月趋势
        monthlySales.keySet().stream().sorted().forEach(month -> {
            monthlyTrend.add(new TrendItem(
                    month,
                    monthlyOrders.getOrDefault(month, 0L),
                    monthlySales.getOrDefault(month, BigDecimal.ZERO)
            ));
        });

        // 统计商品销售排行
        Map<Long, Long> productSalesCount = new HashMap<>();
        Map<Long, BigDecimal> productSalesAmount = new HashMap<>();

        for (SalesOrder order : salesOrders) {
            List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(order.getId());
            for (SalesOrderItem item : items) {
                productSalesCount.merge(item.getProductId(), (long) item.getQuantity(), Long::sum);
                productSalesAmount.merge(item.getProductId(), item.getAmount(), BigDecimal::add);
            }
        }

        int ranking = 1;
        List<Map.Entry<Long, Long>> sortedProducts = productSalesCount.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toList());

        for (Map.Entry<Long, Long> entry : sortedProducts) {
            Product product = productMapper.selectById(entry.getKey());
            if (product == null) continue;

            topSellingProducts.add(new ProductSales(
                    product.getProductName(),
                    product.getProductCode(),
                    entry.getValue(),
                    productSalesAmount.get(entry.getKey()),
                    ranking++
            ));
        }

        return new SalesTrendReport(dailyTrend, monthlyTrend, topSellingProducts);
    }

    @Override
    public PurchaseAnalysisReport getPurchaseAnalysisReport(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(3);
        if (endDate == null) endDate = LocalDate.now();

        List<PurchaseItem> items = new ArrayList<>();
        List<SupplierPurchase> supplierRanking = new ArrayList<>();

        BigDecimal totalPurchaseAmount = BigDecimal.ZERO;
        Long totalPurchaseCount = 0L;

        // 统计供应商采购情况
        Map<Long, BigDecimal> supplierAmounts = new HashMap<>();
        Map<Long, Long> supplierCounts = new HashMap<>();

        List<PurchaseOrder> purchaseOrders = purchaseOrderMapper.selectList(null).stream()
                .filter(order -> !order.getOrderDate().isBefore(startDate) && !order.getOrderDate().isAfter(endDate))
                .collect(Collectors.toList());

        for (PurchaseOrder order : purchaseOrders) {
            totalPurchaseAmount = totalPurchaseAmount.add(order.getTotalAmount());
            totalPurchaseCount++;

            supplierAmounts.merge(order.getSupplierId(), order.getTotalAmount(), BigDecimal::add);
            supplierCounts.merge(order.getSupplierId(), 1L, Long::sum);

            List<PurchaseOrderItem> orderItems = purchaseOrderItemMapper.selectByOrderId(order.getId());
            for (PurchaseOrderItem item : orderItems) {
                boolean found = false;
                for (PurchaseItem pi : items) {
                    if (pi.productCode().equals(item.getProductCode())) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    Product product = productMapper.selectById(item.getProductId());
                    if (product != null) {
                        items.add(new PurchaseItem(
                                product.getProductName(),
                                product.getProductCode(),
                                (long) item.getQuantity(),
                                item.getAmount(),
                                item.getPrice()
                        ));
                    }
                }
            }
        }

        // 供应商排行
        int ranking = 1;
        supplierAmounts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .forEach(entry -> {
                    supplierRanking.add(new SupplierPurchase(
                            "",
                            entry.getValue(),
                            supplierCounts.get(entry.getKey()),
                            ranking++
                    ));
                });

        return new PurchaseAnalysisReport(items, totalPurchaseAmount, totalPurchaseCount, supplierRanking);
    }

    @Override
    public ProfitAnalysisReport getProfitAnalysisReport(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(3);
        if (endDate == null) endDate = LocalDate.now();

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        List<ProfitItem> productProfit = new ArrayList<>();
        List<ProfitItem> categoryProfit = new ArrayList<>();

        // 按商品统计利润
        Map<Long, BigDecimal> productRevenue = new HashMap<>();
        Map<Long, BigDecimal> productCost = new HashMap<>();

        List<SalesOrder> salesOrders = salesOrderMapper.selectList(null).stream()
                .filter(order -> !order.getOrderDate().isBefore(startDate) && !order.getOrderDate().isAfter(endDate))
                .collect(Collectors.toList());

        for (SalesOrder order : salesOrders) {
            List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(order.getId());
            for (SalesOrderItem item : items) {
                Product product = productMapper.selectById(item.getProductId());
                if (product == null) continue;

                BigDecimal revenue = item.getAmount();
                BigDecimal cost = product.getCostPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

                productRevenue.merge(item.getProductId(), revenue, BigDecimal::add);
                productCost.merge(item.getProductId(), cost, BigDecimal::add);

                totalRevenue = totalRevenue.add(revenue);
                totalCost = totalCost.add(cost);
            }
        }

        // 生成商品利润列表
        int ranking = 1;
        List<Map.Entry<Long, BigDecimal>> sortedProducts = productRevenue.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .collect(Collectors.toList());

        for (Map.Entry<Long, BigDecimal> entry : sortedProducts) {
            Product product = productMapper.selectById(entry.getKey());
            if (product == null) continue;

            BigDecimal revenue = entry.getValue();
            BigDecimal cost = productCost.get(entry.getKey());
            BigDecimal profit = revenue.subtract(cost);
            Double profitMargin = 0.0;
            if (revenue.compareTo(BigDecimal.ZERO) > 0) {
                profitMargin = profit.divide(revenue, 4, RoundingMode.HALF_UP).doubleValue() * 100;
            }

            productProfit.add(new ProfitItem(
                    product.getProductName(),
                    revenue,
                    cost,
                    profit,
                    profitMargin,
                    ranking++
            ));
        }

        BigDecimal grossProfit = totalRevenue.subtract(totalCost);
        Double grossProfitMargin = 0.0;
        if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            grossProfitMargin = grossProfit.divide(totalRevenue, 4, RoundingMode.HALF_UP).doubleValue() * 100;
        }

        return new ProfitAnalysisReport(totalRevenue, totalCost, grossProfit, grossProfitMargin, productProfit, categoryProfit);
    }
}