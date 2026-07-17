package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 销售出库单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sales_outbound")
public class SalesOutbound extends BaseEntity {

    /**
     * 出库单号
     */
    private String outboundNo;

    /**
     * 关联销售订单ID
     */
    private Long orderId;

    /**
     * 关联销售单号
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
     * 出库日期
     */
    private LocalDate outboundDate;

    /**
     * 出库金额
     */
    private BigDecimal totalAmount;

    /**
     * 出库状态: 0-草稿, 1-待审核, 2-已审核(已出库), 3-已取消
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