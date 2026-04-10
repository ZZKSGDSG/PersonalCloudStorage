package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.BlogLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlogLikeRepository extends JpaRepository<BlogLike, Long> {
    Optional<BlogLike> findByBlogPostIdAndUserName(Long blogPostId, String userName);
    int countByBlogPostId(Long blogPostId);
    void deleteByBlogPostIdAndUserName(Long blogPostId, String userName);
}