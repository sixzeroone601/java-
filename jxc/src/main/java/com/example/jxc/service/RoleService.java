package com.example.jxc.service;

import com.example.jxc.vo.user.RoleVO;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {

    /**
     * 查询所有角色
     */
    List<RoleVO> getAllRoles();

    /**
     * 根据ID查询角色
     */
    RoleVO getRoleById(Long id);

    /**
     * 根据角色编码查询角色
     */
    RoleVO getRoleByCode(String roleCode);
}