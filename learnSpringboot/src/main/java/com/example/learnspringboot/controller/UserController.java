package com.example.learnspringboot.controller;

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
    public Result delete(@PathVariable Long id){
        userService.removeById(id);
        return Result.success("删除成功");
    }

    /*
    * 修改用户
    * */
    @PutMapping("/update")
    public Result update(@RequestBody User user){
        userService.updateById(user);
        return Result.success("修改成功");
    }

    /*
    * 查询单个用户
    * */
    @GetMapping("/select/{id}")
    public Result select(@PathVariable Long id){
        return Result.success(userService.getById(id));
    }

    /*
    * 查询所有用户
    * */
    @GetMapping("/selectAll")
    public Result selectAll(){
        return Result.success(userService.list());
    }

    /*
    * 用户分页
     */
    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize){
        return Result.success(
                userService.page(new Page<>(pageNum, pageSize))
        );
    }
}
