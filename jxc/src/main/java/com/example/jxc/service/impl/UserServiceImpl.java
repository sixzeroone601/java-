package com.example.jxc.service.impl;

import com.example.jxc.common.ResultCode;
import com.example.jxc.dto.auth.LoginRequestDTO;
import com.example.jxc.dto.auth.LoginResponseDTO;
import com.example.jxc.dto.user.UserCreateDTO;
import com.example.jxc.dto.user.UserUpdateDTO;
import com.example.jxc.entity.SysRole;
import com.example.jxc.entity.SysUser;
import com.example.jxc.entity.SysUserRole;
import com.example.jxc.exception.BusinessException;
import com.example.jxc.mapper.SysRoleMapper;
import com.example.jxc.mapper.SysUserMapper;
import com.example.jxc.mapper.SysUserRoleMapper;
import com.example.jxc.security.JwtTokenUtil;
import com.example.jxc.service.UserService;
import com.example.jxc.vo.user.RoleVO;
import com.example.jxc.vo.user.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        try {
            // 认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 加载用户信息
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            SysUser user = sysUserMapper.selectByUsername(request.getUsername());

            // 生成token
            String token = jwtTokenUtil.generateToken(userDetails);

            // 获取角色信息
            List<Long> roleIds = sysUserMapper.selectRoleIdsByUserId(user.getId());
            List<String> roleCodes = new ArrayList<>();
            List<RoleVO> roles = new ArrayList<>();
            for (Long roleId : roleIds) {
                SysRole role = sysRoleMapper.selectById(roleId);
                if (role != null) {
                    roleCodes.add(role.getRoleCode());
                    roles.add(RoleVO.fromEntity(role));
                }
            }

            // 获取权限信息
            List<String> permissions = sysUserMapper.selectPermissionCodesByUserId(user.getId());

            LoginResponseDTO response = new LoginResponseDTO();
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setRealName(user.getRealName());
            response.setRoles(roleCodes);
            response.setPermissions(permissions);
            response.setToken(token);
            response.setExpiration(expiration);

            log.info("用户登录成功: {}", user.getUsername());
            return response;

        } catch (Exception e) {
            log.warn("用户登录失败: {}", request.getUsername(), e);
            throw new BusinessException(ResultCode.AUTH_FAILED.getCode(), "用户名或密码错误");
        }
    }

    @Override
    public UserVO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        String username = authentication.getName();
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return buildUserVO(user);
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return buildUserVO(user);
    }

    @Override
    public IPage<UserVO> getUserPage(int page, int size, String keyword) {
        Page<SysUser> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getRealName, keyword)
                    .or()
                    .like(SysUser::getPhone, keyword));
        }
        wrapper.orderByDesc(SysUser::getCreatedAt);

        IPage<SysUser> userPage = sysUserMapper.selectPage(pageParam, wrapper);

        IPage<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        voPage.setRecords(userPage.getRecords().stream()
                .map(this::buildUserVO)
                .toList());

        return voPage;
    }

    @Override
    @Transactional
    public UserVO createUser(UserCreateDTO dto) {
        // 检查用户名是否已存在
        if (sysUserMapper.selectByUsername(dto.getUsername()) != null) {
            throw new BusinessException(ResultCode.DATA_CONFLICT, "用户名已存在");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus());
        sysUserMapper.insert(user);

        // 关联角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        log.info("创建用户成功: {}", user.getUsername());
        return buildUserVO(user);
    }

    @Override
    @Transactional
    public UserVO updateUser(Long id, UserUpdateDTO dto) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        // 更新基本信息
        if (dto.getRealName() != null) {
            user.setRealName(dto.getRealName());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        sysUserMapper.updateById(user);

        // 更新角色关联
        if (dto.getRoleIds() != null) {
            // 删除原有角色关联
            LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUserRole::getUserId, id);
            sysUserRoleMapper.delete(wrapper);

            // 添加新角色关联
            for (Long roleId : dto.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(id);
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        log.info("更新用户成功: {}", user.getUsername());
        return buildUserVO(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        sysUserMapper.deleteById(id);
        log.info("删除用户成功: {}", user.getUsername());
    }

    @Override
    public String refreshToken(String token) {
        try {
            return jwtTokenUtil.refreshToken(token);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "刷新token失败");
        }
    }

    /**
     * 构建用户VO（包含角色信息）
     */
    private UserVO buildUserVO(SysUser user) {
        UserVO vo = UserVO.fromEntity(user);
        List<Long> roleIds = sysUserMapper.selectRoleIdsByUserId(user.getId());
        List<RoleVO> roles = new ArrayList<>();
        for (Long roleId : roleIds) {
            SysRole role = sysRoleMapper.selectById(roleId);
            if (role != null) {
                roles.add(RoleVO.fromEntity(role));
            }
        }
        vo.setRoles(roles);
        return vo;
    }
}