package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 采购订单明细实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_order_item")
public class PurchaseOrderItem extends BaseEntity {

    /**
     * 采购订单ID
     */
    private Long orderId;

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
     * 采购数量
     */
    private Integer quantity;

    /**
     * 已入库数量
     */
    private Integer inboundQuantity;

    /**
     * 采购单价
     */
    private BigDecimal price;

    /**
     * 采购金额
     */
    private BigDecimal amount;

    /**
     * 备注
     */
    private String remark;
}