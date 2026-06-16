package com.example.inventorysystem.service.impl;

import com.example.inventorysystem.dto.SalesDto;
import com.example.inventorysystem.entity.Sales;
import com.example.inventorysystem.exception.BusinessException;
import com.example.inventorysystem.repository.SalesRepository;
import com.example.inventorysystem.service.SalesService;
import com.example.inventorysystem.service.StockService;
import com.example.inventorysystem.vo.SalesVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesServiceImpl implements SalesService {

    private final SalesRepository salesRepository;
    private final StockService stockService;

    @Override
    public List<SalesVo> findAll() {
        return salesRepository.findAll().stream()
                .map(SalesVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public SalesVo findById(Integer id) {
        Sales sales = salesRepository.findById(id)
                .orElseThrow(() -> new BusinessException("销售记录不存在: id=" + id));
        return SalesVo.from(sales);
    }

    @Override
    @Transactional
    public SalesVo create(SalesDto dto) {
        // 检查库存是否足够
        Integer currentStock = stockService.findByProductName(dto.getProductName()) == null
                ? 0 : stockService.findByProductName(dto.getProductName()).getStockNum();
        if (currentStock < dto.getSalesNum()) {
            throw new BusinessException("库存不足: " + dto.getProductName() + " 当前库存=" + currentStock);
        }
        Sales sales = new Sales();
        sales.setProductName(dto.getProductName());
        sales.setSalesNum(dto.getSalesNum());
        sales.setSalesPrice(dto.getSalesPrice());
        sales.setSalesDate(dto.getSalesDate());
        Sales saved = salesRepository.save(sales);
        // 扣减库存
        stockService.reduceStock(saved.getProductName(), saved.getSalesNum());
        return SalesVo.from(saved);
    }

    @Override
    @Transactional
    public SalesVo update(Integer id, SalesDto dto) {
        Sales sales = salesRepository.findById(id)
                .orElseThrow(() -> new BusinessException("销售记录不存在: id=" + id));
        // 回退原销售
        stockService.addStock(sales.getProductName(), sales.getSalesNum());
        sales.setProductName(dto.getProductName());
        sales.setSalesNum(dto.getSalesNum());
        sales.setSalesPrice(dto.getSalesPrice());
        sales.setSalesDate(dto.getSalesDate());
        Sales saved = salesRepository.save(sales);
        stockService.reduceStock(saved.getProductName(), saved.getSalesNum());
        return SalesVo.from(saved);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Sales sales = salesRepository.findById(id)
                .orElseThrow(() -> new BusinessException("销售记录不存在: id=" + id));
        stockService.addStock(sales.getProductName(), sales.getSalesNum());
        salesRepository.deleteById(id);
    }

    @Override
    public List<SalesVo> findByProductName(String productName) {
        return salesRepository.findByProductNameContaining(productName).stream()
                .map(SalesVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public Long count() {
        return salesRepository.count();
    }

    @Override
    public BigDecimal sumAmount() {
        List<Sales> all = salesRepository.findAll();
        BigDecimal total = BigDecimal.ZERO;
        for (Sales s : all) {
            if (s.getSalesPrice() != null && s.getSalesNum() != null) {
                total = total.add(s.getSalesPrice().multiply(BigDecimal.valueOf(s.getSalesNum())));
            }
        }
        return total;
    }
}
