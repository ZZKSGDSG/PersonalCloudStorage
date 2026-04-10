package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.model.Tag;
import com.example.personalcloudstorage.repository.TagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TagService {

    private static final Logger logger = LoggerFactory.getLogger(TagService.class);

    @Autowired
    private TagRepository tagRepository;

    public Tag createTag(String name) {
        logger.info("=== 开始创建标签逻辑 ===");
        logger.info("标签名称: {}", name);
        
        try {
            // 检查标签是否已存在
            Tag existingTag = tagRepository.findByName(name);
            if (existingTag != null) {
                logger.error("标签已存在");
                throw new RuntimeException("标签已存在");
            }
            
            // 创建标签对象
            Tag tag = new Tag();
            tag.setName(name);
            
            // 保存到数据库
            Tag savedTag = tagRepository.save(tag);
            logger.info("标签创建成功，ID: {}", savedTag.getId());
            
            return savedTag;
        } catch (Exception e) {
            logger.error("标签创建失败", e);
            throw e;
        } finally {
            logger.info("=== 创建标签逻辑结束 ===");
        }
    }

    public List<Tag> getAllTags() {
        logger.info("=== 开始获取所有标签逻辑 ===");
        
        try {
            List<Tag> tags = tagRepository.findAll();
            logger.info("获取标签成功，总标签数: {}", tags.size());
            return tags;
        } catch (Exception e) {
            logger.error("获取标签失败", e);
            throw e;
        } finally {
            logger.info("=== 获取所有标签逻辑结束 ===");
        }
    }

    public Tag getTagById(Long id) {
        logger.info("=== 开始获取标签详情逻辑 ===");
        logger.info("标签ID: {}", id);
        
        try {
            Tag tag = tagRepository.findById(id).orElse(null);
            if (tag == null) {
                logger.error("标签不存在");
                throw new RuntimeException("标签不存在");
            }
            logger.info("获取标签成功，名称: {}", tag.getName());
            return tag;
        } catch (Exception e) {
            logger.error("获取标签失败", e);
            throw e;
        } finally {
            logger.info("=== 获取标签详情逻辑结束 ===");
        }
    }

    public Tag updateTag(Long id, String name) {
        logger.info("=== 开始更新标签逻辑 ===");
        logger.info("标签ID: {}, 新名称: {}", id, name);
        
        try {
            // 检查标签是否存在
            Tag tag = tagRepository.findById(id).orElse(null);
            if (tag == null) {
                logger.error("标签不存在");
                throw new RuntimeException("标签不存在");
            }
            
            // 检查新名称是否与其他标签重复
            if (!name.equals(tag.getName())) {
                Tag existingTag = tagRepository.findByName(name);
                if (existingTag != null) {
                    logger.error("标签名称已存在");
                    throw new RuntimeException("标签名称已存在");
                }
            }
            
            // 更新标签信息
            tag.setName(name);
            Tag updatedTag = tagRepository.save(tag);
            logger.info("标签更新成功，ID: {}", updatedTag.getId());
            return updatedTag;
        } catch (Exception e) {
            logger.error("标签更新失败", e);
            throw e;
        } finally {
            logger.info("=== 更新标签逻辑结束 ===");
        }
    }

    public void deleteTag(Long id) {
        logger.info("=== 开始删除标签逻辑 ===");
        logger.info("标签ID: {}", id);
        
        try {
            // 检查标签是否存在
            Tag tag = tagRepository.findById(id).orElse(null);
            if (tag == null) {
                logger.error("标签不存在");
                throw new RuntimeException("标签不存在");
            }
            
            // 删除标签
            tagRepository.delete(tag);
            logger.info("标签删除成功，ID: {}", id);
        } catch (Exception e) {
            logger.error("标签删除失败", e);
            throw e;
        } finally {
            logger.info("=== 删除标签逻辑结束 ===");
        }
    }
}
