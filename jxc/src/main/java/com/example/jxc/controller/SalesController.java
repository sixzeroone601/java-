package com.example.jxc.controller;

import com.example.jxc.common.Result;
import com.example.jxc.entity.DeliveryOrder;
import com.example.jxc.entity.ReceiptOrder;
import com.example.jxc.entity.SalesOrder;
import com.example.jxc.entity.SalesOutbound;
import com.example.jxc.service.SalesService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售管理控制器
 */
@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
@Tag(name = "销售管理", description = "销售订单、出库单、发货单、收款单管理接口")
public class SalesController {

    private final SalesService salesService;

    /**
     * 创建销售订单
     */
    @PostMapping("/orders")
    @Operation(summary = "创建销售订单", description = "创建销售订单及明细（自动锁库）")
    public Result<SalesOrder> createOrder(@RequestBody SalesOrderCreateDTO dto) {
        return Result.success("创建成功", salesService.createOrder(dto.getOrder(), dto.getItems()));
    }

    /**
     * 审核销售订单
     */
    @PutMapping("/orders/{orderId}/approve")
    @Operation(summary = "审核销售订单", description = "审核销售订单并执行锁库")
    public Result<SalesOrder> approveOrder(@PathVariable Long orderId) {
        return Result.success("审核成功", salesService.approveOrder(orderId));
    }

    /**
     * 取消销售订单
     */
    @PutMapping("/orders/{orderId}/cancel")
    @Operation(summary = "取消销售订单", description = "取消销售订单并解锁库存")
    public Result<SalesOrder> cancelOrder(@PathVariable Long orderId) {
        return Result.success("取消成功", salesService.cancelOrder(orderId));
    }

    /**
     * 查询销售订单列表
     */
    @GetMapping("/orders")
    @Operation(summary = "查询销售订单", description = "分页查询销售订单列表")
    public Result<IPage<SalesOrder>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(salesService.getOrderPage(page, size, keyword, status));
    }

    /**
     * 查询销售订单详情
     */
    @GetMapping("/orders/{orderId}")
    @Operation(summary = "查询销售订单详情", description = "根据ID查询销售订单详情")
    public Result<SalesOrder> getOrder(@PathVariable Long orderId) {
        return Result.success(salesService.getOrder(orderId));
    }

    /**
     * 创建出库单
     */
    @PostMapping("/outbound")
    @Operation(summary = "创建出库单", description = "根据销售订单创建出库单")
    public Result<SalesOutbound> createOutbound(@RequestBody OutboundCreateDTO dto) {
        return Result.success("创建成功", salesService.createOutbound(dto.getOrderId(), dto.getItems()));
    }

    /**
     * 审核出库单
     */
    @PutMapping("/outbound/{outboundId}/approve")
    @Operation(summary = "审核出库单", description = "审核出库单并扣减库存")
    public Result<SalesOutbound> approveOutbound(@PathVariable Long outboundId) {
        return Result.success("审核成功", salesService.approveOutbound(outboundId));
    }

    /**
     * 查询出库单列表
     */
    @GetMapping("/outbound")
    @Operation(summary = "查询出库单", description = "分页查询出库单列表")
    public Result<IPage<SalesOutbound>> listOutbound(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(salesService.getOutboundPage(page, size, keyword, status));
    }

    /**
     * 创建发货单
     */
    @PostMapping("/delivery")
    @Operation(summary = "创建发货单", description = "创建发货单")
    public Result<DeliveryOrder> createDelivery(@RequestBody DeliveryCreateDTO dto) {
        return Result.success("创建成功", salesService.createDelivery(dto.getOutboundId(), dto.getDto()));
    }

    /**
     * 更新发货状态
     */
    @PutMapping("/delivery/{deliveryId}/status")
    @Operation(summary = "更新发货状态", description = "更新发货单状态")
    public Result<DeliveryOrder> updateDeliveryStatus(
            @PathVariable Long deliveryId,
            @RequestParam Integer status) {
        return Result.success("更新成功", salesService.updateDeliveryStatus(deliveryId, status));
    }

    /**
     * 查询发货单列表
     */
    @GetMapping("/delivery")
    @Operation(summary = "查询发货单", description = "分页查询发货单列表")
    public Result<IPage<DeliveryOrder>> listDelivery(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(salesService.getDeliveryPage(page, size, keyword, status));
    }

    /**
     * 创建收款单
     */
    @PostMapping("/receipt")
    @Operation(summary = "创建收款单", description = "创建收款单")
    public Result<ReceiptOrder> createReceipt(
            @RequestParam Long orderId,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "bank") String paymentMethod) {
        return Result.success("创建成功", salesService.createReceipt(orderId, amount, paymentMethod));
    }

    /**
     * 审核收款单
     */
    @PutMapping("/receipt/{receiptId}/approve")
    @Operation(summary = "审核收款单", description = "审核收款单")
    public Result<ReceiptOrder> approveReceipt(@PathVariable Long receiptId) {
        return Result.success("审核成功", salesService.approveReceipt(receiptId));
    }

    /**
     * 查询收款单列表
     */
    @GetMapping("/receipt")
    @Operation(summary = "查询收款单", description = "分页查询收款单列表")
    public Result<IPage<ReceiptOrder>> listReceipt(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(salesService.getReceiptPage(page, size, keyword, status));
    }

    /**
     * 创建销售订单请求DTO
     */
    public record SalesOrderCreateDTO(SalesOrder order, List<SalesService.SalesOrderItemDTO> items) {}

    /**
     * 创建出库单请求DTO
     */
    public record OutboundCreateDTO(Long orderId, List<SalesService.OutboundItemDTO> items) {}

    /**
     * 创建发货单请求DTO
     */
    public record DeliveryCreateDTO(Long outboundId, SalesService.DeliveryDTO dto) {}
}