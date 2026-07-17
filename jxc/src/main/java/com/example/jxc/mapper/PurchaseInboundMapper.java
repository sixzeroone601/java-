package com.example.jxc.mapper;

import com.example.jxc.entity.PurchaseInbound;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 采购入库单Mapper
 */
public interface PurchaseInboundMapper extends BaseMapper<PurchaseInbound> {

    /**
     * 根据入库单号查询
     */
    @Select("SELECT * FROM purchase_inbound WHERE inbound_no = #{inboundNo} AND deleted = 0")
    PurchaseInbound selectByInboundNo(@Param("inboundNo") String inboundNo);

    /**
     * 根据采购订单ID查询入库单
     */
    @Select("SELECT * FROM purchase_inbound WHERE order_id = #{orderId} AND deleted = 0")
    List<PurchaseInbound> selectByOrderId(@Param("orderId") Long orderId);
}