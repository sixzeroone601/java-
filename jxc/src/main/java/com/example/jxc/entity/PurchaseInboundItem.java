package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 采购入库单明细实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_inbound_item")
public class PurchaseInboundItem extends BaseEntity {

    /**
     * 入库单ID
     */
    private Long inboundId;

    /**
     * 采购订单明细ID
     */
    private Long orderItemId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 入库数量
     */
    private Integer quantity;

    /**
     * 入库单价
     */
    private BigDecimal price;

    /**
     * 入库金额
     */
    private BigDecimal amount;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 有效期至
     */
    private java.time.LocalDate expiryDate;

    /**
     * 货位ID
     */
    private Long locationId;
}