package com.example.jxc.controller;

import com.example.jxc.common.Result;
import com.example.jxc.entity.Inventory;
import com.example.jxc.entity.InventoryBatch;
import com.example.jxc.entity.Product;
import com.example.jxc.service.InventoryService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 库存管理控制器
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "库存管理", description = "库存查询、入库、出库、锁库等接口")
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * 分页查询库存列表
     */
    @GetMapping
    @Operation(summary = "查询库存列表", description = "分页查询库存列表")
    public Result<IPage<Inventory>> listInventory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(inventoryService.getInventoryPage(page, size, keyword));
    }

    /**
     * 查询商品库存
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "查询商品库存", description = "查询商品在所有仓库的库存")
    public Result<List<Inventory>> getProductInventory(@PathVariable Long productId) {
        return Result.success(inventoryService.getInventoryByProduct(productId));
    }

    /**
     * 查询仓库库存
     */
    @GetMapping("/warehouse/{warehouseId}")
    @Operation(summary = "查询仓库库存", description = "查询指定仓库的所有库存")
    public Result<List<Inventory>> getWarehouseInventory(@PathVariable Long warehouseId) {
        return Result.success(inventoryService.getInventoryByWarehouse(warehouseId));
    }

    /**
     * 查询库存详情
     */
    @GetMapping("/detail")
    @Operation(summary = "查询库存详情", description = "根据商品ID和仓库ID查询库存详情")
    public Result<Inventory> getInventoryDetail(
            @RequestParam Long productId,
            @RequestParam Long warehouseId) {
        return Result.success(inventoryService.getInventory(productId, warehouseId));
    }

    /**
     * 库存入库
     */
    @PostMapping("/in")
    @Operation(summary = "库存入库", description = "执行库存入库操作")
    public Result<Void> stockIn(
            @RequestParam Long productId,
            @RequestParam Long warehouseId,
            @RequestParam(required = false) Long locationId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String batchNo,
            @RequestParam(required = false) String expiryDate) {
        java.time.LocalDate expiry = expiryDate != null ? java.time.LocalDate.parse(expiryDate) : null;
        inventoryService.stockIn(productId, warehouseId, locationId, quantity, batchNo, expiry);
        return Result.success("入库成功", null);
    }

    /**
     * 库存出库
     */
    @PostMapping("/out")
    @Operation(summary = "库存出库", description = "执行库存出库操作")
    public Result<Void> stockOut(
            @RequestParam Long productId,
            @RequestParam Long warehouseId,
            @RequestParam(required = false) Long locationId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String batchNo) {
        inventoryService.stockOut(productId, warehouseId, locationId, quantity, batchNo);
        return Result.success("出库成功", null);
    }

    /**
     * 查询批次库存
     */
    @GetMapping("/batches")
    @Operation(summary = "查询批次库存", description = "查询商品在指定仓库的批次库存")
    public Result<List<InventoryBatch>> getBatches(
            @RequestParam Long productId,
            @RequestParam Long warehouseId) {
        return Result.success(inventoryService.getBatches(productId, warehouseId));
    }

    /**
     * 查询库存不足商品
     */
    @GetMapping("/low-stock")
    @Operation(summary = "查询库存不足商品", description = "查询库存低于最低库存的商品")
    public Result<List<Product>> getLowStockProducts() {
        return Result.success(inventoryService.getLowStockProducts());
    }

    /**
     * 查询库存超上限商品
     */
    @GetMapping("/high-stock")
    @Operation(summary = "查询库存超上限商品", description = "查询库存超过最高库存的商品")
    public Result<List<Product>> getHighStockProducts() {
        return Result.success(inventoryService.getHighStockProducts());
    }

    /**
     * 检查库存是否充足
     */
    @GetMapping("/check")
    @Operation(summary = "检查库存", description = "检查指定商品在指定仓库的库存是否充足")
    public Result<Boolean> checkStock(
            @RequestParam Long productId,
            @RequestParam Long warehouseId,
            @RequestParam Integer quantity) {
        return Result.success(inventoryService.checkStock(productId, warehouseId, quantity));
    }
}