package com.example.crm.dto;

import lombok.Data;

/**
 * 客户列表查询条件：支持按名称模糊、按负责人、按状态组合筛选。
 */
@Data
public class CustomersQuery {
    private String name;
    private Integer ownerId;
    private Integer status;
}
