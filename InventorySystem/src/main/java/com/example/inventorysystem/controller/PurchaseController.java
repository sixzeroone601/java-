package com.example.inventorysystem.controller;

import com.example.inventorysystem.dto.PurchaseDto;
import com.example.inventorysystem.response.Result;
import com.example.inventorysystem.service.PurchaseService;
import com.example.inventorysystem.vo.PurchaseVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @GetMapping
    public Result<List<PurchaseVo>> list(@RequestParam(required = false) String productName) {
        List<PurchaseVo> data = (productName == null || productName.isEmpty())
                ? purchaseService.findAll()
                : purchaseService.findByProductName(productName);
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<PurchaseVo> get(@PathVariable Integer id) {
        return Result.success(purchaseService.findById(id));
    }

    @PostMapping
    public Result<PurchaseVo> create(@Valid @RequestBody PurchaseDto dto) {
        return Result.success("创建成功", purchaseService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<PurchaseVo> update(@PathVariable Integer id, @Valid @RequestBody PurchaseDto dto) {
        return Result.success("更新成功", purchaseService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        purchaseService.delete(id);
        return Result.success("删除成功", null);
    }
}
