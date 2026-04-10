package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.model.Post;
import com.example.personalcloudstorage.service.PostService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/forum/posts")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class PostController {

    private static final Logger logger = LoggerFactory.getLogger(PostController.class);

    @Autowired
    private PostService postService;

    // 创建帖子
    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Map<String, String> request) {
        logger.info("=== 开始处理创建帖子请求 ===");
        logger.info("请求数据: {}", request);
        
        try {
            String title = request.get("title");
            String content = request.get("content");
            String author = request.get("author");
            
            // 验证请求参数
            if (title == null || title.isEmpty() || content == null || content.isEmpty() || author == null || author.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "标题、内容和作者不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Post createdPost = postService.createPost(title, content, author);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "帖子创建成功");
            response.put("post", createdPost);
            
            logger.info("=== 创建帖子请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("创建帖子失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "帖子创建失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取帖子列表（分页）
    @GetMapping
    public ResponseEntity<?> getPosts(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        logger.info("=== 开始处理获取帖子列表请求 ===");
        logger.info("页码: {}, 每页大小: {}", page, size);
        
        try {
            Page<Post> posts = postService.getPosts(page, size);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取帖子列表成功");
            response.put("posts", posts.getContent());
            response.put("totalElements", posts.getTotalElements());
            response.put("totalPages", posts.getTotalPages());
            response.put("currentPage", posts.getNumber());
            response.put("pageSize", posts.getSize());
            
            logger.info("=== 获取帖子列表请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取帖子列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取帖子列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取帖子详情
    @GetMapping("/{postId}")
    public ResponseEntity<?> getPostById(@PathVariable Long postId) {
        logger.info("=== 开始处理获取帖子详情请求 ===");
        logger.info("帖子ID: {}", postId);
        
        try {
            Post post = postService.getPostById(postId);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取帖子详情成功");
            response.put("post", post);
            
            logger.info("=== 获取帖子详情请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取帖子详情失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取帖子详情失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 点赞帖子
    @PostMapping("/{postId}/like")
    public ResponseEntity<?> likePost(@PathVariable Long postId) {
        logger.info("=== 开始处理点赞帖子请求 ===");
        logger.info("帖子ID: {}", postId);
        
        try {
            postService.likePost(postId);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "帖子点赞成功");
            
            logger.info("=== 点赞帖子请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("帖子点赞失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "帖子点赞失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 取消点赞帖子
    @PostMapping("/{postId}/unlike")
    public ResponseEntity<?> unlikePost(@PathVariable Long postId) {
        logger.info("=== 开始处理取消点赞帖子请求 ===");
        logger.info("帖子ID: {}", postId);
        
        try {
            postService.unlikePost(postId);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "帖子取消点赞成功");
            
            logger.info("=== 取消点赞帖子请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("帖子取消点赞失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "帖子取消点赞失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}