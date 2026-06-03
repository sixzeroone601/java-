package com.example.nvidiacrm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserDto {
    @Schema(description = "用户名")
    @NotBlank(message = "用户名称不能为空")
    private String userName;
    @NotBlank(message = "密码不能为空")
    @Size(min = 6,  message = "密码长度至少为6位")
    @Schema(description = "密码")
    private String password;

}
