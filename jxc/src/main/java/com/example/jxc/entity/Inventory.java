package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory")
public class Inventory extends BaseEntity {

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 货位ID
     */
    private Long locationId;

    /**
     * 库存数量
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
}