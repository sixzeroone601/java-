package com.example.jxc.mapper;

import com.example.jxc.entity.SalesOutboundItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 销售出库单明细Mapper
 */
public interface SalesOutboundItemMapper extends BaseMapper<SalesOutboundItem> {

    /**
     * 根据出库单ID查询明细
     */
    @Select("SELECT * FROM sales_outbound_item WHERE outbound_id = #{outboundId} AND deleted = 0")
    List<SalesOutboundItem> selectByOutboundId(@Param("outboundId") Long outboundId);
}