package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    
    // 获取所有用户（分页）
    Page<User> findAll(Pageable pageable);
    
    // 根据状态获取用户（分页）
    Page<User> findByStatus(String status, Pageable pageable);
    
    // 获取活跃用户数量
    long countByStatus(String status);
}