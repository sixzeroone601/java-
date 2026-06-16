package com.example.inventorysystem.vo;

import com.example.inventorysystem.entity.Purchase;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PurchaseVo {
    private Integer id;
    private String productName;
    private Integer purchaseNum;
    private BigDecimal purchasePrice;
    private LocalDate purchaseDate;
    private BigDecimal totalAmount;

    public static PurchaseVo from(Purchase purchase) {
        PurchaseVo vo = new PurchaseVo();
        vo.setId(purchase.getId());
        vo.setProductName(purchase.getProductName());
        vo.setPurchaseNum(purchase.getPurchaseNum());
        vo.setPurchasePrice(purchase.getPurchasePrice());
        vo.setPurchaseDate(purchase.getPurchaseDate());
        if (purchase.getPurchasePrice() != null && purchase.getPurchaseNum() != null) {
            vo.setTotalAmount(purchase.getPurchasePrice().multiply(BigDecimal.valueOf(purchase.getPurchaseNum())));
        }
        return vo;
    }
}
