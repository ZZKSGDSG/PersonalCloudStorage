package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.dto.BlogPostDTO;
import com.example.personalcloudstorage.model.BlogPost;
import com.example.personalcloudstorage.service.BlogPostService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.List;

@RestController
@RequestMapping("/api/blog/posts")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5176"})
public class BlogPostController {

    private static final Logger logger = LoggerFactory.getLogger(BlogPostController.class);

    @Autowired
    private BlogPostService blogPostService;

    @PostMapping
    public ResponseEntity<?> createBlogPost(@RequestBody Map<String, Object> request) {
        logger.info("处理创建博客文章请求");
        
        try {
            String title = (String) request.get("title");
            String content = (String) request.get("content");
            String summary = (String) request.get("summary");
            Long categoryId = ((Number) request.get("categoryId")).longValue();
            String author = (String) request.get("author");
            Set<Long> tagIds = new java.util.HashSet<>();
            Object tagIdsObj = request.get("tagIds");
            if (tagIdsObj != null && tagIdsObj instanceof java.util.List) {
                tagIds.addAll((java.util.List<Long>) tagIdsObj);
            }
            
            if (title == null || title.isEmpty() || content == null || content.isEmpty() || 
                summary == null || summary.isEmpty() || categoryId == null || author == null || author.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "标题、内容、摘要、分类和作者不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            BlogPost createdBlogPost = blogPostService.createBlogPost(title, content, summary, categoryId, tagIds, author);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "博客文章创建成功");
            response.put("blogPost", createdBlogPost);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("创建博客文章失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "博客文章创建失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<?> getBlogPosts() {
        logger.info("处理获取博客文章列表请求");
        
        try {
            List<BlogPostDTO> blogPosts = blogPostService.getAllBlogPosts();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取博客文章列表成功");
            response.put("blogPosts", blogPosts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取博客文章列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取博客文章列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{blogPostId}")
    public ResponseEntity<?> getBlogPostById(@PathVariable Long blogPostId) {
        logger.info("处理获取博客文章详情请求: blogPostId={}", blogPostId);
        
        try {
            BlogPostDTO blogPost = blogPostService.getBlogPostById(blogPostId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取博客文章详情成功");
            response.put("blogPost", blogPost);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取博客文章详情失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取博客文章详情失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<?> getBlogPostsByCategory(@PathVariable Long categoryId) {
        logger.info("处理按分类获取博客文章请求: categoryId={}", categoryId);
        
        try {
            List<BlogPostDTO> blogPosts = blogPostService.getBlogPostsByCategory(categoryId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "按分类获取博客文章成功");
            response.put("blogPosts", blogPosts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("按分类获取博客文章失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "按分类获取博客文章失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/tag/{tagId}")
    public ResponseEntity<?> getBlogPostsByTag(@PathVariable Long tagId) {
        logger.info("处理按标签获取博客文章请求: tagId={}", tagId);
        
        try {
            List<BlogPostDTO> blogPosts = blogPostService.getBlogPostsByTag(tagId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "按标签获取博客文章成功");
            response.put("blogPosts", blogPosts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("按标签获取博客文章失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "按标签获取博客文章失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{blogPostId}")
    public ResponseEntity<?> updateBlogPost(@PathVariable Long blogPostId, @RequestBody Map<String, Object> request) {
        logger.info("处理更新博客文章请求: blogPostId={}", blogPostId);
        
        try {
            String title = (String) request.get("title");
            String content = (String) request.get("content");
            String summary = (String) request.get("summary");
            Long categoryId = ((Number) request.get("categoryId")).longValue();
            Set<Long> tagIds = new java.util.HashSet<>();
            Object tagIdsObj = request.get("tagIds");
            if (tagIdsObj != null && tagIdsObj instanceof java.util.List) {
                tagIds.addAll((java.util.List<Long>) tagIdsObj);
            }
            
            if (title == null || title.isEmpty() || content == null || content.isEmpty() || 
                summary == null || summary.isEmpty() || categoryId == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "标题、内容、摘要和分类不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            BlogPost updatedBlogPost = blogPostService.updateBlogPost(blogPostId, title, content, summary, categoryId, tagIds);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "博客文章更新成功");
            response.put("blogPost", updatedBlogPost);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("更新博客文章失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "博客文章更新失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{blogPostId}")
    public ResponseEntity<?> deleteBlogPost(@PathVariable Long blogPostId) {
        logger.info("处理删除博客文章请求: blogPostId={}", blogPostId);
        
        try {
            blogPostService.deleteBlogPost(blogPostId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "博客文章删除成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("删除博客文章失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "博客文章删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    @GetMapping("/author/{author}")
    public ResponseEntity<?> getBlogPostsByAuthor(@PathVariable String author) {
        logger.info("处理按作者获取博客文章请求: author={}", author);
        
        try {
            List<BlogPostDTO> blogPosts = blogPostService.getBlogPostsByAuthor(author);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "按作者获取博客文章成功");
            response.put("blogPosts", blogPosts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("按作者获取博客文章失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "按作者获取博客文章失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
