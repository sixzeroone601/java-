package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 采购订单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_order")
public class PurchaseOrder extends BaseEntity {

    /**
     * 采购单号
     */
    private String orderNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 订单日期
     */
    private LocalDate orderDate;

    /**
     * 预计到货日期
     */
    private LocalDate expectedDate;

    /**
     * 订单金额
     */
    private BigDecimal totalAmount;

    /**
     * 已入库金额
     */
    private BigDecimal inboundAmount;

    /**
     * 已付款金额
     */
    private BigDecimal paidAmount;

    /**
     * 订单状态: 0-草稿, 1-待审核, 2-已审核, 3-已取消
     */
    private Integer status;

    /**
     * 审核人ID
     */
    private Long approvedBy;

    /**
     * 审核时间
     */
    private java.time.LocalDateTime approvedAt;

    /**
     * 备注
     */
    private String remark;
}