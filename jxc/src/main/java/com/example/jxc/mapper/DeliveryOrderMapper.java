package com.example.jxc.mapper;

import com.example.jxc.entity.DeliveryOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 发货单Mapper
 */
public interface DeliveryOrderMapper extends BaseMapper<DeliveryOrder> {

    /**
     * 根据发货单号查询
     */
    @Select("SELECT * FROM delivery_order WHERE delivery_no = #{deliveryNo} AND deleted = 0")
    DeliveryOrder selectByDeliveryNo(@Param("deliveryNo") String deliveryNo);

    /**
     * 根据出库单ID查询发货单
     */
    @Select("SELECT * FROM delivery_order WHERE outbound_id = #{outboundId} AND deleted = 0")
    List<DeliveryOrder> selectByOutboundId(@Param("outboundId") Long outboundId);
}