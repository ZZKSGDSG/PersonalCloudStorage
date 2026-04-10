package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.BlogPostTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BlogPostTagRepository extends JpaRepository<BlogPostTag, Long> {

    // 按文章ID查找标签关联
    List<BlogPostTag> findByBlogPostId(Long blogPostId);

    // 按标签ID查找文章关联
    List<BlogPostTag> findByTagId(Long tagId);

    // 删除文章的所有标签关联
    void deleteByBlogPostId(Long blogPostId);

    // 检查文章是否有指定标签
    @Query("SELECT COUNT(*) FROM BlogPostTag bpt WHERE bpt.blogPostId = :blogPostId AND bpt.tagId = :tagId")
    int countByBlogPostIdAndTagId(@Param("blogPostId") Long blogPostId, @Param("tagId") Long tagId);
}
