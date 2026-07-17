package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 付款单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_order")
public class PaymentOrder extends BaseEntity {

    /**
     * 付款单号
     */
    private String paymentNo;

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
     * 付款日期
     */
    private LocalDate paymentDate;

    /**
     * 付款金额
     */
    private BigDecimal amount;

    /**
     * 付款方式: bank-银行转账, cash-现金, online-在线支付
     */
    private String paymentMethod;

    /**
     * 付款状态: 0-待审核, 1-已审核, 2-已支付, 3-已取消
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