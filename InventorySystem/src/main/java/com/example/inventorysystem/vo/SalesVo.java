package com.example.inventorysystem.vo;

import com.example.inventorysystem.entity.Sales;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalesVo {
    private Integer id;
    private String productName;
    private Integer salesNum;
    private BigDecimal salesPrice;
    private LocalDate salesDate;
    private BigDecimal totalAmount;

    public static SalesVo from(Sales sales) {
        SalesVo vo = new SalesVo();
        vo.setId(sales.getId());
        vo.setProductName(sales.getProductName());
        vo.setSalesNum(sales.getSalesNum());
        vo.setSalesPrice(sales.getSalesPrice());
        vo.setSalesDate(sales.getSalesDate());
        if (sales.getSalesPrice() != null && sales.getSalesNum() != null) {
            vo.setTotalAmount(sales.getSalesPrice().multiply(BigDecimal.valueOf(sales.getSalesNum())));
        }
        return vo;
    }
}
