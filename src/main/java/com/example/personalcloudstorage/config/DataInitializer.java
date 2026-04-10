package com.example.personalcloudstorage.config;

import com.example.personalcloudstorage.model.BlogPost;
import com.example.personalcloudstorage.model.Category;
import com.example.personalcloudstorage.model.Tag;
import com.example.personalcloudstorage.repository.BlogPostRepository;
import com.example.personalcloudstorage.repository.CategoryRepository;
import com.example.personalcloudstorage.repository.TagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private BlogPostRepository blogPostRepository;

    @Override
    public void run(String... args) throws Exception {
        // 初始化分类数据
        if (categoryRepository.count() == 0) {
            logger.info("=== 开始初始化默认分类数据 ===");
            
            // 预定义的分类列表
            List<Category> defaultCategories = new ArrayList<>();
            
            Category tech = new Category();
            tech.setName("科技");
            tech.setDescription("科技相关的文章");
            defaultCategories.add(tech);
            
            Category life = new Category();
            life.setName("生活");
            life.setDescription("生活相关的文章");
            defaultCategories.add(life);
            
            Category study = new Category();
            study.setName("学习");
            study.setDescription("学习相关的文章");
            defaultCategories.add(study);
            
            Category work = new Category();
            work.setName("工作");
            work.setDescription("工作相关的文章");
            defaultCategories.add(work);
            
            Category travel = new Category();
            travel.setName("旅行");
            travel.setDescription("旅行相关的文章");
            defaultCategories.add(travel);
            
            // 保存分类数据
            categoryRepository.saveAll(defaultCategories);
            logger.info("=== 默认分类数据初始化完成，共添加 {} 个分类 ===", defaultCategories.size());
        } else {
            logger.info("=== 分类数据已存在，跳过初始化 ===");
        }

        // 初始化标签数据
        if (tagRepository.count() == 0) {
            logger.info("=== 开始初始化默认标签数据 ===");
            
            // 预定义的标签列表
            List<Tag> defaultTags = new ArrayList<>();
            
            Tag java = new Tag();
            java.setName("Java");
            defaultTags.add(java);
            
            Tag spring = new Tag();
            spring.setName("Spring");
            defaultTags.add(spring);
            
            Tag vue = new Tag();
            vue.setName("Vue");
            defaultTags.add(vue);
            
            Tag javascript = new Tag();
            javascript.setName("JavaScript");
            defaultTags.add(javascript);
            
            Tag linux = new Tag();
            linux.setName("Linux");
            defaultTags.add(linux);
            
            Tag database = new Tag();
            database.setName("数据库");
            defaultTags.add(database);
            
            Tag algorithm = new Tag();
            algorithm.setName("算法");
            defaultTags.add(algorithm);
            
            Tag reading = new Tag();
            reading.setName("阅读");
            defaultTags.add(reading);
            
            // 保存标签数据
            tagRepository.saveAll(defaultTags);
            logger.info("=== 默认标签数据初始化完成，共添加 {} 个标签 ===", defaultTags.size());
        } else {
            logger.info("=== 标签数据已存在，跳过初始化 ===");
        }

        // 初始化博客文章数据
        if (blogPostRepository.count() == 0) {
            logger.info("=== 开始初始化默认博客文章数据 ===");
            
            // 获取分类和标签
            Category techCategory = categoryRepository.findByName("科技");
            Category lifeCategory = categoryRepository.findByName("生活");
            Category studyCategory = categoryRepository.findByName("学习");
            
            Tag javaTag = tagRepository.findByName("Java");
            Tag springTag = tagRepository.findByName("Spring");
            Tag vueTag = tagRepository.findByName("Vue");
            Tag javascriptTag = tagRepository.findByName("JavaScript");
            Tag readingTag = tagRepository.findByName("阅读");
            
            if (techCategory != null && lifeCategory != null && studyCategory != null) {
                List<BlogPost> defaultBlogPosts = new ArrayList<>();
                LocalDateTime now = LocalDateTime.now();
                
                // 文章1：Java基础教程
                BlogPost post1 = new BlogPost();
                post1.setTitle("Java基础教程：从入门到精通");
                post1.setSummary("本文介绍Java的基础知识，包括数据类型、控制语句、面向对象编程等内容，适合Java初学者阅读。");
                post1.setContent("<h2>Java简介</h2><p>Java是一种广泛使用的计算机编程语言，拥有'一次编写，到处运行'的特性。</p><h3>数据类型</h3><p>Java的基本数据类型包括：byte、short、int、long、float、double、char、boolean。</p><h3>控制语句</h3><p>Java的控制语句包括：if-else、switch、for、while、do-while等。</p><h3>面向对象编程</h3><p>Java是一种面向对象的编程语言，支持封装、继承和多态。</p><p>通过本文的学习，您应该对Java的基础知识有了一定的了解。</p>");
                post1.setAuthor("管理员");
                post1.setCategoryId(techCategory.getId());
                post1.setStatus("public");
                post1.setViewCount(0);
                post1.setCreatedAt(now);
                post1.setUpdatedAt(now);
                defaultBlogPosts.add(post1);
                
                // 文章2：Spring Boot入门
                BlogPost post2 = new BlogPost();
                post2.setTitle("Spring Boot入门指南");
                post2.setSummary("本文介绍Spring Boot的基本概念和使用方法，帮助您快速搭建Spring Boot应用。");
                post2.setContent("<h2>Spring Boot简介</h2><p>Spring Boot是Spring框架的一个子项目，旨在简化Spring应用的初始搭建和开发过程。</p><h3>核心特性</h3><ul><li>自动配置</li><li>独立运行</li><li>内置服务器</li><li>生产就绪</li></ul><h3>快速开始</h3><p>使用Spring Initializr创建一个新的Spring Boot项目，选择需要的依赖。</p><p>Spring Boot大大简化了Spring应用的开发，让开发者可以专注于业务逻辑的实现。</p>");
                post2.setAuthor("管理员");
                post2.setCategoryId(techCategory.getId());
                post2.setStatus("public");
                post2.setViewCount(0);
                post2.setCreatedAt(now);
                post2.setUpdatedAt(now);
                defaultBlogPosts.add(post2);
                
                // 文章3：Vue.js基础
                BlogPost post3 = new BlogPost();
                post3.setTitle("Vue.js基础教程");
                post3.setSummary("本文介绍Vue.js的基本概念和使用方法，帮助您快速上手Vue.js前端开发。");
                post3.setContent("<h2>Vue.js简介</h2><p>Vue.js是一款渐进式JavaScript框架，用于构建用户界面。</p><h3>核心概念</h3><ul><li>响应式数据绑定</li><li>组件化开发</li><li>虚拟DOM</li><li>指令系统</li></ul><h3>快速开始</h3><p>使用npm或yarn安装Vue.js，然后创建一个简单的Vue应用。</p><p>Vue.js的设计理念是渐进式的，您可以根据需要逐步采用其功能。</p>");
                post3.setAuthor("管理员");
                post3.setCategoryId(techCategory.getId());
                post3.setStatus("public");
                post3.setViewCount(0);
                post3.setCreatedAt(now);
                post3.setUpdatedAt(now);
                defaultBlogPosts.add(post3);
                
                // 文章4：高效学习方法
                BlogPost post4 = new BlogPost();
                post4.setTitle("高效学习方法分享");
                post4.setSummary("本文分享一些高效的学习方法，帮助您提高学习效率，取得更好的学习效果。");
                post4.setContent("<h2>学习方法的重要性</h2><p>好的学习方法可以大大提高学习效率，让学习变得更加轻松和有效。</p><h3>推荐的学习方法</h3><ul><li>主动学习：通过实践和应用来学习</li><li>间隔重复：定期复习所学内容</li><li>费曼学习法：通过教授他人来加深理解</li><li>番茄工作法：专注学习25分钟，休息5分钟</li></ul><h3>学习环境</h3><p>创造一个安静、整洁的学习环境，减少干扰。</p><p>坚持良好的学习习惯，循序渐进，才能取得更好的学习效果。</p>");
                post4.setAuthor("管理员");
                post4.setCategoryId(studyCategory.getId());
                post4.setStatus("public");
                post4.setViewCount(0);
                post4.setCreatedAt(now);
                post4.setUpdatedAt(now);
                defaultBlogPosts.add(post4);
                
                // 文章5：生活感悟
                BlogPost post5 = new BlogPost();
                post5.setTitle("生活中的小确幸");
                post5.setSummary("本文分享一些生活中的小确幸，提醒我们珍惜身边的美好。");
                post5.setContent("<h2>什么是小确幸？</h2><p>小确幸是指生活中那些微小但确切的幸福瞬间。</p><h3>生活中的小确幸</h3><ul><li>清晨的第一缕阳光</li><li>一杯温暖的咖啡</li><li>朋友的一个问候</li><li>读完一本好书的满足感</li><li>家人的陪伴</li></ul><h3>珍惜当下</h3><p>生活中的美好往往藏在平凡的细节中，我们需要用心去发现和珍惜。</p><p>学会感恩，享受生活中的每一个小确幸，才能拥有更幸福的人生。</p>");
                post5.setAuthor("管理员");
                post5.setCategoryId(lifeCategory.getId());
                post5.setStatus("public");
                post5.setViewCount(0);
                post5.setCreatedAt(now);
                post5.setUpdatedAt(now);
                defaultBlogPosts.add(post5);
                
                // 保存博客文章数据
                blogPostRepository.saveAll(defaultBlogPosts);
                logger.info("=== 默认博客文章数据初始化完成，共添加 {} 篇文章 ===", defaultBlogPosts.size());
            } else {
                logger.warn("=== 分类数据不完整，跳过博客文章初始化 ===");
            }
        } else {
            logger.info("=== 博客文章数据已存在，跳过初始化 ===");
        }
    }
}
