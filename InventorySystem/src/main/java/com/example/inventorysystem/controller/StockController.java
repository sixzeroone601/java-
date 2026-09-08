package com.example.inventorysystem.controller;

import com.example.inventorysystem.dto.StockDto;
import com.example.inventorysystem.response.Result;
import com.example.inventorysystem.service.StockService;
import com.example.inventorysystem.vo.StockVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping
    public Result<List<StockVo>> list(@RequestParam(required = false) String productName) {
        List<StockVo> data = (productName == null || productName.isEmpty())
                ? stockService.findAll()
                : stockService.findByProductNameLike(productName);
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<StockVo> get(@PathVariable Integer id) {
        return Result.success(stockService.findById(id));
    }

    @GetMapping("/by-name")
    public Result<StockVo> getByName(@RequestParam String productName) {
        return Result.success(stockService.findByProductName(productName));
    }

    @PostMapping
    public Result<StockVo> create(@Valid @RequestBody StockDto dto) {
        return Result.success("创建成功", stockService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<StockVo> update(@PathVariable Integer id, @Valid @RequestBody StockDto dto) {
        return Result.success("更新成功", stockService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        stockService.delete(id);
        return Result.success("删除成功", null);
    }
}
