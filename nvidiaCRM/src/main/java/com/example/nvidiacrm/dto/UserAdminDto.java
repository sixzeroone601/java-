package com.example.nvidiacrm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserAdminDto {
    @NotBlank(message = "用户名称不能为空")
    private String userName;
    @NotBlank(message = "密码不能为空")
    @Size(min = 6,  message = "密码长度至少为6位")
    private String password;
    @Pattern(regexp = "^[01]$", message = "权限值非法，只能输入 0 或 1")
    private boolean admin;
}
