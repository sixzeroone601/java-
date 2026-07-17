package com.example.jxc.mapper;

import com.example.jxc.entity.ReceiptOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 收款单Mapper
 */
public interface ReceiptOrderMapper extends BaseMapper<ReceiptOrder> {

    /**
     * 根据收款单号查询
     */
    @Select("SELECT * FROM receipt_order WHERE receipt_no = #{receiptNo} AND deleted = 0")
    ReceiptOrder selectByReceiptNo(@Param("receiptNo") String receiptNo);

    /**
     * 根据销售订单ID查询收款单
     */
    @Select("SELECT * FROM receipt_order WHERE order_id = #{orderId} AND deleted = 0")
    List<ReceiptOrder> selectByOrderId(@Param("orderId") Long orderId);
}