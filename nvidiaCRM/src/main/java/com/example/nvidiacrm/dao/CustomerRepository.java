package com.example.nvidiacrm.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
//    根据客户名称判断是否存在
    boolean existsByCustomerName(String customerName);
}
