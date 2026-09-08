package com.example.inventorysystem.repository;

import com.example.inventorysystem.entity.Sales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesRepository extends JpaRepository<Sales, Integer> {
    List<Sales> findByProductNameContaining(String productName);

    @Query("SELECT s.productName AS productName, SUM(s.salesNum) AS totalNum " +
            "FROM Sales s GROUP BY s.productName ORDER BY SUM(s.salesNum) ASC")
    List<Object[]> sumSalesByProductAsc();
}
