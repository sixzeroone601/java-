package com.example.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import lombok.Data;

@Data
public class UsersDto {
    /** 创建场景校验分组：密码必填 */
    public interface Create extends Default {}

    /** 更新场景校验分组：密码可选（不传则保留原密码） */
    public interface Update extends Default {}

    private Integer id;

    @NotBlank(message = "登录账号不能为空")
    @Size(max = 50, message = "登录账号长度不能超过50")
    private String username;

    @NotBlank(message = "密码不能为空", groups = Create.class)
    @Size(max = 255, message = "密码长度不能超过255")
    private String password;

    @Size(max = 50, message = "真实姓名长度不能超过50")
    private String realName;

    @Size(max = 20, message = "角色长度不能超过20")
    private String role;

    private Integer status;
}
