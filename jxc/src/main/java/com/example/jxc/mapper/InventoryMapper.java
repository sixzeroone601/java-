package com.example.jxc.mapper;

import com.example.jxc.entity.Inventory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 库存Mapper
 */
public interface InventoryMapper extends BaseMapper<Inventory> {

    /**
     * 根据商品ID和仓库ID查询库存
     */
    @Select("SELECT * FROM inventory WHERE product_id = #{productId} AND warehouse_id = #{warehouseId} AND deleted = 0")
    Inventory selectByProductAndWarehouse(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId);

    /**
     * 根据商品ID查询所有仓库库存
     */
    @Select("SELECT * FROM inventory WHERE product_id = #{productId} AND deleted = 0")
    List<Inventory> selectByProductId(@Param("productId") Long productId);

    /**
     * 根据仓库ID查询所有库存
     */
    @Select("SELECT * FROM inventory WHERE warehouse_id = #{warehouseId} AND deleted = 0")
    List<Inventory> selectByWarehouseId(@Param("warehouseId") Long warehouseId);

    /**
     * 乐观锁更新库存数量
     */
    @Update("""
        UPDATE inventory 
        SET quantity = quantity + #{delta}, 
            available_quantity = available_quantity + #{delta},
            version = version + 1
        WHERE product_id = #{productId} 
          AND warehouse_id = #{warehouseId} 
          AND version = #{version}
          AND deleted = 0
    """)
    int updateQuantityWithLock(@Param("productId") Long productId, 
                              @Param("warehouseId") Long warehouseId, 
                              @Param("delta") Integer delta,
                              @Param("version") Integer version);

    /**
     * 锁定库存
     */
    @Update("""
        UPDATE inventory 
        SET locked_quantity = locked_quantity + #{quantity},
            available_quantity = available_quantity - #{quantity},
            version = version + 1
        WHERE product_id = #{productId} 
          AND warehouse_id = #{warehouseId} 
          AND available_quantity >= #{quantity}
          AND version = #{version}
          AND deleted = 0
    """)
    int lockInventory(@Param("productId") Long productId, 
                      @Param("warehouseId") Long warehouseId, 
                      @Param("quantity") Integer quantity,
                      @Param("version") Integer version);

    /**
     * 解锁库存
     */
    @Update("""
        UPDATE inventory 
        SET locked_quantity = locked_quantity - #{quantity},
            available_quantity = available_quantity + #{quantity},
            version = version + 1
        WHERE product_id = #{productId} 
          AND warehouse_id = #{warehouseId} 
          AND locked_quantity >= #{quantity}
          AND version = #{version}
          AND deleted = 0
    """)
    int unlockInventory(@Param("productId") Long productId, 
                        @Param("warehouseId") Long warehouseId, 
                        @Param("quantity") Integer quantity,
                        @Param("version") Integer version);
}