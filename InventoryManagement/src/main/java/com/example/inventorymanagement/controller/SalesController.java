package com.example.inventorymanagement.controller;

import com.example.inventorymanagement.Response;
import com.example.inventorymanagement.dto.SalesDto;
import com.example.inventorymanagement.service.SalesService;
import com.example.inventorymanagement.vo.SalesVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class SalesController {
    @Autowired
    private SalesService salesService;

    @PostMapping("/sales")
    public Response addSales(@RequestBody SalesDto salesDto) {
        SalesVo salesVo = salesService.addSales(salesDto);
        return Response.success("成功添加销售信息！", salesVo);
    }

    @DeleteMapping("/sales/{id}")
    public Response deleteSales(@PathVariable Long id) {
        salesService.deleteSales(id);
        return Response.delete_success("成功删除销售信息！");
    }

    @PutMapping("/sales/{id}")
    public Response updateSales(@PathVariable Long id, @RequestBody SalesDto salesDto) {
        SalesVo sales = salesService.updateSales(id, salesDto);
        return Response.success("成功更新销售信息！", sales);
    }

    @GetMapping("/sales/{id}")
    public Response getSales(@PathVariable Long id) {
        SalesVo salesVo = salesService.getSales(id);
        return Response.success("成功获取销售信息！", salesVo);
    }

    @GetMapping("/saleses")
    public Response getAllSales() {
        return Response.success("成功获取所有销售信息！", salesService.getAllSales());
    }
}