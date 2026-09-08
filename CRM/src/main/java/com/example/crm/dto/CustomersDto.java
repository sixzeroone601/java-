package com.example.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomersDto {
    private Integer id;

    @NotBlank(message = "客户公司名称不能为空")
    @Size(max = 255, message = "客户公司名称长度不能超过255")
    private String name;

    @Size(max = 100, message = "所属行业长度不能超过100")
    private String industry;

    @Size(max = 50, message = "客户来源长度不能超过50")
    private String source;

    private Integer status;

    private Integer ownerId;

    @Size(max = 255, message = "公司地址长度不能超过255")
    private String address;
}
