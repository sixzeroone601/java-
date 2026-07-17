package com.example.jxc.mapper;

import com.example.jxc.entity.InventoryBatch;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 库存批次Mapper
 */
public interface InventoryBatchMapper extends BaseMapper<InventoryBatch> {

    /**
     * 根据商品ID和仓库ID查询批次
     */
    @Select("SELECT * FROM inventory_batch WHERE product_id = #{productId} AND warehouse_id = #{warehouseId} AND deleted = 0 ORDER BY expiry_date ASC")
    List<InventoryBatch> selectByProductAndWarehouse(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId);

    /**
     * 根据批次号查询
     */
    @Select("SELECT * FROM inventory_batch WHERE batch_no = #{batchNo} AND deleted = 0")
    InventoryBatch selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 锁定批次库存
     */
    @Update("""
        UPDATE inventory_batch 
        SET locked_quantity = locked_quantity + #{quantity},
            available_quantity = available_quantity - #{quantity},
            version = version + 1
        WHERE id = #{id} 
          AND available_quantity >= #{quantity}
          AND version = #{version}
          AND deleted = 0
    """)
    int lockBatch(@Param("id") Long id, 
                  @Param("quantity") Integer quantity,
                  @Param("version") Integer version);

    /**
     * 解锁批次库存
     */
    @Update("""
        UPDATE inventory_batch 
        SET locked_quantity = locked_quantity - #{quantity},
            available_quantity = available_quantity + #{quantity},
            version = version + 1
        WHERE id = #{id} 
          AND locked_quantity >= #{quantity}
          AND version = #{version}
          AND deleted = 0
    """)
    int unlockBatch(@Param("id") Long id, 
                    @Param("quantity") Integer quantity,
                    @Param("version") Integer version);
}