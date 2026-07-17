package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 库存锁单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory_lock")
public class InventoryLock extends BaseEntity {

    /**
     * 锁单号
     */
    private String lockNo;

    /**
     * 订单类型: sales-销售订单
     */
    private String orderType;

    /**
     * 关联订单ID
     */
    private Long orderId;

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
     * 锁库数量
     */
    private Integer quantity;

    /**
     * 状态: 0-锁定中, 1-已解锁, 2-已扣减
     */
    private Integer status;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
}