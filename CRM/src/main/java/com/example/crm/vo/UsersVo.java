package com.example.crm.vo;

import com.example.crm.entity.Users;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UsersVo {
    private Integer id;
    private String username;
    private String realName;
    private String role;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static UsersVo from(Users user) {
        UsersVo vo = new UsersVo();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        vo.setUpdatedAt(user.getUpdatedAt());
        return vo;
    }
}
