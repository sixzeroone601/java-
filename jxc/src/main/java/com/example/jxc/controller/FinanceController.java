package com.example.jxc.controller;

import com.example.jxc.common.Result;
import com.example.jxc.entity.AccountingVoucher;
import com.example.jxc.service.FinanceService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 财务集成控制器
 */
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
@Tag(name = "财务集成", description = "会计凭证生成、对账等接口")
public class FinanceController {

    private final FinanceService financeService;

    /**
     * 根据采购入库单生成凭证
     */
    @PostMapping("/voucher/purchase-inbound/{inboundId}")
    @Operation(summary = "生成采购入库凭证", description = "根据采购入库单自动生成会计凭证")
    public Result<AccountingVoucher> generatePurchaseInboundVoucher(@PathVariable Long inboundId) {
        return Result.success("生成成功", financeService.generatePurchaseInboundVoucher(inboundId));
    }

    /**
     * 根据销售出库单生成凭证
     */
    @PostMapping("/voucher/sales-outbound/{outboundId}")
    @Operation(summary = "生成销售出库凭证", description = "根据销售出库单自动生成会计凭证")
    public Result<AccountingVoucher> generateSalesOutboundVoucher(@PathVariable Long outboundId) {
        return Result.success("生成成功", financeService.generateSalesOutboundVoucher(outboundId));
    }

    /**
     * 根据付款单生成凭证
     */
    @PostMapping("/voucher/payment/{paymentId}")
    @Operation(summary = "生成付款凭证", description = "根据付款单自动生成会计凭证")
    public Result<AccountingVoucher> generatePaymentVoucher(@PathVariable Long paymentId) {
        return Result.success("生成成功", financeService.generatePaymentVoucher(paymentId));
    }

    /**
     * 根据收款单生成凭证
     */
    @PostMapping("/voucher/receipt/{receiptId}")
    @Operation(summary = "生成收款凭证", description = "根据收款单自动生成会计凭证")
    public Result<AccountingVoucher> generateReceiptVoucher(@PathVariable Long receiptId) {
        return Result.success("生成成功", financeService.generateReceiptVoucher(receiptId));
    }

    /**
     * 审核凭证
     */
    @PutMapping("/voucher/{voucherId}/approve")
    @Operation(summary = "审核凭证", description = "审核会计凭证")
    public Result<AccountingVoucher> approveVoucher(@PathVariable Long voucherId) {
        return Result.success("审核成功", financeService.approveVoucher(voucherId));
    }

    /**
     * 查询凭证列表
     */
    @GetMapping("/voucher")
    @Operation(summary = "查询凭证列表", description = "分页查询会计凭证")
    public Result<IPage<AccountingVoucher>> listVoucher(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String voucherType,
            @RequestParam(required = false) Integer status) {
        return Result.success(financeService.getVoucherPage(page, size, keyword, voucherType, status));
    }

    /**
     * 查询凭证详情
     */
    @GetMapping("/voucher/{voucherId}")
    @Operation(summary = "查询凭证详情", description = "查询凭证详情（包含分录）")
    public Result<AccountingVoucher> getVoucher(@PathVariable Long voucherId) {
        return Result.success(financeService.getVoucherWithEntries(voucherId));
    }

    /**
     * 对账检查
     */
    @GetMapping("/reconciliation")
    @Operation(summary = "对账检查", description = "库存账与财务账对账检查")
    public Result<FinanceService.ReconciliationResult> reconcile() {
        return Result.success(financeService.reconcileInventoryAndFinance());
    }
}