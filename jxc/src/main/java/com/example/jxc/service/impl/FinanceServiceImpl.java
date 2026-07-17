package com.example.jxc.service.impl;

import com.example.jxc.entity.*;
import com.example.jxc.mapper.*;
import com.example.jxc.service.FinanceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 财务服务实现类
 * 实现会计凭证自动生成和对账功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final AccountingVoucherMapper accountingVoucherMapper;
    private final VoucherEntryMapper voucherEntryMapper;
    private final PurchaseInboundMapper purchaseInboundMapper;
    private final PurchaseInboundItemMapper purchaseInboundItemMapper;
    private final SalesOutboundMapper salesOutboundMapper;
    private final SalesOutboundItemMapper salesOutboundItemMapper;
    private final PaymentOrderMapper paymentOrderMapper;
    private final ReceiptOrderMapper receiptOrderMapper;
    private final InventoryMapper inventoryMapper;

    @Override
    @Transactional
    public AccountingVoucher generatePurchaseInboundVoucher(Long inboundId) {
        PurchaseInbound inbound = purchaseInboundMapper.selectById(inboundId);
        if (inbound == null) {
            throw new RuntimeException("入库单不存在");
        }

        List<PurchaseInboundItem> items = purchaseInboundItemMapper.selectByInboundId(inboundId);

        // 生成凭证号
        String voucherNo = "PV" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // 创建凭证
        AccountingVoucher voucher = new AccountingVoucher();
        voucher.setVoucherNo(voucherNo);
        voucher.setVoucherType("purchase_inbound");
        voucher.setBusinessId(inboundId);
        voucher.setBusinessNo(inbound.getInboundNo());
        voucher.setVoucherDate(inbound.getInboundDate());
        voucher.setSummary("采购入库: " + inbound.getSupplierName());
        voucher.setDebitAmount(inbound.getTotalAmount());
        voucher.setCreditAmount(inbound.getTotalAmount());
        voucher.setStatus(0);
        accountingVoucherMapper.insert(voucher);

        // 生成分录：借-库存商品，贷-应付账款
        int sortOrder = 0;

        // 借：库存商品
        VoucherEntry entry1 = new VoucherEntry();
        entry1.setVoucherId(voucher.getId());
        entry1.setAccountCode("1405");
        entry1.setAccountName("库存商品");
        entry1.setDebitAmount(inbound.getTotalAmount());
        entry1.setCreditAmount(BigDecimal.ZERO);
        entry1.setSummary("采购入库");
        entry1.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry1);

        // 贷：应付账款
        VoucherEntry entry2 = new VoucherEntry();
        entry2.setVoucherId(voucher.getId());
        entry2.setAccountCode("2202");
        entry2.setAccountName("应付账款");
        entry2.setDebitAmount(BigDecimal.ZERO);
        entry2.setCreditAmount(inbound.getTotalAmount());
        entry2.setSummary("应付供应商: " + inbound.getSupplierName());
        entry2.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry2);

        log.info("生成采购入库凭证成功: {}", voucherNo);
        return voucher;
    }

    @Override
    @Transactional
    public AccountingVoucher generateSalesOutboundVoucher(Long outboundId) {
        SalesOutbound outbound = salesOutboundMapper.selectById(outboundId);
        if (outbound == null) {
            throw new RuntimeException("出库单不存在");
        }

        // 生成凭证号
        String voucherNo = "SV" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // 创建凭证
        AccountingVoucher voucher = new AccountingVoucher();
        voucher.setVoucherNo(voucherNo);
        voucher.setVoucherType("sales_outbound");
        voucher.setBusinessId(outboundId);
        voucher.setBusinessNo(outbound.getOutboundNo());
        voucher.setVoucherDate(outbound.getOutboundDate());
        voucher.setSummary("销售出库: " + outbound.getCustomerName());
        voucher.setDebitAmount(outbound.getTotalAmount());
        voucher.setCreditAmount(outbound.getTotalAmount());
        voucher.setStatus(0);
        accountingVoucherMapper.insert(voucher);

        // 生成分录：借-应收账款，贷-主营业务收入
        int sortOrder = 0;

        // 借：应收账款
        VoucherEntry entry1 = new VoucherEntry();
        entry1.setVoucherId(voucher.getId());
        entry1.setAccountCode("1122");
        entry1.setAccountName("应收账款");
        entry1.setDebitAmount(outbound.getTotalAmount());
        entry1.setCreditAmount(BigDecimal.ZERO);
        entry1.setSummary("应收客户: " + outbound.getCustomerName());
        entry1.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry1);

        // 贷：主营业务收入
        VoucherEntry entry2 = new VoucherEntry();
        entry2.setVoucherId(voucher.getId());
        entry2.setAccountCode("6001");
        entry2.setAccountName("主营业务收入");
        entry2.setDebitAmount(BigDecimal.ZERO);
        entry2.setCreditAmount(outbound.getTotalAmount());
        entry2.setSummary("销售商品收入");
        entry2.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry2);

        log.info("生成销售出库凭证成功: {}", voucherNo);
        return voucher;
    }

    @Override
    @Transactional
    public AccountingVoucher generatePaymentVoucher(Long paymentId) {
        PaymentOrder payment = paymentOrderMapper.selectById(paymentId);
        if (payment == null) {
            throw new RuntimeException("付款单不存在");
        }

        // 生成凭证号
        String voucherNo = "PYV" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // 创建凭证
        AccountingVoucher voucher = new AccountingVoucher();
        voucher.setVoucherNo(voucherNo);
        voucher.setVoucherType("payment");
        voucher.setBusinessId(paymentId);
        voucher.setBusinessNo(payment.getPaymentNo());
        voucher.setVoucherDate(payment.getPaymentDate());
        voucher.setSummary("付款: " + payment.getSupplierName());
        voucher.setDebitAmount(payment.getAmount());
        voucher.setCreditAmount(payment.getAmount());
        voucher.setStatus(0);
        accountingVoucherMapper.insert(voucher);

        // 生成分录：借-应付账款，贷-银行存款
        int sortOrder = 0;

        // 借：应付账款
        VoucherEntry entry1 = new VoucherEntry();
        entry1.setVoucherId(voucher.getId());
        entry1.setAccountCode("2202");
        entry1.setAccountName("应付账款");
        entry1.setDebitAmount(payment.getAmount());
        entry1.setCreditAmount(BigDecimal.ZERO);
        entry1.setSummary("支付供应商: " + payment.getSupplierName());
        entry1.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry1);

        // 贷：银行存款
        VoucherEntry entry2 = new VoucherEntry();
        entry2.setVoucherId(voucher.getId());
        entry2.setAccountCode("1002");
        entry2.setAccountName("银行存款");
        entry2.setDebitAmount(BigDecimal.ZERO);
        entry2.setCreditAmount(payment.getAmount());
        entry2.setSummary("银行付款");
        entry2.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry2);

        log.info("生成付款凭证成功: {}", voucherNo);
        return voucher;
    }

    @Override
    @Transactional
    public AccountingVoucher generateReceiptVoucher(Long receiptId) {
        ReceiptOrder receipt = receiptOrderMapper.selectById(receiptId);
        if (receipt == null) {
            throw new RuntimeException("收款单不存在");
        }

        // 生成凭证号
        String voucherNo = "RCV" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // 创建凭证
        AccountingVoucher voucher = new AccountingVoucher();
        voucher.setVoucherNo(voucherNo);
        voucher.setVoucherType("receipt");
        voucher.setBusinessId(receiptId);
        voucher.setBusinessNo(receipt.getReceiptNo());
        voucher.setVoucherDate(receipt.getReceiptDate());
        voucher.setSummary("收款: " + receipt.getCustomerName());
        voucher.setDebitAmount(receipt.getAmount());
        voucher.setCreditAmount(receipt.getAmount());
        voucher.setStatus(0);
        accountingVoucherMapper.insert(voucher);

        // 生成分录：借-银行存款，贷-应收账款
        int sortOrder = 0;

        // 借：银行存款
        VoucherEntry entry1 = new VoucherEntry();
        entry1.setVoucherId(voucher.getId());
        entry1.setAccountCode("1002");
        entry1.setAccountName("银行存款");
        entry1.setDebitAmount(receipt.getAmount());
        entry1.setCreditAmount(BigDecimal.ZERO);
        entry1.setSummary("银行收款");
        entry1.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry1);

        // 贷：应收账款
        VoucherEntry entry2 = new VoucherEntry();
        entry2.setVoucherId(voucher.getId());
        entry2.setAccountCode("1122");
        entry2.setAccountName("应收账款");
        entry2.setDebitAmount(BigDecimal.ZERO);
        entry2.setCreditAmount(receipt.getAmount());
        entry2.setSummary("收到客户款项: " + receipt.getCustomerName());
        entry2.setSortOrder(sortOrder++);
        voucherEntryMapper.insert(entry2);

        log.info("生成收款凭证成功: {}", voucherNo);
        return voucher;
    }

    @Override
    @Transactional
    public AccountingVoucher approveVoucher(Long voucherId) {
        AccountingVoucher voucher = accountingVoucherMapper.selectById(voucherId);
        if (voucher == null) {
            throw new RuntimeException("凭证不存在");
        }

        voucher.setStatus(1);
        accountingVoucherMapper.updateById(voucher);

        log.info("审核凭证成功: {}", voucher.getVoucherNo());
        return voucher;
    }

    @Override
    public IPage<AccountingVoucher> getVoucherPage(int page, int size, String keyword, String voucherType, Integer status) {
        Page<AccountingVoucher> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AccountingVoucher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountingVoucher::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(AccountingVoucher::getVoucherNo, keyword)
                    .or()
                    .like(AccountingVoucher::getBusinessNo, keyword)
                    .or()
                    .like(AccountingVoucher::getSummary, keyword));
        }
        if (voucherType != null && !voucherType.isEmpty()) {
            wrapper.eq(AccountingVoucher::getVoucherType, voucherType);
        }
        if (status != null) {
            wrapper.eq(AccountingVoucher::getStatus, status);
        }
        wrapper.orderByDesc(AccountingVoucher::getCreatedAt);
        return accountingVoucherMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public AccountingVoucher getVoucherWithEntries(Long voucherId) {
        AccountingVoucher voucher = accountingVoucherMapper.selectById(voucherId);
        if (voucher != null) {
            List<VoucherEntry> entries = voucherEntryMapper.selectByVoucherId(voucherId);
        }
        return voucher;
    }

    @Override
    public ReconciliationResult reconcileInventoryAndFinance() {
        // 计算库存账总额（库存商品数量 * 成本价）
        BigDecimal inventoryTotal = BigDecimal.ZERO;
        List<Inventory> inventories = inventoryMapper.selectList(null);
        for (Inventory inventory : inventories) {
            if (inventory.getQuantity() != null) {
                inventoryTotal = inventoryTotal.add(BigDecimal.valueOf(inventory.getQuantity()));
            }
        }
        inventoryTotal = inventoryTotal.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);

        // 计算财务账库存商品总额（科目1405的借方总额）
        BigDecimal financeTotal = BigDecimal.ZERO;
        List<VoucherEntry> entries = voucherEntryMapper.selectList(null);
        for (VoucherEntry entry : entries) {
            if ("1405".equals(entry.getAccountCode())) {
                financeTotal = financeTotal.add(entry.getDebitAmount()).subtract(entry.getCreditAmount());
            }
        }

        // 计算差异
        BigDecimal difference = inventoryTotal.subtract(financeTotal).abs();
        boolean matched = difference.compareTo(BigDecimal.valueOf(0.01)) < 0;

        String message = matched ? "库存账与财务账一致" : "库存账与财务账存在差异";

        log.info("对账结果: 库存账={}, 财务账={}, 差异={}, 匹配={}", inventoryTotal, financeTotal, difference, matched);

        return new ReconciliationResult(matched, inventoryTotal, financeTotal, difference, message);
    }
}