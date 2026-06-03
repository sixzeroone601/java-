package com.example.nvidiacrm.controller;

import com.example.nvidiacrm.dao.User;
import com.example.nvidiacrm.dto.UserDto;
import com.example.nvidiacrm.response.Response;
import com.example.nvidiacrm.service.UserService;
import com.example.nvidiacrm.vo.UserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "用户管理")
public class UserController {
    @Autowired
    private UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Response<User> register(@RequestBody @Valid UserDto userDto) {
        User user = userService.registerUser(userDto);
        return Response.success(user);
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Response<User> login(@RequestBody UserDto userDto, HttpSession session) {
        User user = userService.login(userDto);
        //如果查到了数据，说明用户存在，保存用户信息到session
        if (user != null) {
            session.setAttribute("userInfo", user);
            return Response.success(user);
        }
        return Response.error("用户不存在！请先注册!");
    }

    @Operation(summary = "根据ID获取用户")
    @GetMapping("/user/{id}")
    public Response<UserVo> getUserById(@PathVariable long id) {
        UserVo userVo = userService.getUserById(id);
        return Response.success(userVo);
    }

    @Operation(summary = "获取所有用户")
    @GetMapping("/users")
    public Response<List<UserVo>> getAllUsers() {
        List<UserVo> userVos = userService.getAllUsers();
        return Response.success(userVos);
    }

    @Operation(summary = "创建用户")
    @PostMapping("/user")
    public Response<User> createUser(@RequestBody @Valid UserDto userDto) {
        User user = userService.createUser(userDto);
        return Response.success(user);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/user/{id}")
    public Response<String> deleteUser(@PathVariable long id) {
        userService.deleteUser(id);
        return Response.success("删除成功！");
    }

    @Operation(summary = "修改用户")
    @PutMapping("/user/{id}")
    public Response<User> updateUser(@PathVariable long id, @RequestBody @Valid UserDto userDto) {
        User user = userService.updateUser(id, userDto);
        return Response.success(user);
    }
}