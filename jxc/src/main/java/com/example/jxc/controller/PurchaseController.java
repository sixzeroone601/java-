package com.example.jxc.controller;

import com.example.jxc.common.Result;
import com.example.jxc.entity.PaymentOrder;
import com.example.jxc.entity.PurchaseInbound;
import com.example.jxc.entity.PurchaseOrder;
import com.example.jxc.service.PurchaseService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 采购管理控制器
 */
@RestController
@RequestMapping("/api/purchase")
@RequiredArgsConstructor
@Tag(name = "采购管理", description = "采购订单、入库单、付款单管理接口")
public class PurchaseController {

    private final PurchaseService purchaseService;

    /**
     * 创建采购订单
     */
    @PostMapping("/orders")
    @Operation(summary = "创建采购订单", description = "创建采购订单及明细")
    public Result<PurchaseOrder> createOrder(@RequestBody PurchaseOrderCreateDTO dto) {
        return Result.success("创建成功", purchaseService.createOrder(dto.getOrder(), dto.getItems()));
    }

    /**
     * 审核采购订单
     */
    @PutMapping("/orders/{orderId}/approve")
    @Operation(summary = "审核采购订单", description = "审核通过采购订单")
    public Result<PurchaseOrder> approveOrder(@PathVariable Long orderId) {
        return Result.success("审核成功", purchaseService.approveOrder(orderId));
    }

    /**
     * 取消采购订单
     */
    @PutMapping("/orders/{orderId}/cancel")
    @Operation(summary = "取消采购订单", description = "取消采购订单")
    public Result<PurchaseOrder> cancelOrder(@PathVariable Long orderId) {
        return Result.success("取消成功", purchaseService.cancelOrder(orderId));
    }

    /**
     * 查询采购订单列表
     */
    @GetMapping("/orders")
    @Operation(summary = "查询采购订单", description = "分页查询采购订单列表")
    public Result<IPage<PurchaseOrder>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(purchaseService.getOrderPage(page, size, keyword, status));
    }

    /**
     * 查询采购订单详情
     */
    @GetMapping("/orders/{orderId}")
    @Operation(summary = "查询采购订单详情", description = "根据ID查询采购订单详情")
    public Result<PurchaseOrder> getOrder(@PathVariable Long orderId) {
        return Result.success(purchaseService.getOrder(orderId));
    }

    /**
     * 创建入库单
     */
    @PostMapping("/inbound")
    @Operation(summary = "创建入库单", description = "根据采购订单创建入库单")
    public Result<PurchaseInbound> createInbound(@RequestBody InboundCreateDTO dto) {
        return Result.success("创建成功", purchaseService.createInbound(dto.getOrderId(), dto.getItems()));
    }

    /**
     * 审核入库单
     */
    @PutMapping("/inbound/{inboundId}/approve")
    @Operation(summary = "审核入库单", description = "审核入库单并执行库存入库")
    public Result<PurchaseInbound> approveInbound(@PathVariable Long inboundId) {
        return Result.success("审核成功", purchaseService.approveInbound(inboundId));
    }

    /**
     * 查询入库单列表
     */
    @GetMapping("/inbound")
    @Operation(summary = "查询入库单", description = "分页查询入库单列表")
    public Result<IPage<PurchaseInbound>> listInbound(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(purchaseService.getInboundPage(page, size, keyword, status));
    }

    /**
     * 创建付款单
     */
    @PostMapping("/payment")
    @Operation(summary = "创建付款单", description = "创建付款单")
    public Result<PaymentOrder> createPayment(
            @RequestParam Long orderId,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "bank") String paymentMethod) {
        return Result.success("创建成功", purchaseService.createPayment(orderId, amount, paymentMethod));
    }

    /**
     * 审核付款单
     */
    @PutMapping("/payment/{paymentId}/approve")
    @Operation(summary = "审核付款单", description = "审核付款单")
    public Result<PaymentOrder> approvePayment(@PathVariable Long paymentId) {
        return Result.success("审核成功", purchaseService.approvePayment(paymentId));
    }

    /**
     * 查询付款单列表
     */
    @GetMapping("/payment")
    @Operation(summary = "查询付款单", description = "分页查询付款单列表")
    public Result<IPage<PaymentOrder>> listPayment(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(purchaseService.getPaymentPage(page, size, keyword, status));
    }

    /**
     * 创建采购订单请求DTO
     */
    public record PurchaseOrderCreateDTO(PurchaseOrder order, List<PurchaseService.PurchaseOrderItemDTO> items) {}

    /**
     * 创建入库单请求DTO
     */
    public record InboundCreateDTO(Long orderId, List<PurchaseService.InboundItemDTO> items) {}
}