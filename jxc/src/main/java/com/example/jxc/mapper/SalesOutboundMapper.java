package com.example.jxc.mapper;

import com.example.jxc.entity.SalesOutbound;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 销售出库单Mapper
 */
public interface SalesOutboundMapper extends BaseMapper<SalesOutbound> {

    /**
     * 根据出库单号查询
     */
    @Select("SELECT * FROM sales_outbound WHERE outbound_no = #{outboundNo} AND deleted = 0")
    SalesOutbound selectByOutboundNo(@Param("outboundNo") String outboundNo);

    /**
     * 根据销售订单ID查询出库单
     */
    @Select("SELECT * FROM sales_outbound WHERE order_id = #{orderId} AND deleted = 0")
    List<SalesOutbound> selectByOrderId(@Param("orderId") Long orderId);
}