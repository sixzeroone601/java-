package com.example.jxc.service.impl;

import com.example.jxc.common.ResultCode;
import com.example.jxc.entity.*;
import com.example.jxc.exception.BusinessException;
import com.example.jxc.mapper.*;
import com.example.jxc.service.InventoryService;
import com.example.jxc.service.PurchaseService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 采购服务实现类
 * 实现采购订单→入库单→付款单的完整业务流程
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderItemMapper purchaseOrderItemMapper;
    private final PurchaseInboundMapper purchaseInboundMapper;
    private final PurchaseInboundItemMapper purchaseInboundItemMapper;
    private final PaymentOrderMapper paymentOrderMapper;
    private final InventoryService inventoryService;
    private final SupplierMapper supplierMapper;
    private final WarehouseMapper warehouseMapper;

    @Override
    @Transactional
    public PurchaseOrder createOrder(PurchaseOrder order, List<PurchaseOrderItemDTO> items) {
        // 生成订单号
        String orderNo = "PO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        order.setOrderNo(orderNo);
        order.setStatus(0); // 草稿状态
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(BigDecimal.ZERO);
        order.setInboundAmount(BigDecimal.ZERO);
        order.setPaidAmount(BigDecimal.ZERO);

        // 查询供应商和仓库信息
        if (order.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(order.getSupplierId());
            if (supplier != null) {
                order.setSupplierName(supplier.getSupplierName());
            }
        }
        if (order.getWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(order.getWarehouseId());
            if (warehouse != null) {
                order.setWarehouseName(warehouse.getWarehouseName());
            }
        }

        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseOrderItemDTO item : items) {
            totalAmount = totalAmount.add(item.amount());
        }
        order.setTotalAmount(totalAmount);

        // 保存订单
        purchaseOrderMapper.insert(order);

        // 保存订单明细
        for (PurchaseOrderItemDTO item : items) {
            PurchaseOrderItem orderItem = new PurchaseOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(item.productId());
            orderItem.setProductCode(item.productCode());
            orderItem.setProductName(item.productName());
            orderItem.setSpecification(item.specification());
            orderItem.setUnit(item.unit());
            orderItem.setQuantity(item.quantity());
            orderItem.setInboundQuantity(0);
            orderItem.setPrice(item.price());
            orderItem.setAmount(item.amount());
            purchaseOrderItemMapper.insert(orderItem);
        }

        log.info("创建采购订单成功: {}", orderNo);
        return order;
    }

    @Override
    @Transactional
    public PurchaseOrder approveOrder(Long orderId) {
        PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "采购订单不存在");
        }

        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "订单状态不允许审核");
        }

        // 获取当前用户ID
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        order.setStatus(2); // 已审核
        order.setApprovedBy(getCurrentUserId());
        order.setApprovedAt(LocalDateTime.now());
        purchaseOrderMapper.updateById(order);

        log.info("审核采购订单成功: {}", order.getOrderNo());
        return order;
    }

    @Override
    @Transactional
    public PurchaseOrder cancelOrder(Long orderId) {
        PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "采购订单不存在");
        }

        if (order.getStatus() == 2) {
            // 已审核的订单需要检查是否有已入库记录
            List<PurchaseInbound> inbounds = purchaseInboundMapper.selectByOrderId(orderId);
            for (PurchaseInbound inbound : inbounds) {
                if (inbound.getStatus() == 2) {
                    throw new BusinessException(ResultCode.STATUS_ERROR, "订单已有已入库记录，无法取消");
                }
            }
        }

        order.setStatus(3); // 已取消
        purchaseOrderMapper.updateById(order);

        log.info("取消采购订单: {}", order.getOrderNo());
        return order;
    }

    @Override
    public PurchaseOrder getOrder(Long orderId) {
        return purchaseOrderMapper.selectById(orderId);
    }

    @Override
    public PurchaseOrder getOrderByNo(String orderNo) {
        return purchaseOrderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public IPage<PurchaseOrder> getOrderPage(int page, int size, String keyword, Integer status) {
        Page<PurchaseOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrder::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(PurchaseOrder::getOrderNo, keyword)
                    .or()
                    .like(PurchaseOrder::getSupplierName, keyword));
        }
        if (status != null) {
            wrapper.eq(PurchaseOrder::getStatus, status);
        }
        wrapper.orderByDesc(PurchaseOrder::getCreatedAt);
        return purchaseOrderMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public PurchaseInbound createInbound(Long orderId, List<InboundItemDTO> items) {
        PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "采购订单不存在");
        }

        if (order.getStatus() != 2) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "采购订单未审核，无法生成入库单");
        }

        // 生成入库单号
        String inboundNo = "PI" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        PurchaseInbound inbound = new PurchaseInbound();
        inbound.setInboundNo(inboundNo);
        inbound.setOrderId(orderId);
        inbound.setOrderNo(order.getOrderNo());
        inbound.setSupplierId(order.getSupplierId());
        inbound.setSupplierName(order.getSupplierName());
        inbound.setWarehouseId(order.getWarehouseId());
        inbound.setWarehouseName(order.getWarehouseName());
        inbound.setInboundDate(LocalDate.now());
        inbound.setTotalAmount(BigDecimal.ZERO);
        inbound.setStatus(1); // 待审核

        purchaseInboundMapper.insert(inbound);

        // 计算总金额并保存入库明细
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (InboundItemDTO item : items) {
            PurchaseOrderItem orderItem = purchaseOrderItemMapper.selectById(item.orderItemId());
            if (orderItem == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "订单明细不存在");
            }

            // 检查入库数量是否超过采购数量
            if (orderItem.getInboundQuantity() + item.quantity() > orderItem.getQuantity()) {
                throw new BusinessException(ResultCode.VALIDATION_ERROR, "入库数量超过采购数量");
            }

            PurchaseInboundItem inboundItem = new PurchaseInboundItem();
            inboundItem.setInboundId(inbound.getId());
            inboundItem.setOrderItemId(item.orderItemId());
            inboundItem.setProductId(item.productId());
            inboundItem.setProductCode(orderItem.getProductCode());
            inboundItem.setProductName(orderItem.getProductName());
            inboundItem.setSpecification(orderItem.getSpecification());
            inboundItem.setUnit(orderItem.getUnit());
            inboundItem.setQuantity(item.quantity());
            inboundItem.setPrice(item.price());
            inboundItem.setAmount(item.price().multiply(BigDecimal.valueOf(item.quantity())));
            inboundItem.setBatchNo(item.batchNo());
            if (item.expiryDate() != null) {
                inboundItem.setExpiryDate(LocalDate.parse(item.expiryDate()));
            }
            inboundItem.setLocationId(item.locationId());

            purchaseInboundItemMapper.insert(inboundItem);
            totalAmount = totalAmount.add(inboundItem.getAmount());
        }

        inbound.setTotalAmount(totalAmount);
        purchaseInboundMapper.updateById(inbound);

        log.info("创建采购入库单成功: {}", inboundNo);
        return inbound;
    }

    @Override
    @Transactional
    public PurchaseInbound approveInbound(Long inboundId) {
        PurchaseInbound inbound = purchaseInboundMapper.selectById(inboundId);
        if (inbound == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "入库单不存在");
        }

        if (inbound.getStatus() != 1) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "入库单状态不允许审核");
        }

        // 获取入库明细
        List<PurchaseInboundItem> items = purchaseInboundItemMapper.selectByInboundId(inboundId);

        // 执行库存入库
        for (PurchaseInboundItem item : items) {
            inventoryService.stockIn(
                    item.getProductId(),
                    inbound.getWarehouseId(),
                    item.getLocationId(),
                    item.getQuantity(),
                    item.getBatchNo(),
                    item.getExpiryDate()
            );

            // 更新采购订单明细的已入库数量
            PurchaseOrderItem orderItem = purchaseOrderItemMapper.selectById(item.getOrderItemId());
            if (orderItem != null) {
                orderItem.setInboundQuantity(orderItem.getInboundQuantity() + item.getQuantity());
                purchaseOrderItemMapper.updateById(orderItem);
            }
        }

        // 更新入库单状态
        inbound.setStatus(2); // 已审核(已入库)
        inbound.setApprovedBy(getCurrentUserId());
        inbound.setApprovedAt(LocalDateTime.now());
        purchaseInboundMapper.updateById(inbound);

        // 更新采购订单的已入库金额
        PurchaseOrder order = purchaseOrderMapper.selectById(inbound.getOrderId());
        if (order != null) {
            order.setInboundAmount(order.getInboundAmount().add(inbound.getTotalAmount()));
            purchaseOrderMapper.updateById(order);
        }

        log.info("审核采购入库单成功: {}", inbound.getInboundNo());
        return inbound;
    }

    @Override
    public IPage<PurchaseInbound> getInboundPage(int page, int size, String keyword, Integer status) {
        Page<PurchaseInbound> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PurchaseInbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseInbound::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(PurchaseInbound::getInboundNo, keyword)
                    .or()
                    .like(PurchaseInbound::getOrderNo, keyword)
                    .or()
                    .like(PurchaseInbound::getSupplierName, keyword));
        }
        if (status != null) {
            wrapper.eq(PurchaseInbound::getStatus, status);
        }
        wrapper.orderByDesc(PurchaseInbound::getCreatedAt);
        return purchaseInboundMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public PaymentOrder createPayment(Long orderId, BigDecimal amount, String paymentMethod) {
        PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "采购订单不存在");
        }

        // 检查付款金额是否超过待付款金额
        BigDecimal pendingAmount = order.getTotalAmount().subtract(order.getPaidAmount());
        if (amount.compareTo(pendingAmount) > 0) {
            throw new BusinessException(ResultCode.VALIDATION_ERROR, "付款金额超过待付款金额");
        }

        // 生成付款单号
        String paymentNo = "PY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        PaymentOrder payment = new PaymentOrder();
        payment.setPaymentNo(paymentNo);
        payment.setOrderId(orderId);
        payment.setOrderNo(order.getOrderNo());
        payment.setSupplierId(order.getSupplierId());
        payment.setSupplierName(order.getSupplierName());
        payment.setPaymentDate(LocalDate.now());
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(0); // 待审核

        paymentOrderMapper.insert(payment);

        log.info("创建付款单成功: {}", paymentNo);
        return payment;
    }

    @Override
    @Transactional
    public PaymentOrder approvePayment(Long paymentId) {
        PaymentOrder payment = paymentOrderMapper.selectById(paymentId);
        if (payment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != 0) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "付款单状态不允许审核");
        }

        payment.setStatus(1); // 已审核
        payment.setApprovedBy(getCurrentUserId());
        payment.setApprovedAt(LocalDateTime.now());
        paymentOrderMapper.updateById(payment);

        // 更新采购订单的已付款金额
        PurchaseOrder order = purchaseOrderMapper.selectById(payment.getOrderId());
        if (order != null) {
            order.setPaidAmount(order.getPaidAmount().add(payment.getAmount()));
            purchaseOrderMapper.updateById(order);
        }

        log.info("审核付款单成功: {}", payment.getPaymentNo());
        return payment;
    }

    @Override
    public IPage<PaymentOrder> getPaymentPage(int page, int size, String keyword, Integer status) {
        Page<PaymentOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(PaymentOrder::getPaymentNo, keyword)
                    .or()
                    .like(PaymentOrder::getOrderNo, keyword)
                    .or()
                    .like(PaymentOrder::getSupplierName, keyword));
        }
        if (status != null) {
            wrapper.eq(PaymentOrder::getStatus, status);
        }
        wrapper.orderByDesc(PaymentOrder::getCreatedAt);
        return paymentOrderMapper.selectPage(pageParam, wrapper);
    }

    /**
     * 获取当前用户ID（简化实现，实际应从用户详情中获取）
     */
    private Long getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return 1L; // 简化处理
    }
}