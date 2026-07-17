package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 库存批次实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory_batch")
public class InventoryBatch extends BaseEntity {

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 货位ID
     */
    private Long locationId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 批次数量
     */
    private Integer quantity;

    /**
     * 已锁库数量
     */
    private Integer lockedQuantity;

    /**
     * 可用数量
     */
    private Integer availableQuantity;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 生产日期
     */
    private LocalDate productionDate;
}