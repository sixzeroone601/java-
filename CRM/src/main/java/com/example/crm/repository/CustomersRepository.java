package com.example.crm.repository;

import com.example.crm.entity.Customers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomersRepository extends JpaRepository<Customers, Integer>,
        JpaSpecificationExecutor<Customers> {
    List<Customers> findByOwnerId(Integer ownerId);
    List<Customers> findByStatus(Integer status);
    List<Customers> findByNameContaining(String name);
    List<Customers> findByIndustry(String industry);
    List<Customers> findBySource(String source);
    List<Customers> findByOwnerIdAndStatus(Integer ownerId, Integer status);
}
