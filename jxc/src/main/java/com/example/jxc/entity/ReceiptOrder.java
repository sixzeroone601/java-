package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 收款单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("receipt_order")
public class ReceiptOrder extends BaseEntity {

    /**
     * 收款单号
     */
    private String receiptNo;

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
     * 收款日期
     */
    private LocalDate receiptDate;

    /**
     * 收款金额
     */
    private BigDecimal amount;

    /**
     * 收款方式: bank-银行转账, cash-现金, online-在线支付
     */
    private String paymentMethod;

    /**
     * 收款状态: 0-待审核, 1-已审核, 2-已到账, 3-已取消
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