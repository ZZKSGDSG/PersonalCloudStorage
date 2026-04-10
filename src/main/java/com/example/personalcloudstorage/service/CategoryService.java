package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.model.Category;
import com.example.personalcloudstorage.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);

    @Autowired
    private CategoryRepository categoryRepository;

    public Category createCategory(String name, String description) {
        logger.info("=== 开始创建分类逻辑 ===");
        logger.info("分类名称: {}", name);
        
        try {
            // 检查分类是否已存在
            Category existingCategory = categoryRepository.findByName(name);
            if (existingCategory != null) {
                logger.error("分类已存在");
                throw new RuntimeException("分类已存在");
            }
            
            // 创建分类对象
            Category category = new Category();
            category.setName(name);
            category.setDescription(description);
            
            // 保存到数据库
            Category savedCategory = categoryRepository.save(category);
            logger.info("分类创建成功，ID: {}", savedCategory.getId());
            
            return savedCategory;
        } catch (Exception e) {
            logger.error("分类创建失败", e);
            throw e;
        } finally {
            logger.info("=== 创建分类逻辑结束 ===");
        }
    }

    public List<Category> getAllCategories() {
        logger.info("=== 开始获取所有分类逻辑 ===");
        
        try {
            List<Category> categories = categoryRepository.findAll();
            logger.info("获取分类成功，总分类数: {}", categories.size());
            return categories;
        } catch (Exception e) {
            logger.error("获取分类失败", e);
            throw e;
        } finally {
            logger.info("=== 获取所有分类逻辑结束 ===");
        }
    }

    public Category getCategoryById(Long categoryId) {
        logger.info("=== 开始获取分类详情逻辑 ===");
        logger.info("分类ID: {}", categoryId);
        
        try {
            Category category = categoryRepository.findById(categoryId).orElse(null);
            if (category == null) {
                logger.error("分类不存在");
                throw new RuntimeException("分类不存在");
            }
            logger.info("获取分类详情成功，名称: {}", category.getName());
            return category;
        } catch (Exception e) {
            logger.error("获取分类详情失败", e);
            throw e;
        } finally {
            logger.info("=== 获取分类详情逻辑结束 ===");
        }
    }

    public Category updateCategory(Long categoryId, String name, String description) {
        logger.info("=== 开始更新分类逻辑 ===");
        logger.info("分类ID: {}, 新名称: {}", categoryId, name);
        
        try {
            // 检查分类是否存在
            Category category = categoryRepository.findById(categoryId).orElse(null);
            if (category == null) {
                logger.error("分类不存在");
                throw new RuntimeException("分类不存在");
            }
            
            // 检查新名称是否与其他分类重复
            if (!name.equals(category.getName())) {
                Category existingCategory = categoryRepository.findByName(name);
                if (existingCategory != null) {
                    logger.error("分类名称已存在");
                    throw new RuntimeException("分类名称已存在");
                }
            }
            
            // 更新分类信息
            category.setName(name);
            category.setDescription(description);
            
            // 保存到数据库
            Category updatedCategory = categoryRepository.save(category);
            logger.info("分类更新成功，ID: {}", updatedCategory.getId());
            
            return updatedCategory;
        } catch (Exception e) {
            logger.error("分类更新失败", e);
            throw e;
        } finally {
            logger.info("=== 更新分类逻辑结束 ===");
        }
    }

    public void deleteCategory(Long categoryId) {
        logger.info("=== 开始删除分类逻辑 ===");
        logger.info("分类ID: {}", categoryId);
        
        try {
            // 检查分类是否存在
            Category category = categoryRepository.findById(categoryId).orElse(null);
            if (category == null) {
                logger.error("分类不存在");
                throw new RuntimeException("分类不存在");
            }
            
            // 删除分类
            categoryRepository.delete(category);
            logger.info("分类删除成功，ID: {}", categoryId);
        } catch (Exception e) {
            logger.error("分类删除失败", e);
            throw e;
        } finally {
            logger.info("=== 删除分类逻辑结束 ===");
        }
    }
}
