package com.example.jxc.service;

import com.example.jxc.entity.PaymentOrder;
import com.example.jxc.entity.PurchaseInbound;
import com.example.jxc.entity.PurchaseOrder;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;
import java.util.List;

/**
 * 采购服务接口
 */
public interface PurchaseService {

    /**
     * 创建采购订单
     */
    PurchaseOrder createOrder(PurchaseOrder order, List<PurchaseOrderItemDTO> items);

    /**
     * 审核采购订单
     */
    PurchaseOrder approveOrder(Long orderId);

    /**
     * 取消采购订单
     */
    PurchaseOrder cancelOrder(Long orderId);

    /**
     * 查询采购订单
     */
    PurchaseOrder getOrder(Long orderId);

    /**
     * 根据订单号查询采购订单
     */
    PurchaseOrder getOrderByNo(String orderNo);

    /**
     * 分页查询采购订单列表
     */
    IPage<PurchaseOrder> getOrderPage(int page, int size, String keyword, Integer status);

    /**
     * 根据采购订单生成入库单
     */
    PurchaseInbound createInbound(Long orderId, List<InboundItemDTO> items);

    /**
     * 审核入库单（确认入库）
     */
    PurchaseInbound approveInbound(Long inboundId);

    /**
     * 查询入库单列表
     */
    IPage<PurchaseInbound> getInboundPage(int page, int size, String keyword, Integer status);

    /**
     * 创建付款单
     */
    PaymentOrder createPayment(Long orderId, BigDecimal amount, String paymentMethod);

    /**
     * 审核付款单
     */
    PaymentOrder approvePayment(Long paymentId);

    /**
     * 查询付款单列表
     */
    IPage<PaymentOrder> getPaymentPage(int page, int size, String keyword, Integer status);

    /**
     * 采购订单明细DTO
     */
    record PurchaseOrderItemDTO(Long productId, String productCode, String productName,
                                String specification, String unit, Integer quantity,
                                BigDecimal price, BigDecimal amount) {}

    /**
     * 入库单明细DTO
     */
    record InboundItemDTO(Long orderItemId, Long productId, Integer quantity,
                          BigDecimal price, String batchNo, String expiryDate, Long locationId) {}
}