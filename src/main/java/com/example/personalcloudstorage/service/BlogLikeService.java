package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.model.BlogLike;
import com.example.personalcloudstorage.repository.BlogLikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class BlogLikeService {

    @Autowired
    private BlogLikeRepository blogLikeRepository;

    public boolean likeBlogPost(Long blogPostId, String userName) {
        Optional<BlogLike> existingLike = blogLikeRepository.findByBlogPostIdAndUserName(blogPostId, userName);
        if (existingLike.isPresent()) {
            // 用户已经点赞过，返回false表示操作失败
            return false;
        }
        
        BlogLike like = new BlogLike();
        like.setBlogPostId(blogPostId);
        like.setUserName(userName);
        like.setCreatedAt(LocalDateTime.now());
        blogLikeRepository.save(like);
        return true;
    }

    public boolean unlikeBlogPost(Long blogPostId, String userName) {
        Optional<BlogLike> existingLike = blogLikeRepository.findByBlogPostIdAndUserName(blogPostId, userName);
        if (existingLike.isPresent()) {
            blogLikeRepository.delete(existingLike.get());
            return true;
        }
        return false;
    }

    public int countLikesByBlogPostId(Long blogPostId) {
        return blogLikeRepository.countByBlogPostId(blogPostId);
    }

    public boolean hasUserLiked(Long blogPostId, String userName) {
        return blogLikeRepository.findByBlogPostIdAndUserName(blogPostId, userName).isPresent();
    }
}
