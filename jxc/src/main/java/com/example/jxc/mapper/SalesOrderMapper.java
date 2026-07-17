package com.example.jxc.mapper;

import com.example.jxc.entity.SalesOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 销售订单Mapper
 */
public interface SalesOrderMapper extends BaseMapper<SalesOrder> {

    /**
     * 根据订单号查询
     */
    @Select("SELECT * FROM sales_order WHERE order_no = #{orderNo} AND deleted = 0")
    SalesOrder selectByOrderNo(@Param("orderNo") String orderNo);
}