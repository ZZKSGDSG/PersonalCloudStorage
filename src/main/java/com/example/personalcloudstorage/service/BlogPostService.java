package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.dto.BlogPostDTO;
import com.example.personalcloudstorage.model.BlogPost;
import com.example.personalcloudstorage.model.Category;
import com.example.personalcloudstorage.model.Tag;
import com.example.personalcloudstorage.model.BlogPostTag;
import com.example.personalcloudstorage.repository.BlogPostRepository;
import com.example.personalcloudstorage.repository.CategoryRepository;
import com.example.personalcloudstorage.repository.TagRepository;
import com.example.personalcloudstorage.repository.BlogPostTagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BlogPostService {

    private static final Logger logger = LoggerFactory.getLogger(BlogPostService.class);

    @Autowired
    private BlogPostRepository blogPostRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private BlogPostTagRepository blogPostTagRepository;

    @Autowired
    private BlogCommentService blogCommentService;

    @Autowired
    private BlogLikeService blogLikeService;

    // 转换为DTO
    private BlogPostDTO convertToDTO(BlogPost blogPost) {
        if (blogPost == null) return null;
        
        BlogPostDTO dto = new BlogPostDTO();
        dto.setId(blogPost.getId());
        dto.setTitle(blogPost.getTitle());
        dto.setContent(blogPost.getContent());
        dto.setSummary(blogPost.getSummary());
        dto.setCategoryId(blogPost.getCategoryId());
        dto.setAuthor(blogPost.getAuthor());
        dto.setStatus(blogPost.getStatus());
        dto.setViewCount(blogPost.getViewCount());
        dto.setLikesCount(blogPost.getLikesCount());
        dto.setCommentsCount(blogPost.getCommentsCount());
        dto.setCreatedAt(blogPost.getCreatedAt());
        dto.setUpdatedAt(blogPost.getUpdatedAt());
        
        // 获取分类名称
        Category category = categoryRepository.findById(blogPost.getCategoryId()).orElse(null);
        dto.setCategoryName(category != null ? category.getName() : "未知分类");
        
        return dto;
    }

    @CacheEvict(value = "blogPosts", allEntries = true)
    public BlogPost createBlogPost(String title, String content, String summary, Long categoryId, Set<Long> tagIds, String author) {
        logger.info("创建博客文章: title={}, categoryId={}, author={}", title, categoryId, author);
        
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null) {
            logger.error("分类不存在");
            throw new RuntimeException("分类不存在");
        }
        
        List<Tag> tags = tagRepository.findAllById(tagIds);
        if (tags.size() != tagIds.size()) {
            logger.error("部分标签不存在");
            throw new RuntimeException("部分标签不存在");
        }
        
        BlogPost blogPost = new BlogPost();
        blogPost.setTitle(title);
        blogPost.setContent(content);
        blogPost.setSummary(summary);
        blogPost.setCategoryId(category.getId());
        blogPost.setAuthor(author);
        blogPost.setStatus("public");
        blogPost.setViewCount(0);
        blogPost.setLikesCount(0);
        blogPost.setCommentsCount(0);
        blogPost.setCreatedAt(java.time.LocalDateTime.now());
        blogPost.setUpdatedAt(java.time.LocalDateTime.now());
        
        BlogPost savedBlogPost = blogPostRepository.save(blogPost);
        logger.info("博客文章创建成功，ID: {}", savedBlogPost.getId());
        
        // 批量保存标签关联
        List<BlogPostTag> blogPostTags = tags.stream()
            .map(tag -> {
                BlogPostTag bpt = new BlogPostTag();
                bpt.setBlogPostId(savedBlogPost.getId());
                bpt.setTagId(tag.getId());
                return bpt;
            })
            .collect(Collectors.toList());
        blogPostTagRepository.saveAll(blogPostTags);
        
        return savedBlogPost;
    }

    @Cacheable(value = "blogPosts", key = "'all'")
    public List<BlogPostDTO> getAllBlogPosts() {
        logger.info("获取所有博客文章");
        
        List<BlogPost> blogPosts = blogPostRepository.findAll();
        
        // 预加载所有分类信息，避免N+1查询
        Set<Long> categoryIds = blogPosts.stream()
            .map(BlogPost::getCategoryId)
            .collect(Collectors.toSet());
        Map<Long, Category> categoryMap = categoryRepository.findAllById(categoryIds)
            .stream()
            .collect(Collectors.toMap(Category::getId, c -> c));
        
        // 批量更新点赞数和评论数
        for (BlogPost blogPost : blogPosts) {
            int likesCount = blogLikeService.countLikesByBlogPostId(blogPost.getId());
            int commentsCount = blogCommentService.countCommentsByBlogPostId(blogPost.getId());
            if (blogPost.getLikesCount() != likesCount || blogPost.getCommentsCount() != commentsCount) {
                blogPost.setLikesCount(likesCount);
                blogPost.setCommentsCount(commentsCount);
                blogPostRepository.save(blogPost);
            }
        }
        
        return blogPosts.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Cacheable(value = "blogPosts", key = "#id")
    public BlogPostDTO getBlogPostById(Long id) {
        logger.info("获取博客文章详情: id={}", id);
        
        BlogPost blogPost = blogPostRepository.findById(id).orElse(null);
        if (blogPost == null) {
            logger.error("博客文章不存在");
            throw new RuntimeException("博客文章不存在");
        }
        
        // 增加浏览量
        blogPost.setViewCount(blogPost.getViewCount() + 1);
        blogPostRepository.save(blogPost);
        
        // 更新点赞数和评论数
        int likesCount = blogLikeService.countLikesByBlogPostId(id);
        int commentsCount = blogCommentService.countCommentsByBlogPostId(id);
        blogPost.setLikesCount(likesCount);
        blogPost.setCommentsCount(commentsCount);
        blogPostRepository.save(blogPost);
        
        return convertToDTO(blogPost);
    }

    @Cacheable(value = "blogPosts", key = "'category_' + #categoryId")
    public List<BlogPostDTO> getBlogPostsByCategory(Long categoryId) {
        logger.info("按分类获取博客文章: categoryId={}", categoryId);
        
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null) {
            logger.error("分类不存在");
            throw new RuntimeException("分类不存在");
        }
        
        List<BlogPost> blogPosts = blogPostRepository.findByCategoryId(categoryId, PageRequest.of(0, 100)).getContent();
        
        return blogPosts.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<BlogPostDTO> getBlogPostsByTag(Long tagId) {
        logger.info("按标签获取博客文章: tagId={}", tagId);
        
        Tag tag = tagRepository.findById(tagId).orElse(null);
        if (tag == null) {
            logger.error("标签不存在");
            throw new RuntimeException("标签不存在");
        }
        
        List<BlogPostTag> blogPostTags = blogPostTagRepository.findByTagId(tagId);
        List<Long> blogPostIds = blogPostTags.stream()
                .map(BlogPostTag::getBlogPostId)
                .collect(Collectors.toList());
        
        if (blogPostIds.isEmpty()) {
            return List.of();
        }
        
        List<BlogPost> blogPosts = blogPostRepository.findAllById(blogPostIds);
        
        return blogPosts.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @CacheEvict(value = "blogPosts", allEntries = true)
    public BlogPost updateBlogPost(Long id, String title, String content, String summary, Long categoryId, Set<Long> tagIds) {
        logger.info("更新博客文章: id={}", id);
        
        BlogPost blogPost = blogPostRepository.findById(id).orElse(null);
        if (blogPost == null) {
            logger.error("博客文章不存在");
            throw new RuntimeException("博客文章不存在");
        }
        
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null) {
            logger.error("分类不存在");
            throw new RuntimeException("分类不存在");
        }
        
        List<Tag> tags = tagRepository.findAllById(tagIds);
        if (tags.size() != tagIds.size()) {
            logger.error("部分标签不存在");
            throw new RuntimeException("部分标签不存在");
        }
        
        blogPost.setTitle(title);
        blogPost.setContent(content);
        blogPost.setSummary(summary);
        blogPost.setCategoryId(category.getId());
        blogPost.setUpdatedAt(java.time.LocalDateTime.now());
        
        BlogPost updatedBlogPost = blogPostRepository.save(blogPost);
        logger.info("博客文章更新成功，ID: {}", updatedBlogPost.getId());
        
        // 删除旧标签关联
        List<BlogPostTag> oldBlogPostTags = blogPostTagRepository.findByBlogPostId(id);
        blogPostTagRepository.deleteAll(oldBlogPostTags);
        
        // 批量保存新标签关联
        List<BlogPostTag> newBlogPostTags = tags.stream()
            .map(tag -> {
                BlogPostTag bpt = new BlogPostTag();
                bpt.setBlogPostId(updatedBlogPost.getId());
                bpt.setTagId(tag.getId());
                return bpt;
            })
            .collect(Collectors.toList());
        blogPostTagRepository.saveAll(newBlogPostTags);
        
        return updatedBlogPost;
    }

    @CacheEvict(value = "blogPosts", allEntries = true)
    public void deleteBlogPost(Long id) {
        logger.info("删除博客文章: id={}", id);
        
        BlogPost blogPost = blogPostRepository.findById(id).orElse(null);
        if (blogPost == null) {
            logger.error("博客文章不存在");
            throw new RuntimeException("博客文章不存在");
        }
        
        // 删除标签关联
        List<BlogPostTag> blogPostTags = blogPostTagRepository.findByBlogPostId(id);
        blogPostTagRepository.deleteAll(blogPostTags);
        
        // 删除博客文章
        blogPostRepository.delete(blogPost);
        logger.info("博客文章删除成功，ID: {}", id);
    }
    
    @Cacheable(value = "blogPosts", key = "'author_' + #author")
    public List<BlogPostDTO> getBlogPostsByAuthor(String author) {
        logger.info("按作者获取博客文章: author={}", author);
        
        List<BlogPost> blogPosts = blogPostRepository.findByAuthor(author, PageRequest.of(0, 100)).getContent();
        
        // 批量更新点赞数和评论数
        for (BlogPost blogPost : blogPosts) {
            int likesCount = blogLikeService.countLikesByBlogPostId(blogPost.getId());
            int commentsCount = blogCommentService.countCommentsByBlogPostId(blogPost.getId());
            if (blogPost.getLikesCount() != likesCount || blogPost.getCommentsCount() != commentsCount) {
                blogPost.setLikesCount(likesCount);
                blogPost.setCommentsCount(commentsCount);
                blogPostRepository.save(blogPost);
            }
        }
        
        return blogPosts.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
}
