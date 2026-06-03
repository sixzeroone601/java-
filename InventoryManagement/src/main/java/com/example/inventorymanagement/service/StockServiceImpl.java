package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dao.Stock;
import com.example.inventorymanagement.dao.StockRepository;
import com.example.inventorymanagement.dto.StockDto;
import com.example.inventorymanagement.vo.StockVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class StockServiceImpl implements StockService {
    @Autowired
    private StockRepository stockRepository;

    @Override
    public StockVo addStock(StockDto stockDto) {
        Stock stock = new Stock();
        BeanUtils.copyProperties(stockDto, stock);
        stock.setCreateTime(new Date());
        StockVo stockVo = new StockVo();
        BeanUtils.copyProperties(stock, stockVo);
        stockRepository.save(stock);
        return stockVo;
    }

    @Override
    public void deleteStock(Long id) {
        Stock stock = stockRepository.findById(id).orElseThrow(() -> new RuntimeException("库存信息不存在！"));
        stockRepository.delete(stock);
    }

    @Override
    public StockVo updateStock(Long id, StockDto stockDto) {
        Stock stock = stockRepository.findById(id).orElseThrow(() -> new RuntimeException("库存信息不存在！"));
        stock.setProductName(stockDto.getProductName());
        stock.setStockNum(stockDto.getStockNum());
        stockRepository.save(stock);
        StockVo stockVo = new StockVo();
        BeanUtils.copyProperties(stock, stockVo);
        return stockVo;
    }

    @Override
    public StockVo getStock(Long id) {
        Stock stock = stockRepository.findById(id).orElseThrow(() -> new RuntimeException("库存信息不存在！"));
        StockVo stockVo = new StockVo();
        BeanUtils.copyProperties(stock, stockVo);
        return stockVo;
    }

    @Override
    public List<StockVo> getAllStocks() {
        List<Stock> stocks = stockRepository.findAll();
        List<StockVo> stockVos = new ArrayList<>() ;
        for (Stock stock : stocks) {
            StockVo stockVo = new StockVo();
            BeanUtils.copyProperties(stock, stockVo);
            stockVos.add(stockVo);
        }
        return stockVos;
    }
}