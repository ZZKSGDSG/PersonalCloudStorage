package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.model.Comment;
import com.example.personalcloudstorage.repository.CommentRepository;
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
public class CommentService {

    private static final Logger logger = LoggerFactory.getLogger(CommentService.class);

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    public Comment createComment(Long postId, String content, String author) {
        logger.info("=== 开始创建评论逻辑 ===");
        logger.info("帖子ID: {}, 作者: {}", postId, author);
        
        try {
            // 检查帖子是否存在
            if (!postRepository.existsById(postId)) {
                logger.error("帖子不存在");
                throw new RuntimeException("帖子不存在");
            }
            
            // 创建评论对象
            Comment comment = new Comment();
            comment.setPostId(postId);
            comment.setContent(content);
            comment.setAuthor(author);
            comment.setCreatedAt(LocalDateTime.now());
            
            // 保存到数据库
            Comment savedComment = commentRepository.save(comment);
            
            // 增加帖子的评论数
            postRepository.incrementCommentsCount(postId);
            
            logger.info("评论创建成功，ID: {}", savedComment.getId());
            return savedComment;
        } catch (Exception e) {
            logger.error("评论创建失败", e);
            throw e;
        } finally {
            logger.info("=== 创建评论逻辑结束 ===");
        }
    }

    public Page<Comment> getCommentsByPostId(Long postId, int page, int size) {
        logger.info("=== 开始获取评论列表逻辑 ===");
        logger.info("帖子ID: {}, 页码: {}, 每页大小: {}", postId, page, size);
        
        try {
            // 检查帖子是否存在
            if (!postRepository.existsById(postId)) {
                logger.error("帖子不存在");
                throw new RuntimeException("帖子不存在");
            }
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Comment> comments = commentRepository.findByPostId(postId, pageable);
            logger.info("获取评论列表成功，总评论数: {}, 总页数: {}", comments.getTotalElements(), comments.getTotalPages());
            return comments;
        } catch (Exception e) {
            logger.error("获取评论列表失败", e);
            throw e;
        } finally {
            logger.info("=== 获取评论列表逻辑结束 ===");
        }
    }
}