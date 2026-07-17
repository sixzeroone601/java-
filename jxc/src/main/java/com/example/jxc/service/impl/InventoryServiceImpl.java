package com.example.jxc.service.impl;

import com.example.jxc.common.ResultCode;
import com.example.jxc.entity.*;
import com.example.jxc.exception.BusinessException;
import com.example.jxc.mapper.*;
import com.example.jxc.service.InventoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 库存服务实现类
 * 实现库存入库、出库、锁库、解锁等核心业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryMapper inventoryMapper;
    private final InventoryBatchMapper inventoryBatchMapper;
    private final InventoryLockMapper inventoryLockMapper;
    private final ProductMapper productMapper;
    private final WarehouseMapper warehouseMapper;

    @Override
    public Inventory getInventory(Long productId, Long warehouseId) {
        return inventoryMapper.selectByProductAndWarehouse(productId, warehouseId);
    }

    @Override
    public List<Inventory> getInventoryByProduct(Long productId) {
        return inventoryMapper.selectByProductId(productId);
    }

    @Override
    public List<Inventory> getInventoryByWarehouse(Long warehouseId) {
        return inventoryMapper.selectByWarehouseId(warehouseId);
    }

    @Override
    public IPage<Inventory> getInventoryPage(int page, int size, String keyword) {
        Page<Inventory> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Inventory::getProductCode, keyword);
        }
        wrapper.orderByDesc(Inventory::getCreatedAt);
        return inventoryMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public void stockIn(Long productId, Long warehouseId, Long locationId, 
                        Integer quantity, String batchNo, java.time.LocalDate expiryDate) {
        // 查询商品
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }

        // 查询仓库
        Warehouse warehouse = warehouseMapper.selectById(warehouseId);
        if (warehouse == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "仓库不存在");
        }

        // 查询或创建库存记录
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(productId, warehouseId);
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setProductId(productId);
            inventory.setProductCode(product.getProductCode());
            inventory.setWarehouseId(warehouseId);
            inventory.setLocationId(locationId);
            inventory.setQuantity(0);
            inventory.setLockedQuantity(0);
            inventory.setAvailableQuantity(0);
            inventoryMapper.insert(inventory);
        }

        // 更新库存数量（乐观锁）
        int updated = inventoryMapper.updateQuantityWithLock(
                productId, warehouseId, quantity, inventory.getVersion());
        if (updated == 0) {
            throw new BusinessException(ResultCode.DATA_CONFLICT, "库存更新冲突，请重试");
        }

        // 如果需要批次管理，创建批次记录
        if (product.getBatchRequired() != null && product.getBatchRequired() == 1) {
            if (batchNo == null || batchNo.isEmpty()) {
                throw new BusinessException(ResultCode.VALIDATION_ERROR, "批次商品必须提供批次号");
            }

            InventoryBatch batch = inventoryBatchMapper.selectByBatchNo(batchNo);
            if (batch == null) {
                batch = new InventoryBatch();
                batch.setProductId(productId);
                batch.setWarehouseId(warehouseId);
                batch.setLocationId(locationId);
                batch.setBatchNo(batchNo);
                batch.setQuantity(0);
                batch.setLockedQuantity(0);
                batch.setAvailableQuantity(0);
                batch.setExpiryDate(expiryDate);
                batch.setProductionDate(java.time.LocalDate.now());
                inventoryBatchMapper.insert(batch);
            } else {
                // 更新批次数量
                batch.setQuantity(batch.getQuantity() + quantity);
                batch.setAvailableQuantity(batch.getAvailableQuantity() + quantity);
                inventoryBatchMapper.updateById(batch);
            }
        }

        log.info("库存入库成功: productId={}, warehouseId={}, quantity={}", productId, warehouseId, quantity);

        // 检查库存预警
        checkInventoryWarnings();
    }

    @Override
    @Transactional
    public void stockOut(Long productId, Long warehouseId, Long locationId, Integer quantity, String batchNo) {
        // 查询库存
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(productId, warehouseId);
        if (inventory == null) {
            throw new BusinessException(ResultCode.INVENTORY_INSUFFICIENT, "库存不存在");
        }

        // 检查库存是否充足
        if (inventory.getAvailableQuantity() < quantity) {
            throw new BusinessException(ResultCode.INVENTORY_INSUFFICIENT, "库存不足");
        }

        // 更新库存数量（乐观锁）
        int updated = inventoryMapper.updateQuantityWithLock(
                productId, warehouseId, -quantity, inventory.getVersion());
        if (updated == 0) {
            throw new BusinessException(ResultCode.DATA_CONFLICT, "库存更新冲突，请重试");
        }

        // 如果需要批次管理，扣减批次库存
        Product product = productMapper.selectById(productId);
        if (product != null && product.getBatchRequired() != null && product.getBatchRequired() == 1) {
            if (batchNo != null && !batchNo.isEmpty()) {
                // 指定批次出库
                InventoryBatch batch = inventoryBatchMapper.selectByBatchNo(batchNo);
                if (batch == null || batch.getAvailableQuantity() < quantity) {
                    throw new BusinessException(ResultCode.INVENTORY_INSUFFICIENT, "批次库存不足");
                }
                batch.setQuantity(batch.getQuantity() - quantity);
                batch.setAvailableQuantity(batch.getAvailableQuantity() - quantity);
                inventoryBatchMapper.updateById(batch);
            } else {
                // FIFO：先出最早到期的批次
                List<InventoryBatch> batches = inventoryBatchMapper.selectByProductAndWarehouse(productId, warehouseId);
                int remaining = quantity;
                for (InventoryBatch batch : batches) {
                    if (remaining <= 0) break;
                    int deduct = Math.min(batch.getAvailableQuantity(), remaining);
                    batch.setQuantity(batch.getQuantity() - deduct);
                    batch.setAvailableQuantity(batch.getAvailableQuantity() - deduct);
                    inventoryBatchMapper.updateById(batch);
                    remaining -= deduct;
                }
                if (remaining > 0) {
                    throw new BusinessException(ResultCode.INVENTORY_INSUFFICIENT, "批次库存不足");
                }
            }
        }

        log.info("库存出库成功: productId={}, warehouseId={}, quantity={}", productId, warehouseId, quantity);

        // 检查库存预警
        checkInventoryWarnings();
    }

    @Override
    @Transactional
    public List<InventoryLock> lockInventory(Long orderId, String orderType, List<LockItem> lockItems) {
        List<InventoryLock> locks = new ArrayList<>();

        for (LockItem item : lockItems) {
            // 查询库存
            Inventory inventory = inventoryMapper.selectByProductAndWarehouse(item.productId(), item.warehouseId());
            if (inventory == null) {
                throw new BusinessException(ResultCode.INVENTORY_INSUFFICIENT, "库存不存在");
            }

            // 检查可用库存是否充足
            if (inventory.getAvailableQuantity() < item.quantity()) {
                throw new BusinessException(ResultCode.INVENTORY_INSUFFICIENT, "库存不足");
            }

            // 锁定库存（乐观锁）
            int updated = inventoryMapper.lockInventory(
                    item.productId(), item.warehouseId(), item.quantity(), inventory.getVersion());
            if (updated == 0) {
                throw new BusinessException(ResultCode.LOCK_FAILED, "锁库失败，库存已被其他订单占用");
            }

            // 如果需要批次管理，锁定批次库存
            if (item.batchNo() != null && !item.batchNo().isEmpty()) {
                InventoryBatch batch = inventoryBatchMapper.selectByBatchNo(item.batchNo());
                if (batch != null) {
                    inventoryBatchMapper.lockBatch(batch.getId(), item.quantity(), batch.getVersion());
                }
            }

            // 创建锁单记录
            InventoryLock lock = new InventoryLock();
            lock.setLockNo("LOCK" + System.currentTimeMillis());
            lock.setOrderType(orderType);
            lock.setOrderId(orderId);
            lock.setProductId(item.productId());
            lock.setWarehouseId(item.warehouseId());
            lock.setLocationId(item.locationId());
            lock.setBatchNo(item.batchNo());
            lock.setQuantity(item.quantity());
            lock.setStatus(0); // 0-锁定中
            lock.setExpireTime(LocalDateTime.now().plusHours(24)); // 24小时过期
            inventoryLockMapper.insert(lock);
            locks.add(lock);

            log.info("锁库成功: orderId={}, productId={}, quantity={}", orderId, item.productId(), item.quantity());
        }

        return locks;
    }

    @Override
    @Transactional
    public void unlockInventory(Long orderId, String orderType) {
        // 查询锁单记录
        List<InventoryLock> locks = inventoryLockMapper.selectByOrderId(orderId);
        
        for (InventoryLock lock : locks) {
            if (lock.getStatus() != 0) continue; // 只处理锁定中的记录

            // 查询库存
            Inventory inventory = inventoryMapper.selectByProductAndWarehouse(lock.getProductId(), lock.getWarehouseId());
            if (inventory != null) {
                // 解锁库存
                inventoryMapper.unlockInventory(
                        lock.getProductId(), lock.getWarehouseId(), lock.getQuantity(), inventory.getVersion());
            }

            // 如果有批次号，解锁批次库存
            if (lock.getBatchNo() != null) {
                InventoryBatch batch = inventoryBatchMapper.selectByBatchNo(lock.getBatchNo());
                if (batch != null) {
                    inventoryBatchMapper.unlockBatch(batch.getId(), lock.getQuantity(), batch.getVersion());
                }
            }

            // 更新锁单状态
            lock.setStatus(1); // 1-已解锁
            inventoryLockMapper.updateById(lock);

            log.info("解锁库存成功: orderId={}, productId={}, quantity={}", orderId, lock.getProductId(), lock.getQuantity());
        }
    }

    @Override
    @Transactional
    public void deductLockedInventory(Long orderId, String orderType) {
        // 查询锁单记录
        List<InventoryLock> locks = inventoryLockMapper.selectByOrderId(orderId);
        
        for (InventoryLock lock : locks) {
            if (lock.getStatus() != 0) continue; // 只处理锁定中的记录

            // 查询库存
            Inventory inventory = inventoryMapper.selectByProductAndWarehouse(lock.getProductId(), lock.getWarehouseId());
            if (inventory != null) {
                // 扣减锁定数量，可用数量不变（锁库时已减少）
                inventory.setLockedQuantity(inventory.getLockedQuantity() - lock.getQuantity());
                inventoryMapper.updateById(inventory);
            }

            // 如果有批次号，扣减批次库存
            if (lock.getBatchNo() != null) {
                InventoryBatch batch = inventoryBatchMapper.selectByBatchNo(lock.getBatchNo());
                if (batch != null) {
                    batch.setLockedQuantity(batch.getLockedQuantity() - lock.getQuantity());
                    inventoryBatchMapper.updateById(batch);
                }
            }

            // 更新锁单状态
            lock.setStatus(2); // 2-已扣减
            inventoryLockMapper.updateById(lock);

            log.info("扣减锁定库存成功: orderId={}, productId={}, quantity={}", orderId, lock.getProductId(), lock.getQuantity());
        }
    }

    @Override
    public boolean checkStock(Long productId, Long warehouseId, Integer quantity) {
        Inventory inventory = inventoryMapper.selectByProductAndWarehouse(productId, warehouseId);
        return inventory != null && inventory.getAvailableQuantity() >= quantity;
    }

    @Override
    public boolean checkBatchStock(Long productId, Long warehouseId, String batchNo, Integer quantity) {
        InventoryBatch batch = inventoryBatchMapper.selectByBatchNo(batchNo);
        return batch != null && batch.getAvailableQuantity() >= quantity;
    }

    @Override
    public List<Product> getLowStockProducts() {
        return productMapper.selectLowStockProducts();
    }

    @Override
    public List<Product> getHighStockProducts() {
        return productMapper.selectHighStockProducts();
    }

    @Override
    public void checkInventoryWarnings() {
        // 查询库存不足的商品并生成预警记录
        List<Product> lowStockProducts = getLowStockProducts();
        for (Product product : lowStockProducts) {
            log.warn("库存预警: 商品[{}]库存低于最低库存", product.getProductName());
        }

        // 查询库存超上限的商品并生成预警记录
        List<Product> highStockProducts = getHighStockProducts();
        for (Product product : highStockProducts) {
            log.warn("库存预警: 商品[{}]库存超过最高库存", product.getProductName());
        }
    }

    @Override
    public List<InventoryBatch> getBatches(Long productId, Long warehouseId) {
        return inventoryBatchMapper.selectByProductAndWarehouse(productId, warehouseId);
    }
}