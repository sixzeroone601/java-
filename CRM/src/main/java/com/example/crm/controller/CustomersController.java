package com.example.crm.controller;

import com.example.crm.dto.CustomersDto;
import com.example.crm.dto.CustomersQuery;
import com.example.crm.response.Result;
import com.example.crm.service.CustomersService;
import com.example.crm.vo.CustomersVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomersController {

    private final CustomersService customersService;

    @GetMapping
    public Result<Page<CustomersVo>> list(@RequestParam(required = false) Integer ownerId,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) String name,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        CustomersQuery query = new CustomersQuery();
        query.setName(name);
        query.setOwnerId(ownerId);
        query.setStatus(status);
        Pageable pageable = PageRequest.of(page, size);
        return Result.success(customersService.search(query, pageable));
    }

    @GetMapping("/{id}")
    public Result<CustomersVo> get(@PathVariable Integer id) {
        return Result.success(customersService.findById(id));
    }

    @PostMapping
    public Result<CustomersVo> create(@Valid @RequestBody CustomersDto dto) {
        return Result.success("创建成功", customersService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<CustomersVo> update(@PathVariable Integer id, @Valid @RequestBody CustomersDto dto) {
        return Result.success("更新成功", customersService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        customersService.delete(id);
        return Result.success("删除成功", null);
    }
}
