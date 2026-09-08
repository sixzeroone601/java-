package com.example.crm.vo;

import com.example.crm.entity.Customers;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomersVo {
    private Integer id;
    private String name;
    private String industry;
    private String source;
    private Integer status;
    private String statusText;
    private Integer ownerId;
    private String ownerName;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CustomersVo from(Customers customer) {
        CustomersVo vo = new CustomersVo();
        vo.setId(customer.getId());
        vo.setName(customer.getName());
        vo.setIndustry(customer.getIndustry());
        vo.setSource(customer.getSource());
        vo.setStatus(customer.getStatus());
        vo.setStatusText(getStatusText(customer.getStatus()));
        vo.setOwnerId(customer.getOwnerId());
        vo.setAddress(customer.getAddress());
        vo.setCreatedAt(customer.getCreatedAt());
        vo.setUpdatedAt(customer.getUpdatedAt());
        return vo;
    }

    private static String getStatusText(Integer status) {
        return switch (status) {
            case 1 -> "潜在";
            case 2 -> "跟进中";
            case 3 -> "已成交";
            case 4 -> "流失";
            default -> "未知";
        };
    }
}
