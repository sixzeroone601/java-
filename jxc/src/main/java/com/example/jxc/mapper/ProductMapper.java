package com.example.jxc.mapper;

import com.example.jxc.entity.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品Mapper
 */
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 根据商品编码查询
     */
    @Select("SELECT * FROM product WHERE product_code = #{productCode} AND deleted = 0")
    Product selectByCode(@Param("productCode") String productCode);

    /**
     * 查询库存不足的商品
     */
    @Select("""
        SELECT p.*, COALESCE(SUM(i.quantity), 0) as total_quantity 
        FROM product p 
        LEFT JOIN inventory i ON p.id = i.product_id 
        WHERE p.deleted = 0 AND p.status = 1
        GROUP BY p.id 
        HAVING COALESCE(SUM(i.quantity), 0) < p.min_stock
    """)
    List<Product> selectLowStockProducts();

    /**
     * 查询库存超上限的商品
     */
    @Select("""
        SELECT p.*, COALESCE(SUM(i.quantity), 0) as total_quantity 
        FROM product p 
        LEFT JOIN inventory i ON p.id = i.product_id 
        WHERE p.deleted = 0 AND p.status = 1
        GROUP BY p.id 
        HAVING COALESCE(SUM(i.quantity), 0) > p.max_stock
    """)
    List<Product> selectHighStockProducts();
}