package com.example.inventorysystem.vo;

import com.example.inventorysystem.entity.Stock;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StockVo {
    private Integer id;
    private String productName;
    private Integer stockNum;
    private LocalDateTime createTime;

    public static StockVo from(Stock stock) {
        StockVo vo = new StockVo();
        vo.setId(stock.getId());
        vo.setProductName(stock.getProductName());
        vo.setStockNum(stock.getStockNum());
        vo.setCreateTime(stock.getCreateTime());
        return vo;
    }
}
