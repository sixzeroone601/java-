package com.example.inventorysystem.repository;

import com.example.inventorysystem.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {
    List<Purchase> findByProductNameContaining(String productName);

    @Query("SELECT p.productName AS productName, SUM(p.purchaseNum) AS totalNum " +
            "FROM Purchase p GROUP BY p.productName ORDER BY SUM(p.purchaseNum) DESC")
    List<Object[]> sumPurchaseByProduct();

    @Query("SELECT p.productName AS productName, SUM(p.purchaseNum) AS totalNum " +
            "FROM Purchase p GROUP BY p.productName ORDER BY SUM(p.purchaseNum) ASC")
    List<Object[]> sumPurchaseByProductAsc();
}
