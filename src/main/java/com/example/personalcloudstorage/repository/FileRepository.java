package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.File;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface FileRepository extends JpaRepository<File, Long> {

    // 根据用户ID查询文件列表（分页）
    Page<File> findByUserId(Long userId, Pageable pageable);

    // 根据用户ID和文件名模糊查询（搜索功能）
    Page<File> findByUserIdAndFilenameContaining(Long userId, String filename, Pageable pageable);

    // 根据用户ID和文件ID查询文件
    File findByUserIdAndId(Long userId, Long id);

    // 根据用户ID删除文件
    void deleteByUserIdAndId(Long userId, Long id);

    // 根据用户ID查询已分享的文件列表（分页）
    Page<File> findByUserIdAndIsSharedTrue(Long userId, Pageable pageable);

    // 根据分享链接查询文件
    File findByShareLink(String shareLink);

    // 根据用户ID和文件ID更新分享状态
    @Modifying
    @Query("UPDATE File f SET f.isShared = :isShared WHERE f.userId = :userId AND f.id = :id")
    void updateByUserIdAndIdSetIsShared(Long userId, Long id, boolean isShared);

    // 统计总文件数
    @Query("SELECT COUNT(f) FROM File f")
    long countAllFiles();

    // 统计总存储量
    @Query("SELECT SUM(f.size) FROM File f")
    Long getTotalStorage();
}