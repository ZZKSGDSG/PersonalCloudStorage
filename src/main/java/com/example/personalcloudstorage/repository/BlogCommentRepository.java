package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.BlogComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogCommentRepository extends JpaRepository<BlogComment, Long> {
    List<BlogComment> findByBlogPostId(Long blogPostId);
    int countByBlogPostId(Long blogPostId);
}