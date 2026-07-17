package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 会计凭证实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("accounting_voucher")
public class AccountingVoucher extends BaseEntity {

    /**
     * 凭证号
     */
    private String voucherNo;

    /**
     * 凭证类型: purchase_inbound-采购入库, sales_outbound-销售出库, payment-付款, receipt-收款
     */
    private String voucherType;

    /**
     * 关联业务单据ID
     */
    private Long businessId;

    /**
     * 关联业务单号
     */
    private String businessNo;

    /**
     * 凭证日期
     */
    private LocalDate voucherDate;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 借方金额
     */
    private BigDecimal debitAmount;

    /**
     * 贷方金额
     */
    private BigDecimal creditAmount;

    /**
     * 状态: 0-待审核, 1-已审核, 2-已过账
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}