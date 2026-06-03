package com.example.inventorymanagement.controller;

import com.example.inventorymanagement.Response;
import com.example.inventorymanagement.dto.PurchaseDto;
import com.example.inventorymanagement.service.PurchaseService;
import com.example.inventorymanagement.vo.PurchaseVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class PurchaseController {
    @Autowired
    private PurchaseService purchaseService;

    @PostMapping("/purchase")
    public Response addPurchase(@RequestBody PurchaseDto purchaseDto) {
        // Add purchase logic here
        PurchaseVo purchaseVo = purchaseService.addPurchase(purchaseDto);
        return Response.success("成功添加进货信息！", purchaseVo);
    }

    @DeleteMapping("/purchase/{id}")
    public Response deletePurchase(@PathVariable Long id) {
        // Delete purchase logic here
        purchaseService.deletePurchase(id);
        return Response.delete_success("成功删除进货信息！");
    }

    @PutMapping("/purchase/{id}")
    public Response updatePurchase(@PathVariable Long id, @RequestBody PurchaseDto purchaseDto) {
        // Update purchase logic here
        PurchaseVo purchase = purchaseService.updatePurchase(id, purchaseDto);
        return Response.success("成功更新进货信息！", purchase);
    }

    @GetMapping("/purchase/{id}")
    public Response getPurchase(@PathVariable Long id) {
        // Get purchase logic here
        PurchaseVo purchaseVo = purchaseService.getPurchase(id);
        return Response.success("成功获取进货信息！", purchaseVo);
    }

    @GetMapping("/purchases")
    public Response getAllPurchases() {
        // Get all purchases logic here
        return Response.success("成功获取所有进货信息！", purchaseService.getAllPurchases());
    }
}
