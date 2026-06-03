package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.PurchaseDto;
import com.example.inventorymanagement.vo.PurchaseVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface PurchaseService {
    PurchaseVo addPurchase(PurchaseDto purchaseDto);

    void deletePurchase(Long id);

    PurchaseVo updatePurchase(Long id, PurchaseDto purchaseDto);

    PurchaseVo getPurchase(Long id);

    List<PurchaseVo> getAllPurchases();
}
