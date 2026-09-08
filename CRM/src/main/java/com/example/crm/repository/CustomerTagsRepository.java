package com.example.crm.repository;

import com.example.crm.entity.CustomerTags;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerTagsRepository extends JpaRepository<CustomerTags, Integer> {
    List<CustomerTags> findByCustomerId(Integer customerId);
    List<CustomerTags> findByTagName(String tagName);
    void deleteByCustomerId(Integer customerId);
}
