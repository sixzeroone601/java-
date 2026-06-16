package com.example.crm.controller;

import com.example.crm.dto.CustomerTagsDto;
import com.example.crm.response.Result;
import com.example.crm.service.CustomerTagsService;
import com.example.crm.vo.CustomerTagsVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer-tags")
@RequiredArgsConstructor
public class CustomerTagsController {

    private final CustomerTagsService customerTagsService;

    @GetMapping
    public Result<List<CustomerTagsVo>> list(@RequestParam(required = false) Integer customerId) {
        List<CustomerTagsVo> data = (customerId != null)
                ? customerTagsService.findByCustomerId(customerId)
                : customerTagsService.findAll();
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<CustomerTagsVo> get(@PathVariable Integer id) {
        return Result.success(customerTagsService.findById(id));
    }

    @PostMapping
    public Result<CustomerTagsVo> create(@Valid @RequestBody CustomerTagsDto dto) {
        return Result.success("创建成功", customerTagsService.create(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        customerTagsService.delete(id);
        return Result.success("删除成功", null);
    }
}
