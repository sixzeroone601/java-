package com.example.jxc.service.impl;

import com.example.jxc.common.ResultCode;
import com.example.jxc.entity.*;
import com.example.jxc.exception.BusinessException;
import com.example.jxc.mapper.*;
import com.example.jxc.service.InventoryService;
import com.example.jxc.service.SalesService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 销售服务实现类
 * 实现销售订单→出库单→发货单→收款单的完整业务流程
 * 包含库存预占/锁库功能，防止超卖
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesServiceImpl implements SalesService {

    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final SalesOutboundMapper salesOutboundMapper;
    private final SalesOutboundItemMapper salesOutboundItemMapper;
    private final DeliveryOrderMapper deliveryOrderMapper;
    private final ReceiptOrderMapper receiptOrderMapper;
    private final InventoryService inventoryService;
    private final CustomerMapper customerMapper;
    private final WarehouseMapper warehouseMapper;

    @Override
    @Transactional
    public SalesOrder createOrder(SalesOrder order, List<SalesOrderItemDTO> items) {
        // 生成订单号
        String orderNo = "SO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        order.setOrderNo(orderNo);
        order.setStatus(0); // 草稿状态
        order.setLocked(0); // 未锁库
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(BigDecimal.ZERO);
        order.setOutboundAmount(BigDecimal.ZERO);
        order.setReceivedAmount(BigDecimal.ZERO);

        // 查询客户和仓库信息
        if (order.getCustomerId() != null) {
            Customer customer = customerMapper.selectById(order.getCustomerId());
            if (customer != null) {
                order.setCustomerName(customer.getCustomerName());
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
        for (SalesOrderItemDTO item : items) {
            totalAmount = totalAmount.add(item.amount());
        }
        order.setTotalAmount(totalAmount);

        // 保存订单
        salesOrderMapper.insert(order);

        // 保存订单明细
        for (SalesOrderItemDTO item : items) {
            SalesOrderItem orderItem = new SalesOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(item.productId());
            orderItem.setProductCode(item.productCode());
            orderItem.setProductName(item.productName());
            orderItem.setSpecification(item.specification());
            orderItem.setUnit(item.unit());
            orderItem.setQuantity(item.quantity());
            orderItem.setOutboundQuantity(0);
            orderItem.setPrice(item.price());
            orderItem.setAmount(item.amount());
            orderItem.setBatchNo(item.batchNo());
            salesOrderItemMapper.insert(orderItem);
        }

        log.info("创建销售订单成功: {}", orderNo);
        return order;
    }

    @Override
    @Transactional
    public SalesOrder approveOrder(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "销售订单不存在");
        }

        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "订单状态不允许审核");
        }

        // 获取订单明细
        List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(orderId);

        // 构建锁库项列表
        List<InventoryService.LockItem> lockItems = new ArrayList<>();
        for (SalesOrderItem item : items) {
            lockItems.add(new InventoryService.LockItem(
                    item.getProductId(),
                    order.getWarehouseId(),
                    null,
                    item.getBatchNo(),
                    item.getQuantity()
            ));
        }

        // 执行锁库
        try {
            inventoryService.lockInventory(orderId, "sales", lockItems);
        } catch (BusinessException e) {
            throw new BusinessException(ResultCode.LOCK_FAILED, "锁库失败: " + e.getMessage());
        }

        // 更新订单状态
        order.setStatus(2); // 已审核(已锁库)
        order.setLocked(1); // 已锁库
        order.setApprovedBy(getCurrentUserId());
        order.setApprovedAt(LocalDateTime.now());
        salesOrderMapper.updateById(order);

        log.info("审核销售订单成功(已锁库): {}", order.getOrderNo());
        return order;
    }

    @Override
    @Transactional
    public SalesOrder cancelOrder(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "销售订单不存在");
        }

        if (order.getStatus() == 4) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "订单已完成，无法取消");
        }

        // 如果已锁库，执行解锁
        if (order.getLocked() != null && order.getLocked() == 1) {
            inventoryService.unlockInventory(orderId, "sales");
        }

        order.setStatus(5); // 已取消
        order.setLocked(0); // 未锁库
        salesOrderMapper.updateById(order);

        log.info("取消销售订单(已解锁库存): {}", order.getOrderNo());
        return order;
    }

    @Override
    public SalesOrder getOrder(Long orderId) {
        return salesOrderMapper.selectById(orderId);
    }

    @Override
    public SalesOrder getOrderByNo(String orderNo) {
        return salesOrderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public IPage<SalesOrder> getOrderPage(int page, int size, String keyword, Integer status) {
        Page<SalesOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOrder::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(SalesOrder::getOrderNo, keyword)
                    .or()
                    .like(SalesOrder::getCustomerName, keyword));
        }
        if (status != null) {
            wrapper.eq(SalesOrder::getStatus, status);
        }
        wrapper.orderByDesc(SalesOrder::getCreatedAt);
        return salesOrderMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public SalesOutbound createOutbound(Long orderId, List<OutboundItemDTO> items) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "销售订单不存在");
        }

        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "销售订单未审核或已完成，无法生成出库单");
        }

        // 生成出库单号
        String outboundNo = "SOUT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        SalesOutbound outbound = new SalesOutbound();
        outbound.setOutboundNo(outboundNo);
        outbound.setOrderId(orderId);
        outbound.setOrderNo(order.getOrderNo());
        outbound.setCustomerId(order.getCustomerId());
        outbound.setCustomerName(order.getCustomerName());
        outbound.setWarehouseId(order.getWarehouseId());
        outbound.setWarehouseName(order.getWarehouseName());
        outbound.setOutboundDate(LocalDate.now());
        outbound.setTotalAmount(BigDecimal.ZERO);
        outbound.setStatus(1); // 待审核

        salesOutboundMapper.insert(outbound);

        // 计算总金额并保存出库明细
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OutboundItemDTO item : items) {
            SalesOrderItem orderItem = salesOrderItemMapper.selectById(item.orderItemId());
            if (orderItem == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "订单明细不存在");
            }

            // 检查出库数量是否超过未出库数量
            if (orderItem.getOutboundQuantity() + item.quantity() > orderItem.getQuantity()) {
                throw new BusinessException(ResultCode.VALIDATION_ERROR, "出库数量超过订单数量");
            }

            SalesOutboundItem outboundItem = new SalesOutboundItem();
            outboundItem.setOutboundId(outbound.getId());
            outboundItem.setOrderItemId(item.orderItemId());
            outboundItem.setProductId(item.productId());
            outboundItem.setProductCode(orderItem.getProductCode());
            outboundItem.setProductName(orderItem.getProductName());
            outboundItem.setSpecification(orderItem.getSpecification());
            outboundItem.setUnit(orderItem.getUnit());
            outboundItem.setQuantity(item.quantity());
            outboundItem.setPrice(item.price());
            outboundItem.setAmount(item.price().multiply(BigDecimal.valueOf(item.quantity())));
            outboundItem.setBatchNo(item.batchNo());
            outboundItem.setLocationId(item.locationId());

            salesOutboundItemMapper.insert(outboundItem);
            totalAmount = totalAmount.add(outboundItem.getAmount());
        }

        outbound.setTotalAmount(totalAmount);
        salesOutboundMapper.updateById(outbound);

        log.info("创建销售出库单成功: {}", outboundNo);
        return outbound;
    }

    @Override
    @Transactional
    public SalesOutbound approveOutbound(Long outboundId) {
        SalesOutbound outbound = salesOutboundMapper.selectById(outboundId);
        if (outbound == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }

        if (outbound.getStatus() != 1) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "出库单状态不允许审核");
        }

        // 获取出库明细
        List<SalesOutboundItem> items = salesOutboundItemMapper.selectByOutboundId(outboundId);

        // 执行库存出库（扣减已锁定库存）
        inventoryService.deductLockedInventory(outbound.getOrderId(), "sales");

        // 更新出库明细对应的订单明细
        for (SalesOutboundItem item : items) {
            SalesOrderItem orderItem = salesOrderItemMapper.selectById(item.getOrderItemId());
            if (orderItem != null) {
                orderItem.setOutboundQuantity(orderItem.getOutboundQuantity() + item.getQuantity());
                salesOrderItemMapper.updateById(orderItem);
            }
        }

        // 更新出库单状态
        outbound.setStatus(2); // 已审核(已出库)
        outbound.setApprovedBy(getCurrentUserId());
        outbound.setApprovedAt(LocalDateTime.now());
        salesOutboundMapper.updateById(outbound);

        // 更新销售订单状态和已出库金额
        SalesOrder order = salesOrderMapper.selectById(outbound.getOrderId());
        if (order != null) {
            order.setOutboundAmount(order.getOutboundAmount().add(outbound.getTotalAmount()));

            // 检查是否全部出库
            boolean allOutbound = true;
            List<SalesOrderItem> orderItems = salesOrderItemMapper.selectByOrderId(order.getId());
            for (SalesOrderItem orderItem : orderItems) {
                if (orderItem.getOutboundQuantity() < orderItem.getQuantity()) {
                    allOutbound = false;
                    break;
                }
            }

            if (allOutbound) {
                order.setStatus(4); // 已完成
            } else {
                order.setStatus(3); // 部分发货
            }
            salesOrderMapper.updateById(order);
        }

        log.info("审核销售出库单成功: {}", outbound.getOutboundNo());
        return outbound;
    }

    @Override
    public IPage<SalesOutbound> getOutboundPage(int page, int size, String keyword, Integer status) {
        Page<SalesOutbound> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SalesOutbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOutbound::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(SalesOutbound::getOutboundNo, keyword)
                    .or()
                    .like(SalesOutbound::getOrderNo, keyword)
                    .or()
                    .like(SalesOutbound::getCustomerName, keyword));
        }
        if (status != null) {
            wrapper.eq(SalesOutbound::getStatus, status);
        }
        wrapper.orderByDesc(SalesOutbound::getCreatedAt);
        return salesOutboundMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public DeliveryOrder createDelivery(Long outboundId, DeliveryDTO dto) {
        SalesOutbound outbound = salesOutboundMapper.selectById(outboundId);
        if (outbound == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }

        if (outbound.getStatus() != 2) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "出库单未审核，无法发货");
        }

        // 生成发货单号
        String deliveryNo = "DEL" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        DeliveryOrder delivery = new DeliveryOrder();
        delivery.setDeliveryNo(deliveryNo);
        delivery.setOutboundId(outboundId);
        delivery.setOutboundNo(outbound.getOutboundNo());
        delivery.setOrderId(outbound.getOrderId());
        delivery.setOrderNo(outbound.getOrderNo());
        delivery.setCustomerId(outbound.getCustomerId());
        delivery.setCustomerName(outbound.getCustomerName());
        delivery.setAddress(dto.address());
        delivery.setReceiver(dto.receiver());
        delivery.setPhone(dto.phone());
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setLogisticsCompany(dto.logisticsCompany());
        delivery.setTrackingNo(dto.trackingNo());
        delivery.setStatus(0); // 待发货

        deliveryOrderMapper.insert(delivery);

        log.info("创建发货单成功: {}", deliveryNo);
        return delivery;
    }

    @Override
    @Transactional
    public DeliveryOrder updateDeliveryStatus(Long deliveryId, Integer status) {
        DeliveryOrder delivery = deliveryOrderMapper.selectById(deliveryId);
        if (delivery == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "发货单不存在");
        }

        delivery.setStatus(status);
        deliveryOrderMapper.updateById(delivery);

        log.info("更新发货单状态: {} -> {}", delivery.getDeliveryNo(), status);
        return delivery;
    }

    @Override
    public IPage<DeliveryOrder> getDeliveryPage(int page, int size, String keyword, Integer status) {
        Page<DeliveryOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<DeliveryOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeliveryOrder::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(DeliveryOrder::getDeliveryNo, keyword)
                    .or()
                    .like(DeliveryOrder::getOrderNo, keyword)
                    .or()
                    .like(DeliveryOrder::getCustomerName, keyword));
        }
        if (status != null) {
            wrapper.eq(DeliveryOrder::getStatus, status);
        }
        wrapper.orderByDesc(DeliveryOrder::getCreatedAt);
        return deliveryOrderMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public ReceiptOrder createReceipt(Long orderId, BigDecimal amount, String paymentMethod) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "销售订单不存在");
        }

        // 检查收款金额是否超过待收款金额
        BigDecimal pendingAmount = order.getTotalAmount().subtract(order.getReceivedAmount());
        if (amount.compareTo(pendingAmount) > 0) {
            throw new BusinessException(ResultCode.VALIDATION_ERROR, "收款金额超过待收款金额");
        }

        // 生成收款单号
        String receiptNo = "REC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        ReceiptOrder receipt = new ReceiptOrder();
        receipt.setReceiptNo(receiptNo);
        receipt.setOrderId(orderId);
        receipt.setOrderNo(order.getOrderNo());
        receipt.setCustomerId(order.getCustomerId());
        receipt.setCustomerName(order.getCustomerName());
        receipt.setReceiptDate(LocalDate.now());
        receipt.setAmount(amount);
        receipt.setPaymentMethod(paymentMethod);
        receipt.setStatus(0); // 待审核

        receiptOrderMapper.insert(receipt);

        log.info("创建收款单成功: {}", receiptNo);
        return receipt;
    }

    @Override
    @Transactional
    public ReceiptOrder approveReceipt(Long receiptId) {
        ReceiptOrder receipt = receiptOrderMapper.selectById(receiptId);
        if (receipt == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "收款单不存在");
        }

        if (receipt.getStatus() != 0) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "收款单状态不允许审核");
        }

        receipt.setStatus(1); // 已审核
        receipt.setApprovedBy(getCurrentUserId());
        receipt.setApprovedAt(LocalDateTime.now());
        receiptOrderMapper.updateById(receipt);

        // 更新销售订单的已收款金额
        SalesOrder order = salesOrderMapper.selectById(receipt.getOrderId());
        if (order != null) {
            order.setReceivedAmount(order.getReceivedAmount().add(receipt.getAmount()));
            salesOrderMapper.updateById(order);
        }

        log.info("审核收款单成功: {}", receipt.getReceiptNo());
        return receipt;
    }

    @Override
    public IPage<ReceiptOrder> getReceiptPage(int page, int size, String keyword, Integer status) {
        Page<ReceiptOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ReceiptOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReceiptOrder::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(ReceiptOrder::getReceiptNo, keyword)
                    .or()
                    .like(ReceiptOrder::getOrderNo, keyword)
                    .or()
                    .like(ReceiptOrder::getCustomerName, keyword));
        }
        if (status != null) {
            wrapper.eq(ReceiptOrder::getStatus, status);
        }
        wrapper.orderByDesc(ReceiptOrder::getCreatedAt);
        return receiptOrderMapper.selectPage(pageParam, wrapper);
    }

    /**
     * 获取当前用户ID（简化实现）
     */
    private Long getCurrentUserId() {
        return 1L;
    }
}