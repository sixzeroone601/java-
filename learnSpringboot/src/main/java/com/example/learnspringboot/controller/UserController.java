package com.example.learnspringboot.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.learnspringboot.common.Result;
import com.example.learnspringboot.entity.User;
import com.example.learnspringboot.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;

    /*
     * 新增用户
     * */
    @PostMapping("/add")
    public Result add(@RequestBody User user) {
        userService.save(user);
        return Result.success("添加成功");
    }

    /*
     * 删除用户
     * */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success("删除成功");
    }

    /*
     * 修改用户
     * */
    @PutMapping("/update")
    public Result update(@RequestBody User user) {
        userService.updateById(user);
        return Result.success("修改成功");
    }

    /*
     * 查询单个用户
     * */
    @GetMapping("/select/{id}")
    public Result select(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    /*
     * 查询所有用户
     * */
    //权限校验 —— 必须具有指定权限才能进入该方法。
    @SaCheckPermission("user:list")
    @GetMapping("/selectAll")
    public Result selectAll() {
        return Result.success(userService.list());
    }

    /*
     * 用户分页
     */
    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize, @RequestParam(defaultValue = "") String name) {
        //对姓名字段的模糊查询
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (!"".equals(name)) {
            queryWrapper.like(User::getName, name);
        }
        return Result.success(userService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    /*
     * satoken 登录测试
     * */
    // 测试登录，浏览器访问： http://localhost:8080/user/doLogin?username=zhang&password=123456
    @RequestMapping("doLogin")
    public Result doLogin() {
        // 第1步，先登录上
        StpUtil.login(10001);
        // 第2步，获取 Token  相关参数
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        // 第3步，返回给前端
        return Result.success(tokenInfo);
    }


    // 查询登录状态，浏览器访问： http://localhost:8080/user/isLogin
    @RequestMapping("isLogin")
    public String isLogin() {
        return "当前会话是否登录：" + StpUtil.isLogin();
    }
}
