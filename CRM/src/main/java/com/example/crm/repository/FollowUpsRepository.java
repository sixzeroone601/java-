package com.example.crm.repository;

import com.example.crm.entity.FollowUps;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FollowUpsRepository extends JpaRepository<FollowUps, Integer> {
    List<FollowUps> findByCustomerId(Integer customerId);
    List<FollowUps> findBySalesId(Integer salesId);
    List<FollowUps> findByCustomerIdOrderByCreatedAtDesc(Integer customerId);
}
