package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.model.Post;
import com.example.personalcloudstorage.repository.PostRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class PostService {

    private static final Logger logger = LoggerFactory.getLogger(PostService.class);

    @Autowired
    private PostRepository postRepository;

    public Post createPost(String title, String content, String author) {
        logger.info("=== 开始创建帖子逻辑 ===");
        logger.info("标题: {}, 作者: {}", title, author);
        
        try {
            // 创建帖子对象
            Post post = new Post();
            post.setTitle(title);
            post.setContent(content);
            post.setAuthor(author);
            post.setCreatedAt(LocalDateTime.now());
            post.setCommentsCount(0);
            post.setLikesCount(0);
            
            // 保存到数据库
            Post savedPost = postRepository.save(post);
            logger.info("帖子创建成功，ID: {}", savedPost.getId());
            
            return savedPost;
        } catch (Exception e) {
            logger.error("帖子创建失败", e);
            throw e;
        } finally {
            logger.info("=== 创建帖子逻辑结束 ===");
        }
    }

    public Page<Post> getPosts(int page, int size) {
        logger.info("=== 开始获取帖子列表逻辑 ===");
        logger.info("页码: {}, 每页大小: {}", page, size);
        
        try {
            // 按创建时间倒序排列，最近发布的帖子排在最上面
            Pageable pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
            Page<Post> posts = postRepository.findAll(pageable);
            logger.info("获取帖子列表成功，总帖子数: {}, 总页数: {}", posts.getTotalElements(), posts.getTotalPages());
            return posts;
        } catch (Exception e) {
            logger.error("获取帖子列表失败", e);
            throw e;
        } finally {
            logger.info("=== 获取帖子列表逻辑结束 ===");
        }
    }

    public Post getPostById(Long postId) {
        logger.info("=== 开始获取帖子详情逻辑 ===");
        logger.info("帖子ID: {}", postId);
        
        try {
            Post post = postRepository.findById(postId).orElse(null);
            if (post == null) {
                logger.error("帖子不存在");
                throw new RuntimeException("帖子不存在");
            }
            logger.info("获取帖子详情成功，标题: {}", post.getTitle());
            return post;
        } catch (Exception e) {
            logger.error("获取帖子详情失败", e);
            throw e;
        } finally {
            logger.info("=== 获取帖子详情逻辑结束 ===");
        }
    }

    public void likePost(Long postId) {
        logger.info("=== 开始点赞帖子逻辑 ===");
        logger.info("帖子ID: {}", postId);
        
        try {
            // 检查帖子是否存在
            Post post = postRepository.findById(postId).orElse(null);
            if (post == null) {
                logger.error("帖子不存在");
                throw new RuntimeException("帖子不存在");
            }
            
            // 增加点赞数
            postRepository.incrementLikesCount(postId);
            logger.info("帖子点赞成功");
        } catch (Exception e) {
            logger.error("帖子点赞失败", e);
            throw e;
        } finally {
            logger.info("=== 点赞帖子逻辑结束 ===");
        }
    }

    public void unlikePost(Long postId) {
        logger.info("=== 开始取消点赞帖子逻辑 ===");
        logger.info("帖子ID: {}", postId);
        
        try {
            // 检查帖子是否存在
            Post post = postRepository.findById(postId).orElse(null);
            if (post == null) {
                logger.error("帖子不存在");
                throw new RuntimeException("帖子不存在");
            }
            
            // 检查点赞数是否大于0
            if (post.getLikesCount() > 0) {
                // 减少点赞数
                post.setLikesCount(post.getLikesCount() - 1);
                postRepository.save(post);
                logger.info("帖子取消点赞成功");
            } else {
                logger.info("帖子点赞数已经为0，无法取消点赞");
            }
        } catch (Exception e) {
            logger.error("帖子取消点赞失败", e);
            throw e;
        } finally {
            logger.info("=== 取消点赞帖子逻辑结束 ===");
        }
    }
}