package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 销售出库单明细实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sales_outbound_item")
public class SalesOutboundItem extends BaseEntity {

    /**
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 销售订单明细ID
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
     * 出库数量
     */
    private Integer quantity;

    /**
     * 出库单价
     */
    private BigDecimal price;

    /**
     * 出库金额
     */
    private BigDecimal amount;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 货位ID
     */
    private Long locationId;
}