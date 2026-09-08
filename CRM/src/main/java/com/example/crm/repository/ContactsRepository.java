package com.example.crm.repository;

import com.example.crm.entity.Contacts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactsRepository extends JpaRepository<Contacts, Integer> {
    List<Contacts> findByCustomerId(Integer customerId);
    List<Contacts> findByCustomerIdAndIsPrimary(Integer customerId, Integer isPrimary);
}
