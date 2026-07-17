package com.example.jxc.service;

import com.example.jxc.entity.AccountingVoucher;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;

/**
 * 财务服务接口
 */
public interface FinanceService {

    /**
     * 根据采购入库单生成会计凭证
     */
    AccountingVoucher generatePurchaseInboundVoucher(Long inboundId);

    /**
     * 根据销售出库单生成会计凭证
     */
    AccountingVoucher generateSalesOutboundVoucher(Long outboundId);

    /**
     * 根据付款单生成会计凭证
     */
    AccountingVoucher generatePaymentVoucher(Long paymentId);

    /**
     * 根据收款单生成会计凭证
     */
    AccountingVoucher generateReceiptVoucher(Long receiptId);

    /**
     * 审核凭证
     */
    AccountingVoucher approveVoucher(Long voucherId);

    /**
     * 查询凭证列表
     */
    IPage<AccountingVoucher> getVoucherPage(int page, int size, String keyword, String voucherType, Integer status);

    /**
     * 查询凭证详情（包含分录）
     */
    AccountingVoucher getVoucherWithEntries(Long voucherId);

    /**
     * 对账检查（库存账与财务账）
     */
    ReconciliationResult reconcileInventoryAndFinance();

    /**
     * 对账结果记录
     */
    record ReconciliationResult(
            boolean matched,
            BigDecimal inventoryTotal,
            BigDecimal financeTotal,
            BigDecimal difference,
            String message
    ) {}
}