package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
public class Product extends BaseEntity {

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品类型
     */
    private String productType;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 单价
     */
    private java.math.BigDecimal price;

    /**
     * 成本价
     */
    private java.math.BigDecimal costPrice;

    /**
     * 最低库存
     */
    private Integer minStock;

    /**
     * 最高库存
     */
    private Integer maxStock;

    /**
     * 是否需要批次管理: 0-否, 1-是
     */
    private Integer batchRequired;

    /**
     * 是否需要序列号: 0-否, 1-是
     */
    private Integer serialRequired;

    /**
     * 状态: 0-停用, 1-启用
     */
    private Integer status;
}