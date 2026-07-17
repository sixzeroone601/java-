package com.example.jxc.mapper;

import com.example.jxc.entity.Supplier;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 供应商Mapper
 */
public interface SupplierMapper extends BaseMapper<Supplier> {

    /**
     * 根据供应商编码查询
     */
    @Select("SELECT * FROM supplier WHERE supplier_code = #{supplierCode} AND deleted = 0")
    Supplier selectByCode(@Param("supplierCode") String supplierCode);
}