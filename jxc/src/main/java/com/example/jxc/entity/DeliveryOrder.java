package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 发货单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("delivery_order")
public class DeliveryOrder extends BaseEntity {

    /**
     * 发货单号
     */
    private String deliveryNo;

    /**
     * 关联出库单ID
     */
    private Long outboundId;

    /**
     * 关联出库单号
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
     * 收货地址
     */
    private String address;

    /**
     * 收货人
     */
    private String receiver;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 发货日期
     */
    private LocalDate deliveryDate;

    /**
     * 物流公司
     */
    private String logisticsCompany;

    /**
     * 物流单号
     */
    private String trackingNo;

    /**
     * 发货状态: 0-待发货, 1-已发货, 2-已签收, 3-已取消
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}