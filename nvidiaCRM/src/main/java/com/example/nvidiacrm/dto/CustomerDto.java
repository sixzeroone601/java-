package com.example.nvidiacrm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CustomerDto {
    @NotBlank(message = "公司名称不能为空")
    @Schema(description = "公司名称")
    private String customerName;
    @NotBlank(message = "联系人不能为空")
    @Schema(description = "联系人")
    private String contactPerson;
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号")
    private String phone;
    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "地址")
    private String address;
}
