package com.example.jxc.mapper;

import com.example.jxc.entity.PurchaseOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 采购订单Mapper
 */
public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrder> {

    /**
     * 根据订单号查询
     */
    @Select("SELECT * FROM purchase_order WHERE order_no = #{orderNo} AND deleted = 0")
    PurchaseOrder selectByOrderNo(@Param("orderNo") String orderNo);
}