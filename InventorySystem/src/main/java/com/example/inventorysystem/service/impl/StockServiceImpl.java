package com.example.inventorysystem.service.impl;

import com.example.inventorysystem.dto.StockDto;
import com.example.inventorysystem.entity.Stock;
import com.example.inventorysystem.exception.BusinessException;
import com.example.inventorysystem.repository.StockRepository;
import com.example.inventorysystem.service.StockService;
import com.example.inventorysystem.vo.StockVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;

    @Override
    public List<StockVo> findAll() {
        return stockRepository.findAll().stream()
                .map(StockVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public StockVo findById(Integer id) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new BusinessException("库存记录不存在: id=" + id));
        return StockVo.from(stock);
    }

    @Override
    @Transactional
    public StockVo create(StockDto dto) {
        if (stockRepository.findByProductName(dto.getProductName()).isPresent()) {
            throw new BusinessException("该商品库存已存在: " + dto.getProductName());
        }
        Stock stock = new Stock();
        stock.setProductName(dto.getProductName());
        stock.setStockNum(dto.getStockNum() == null ? 0 : dto.getStockNum());
        Stock saved = stockRepository.save(stock);
        return StockVo.from(saved);
    }

    @Override
    @Transactional
    public StockVo update(Integer id, StockDto dto) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new BusinessException("库存记录不存在: id=" + id));
        stock.setProductName(dto.getProductName());
        if (dto.getStockNum() != null) {
            stock.setStockNum(dto.getStockNum());
        }
        Stock saved = stockRepository.save(stock);
        return StockVo.from(saved);
    }

    @Override
    public void delete(Integer id) {
        if (!stockRepository.existsById(id)) {
            throw new BusinessException("库存记录不存在: id=" + id);
        }
        stockRepository.deleteById(id);
    }

    @Override
    public StockVo findByProductName(String productName) {
        return stockRepository.findByProductName(productName)
                .map(StockVo::from)
                .orElse(null);
    }

    @Override
    public List<StockVo> findByProductNameLike(String productName) {
        return stockRepository.findByProductNameContaining(productName).stream()
                .map(StockVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public Long count() {
        return stockRepository.count();
    }

    @Override
    public List<StockVo> findLowStocks(Integer threshold) {
        return stockRepository.findByStockNumLessThan(threshold).stream()
                .map(StockVo::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addStock(String productName, Integer num) {
        Stock stock = stockRepository.findLockedByProductName(productName)
                .orElseGet(() -> {
                    Stock s = new Stock();
                    s.setProductName(productName);
                    s.setStockNum(0);
                    return s;
                });
        stock.setStockNum((stock.getStockNum() == null ? 0 : stock.getStockNum()) + num);
        stockRepository.save(stock);
    }

    @Override
    @Transactional
    public void reduceStock(String productName, Integer num) {
        Stock stock = stockRepository.findLockedByProductName(productName)
                .orElseThrow(() -> new BusinessException("库存中不存在该商品: " + productName));
        int newNum = (stock.getStockNum() == null ? 0 : stock.getStockNum()) - num;
        if (newNum < 0) {
            throw new BusinessException("库存不足: " + productName);
        }
        stock.setStockNum(newNum);
        stockRepository.save(stock);
    }
}
