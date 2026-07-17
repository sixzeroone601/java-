package com.example.jxc.controller;

import com.example.jxc.common.Result;
import com.example.jxc.dto.auth.LoginRequestDTO;
import com.example.jxc.dto.auth.LoginResponseDTO;
import com.example.jxc.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证接口", description = "用户登录、token刷新等接口")
public class AuthController {

    private final UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录获取JWT令牌")
    public Result<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return Result.success(userService.login(request));
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/current")
    @Operation(summary = "获取当前用户", description = "获取当前登录用户的详细信息")
    public Result<?> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    /**
     * 刷新token
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "刷新token", description = "刷新JWT令牌")
    public Result<String> refreshToken(@RequestParam String token) {
        return Result.success(userService.refreshToken(token));
    }
}