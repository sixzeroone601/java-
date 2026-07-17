package com.example.jxc.service.impl;

import com.example.jxc.common.ResultCode;
import com.example.jxc.entity.SysRole;
import com.example.jxc.exception.BusinessException;
import com.example.jxc.mapper.SysRoleMapper;
import com.example.jxc.service.RoleService;
import com.example.jxc.vo.user.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色服务实现类
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final SysRoleMapper sysRoleMapper;

    @Override
    public List<RoleVO> getAllRoles() {
        return sysRoleMapper.selectList(null).stream()
                .map(RoleVO::fromEntity)
                .toList();
    }

    @Override
    public RoleVO getRoleById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }
        return RoleVO.fromEntity(role);
    }

    @Override
    public RoleVO getRoleByCode(String roleCode) {
        SysRole role = sysRoleMapper.selectByRoleCode(roleCode);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }
        return RoleVO.fromEntity(role);
    }
}