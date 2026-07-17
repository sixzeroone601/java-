package com.example.jxc.mapper;

import com.example.jxc.entity.Customer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 客户Mapper
 */
public interface CustomerMapper extends BaseMapper<Customer> {

    /**
     * 根据客户编码查询
     */
    @Select("SELECT * FROM customer WHERE customer_code = #{customerCode} AND deleted = 0")
    Customer selectByCode(@Param("customerCode") String customerCode);
}