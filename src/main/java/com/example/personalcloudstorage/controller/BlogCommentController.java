package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.model.BlogComment;
import com.example.personalcloudstorage.service.BlogCommentService;
import com.example.personalcloudstorage.service.BlogPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blog/comments")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5176"})
public class BlogCommentController {

    @Autowired
    private BlogCommentService blogCommentService;

    @Autowired
    private BlogPostService blogPostService;

    @PostMapping
    public ResponseEntity<?> createComment(@RequestBody Map<String, Object> request) {
        try {
            Long blogPostId = Long.parseLong(request.get("blogPostId").toString());
            String content = request.get("content").toString();
            String author = request.get("author").toString();

            BlogComment comment = blogCommentService.createComment(blogPostId, content, author);
            
            // 重新获取博客文章，以更新评论数
            blogPostService.getBlogPostById(blogPostId);
            
            return ResponseEntity.ok(Map.of("success", true, "comment", comment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "评论发表失败: " + e.getMessage()));
        }
    }

    @GetMapping("/post/{blogPostId}")
    public ResponseEntity<?> getCommentsByBlogPostId(@PathVariable Long blogPostId) {
        try {
            List<BlogComment> comments = blogCommentService.getCommentsByBlogPostId(blogPostId);
            return ResponseEntity.ok(Map.of("success", true, "comments", comments));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "获取评论列表失败: " + e.getMessage()));
        }
    }

    @GetMapping("/count/{blogPostId}")
    public ResponseEntity<?> countCommentsByBlogPostId(@PathVariable Long blogPostId) {
        try {
            int count = blogCommentService.countCommentsByBlogPostId(blogPostId);
            return ResponseEntity.ok(Map.of("success", true, "count", count));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "获取评论数失败: " + e.getMessage()));
        }
    }
}