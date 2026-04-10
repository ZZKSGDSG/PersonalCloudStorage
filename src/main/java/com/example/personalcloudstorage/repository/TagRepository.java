package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {

    // 按名称查找标签
    Tag findByName(String name);
}
