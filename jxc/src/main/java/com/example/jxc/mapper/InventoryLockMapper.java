package com.example.jxc.mapper;

import com.example.jxc.entity.InventoryLock;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存锁单Mapper
 */
public interface InventoryLockMapper extends BaseMapper<InventoryLock> {

    /**
     * 根据订单ID查询锁单记录
     */
    @Select("SELECT * FROM inventory_lock WHERE order_id = #{orderId} AND deleted = 0")
    List<InventoryLock> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 查询过期未处理的锁单
     */
    @Select("SELECT * FROM inventory_lock WHERE expire_time < #{time} AND status = 0 AND deleted = 0")
    List<InventoryLock> selectExpiredLocks(@Param("time") LocalDateTime time);
}