package com.example.jxc.service;

import com.example.jxc.entity.DeliveryOrder;
import com.example.jxc.entity.ReceiptOrder;
import com.example.jxc.entity.SalesOrder;
import com.example.jxc.entity.SalesOutbound;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售服务接口
 */
public interface SalesService {

    /**
     * 创建销售订单
     */
    SalesOrder createOrder(SalesOrder order, List<SalesOrderItemDTO> items);

    /**
     * 审核销售订单（自动锁库）
     */
    SalesOrder approveOrder(Long orderId);

    /**
     * 取消销售订单（解锁库存）
     */
    SalesOrder cancelOrder(Long orderId);

    /**
     * 查询销售订单
     */
    SalesOrder getOrder(Long orderId);

    /**
     * 根据订单号查询销售订单
     */
    SalesOrder getOrderByNo(String orderNo);

    /**
     * 分页查询销售订单列表
     */
    IPage<SalesOrder> getOrderPage(int page, int size, String keyword, Integer status);

    /**
     * 根据销售订单生成出库单
     */
    SalesOutbound createOutbound(Long orderId, List<OutboundItemDTO> items);

    /**
     * 审核出库单（扣减库存）
     */
    SalesOutbound approveOutbound(Long outboundId);

    /**
     * 查询出库单列表
     */
    IPage<SalesOutbound> getOutboundPage(int page, int size, String keyword, Integer status);

    /**
     * 创建发货单
     */
    DeliveryOrder createDelivery(Long outboundId, DeliveryDTO dto);

    /**
     * 更新发货状态
     */
    DeliveryOrder updateDeliveryStatus(Long deliveryId, Integer status);

    /**
     * 查询发货单列表
     */
    IPage<DeliveryOrder> getDeliveryPage(int page, int size, String keyword, Integer status);

    /**
     * 创建收款单
     */
    ReceiptOrder createReceipt(Long orderId, BigDecimal amount, String paymentMethod);

    /**
     * 审核收款单
     */
    ReceiptOrder approveReceipt(Long receiptId);

    /**
     * 查询收款单列表
     */
    IPage<ReceiptOrder> getReceiptPage(int page, int size, String keyword, Integer status);

    /**
     * 销售订单明细DTO
     */
    record SalesOrderItemDTO(Long productId, String productCode, String productName,
                             String specification, String unit, Integer quantity,
                             BigDecimal price, BigDecimal amount, String batchNo) {}

    /**
     * 出库单明细DTO
     */
    record OutboundItemDTO(Long orderItemId, Long productId, Integer quantity,
                           BigDecimal price, String batchNo, Long locationId) {}

    /**
     * 发货单DTO
     */
    record DeliveryDTO(String address, String receiver, String phone,
                       String logisticsCompany, String trackingNo) {}
}