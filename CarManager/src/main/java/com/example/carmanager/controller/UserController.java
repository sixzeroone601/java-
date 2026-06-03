package com.example.carmanager.controller;

import com.example.carmanager.mappers.UserMapper;
import com.example.carmanager.pojo.dto.UserLoginParam;
import com.example.carmanager.pojo.dto.UserRegParam;
import com.example.carmanager.pojo.entity.User;
import com.example.carmanager.pojo.vo.UserVo;
import com.example.carmanager.response.JsonResult;
import com.example.carmanager.response.StatusCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@Slf4j
@RestController
@RequestMapping("/v1/user")
@Tag(name = "用户模块")
public class UserController {
    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "用户注册")
    @PostMapping("/reg")
    public JsonResult registerUser(@RequestBody UserRegParam userRegParam) {
        log.info("userRegParam：{}", userRegParam);
        //判断用户是否存在
        int num = userMapper.selectByUsername(userRegParam.getUsername());
        if (num > 0) {
            return new JsonResult(StatusCode.USERNAME_EXISTS);
        }
        User user = new User();
        BeanUtils.copyProperties(userRegParam, user);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        userMapper.insertUser(user);
        return JsonResult.ok();
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public JsonResult loginUser(@RequestBody UserLoginParam userLoginParam, HttpSession session) {
        log.info("userLoginParam：{}", userLoginParam);
        //检查该用户是否存在,匹配就返回VO
        UserVo userVo = userMapper.selectByUserInfo(userLoginParam);
        if (userVo == null) {
            return new JsonResult(StatusCode.USERNAME_PASSWORD_ERROR);
        }
        // 登录成功,把vo类存储到session中
        session.setAttribute("userInfo", userVo);
        return JsonResult.ok(userVo);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/currentUser")
    public JsonResult getCurrentUser(HttpSession session) {
        // 从session获取当前用户信息
        UserVo userVo = (UserVo) session.getAttribute("userInfo");
        return JsonResult.ok(userVo);
    }

    @Operation(summary = "用户登出")
    @GetMapping("/logout")
    public JsonResult logoutUser(HttpSession session) {
        // 从session删除当前用户信息
        session.removeAttribute("userInfo");
        return JsonResult.ok();
    }
}
