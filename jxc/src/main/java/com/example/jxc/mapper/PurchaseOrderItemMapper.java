package com.example.jxc.mapper;

import com.example.jxc.entity.PurchaseOrderItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 采购订单明细Mapper
 */
public interface PurchaseOrderItemMapper extends BaseMapper<PurchaseOrderItem> {

    /**
     * 根据订单ID查询明细
     */
    @Select("SELECT * FROM purchase_order_item WHERE order_id = #{orderId} AND deleted = 0")
    List<PurchaseOrderItem> selectByOrderId(@Param("orderId") Long orderId);
}