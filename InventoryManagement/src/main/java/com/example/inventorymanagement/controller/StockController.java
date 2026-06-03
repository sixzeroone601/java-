package com.example.inventorymanagement.controller;

import com.example.inventorymanagement.Response;
import com.example.inventorymanagement.dto.StockDto;
import com.example.inventorymanagement.service.StockService;
import com.example.inventorymanagement.vo.StockVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class StockController {
    @Autowired
    private StockService stockService;

    @PostMapping("/stock")
    public Response addStock(@RequestBody StockDto stockDto) {
        StockVo stockVo = stockService.addStock(stockDto);
        return Response.success("成功添加库存信息！", stockVo);
    }

    @DeleteMapping("/stock/{id}")
    public Response deleteStock(@PathVariable Long id) {
        stockService.deleteStock(id);
        return Response.delete_success("成功删除库存信息！");
    }

    @PutMapping("/stock/{id}")
    public Response updateStock(@PathVariable Long id, @RequestBody StockDto stockDto) {
        StockVo stock = stockService.updateStock(id, stockDto);
        return Response.success("成功更新库存信息！", stock);
    }

    @GetMapping("/stock/{id}")
    public Response getStock(@PathVariable Long id) {
        StockVo stockVo = stockService.getStock(id);
        return Response.success("成功获取库存信息！", stockVo);
    }

    @GetMapping("/stocks")
    public Response getAllStocks() {
        return Response.success("成功获取所有库存信息！", stockService.getAllStocks());
    }
}