package com.example.inventorysystem.service.impl;

import com.example.inventorysystem.dto.PurchaseDto;
import com.example.inventorysystem.entity.Purchase;
import com.example.inventorysystem.entity.Stock;
import com.example.inventorysystem.exception.BusinessException;
import com.example.inventorysystem.repository.PurchaseRepository;
import com.example.inventorysystem.service.PurchaseService;
import com.example.inventorysystem.service.StockService;
import com.example.inventorysystem.vo.PurchaseVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final StockService stockService;

    @Override
    public List<PurchaseVo> findAll() {
        return purchaseRepository.findAll().stream()
                .map(PurchaseVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public PurchaseVo findById(Integer id) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("进货记录不存在: id=" + id));
        return PurchaseVo.from(purchase);
    }

    @Override
    @Transactional
    public PurchaseVo create(PurchaseDto dto) {
        Purchase purchase = new Purchase();
        purchase.setProductName(dto.getProductName());
        purchase.setPurchaseNum(dto.getPurchaseNum());
        purchase.setPurchasePrice(dto.getPurchasePrice());
        purchase.setPurchaseDate(dto.getPurchaseDate());
        Purchase saved = purchaseRepository.save(purchase);
        // 同步库存
        stockService.addStock(saved.getProductName(), saved.getPurchaseNum());
        return PurchaseVo.from(saved);
    }

    @Override
    @Transactional
    public PurchaseVo update(Integer id, PurchaseDto dto) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("进货记录不存在: id=" + id));
        // 旧的进货数量先回退（reduceStock 语义为"库存减 num"，这里传正量=撤销旧进货）
        stockService.reduceStock(purchase.getProductName(), purchase.getPurchaseNum());
        purchase.setProductName(dto.getProductName());
        purchase.setPurchaseNum(dto.getPurchaseNum());
        purchase.setPurchasePrice(dto.getPurchasePrice());
        purchase.setPurchaseDate(dto.getPurchaseDate());
        Purchase saved = purchaseRepository.save(purchase);
        stockService.addStock(saved.getProductName(), saved.getPurchaseNum());
        return PurchaseVo.from(saved);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("进货记录不存在: id=" + id));
        stockService.reduceStock(purchase.getProductName(), purchase.getPurchaseNum());
        purchaseRepository.deleteById(id);
    }

    @Override
    public List<PurchaseVo> findByProductName(String productName) {
        return purchaseRepository.findByProductNameContaining(productName).stream()
                .map(PurchaseVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public Long count() {
        return purchaseRepository.count();
    }

    @Override
    public BigDecimal sumAmount() {
        List<Purchase> all = purchaseRepository.findAll();
        BigDecimal total = BigDecimal.ZERO;
        for (Purchase p : all) {
            if (p.getPurchasePrice() != null && p.getPurchaseNum() != null) {
                total = total.add(p.getPurchasePrice().multiply(BigDecimal.valueOf(p.getPurchaseNum())));
            }
        }
        return total;
    }
}
