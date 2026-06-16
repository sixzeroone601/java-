package com.example.inventorysystem.repository;

import com.example.inventorysystem.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {
    Optional<Stock> findByProductName(String productName);

    List<Stock> findByStockNumLessThan(Integer threshold);

    List<Stock> findByProductNameContaining(String productName);
}
