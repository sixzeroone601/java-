package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 会计凭证分录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("voucher_entry")
public class VoucherEntry extends BaseEntity {

    /**
     * 凭证ID
     */
    private Long voucherId;

    /**
     * 科目代码
     */
    private String accountCode;

    /**
     * 科目名称
     */
    private String accountName;

    /**
     * 借方金额
     */
    private BigDecimal debitAmount;

    /**
     * 贷方金额
     */
    private BigDecimal creditAmount;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 排序号
     */
    private Integer sortOrder;
}