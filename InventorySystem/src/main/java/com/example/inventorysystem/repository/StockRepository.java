package com.example.inventorysystem.repository;

import com.example.inventorysystem.entity.Stock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {
    Optional<Stock> findByProductName(String productName);

    List<Stock> findByStockNumLessThan(Integer threshold);

    List<Stock> findByProductNameContaining(String productName);

    /**
     * 加悲观行锁（SELECT ... FOR UPDATE），保证入库/出库期间该行不会被并发改掉，避免超卖。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("from Stock s where s.productName = :name")
    Optional<Stock> findLockedByProductName(@Param("name") String name);
}
