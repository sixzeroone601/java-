package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 采购入库单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_inbound")
public class PurchaseInbound extends BaseEntity {

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 关联采购订单ID
     */
    private Long orderId;

    /**
     * 关联采购单号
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
     * 入库日期
     */
    private LocalDate inboundDate;

    /**
     * 入库金额
     */
    private BigDecimal totalAmount;

    /**
     * 入库状态: 0-草稿, 1-待审核, 2-已审核(已入库), 3-已取消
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