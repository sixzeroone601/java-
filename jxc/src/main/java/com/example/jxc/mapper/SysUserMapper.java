package com.example.jxc.mapper;

import com.example.jxc.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户Mapper
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 查询用户拥有的角色ID列表
     */
    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户拥有的权限代码列表
     */
    @Select("""
        SELECT p.perm_code 
        FROM sys_permission p 
        JOIN sys_role_permission rp ON p.id = rp.permission_id 
        JOIN sys_user_role ur ON rp.role_id = ur.role_id 
        WHERE ur.user_id = #{userId} AND p.deleted = 0
    """)
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);
}