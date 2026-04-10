package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.service.BlogLikeService;
import com.example.personalcloudstorage.service.BlogPostService;
import com.example.personalcloudstorage.model.BlogPost;
import com.example.personalcloudstorage.repository.BlogPostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/blog/likes")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5176"})
public class BlogLikeController {

    @Autowired
    private BlogLikeService blogLikeService;

    @Autowired
    private BlogPostService blogPostService;

    @Autowired
    private BlogPostRepository blogPostRepository;

    @PostMapping("/{blogPostId}/like")
    public ResponseEntity<?> likeBlogPost(@PathVariable Long blogPostId, @RequestBody Map<String, Object> request) {
        try {
            String userName = request.get("userName").toString();
            boolean success = blogLikeService.likeBlogPost(blogPostId, userName);
            
            if (success) {
                // 直接更新博客文章的点赞数
                updateBlogPostLikeCount(blogPostId);
                return ResponseEntity.ok(Map.of("success", true, "message", "点赞成功"));
            } else {
                return ResponseEntity.ok(Map.of("success", false, "message", "您已经点赞过这篇文章"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "点赞失败: " + e.getMessage()));
        }
    }

    @PostMapping("/{blogPostId}/unlike")
    public ResponseEntity<?> unlikeBlogPost(@PathVariable Long blogPostId, @RequestBody Map<String, Object> request) {
        try {
            String userName = request.get("userName").toString();
            boolean success = blogLikeService.unlikeBlogPost(blogPostId, userName);
            
            if (success) {
                // 直接更新博客文章的点赞数
                updateBlogPostLikeCount(blogPostId);
                return ResponseEntity.ok(Map.of("success", true, "message", "取消点赞成功"));
            } else {
                return ResponseEntity.ok(Map.of("success", false, "message", "您还没有点赞过这篇文章"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "取消点赞失败: " + e.getMessage()));
        }
    }

    @GetMapping("/count/{blogPostId}")
    public ResponseEntity<?> countLikesByBlogPostId(@PathVariable Long blogPostId) {
        try {
            int count = blogLikeService.countLikesByBlogPostId(blogPostId);
            return ResponseEntity.ok(Map.of("success", true, "count", count));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "获取点赞数失败: " + e.getMessage()));
        }
    }

    @GetMapping("/check/{blogPostId}/{userName}")
    public ResponseEntity<?> checkUserLike(@PathVariable Long blogPostId, @PathVariable String userName) {
        try {
            boolean hasLiked = blogLikeService.hasUserLiked(blogPostId, userName);
            return ResponseEntity.ok(Map.of("success", true, "hasLiked", hasLiked));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "检查点赞状态失败: " + e.getMessage()));
        }
    }

    // 直接更新博客文章的点赞数，避免调用 getBlogPostById 增加浏览量
    private void updateBlogPostLikeCount(Long blogPostId) {
        BlogPost blogPost = blogPostRepository.findById(blogPostId).orElse(null);
        if (blogPost != null) {
            int likesCount = blogLikeService.countLikesByBlogPostId(blogPostId);
            blogPost.setLikesCount(likesCount);
            blogPostRepository.save(blogPost);
        }
    }
}
