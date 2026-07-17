package com.example.crm.controller;

import com.example.crm.dto.UsersDto;
import com.example.crm.response.Result;
import com.example.crm.service.UsersService;
import com.example.crm.vo.UsersVo;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UsersController {

    private final UsersService usersService;

    @GetMapping
    public Result<List<UsersVo>> list(@RequestParam(required = false) String role,
                                      @RequestParam(required = false) Integer status) {
        List<UsersVo> data;
        if (role != null && !role.isEmpty()) {
            data = usersService.findByRole(role);
        } else if (status != null) {
            data = usersService.findByStatus(status);
        } else {
            data = usersService.findAll();
        }
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<UsersVo> get(@PathVariable Integer id) {
        return Result.success(usersService.findById(id));
    }

    @PostMapping
    public Result<UsersVo> create(@Validated(UsersDto.Create.class) @RequestBody UsersDto dto) {
        return Result.success("创建成功", usersService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<UsersVo> update(@PathVariable Integer id, @Validated(UsersDto.Update.class) @RequestBody UsersDto dto) {
        return Result.success("更新成功", usersService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        usersService.delete(id);
        return Result.success("删除成功", null);
    }
}
