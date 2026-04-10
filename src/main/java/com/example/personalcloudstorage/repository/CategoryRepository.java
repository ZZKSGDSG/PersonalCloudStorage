package com.example.personalcloudstorage.repository;

import com.example.personalcloudstorage.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // 按名称查找分类
    Category findByName(String name);
}
