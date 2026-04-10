package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.dto.LoginRequest;
import com.example.personalcloudstorage.dto.RegisterRequest;
import com.example.personalcloudstorage.dto.UpdateProfileRequest;
import com.example.personalcloudstorage.dto.UserResponse;
import com.example.personalcloudstorage.model.User;
import com.example.personalcloudstorage.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175", "http://localhost:5176"})
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        logger.info("=== 开始处理注册请求 ===");
        logger.info("当前时间: {}", java.time.LocalDateTime.now());
        logger.info("收到注册请求: username={}, email={}, phone={}, request={}", 
            request.getUsername(), 
            request.getEmail(), 
            request.getPhone(),
            request);
        
        // 检查请求数据完整性
        logger.info("请求数据检查: username存在={}, password存在={}, email或phone存在={}",
            request.getUsername() != null && !request.getUsername().isEmpty(),
            request.getPassword() != null && !request.getPassword().isEmpty(),
            (request.getEmail() != null && !request.getEmail().isEmpty()) || 
            (request.getPhone() != null && !request.getPhone().isEmpty()));
        
        UserResponse response = userService.register(request);
        
        logger.info("=== 注册请求处理完成 ===");
        logger.info("注册响应: success={}, message={}, response={}", 
            response.isSuccess(), 
            response.getMessage(),
            response);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody LoginRequest request) {
        logger.info("收到登录请求: username={}", request.getUsername());
        UserResponse response = userService.login(request);
        logger.info("登录响应: success={}, message={}", response.isSuccess(), response.getMessage());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/profile/{username}")
    public ResponseEntity<UserResponse> getProfile(@PathVariable String username) {
        logger.info("=== 开始处理获取用户资料请求 ===");
        logger.info("请求的用户名: {}", username);
        
        UserResponse response = userService.getProfile(username);
        
        logger.info("=== 获取用户资料请求处理完成 ===");
        logger.info("响应: success={}, message={}", response.isSuccess(), response.getMessage());
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/profile/{username}")
    public ResponseEntity<UserResponse> updateProfile(@PathVariable String username, @RequestBody UpdateProfileRequest request) {
        logger.info("=== 开始处理更新用户资料请求 ===");
        logger.info("请求的用户名: {}, 请求数据: {}", username, request);
        
        UserResponse response = userService.updateProfile(username, request);
        
        logger.info("=== 更新用户资料请求处理完成 ===");
        logger.info("响应: success={}, message={}", response.isSuccess(), response.getMessage());
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/profile/{username}")
    public ResponseEntity<UserResponse> deleteAccount(@PathVariable String username) {
        logger.info("=== 开始处理删除用户账户请求 ===");
        logger.info("请求删除的用户名: {}", username);
        
        UserResponse response = userService.deleteAccount(username);
        
        logger.info("=== 删除用户账户请求处理完成 ===");
        logger.info("响应: success={}, message={}", response.isSuccess(), response.getMessage());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/all")
    public ResponseEntity<Page<User>> getAllUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {
        logger.info("=== 开始处理获取所有用户请求 ===");
        logger.info("页码: {}, 每页大小: {}", page, size);
        
        Page<User> users = userService.getAllUsers(page, size);
        
        logger.info("=== 获取所有用户请求处理完成 ===");
        logger.info("总用户数: {}, 总页数: {}", users.getTotalElements(), users.getTotalPages());
        
        return ResponseEntity.ok(users);
    }
    
    @PutMapping("/toggle-status/{username}")
    public ResponseEntity<UserResponse> toggleUserStatus(@PathVariable String username) {
        logger.info("=== 开始处理切换用户状态请求 ===");
        logger.info("请求切换状态的用户名: {}", username);
        
        UserResponse response = userService.toggleUserStatus(username);
        
        logger.info("=== 切换用户状态请求处理完成 ===");
        logger.info("响应: success={}, message={}, newStatus={}", response.isSuccess(), response.getMessage(), response.getStatus());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/details/{username}")
    public ResponseEntity<UserResponse> getUserDetails(@PathVariable String username) {
        logger.info("=== 开始处理获取用户详情请求 ===");
        logger.info("请求详情的用户名: {}", username);
        
        UserResponse response = userService.getUserDetails(username);
        
        logger.info("=== 获取用户详情请求处理完成 ===");
        logger.info("响应: success={}, message={}", response.isSuccess(), response.getMessage());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getUserStats() {
        logger.info("=== 开始处理获取用户统计请求 ===");
        
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalUsers", userService.getTotalUserCount());
        stats.put("activeUsers", userService.getActiveUserCount());
        
        logger.info("=== 获取用户统计请求处理完成 ===");
        logger.info("总用户数: {}, 活跃用户数: {}", stats.get("totalUsers"), stats.get("activeUsers"));
        
        return ResponseEntity.ok(stats);
    }
}