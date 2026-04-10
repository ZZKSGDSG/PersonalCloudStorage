package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.dto.LoginRequest;
import com.example.personalcloudstorage.dto.RegisterRequest;
import com.example.personalcloudstorage.dto.UpdateProfileRequest;
import com.example.personalcloudstorage.dto.UserResponse;
import com.example.personalcloudstorage.model.User;
import com.example.personalcloudstorage.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest request) {
        UserResponse response = new UserResponse();
        logger.info("=== 开始用户注册逻辑 ===");
        
        try {
            // Check if username already exists
            logger.info("1. 检查用户名是否已存在: {}", request.getUsername());
            boolean usernameExists = userRepository.existsByUsername(request.getUsername());
            logger.info("   用户名存在: {}", usernameExists);
            
            if (usernameExists) {
                response.setSuccess(false);
                response.setMessage("Username already exists");
                logger.info("   返回结果: 用户名已存在");
                return response;
            }

            // Check if at least one of email or phone is provided
            logger.info("2. 检查邮箱或手机号是否至少提供一个");
            logger.info("   邮箱: {}, 手机号: {}", request.getEmail(), request.getPhone());
            
            boolean hasEmail = request.getEmail() != null && !request.getEmail().isEmpty();
            boolean hasPhone = request.getPhone() != null && !request.getPhone().isEmpty();
            logger.info("   有邮箱: {}, 有手机号: {}", hasEmail, hasPhone);
            
            if (!hasEmail && !hasPhone) {
                response.setSuccess(false);
                response.setMessage("Please provide either email or phone");
                logger.info("   返回结果: 请提供邮箱或手机号");
                return response;
            }

            // Check if email already exists if provided
            if (hasEmail) {
                logger.info("3. 检查邮箱是否已存在: {}", request.getEmail());
                boolean emailExists = userRepository.existsByEmail(request.getEmail());
                logger.info("   邮箱存在: {}", emailExists);
                
                if (emailExists) {
                    response.setSuccess(false);
                    response.setMessage("Email already exists");
                    logger.info("   返回结果: 邮箱已存在");
                    return response;
                }
            }

            // Check if phone already exists if provided
            if (hasPhone) {
                logger.info("4. 检查手机号是否已存在: {}", request.getPhone());
                boolean phoneExists = userRepository.existsByPhone(request.getPhone());
                logger.info("   手机号存在: {}", phoneExists);
                
                if (phoneExists) {
                    response.setSuccess(false);
                    response.setMessage("Phone already exists");
                    logger.info("   返回结果: 手机号已存在");
                    return response;
                }
            }

            // Create new user
            logger.info("5. 创建新用户对象");
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            // 将空字符串转换为null，避免违反unique约束
            user.setEmail(hasEmail ? request.getEmail() : null);
            user.setPhone(hasPhone ? request.getPhone() : null);
            user.setRole("user");
            user.setAvatar("default-avatar.png"); // Set default avatar
            user.setStatus("active"); // Set default status
            
            logger.info("   用户对象创建完成: {}", user);
            logger.info("   用户名: {}, 邮箱: {}, 手机号: {}, 角色: {}, 头像: {}", 
                user.getUsername(), user.getEmail(), user.getPhone(), user.getRole(), user.getAvatar());

            logger.info("6. 保存用户到数据库");
            User savedUser = userRepository.save(user);
            logger.info("   用户保存成功，ID: {}", savedUser.getId());
            logger.info("   保存后的用户: {}", savedUser);

            // Set response
            logger.info("7. 构建响应对象");
            response.setSuccess(true);
            response.setMessage("Registration successful");
            response.setId(savedUser.getId());
            response.setUsername(savedUser.getUsername());
            response.setEmail(savedUser.getEmail());
            response.setPhone(savedUser.getPhone());
            response.setAvatar(savedUser.getAvatar());
            response.setRole(savedUser.getRole());
            response.setStatus(savedUser.getStatus());
            
            logger.info("   响应对象构建完成: {}", response);
        } catch (Exception e) {
            logger.error("=== 注册过程中发生异常 ===", e);
            response.setSuccess(false);
            response.setMessage("Registration failed due to internal error");
        } finally {
            logger.info("=== 用户注册逻辑结束 ===");
        }

        return response;
    }

    public UserResponse login(LoginRequest request) {
        UserResponse response = new UserResponse();

        // Find user by username
        User user = userRepository.findByUsername(request.getUsername())
                .orElse(null);

        if (user == null) {
            response.setSuccess(false);
            response.setMessage("Invalid username or password");
            return response;
        }

        // Check if user is inactive
        if (user.getStatus().equals("inactive")) {
            response.setSuccess(false);
            response.setMessage("您的账户存在异常，请联系管理员！");
            return response;
        }

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            response.setSuccess(false);
            response.setMessage("Invalid username or password");
            return response;
        }

        // Set response
        response.setSuccess(true);
        response.setMessage("Login successful");
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());

        return response;
    }
    
    public UserResponse getProfile(String username) {
        UserResponse response = new UserResponse();
        
        // Find user by username
        User user = userRepository.findByUsername(username)
                .orElse(null);
        
        if (user == null) {
            response.setSuccess(false);
            response.setMessage("User not found");
            return response;
        }
        
        // Set response
        response.setSuccess(true);
        response.setMessage("Profile retrieved successfully");
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        
        return response;
    }
    
    public UserResponse updateProfile(String username, UpdateProfileRequest request) {
        UserResponse response = new UserResponse();
        
        try {
            // Find user by username
            User user = userRepository.findByUsername(username)
                    .orElse(null);
            
            if (user == null) {
                response.setSuccess(false);
                response.setMessage("User not found");
                return response;
            }
            
            // Update user information
            if (request.getUsername() != null && !request.getUsername().isEmpty()) {
                // Check if username already exists
                if (!request.getUsername().equals(username)) {
                    if (userRepository.existsByUsername(request.getUsername())) {
                        response.setSuccess(false);
                        response.setMessage("Username already exists");
                        return response;
                    }
                    user.setUsername(request.getUsername());
                }
            }
            
            // Update email if provided
            if (request.getEmail() != null) {
                if (request.getEmail().isEmpty()) {
                    user.setEmail(null);
                } else {
                    // Check if email already exists
                    if (!request.getEmail().equals(user.getEmail())) {
                        if (userRepository.existsByEmail(request.getEmail())) {
                            response.setSuccess(false);
                            response.setMessage("Email already exists");
                            return response;
                        }
                        user.setEmail(request.getEmail());
                    }
                }
            }
            
            // Update phone if provided
            if (request.getPhone() != null) {
                if (request.getPhone().isEmpty()) {
                    user.setPhone(null);
                } else {
                    // Check if phone already exists
                    if (!request.getPhone().equals(user.getPhone())) {
                        if (userRepository.existsByPhone(request.getPhone())) {
                            response.setSuccess(false);
                            response.setMessage("Phone already exists");
                            return response;
                        }
                        user.setPhone(request.getPhone());
                    }
                }
            }
            
            // Update avatar if provided
            if (request.getAvatar() != null && !request.getAvatar().isEmpty()) {
                user.setAvatar(request.getAvatar());
            }
            
            // Save updated user
            User savedUser = userRepository.save(user);
            
            // Set response
            response.setSuccess(true);
            response.setMessage("Profile updated successfully");
            response.setId(savedUser.getId());
            response.setUsername(savedUser.getUsername());
            response.setEmail(savedUser.getEmail());
            response.setPhone(savedUser.getPhone());
            response.setAvatar(savedUser.getAvatar());
            response.setRole(savedUser.getRole());
            
        } catch (Exception e) {
            logger.error("=== 更新个人资料过程中发生异常 ===", e);
            response.setSuccess(false);
            response.setMessage("Profile update failed due to internal error");
        }
        
        return response;
    }
    
    public UserResponse deleteAccount(String username) {
        UserResponse response = new UserResponse();
        
        try {
            // Find user by username
            User user = userRepository.findByUsername(username)
                    .orElse(null);
            
            if (user == null) {
                response.setSuccess(false);
                response.setMessage("User not found");
                return response;
            }
            
            // Delete user
            userRepository.delete(user);
            
            // Set response
            response.setSuccess(true);
            response.setMessage("Account deleted successfully");
            
        } catch (Exception e) {
            logger.error("=== 删除账户过程中发生异常 ===", e);
            response.setSuccess(false);
            response.setMessage("Account deletion failed due to internal error");
        }
        
        return response;
    }
    
    public Page<User> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable);
    }
    
    public UserResponse toggleUserStatus(String username) {
        UserResponse response = new UserResponse();
        
        try {
            // Find user by username
            User user = userRepository.findByUsername(username)
                    .orElse(null);
            
            if (user == null) {
                response.setSuccess(false);
                response.setMessage("User not found");
                return response;
            }
            
            // Toggle user status
            String newStatus = user.getStatus().equals("active") ? "inactive" : "active";
            user.setStatus(newStatus);
            userRepository.save(user);
            
            // Set response
            response.setSuccess(true);
            response.setMessage("User status updated successfully");
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            response.setAvatar(user.getAvatar());
            response.setRole(user.getRole());
            response.setStatus(user.getStatus());
            
        } catch (Exception e) {
            logger.error("=== 更新用户状态过程中发生异常 ===", e);
            response.setSuccess(false);
            response.setMessage("User status update failed due to internal error");
        }
        
        return response;
    }
    
    public UserResponse getUserDetails(String username) {
        UserResponse response = new UserResponse();
        
        try {
            // Find user by username
            User user = userRepository.findByUsername(username)
                    .orElse(null);
            
            if (user == null) {
                response.setSuccess(false);
                response.setMessage("User not found");
                return response;
            }
            
            // Set response
            response.setSuccess(true);
            response.setMessage("User details retrieved successfully");
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            response.setAvatar(user.getAvatar());
            response.setRole(user.getRole());
            response.setStatus(user.getStatus());
            
        } catch (Exception e) {
            logger.error("=== 获取用户详情过程中发生异常 ===", e);
            response.setSuccess(false);
            response.setMessage("User details retrieval failed due to internal error");
        }
        
        return response;
    }
    
    public long getActiveUserCount() {
        return userRepository.countByStatus("active");
    }
    
    public long getTotalUserCount() {
        return userRepository.count();
    }
}