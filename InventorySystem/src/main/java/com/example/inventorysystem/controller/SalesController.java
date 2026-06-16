package com.example.inventorysystem.controller;

import com.example.inventorysystem.dto.SalesDto;
import com.example.inventorysystem.response.Result;
import com.example.inventorysystem.service.SalesService;
import com.example.inventorysystem.vo.SalesVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService salesService;

    @GetMapping
    public Result<List<SalesVo>> list(@RequestParam(required = false) String productName) {
        List<SalesVo> data = (productName == null || productName.isEmpty())
                ? salesService.findAll()
                : salesService.findByProductName(productName);
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<SalesVo> get(@PathVariable Integer id) {
        return Result.success(salesService.findById(id));
    }

    @PostMapping
    public Result<SalesVo> create(@Valid @RequestBody SalesDto dto) {
        return Result.success("销售成功", salesService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<SalesVo> update(@PathVariable Integer id, @Valid @RequestBody SalesDto dto) {
        return Result.success("更新成功", salesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        salesService.delete(id);
        return Result.success("删除成功", null);
    }
}
