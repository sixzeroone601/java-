package com.example.jxc.controller;

import com.example.jxc.common.Result;
import com.example.jxc.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 报表管理控制器
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "报表管理", description = "统计分析报表和数据可视化接口")
public class ReportController {

    private final ReportService reportService;

    /**
     * 获取仪表盘数据
     */
    @GetMapping("/dashboard")
    @Operation(summary = "获取仪表盘数据", description = "获取首页仪表盘核心指标数据")
    public Result<ReportService.DashboardData> getDashboardData() {
        return Result.success(reportService.getDashboardData());
    }

    /**
     * 库存周转率报表
     */
    @GetMapping("/inventory-turnover")
    @Operation(summary = "库存周转率报表", description = "获取库存周转率分析报表")
    public Result<ReportService.InventoryTurnoverReport> getInventoryTurnoverReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(reportService.getInventoryTurnoverReport(startDate, endDate));
    }

    /**
     * 商品销售趋势分析
     */
    @GetMapping("/sales-trend")
    @Operation(summary = "销售趋势分析", description = "获取商品销售趋势分析报表")
    public Result<ReportService.SalesTrendReport> getSalesTrendReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(reportService.getSalesTrendReport(startDate, endDate));
    }

    /**
     * 采购分析报表
     */
    @GetMapping("/purchase-analysis")
    @Operation(summary = "采购分析报表", description = "获取采购分析报表")
    public Result<ReportService.PurchaseAnalysisReport> getPurchaseAnalysisReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(reportService.getPurchaseAnalysisReport(startDate, endDate));
    }

    /**
     * 利润分析报表
     */
    @GetMapping("/profit-analysis")
    @Operation(summary = "利润分析报表", description = "获取利润分析报表")
    public Result<ReportService.ProfitAnalysisReport> getProfitAnalysisReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(reportService.getProfitAnalysisReport(startDate, endDate));
    }
}