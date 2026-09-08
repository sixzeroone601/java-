package com.example.crm.repository;

import com.example.crm.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByUsername(String username);
    List<Users> findByRole(String role);
    List<Users> findByStatus(Integer status);
    List<Users> findByRealNameContaining(String realName);
    boolean existsByUsername(String username);
}
