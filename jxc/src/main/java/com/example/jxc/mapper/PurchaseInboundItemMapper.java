package com.example.jxc.mapper;

import com.example.jxc.entity.PurchaseInboundItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 采购入库单明细Mapper
 */
public interface PurchaseInboundItemMapper extends BaseMapper<PurchaseInboundItem> {

    /**
     * 根据入库单ID查询明细
     */
    @Select("SELECT * FROM purchase_inbound_item WHERE inbound_id = #{inboundId} AND deleted = 0")
    List<PurchaseInboundItem> selectByInboundId(@Param("inboundId") Long inboundId);
}