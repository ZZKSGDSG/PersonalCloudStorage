package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.model.BlogComment;
import com.example.personalcloudstorage.repository.BlogCommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlogCommentService {

    @Autowired
    private BlogCommentRepository blogCommentRepository;

    public BlogComment createComment(Long blogPostId, String content, String author) {
        BlogComment comment = new BlogComment();
        comment.setBlogPostId(blogPostId);
        comment.setContent(content);
        comment.setAuthor(author);
        comment.setCreatedAt(LocalDateTime.now());
        return blogCommentRepository.save(comment);
    }

    public List<BlogComment> getCommentsByBlogPostId(Long blogPostId) {
        return blogCommentRepository.findByBlogPostId(blogPostId);
    }

    public int countCommentsByBlogPostId(Long blogPostId) {
        return blogCommentRepository.countByBlogPostId(blogPostId);
    }
}