package com.example.jxc.service;

import com.example.jxc.entity.Inventory;
import com.example.jxc.entity.InventoryBatch;
import com.example.jxc.entity.InventoryLock;
import com.example.jxc.entity.Product;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 库存服务接口
 */
public interface InventoryService {

    /**
     * 查询商品库存
     */
    Inventory getInventory(Long productId, Long warehouseId);

    /**
     * 查询商品在所有仓库的库存
     */
    List<Inventory> getInventoryByProduct(Long productId);

    /**
     * 查询仓库所有库存
     */
    List<Inventory> getInventoryByWarehouse(Long warehouseId);

    /**
     * 分页查询库存列表
     */
    IPage<Inventory> getInventoryPage(int page, int size, String keyword);

    /**
     * 库存入库
     */
    void stockIn(Long productId, Long warehouseId, Long locationId, 
                 Integer quantity, String batchNo, java.time.LocalDate expiryDate);

    /**
     * 库存出库
     */
    void stockOut(Long productId, Long warehouseId, Long locationId, Integer quantity, String batchNo);

    /**
     * 锁定库存（用于销售订单预占）
     */
    List<InventoryLock> lockInventory(Long orderId, String orderType, 
                                       List<LockItem> lockItems);

    /**
     * 解锁库存
     */
    void unlockInventory(Long orderId, String orderType);

    /**
     * 扣减已锁定的库存（用于实际出库）
     */
    void deductLockedInventory(Long orderId, String orderType);

    /**
     * 检查库存是否充足
     */
    boolean checkStock(Long productId, Long warehouseId, Integer quantity);

    /**
     * 检查批次库存是否充足
     */
    boolean checkBatchStock(Long productId, Long warehouseId, String batchNo, Integer quantity);

    /**
     * 查询库存预警商品
     */
    List<Product> getLowStockProducts();

    /**
     * 查询库存超上限商品
     */
    List<Product> getHighStockProducts();

    /**
     * 执行库存预警检查
     */
    void checkInventoryWarnings();

    /**
     * 查询批次库存
     */
    List<InventoryBatch> getBatches(Long productId, Long warehouseId);

    /**
     * 锁库项
     */
    record LockItem(Long productId, Long warehouseId, Long locationId, 
                    String batchNo, Integer quantity) {}
}