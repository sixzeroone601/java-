package com.example.jxc.entity;

import com.example.jxc.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 货位实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("location")
public class Location extends BaseEntity {

    /**
     * 货位编码
     */
    private String locationCode;

    /**
     * 所属仓库ID
     */
    private Long warehouseId;

    /**
     * 货位名称
     */
    private String locationName;

    /**
     * 行号
     */
    private String rowNo;

    /**
     * 列号
     */
    private String colNo;

    /**
     * 层号
     */
    private String levelNo;

    /**
     * 容量
     */
    private Integer capacity;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;
}