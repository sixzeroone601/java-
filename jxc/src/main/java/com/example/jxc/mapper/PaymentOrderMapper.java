package com.example.jxc.mapper;

import com.example.jxc.entity.PaymentOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 付款单Mapper
 */
public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {

    /**
     * 根据付款单号查询
     */
    @Select("SELECT * FROM payment_order WHERE payment_no = #{paymentNo} AND deleted = 0")
    PaymentOrder selectByPaymentNo(@Param("paymentNo") String paymentNo);

    /**
     * 根据采购订单ID查询付款单
     */
    @Select("SELECT * FROM payment_order WHERE order_id = #{orderId} AND deleted = 0")
    List<PaymentOrder> selectByOrderId(@Param("orderId") Long orderId);
}