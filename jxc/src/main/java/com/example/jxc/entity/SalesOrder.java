package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 销售订单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sales_order")
public class SalesOrder extends BaseEntity {

    /**
     * 销售单号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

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
     * 预计发货日期
     */
    private LocalDate expectedDate;

    /**
     * 订单金额
     */
    private BigDecimal totalAmount;

    /**
     * 已出库金额
     */
    private BigDecimal outboundAmount;

    /**
     * 已收款金额
     */
    private BigDecimal receivedAmount;

    /**
     * 订单状态: 0-草稿, 1-待审核, 2-已审核(已锁库), 3-部分发货, 4-已完成, 5-已取消
     */
    private Integer status;

    /**
     * 是否已锁库: 0-未锁库, 1-已锁库
     */
    private Integer locked;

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