package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.model.Tag;
import com.example.personalcloudstorage.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/blog/tags")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class TagController {

    private static final Logger logger = LoggerFactory.getLogger(TagController.class);

    @Autowired
    private TagService tagService;

    // 创建标签
    @PostMapping
    public ResponseEntity<?> createTag(@RequestBody Map<String, String> request) {
        logger.info("=== 开始处理创建标签请求 ===");
        logger.info("请求数据: {}", request);
        
        try {
            String name = request.get("name");
            
            // 验证请求参数
            if (name == null || name.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "标签名称不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Tag createdTag = tagService.createTag(name);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "标签创建成功");
            response.put("tag", createdTag);
            
            logger.info("=== 创建标签请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("创建标签失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "标签创建失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取所有标签
    @GetMapping
    public ResponseEntity<?> getAllTags() {
        logger.info("=== 开始处理获取所有标签请求 ===");
        
        try {
            java.util.List<Tag> tags = tagService.getAllTags();
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取标签列表成功");
            response.put("tags", tags);
            
            logger.info("=== 获取所有标签请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取标签列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取标签列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取标签详情
    @GetMapping("/{tagId}")
    public ResponseEntity<?> getTagById(@PathVariable Long tagId) {
        logger.info("=== 开始处理获取标签详情请求 ===");
        logger.info("标签ID: {}", tagId);
        
        try {
            Tag tag = tagService.getTagById(tagId);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取标签详情成功");
            response.put("tag", tag);
            
            logger.info("=== 获取标签详情请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取标签详情失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取标签详情失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 更新标签
    @PutMapping("/{tagId}")
    public ResponseEntity<?> updateTag(@PathVariable Long tagId, @RequestBody Map<String, String> request) {
        logger.info("=== 开始处理更新标签请求 ===");
        logger.info("标签ID: {}", tagId);
        logger.info("请求数据: {}", request);
        
        try {
            String name = request.get("name");
            
            // 验证请求参数
            if (name == null || name.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "标签名称不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Tag updatedTag = tagService.updateTag(tagId, name);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "标签更新成功");
            response.put("tag", updatedTag);
            
            logger.info("=== 更新标签请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("更新标签失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "标签更新失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 删除标签
    @DeleteMapping("/{tagId}")
    public ResponseEntity<?> deleteTag(@PathVariable Long tagId) {
        logger.info("=== 开始处理删除标签请求 ===");
        logger.info("标签ID: {}", tagId);
        
        try {
            tagService.deleteTag(tagId);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "标签删除成功");
            
            logger.info("=== 删除标签请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("删除标签失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "标签删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
