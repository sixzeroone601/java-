package com.example.jxc.mapper;

import com.example.jxc.entity.SalesOrderItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 销售订单明细Mapper
 */
public interface SalesOrderItemMapper extends BaseMapper<SalesOrderItem> {

    /**
     * 根据订单ID查询明细
     */
    @Select("SELECT * FROM sales_order_item WHERE order_id = #{orderId} AND deleted = 0")
    List<SalesOrderItem> selectByOrderId(@Param("orderId") Long orderId);
}