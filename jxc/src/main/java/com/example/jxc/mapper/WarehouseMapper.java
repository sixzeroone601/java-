package com.example.jxc.mapper;

import com.example.jxc.entity.Warehouse;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 仓库Mapper
 */
public interface WarehouseMapper extends BaseMapper<Warehouse> {

    /**
     * 根据仓库编码查询
     */
    @Select("SELECT * FROM warehouse WHERE warehouse_code = #{warehouseCode} AND deleted = 0")
    Warehouse selectByCode(@Param("warehouseCode") String warehouseCode);
}