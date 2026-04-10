package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.model.Comment;
import com.example.personalcloudstorage.service.CommentService;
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
@RequestMapping("/api/forum/comments")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class CommentController {

    private static final Logger logger = LoggerFactory.getLogger(CommentController.class);

    @Autowired
    private CommentService commentService;

    // 创建评论
    @PostMapping
    public ResponseEntity<?> createComment(@RequestBody Map<String, Object> request) {
        logger.info("=== 开始处理创建评论请求 ===");
        logger.info("请求数据: {}", request);
        
        try {
            Long postId = ((Number) request.get("postId")).longValue();
            String content = (String) request.get("content");
            String author = (String) request.get("author");
            
            // 验证请求参数
            if (postId == null || content == null || content.isEmpty() || author == null || author.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "帖子ID、内容和作者不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Comment createdComment = commentService.createComment(postId, content, author);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "评论创建成功");
            response.put("comment", createdComment);
            
            logger.info("=== 创建评论请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("创建评论失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "评论创建失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取帖子的评论列表（分页）
    @GetMapping("/post/{postId}")
    public ResponseEntity<?> getCommentsByPostId(@PathVariable Long postId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        logger.info("=== 开始处理获取评论列表请求 ===");
        logger.info("帖子ID: {}, 页码: {}, 每页大小: {}", postId, page, size);
        
        try {
            Page<Comment> comments = commentService.getCommentsByPostId(postId, page, size);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取评论列表成功");
            response.put("comments", comments.getContent());
            response.put("totalElements", comments.getTotalElements());
            response.put("totalPages", comments.getTotalPages());
            response.put("currentPage", comments.getNumber());
            response.put("pageSize", comments.getSize());
            
            logger.info("=== 获取评论列表请求处理完成 ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取评论列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取评论列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}