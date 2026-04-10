package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.model.Category;
import com.example.personalcloudstorage.service.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/blog/categories")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class CategoryController {

    private static final Logger logger = LoggerFactory.getLogger(CategoryController.class);

    @Autowired
    private CategoryService categoryService;

    // 创建分类
    @PostMapping
    public ResponseEntity<?> createCategory(@RequestBody Map<String, String> request) {
        logger.info("=== 开始处理创建分类请求 ===");
        logger.info("请求数据: {}", request);
        
        try {
            String name = request.get("name");
            String description = request.get("description");
            
            // 验证请求参数
            if (name == null || name.isEmpty() || description == null || description.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "分类名称和描述不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Category createdCategory = categoryService.createCategory(name, description);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "分类创建成功");
            response.put("category", createdCategory);
            
            logger.info("=== 创建分类请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("创建分类失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "分类创建失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取所有分类
    @GetMapping
    public ResponseEntity<?> getAllCategories() {
        logger.info("=== 开始处理获取所有分类请求 ===");
        
        try {
            java.util.List<Category> categories = categoryService.getAllCategories();
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取分类列表成功");
            response.put("categories", categories);
            
            logger.info("=== 获取所有分类请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取分类列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取分类列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取分类详情
    @GetMapping("/{categoryId}")
    public ResponseEntity<?> getCategoryById(@PathVariable Long categoryId) {
        logger.info("=== 开始处理获取分类详情请求 ===");
        logger.info("分类ID: {}", categoryId);
        
        try {
            Category category = categoryService.getCategoryById(categoryId);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取分类详情成功");
            response.put("category", category);
            
            logger.info("=== 获取分类详情请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取分类详情失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取分类详情失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 更新分类
    @PutMapping("/{categoryId}")
    public ResponseEntity<?> updateCategory(@PathVariable Long categoryId, @RequestBody Map<String, String> request) {
        logger.info("=== 开始处理更新分类请求 ===");
        logger.info("分类ID: {}", categoryId);
        logger.info("请求数据: {}", request);
        
        try {
            String name = request.get("name");
            String description = request.get("description");
            
            // 验证请求参数
            if (name == null || name.isEmpty() || description == null || description.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "分类名称和描述不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Category updatedCategory = categoryService.updateCategory(categoryId, name, description);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "分类更新成功");
            response.put("category", updatedCategory);
            
            logger.info("=== 更新分类请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("更新分类失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "分类更新失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 删除分类
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long categoryId) {
        logger.info("=== 开始处理删除分类请求 ===");
        logger.info("分类ID: {}", categoryId);
        
        try {
            categoryService.deleteCategory(categoryId);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "分类删除成功");
            
            logger.info("=== 删除分类请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("删除分类失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "分类删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
