package com.example.jxc.service;

import com.example.jxc.dto.auth.LoginRequestDTO;
import com.example.jxc.dto.auth.LoginResponseDTO;
import com.example.jxc.dto.user.UserCreateDTO;
import com.example.jxc.dto.user.UserUpdateDTO;
import com.example.jxc.vo.user.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户登录
     */
    LoginResponseDTO login(LoginRequestDTO request);

    /**
     * 获取当前登录用户信息
     */
    UserVO getCurrentUser();

    /**
     * 根据ID查询用户
     */
    UserVO getUserById(Long id);

    /**
     * 分页查询用户列表
     */
    IPage<UserVO> getUserPage(int page, int size, String keyword);

    /**
     * 创建用户
     */
    UserVO createUser(UserCreateDTO dto);

    /**
     * 更新用户
     */
    UserVO updateUser(Long id, UserUpdateDTO dto);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 刷新token
     */
    String refreshToken(String token);
}