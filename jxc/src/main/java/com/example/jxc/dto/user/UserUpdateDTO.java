package com.example.jxc.dto.user;

import lombok.Data;

/**
 * 用户更新请求DTO
 */
@Data
public class UserUpdateDTO {

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 角色ID列表
     */
    private List<Long> roleIds;
}