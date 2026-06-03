package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dao.Purchase;
import com.example.inventorymanagement.dao.PurchaseRepository;
import com.example.inventorymanagement.dto.PurchaseDto;
import com.example.inventorymanagement.vo.PurchaseVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class PurchaseServiceImpl implements PurchaseService {
    @Autowired
    private PurchaseRepository purchaseRepository;

    @Override
    public PurchaseVo addPurchase(PurchaseDto purchaseDto) {
        Purchase purchase = new Purchase();
        BeanUtils.copyProperties(purchaseDto, purchase);
        purchase.setPurchaseDate(new Date());
        PurchaseVo purchaseVo = new PurchaseVo();
        BeanUtils.copyProperties(purchase, purchaseVo);
        purchaseRepository.save(purchase);
        return purchaseVo;
    }

    @Override
    public void deletePurchase(Long id) {
        Purchase purchase = purchaseRepository.findById(id).orElseThrow(() -> new RuntimeException("进货信息不存在！"));
        purchaseRepository.delete(purchase);
    }

    @Override
    public PurchaseVo updatePurchase(Long id, PurchaseDto purchaseDto) {
        Purchase purchase = purchaseRepository.findById(id).orElseThrow(() -> new RuntimeException("进货信息不存在！"));
        purchase.setProductName(purchaseDto.getProductName());
        purchase.setPurchaseNum(purchaseDto.getPurchaseNum());
        purchase.setPurchasePrice(purchaseDto.getPurchasePrice());
        purchaseRepository.save(purchase);
        PurchaseVo purchaseVo = new PurchaseVo();
        BeanUtils.copyProperties(purchase, purchaseVo);
        return purchaseVo;
    }

    @Override
    public PurchaseVo getPurchase(Long id) {
        Purchase purchase = purchaseRepository.findById(id).orElseThrow(() -> new RuntimeException("进货信息不存在！"));
        PurchaseVo purchaseVo = new PurchaseVo();
        BeanUtils.copyProperties(purchase, purchaseVo);
        return purchaseVo;
    }

    @Override
    public List<PurchaseVo> getAllPurchases() {
        List<Purchase> purchases = purchaseRepository.findAll();
        List<PurchaseVo> purchaseVos = new ArrayList<>();
        for (Purchase purchase : purchases){
            PurchaseVo purchaseVo = new PurchaseVo();
            BeanUtils.copyProperties(purchase, purchaseVo);
            purchaseVos.add(purchaseVo);
        }
        return purchaseVos;
    }


}
