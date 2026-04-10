package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.BlogPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {

    // 按作者查找文章
    Page<BlogPost> findByAuthor(String author, Pageable pageable);

    // 按分类查找文章
    Page<BlogPost> findByCategoryId(Long categoryId, Pageable pageable);

    // 按状态查找文章
    Page<BlogPost> findByStatus(String status, Pageable pageable);

    // 按作者和状态查找文章
    Page<BlogPost> findByAuthorAndStatus(String author, String status, Pageable pageable);

    // 按标签查找文章
    @Query("SELECT bp FROM BlogPost bp WHERE bp.id IN (SELECT bpt.blogPostId FROM BlogPostTag bpt JOIN Tag t ON bpt.tagId = t.id WHERE t.name = :tagName)")
    Page<BlogPost> findByTagName(@Param("tagName") String tagName, Pageable pageable);

    // 按分类和状态查找文章
    Page<BlogPost> findByCategoryIdAndStatus(Long categoryId, String status, Pageable pageable);

    // 按标签和状态查找文章
    @Query("SELECT bp FROM BlogPost bp WHERE bp.id IN (SELECT bpt.blogPostId FROM BlogPostTag bpt JOIN Tag t ON bpt.tagId = t.id WHERE t.name = :tagName) AND bp.status = :status")
    Page<BlogPost> findByTagNameAndStatus(@Param("tagName") String tagName, @Param("status") String status, Pageable pageable);
}
