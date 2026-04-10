<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()

const blogPosts = ref([])
const categories = ref([])
const tags = ref([])
const selectedCategory = ref(null)
const selectedTag = ref(null)
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const messageTimeout = ref(null)

// 计算属性：根据分类ID获取分类名称
const getCategoryName = (categoryId) => {
  const category = categories.value.find(cat => cat.id === categoryId)
  return category ? category.name : '未知分类'
}

// 获取博客文章列表
const fetchBlogPosts = async () => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    let url = '/api/blog/posts'
    if (selectedCategory.value) {
      url = `/api/blog/posts/category/${selectedCategory.value}`
    } else if (selectedTag.value) {
      url = `/api/blog/posts/tag/${selectedTag.value}`
    }
    
    const response = await axios.get(url)
    if (response.data.success) {
      blogPosts.value = response.data.blogPosts
    } else {
      setMessage('error', response.data.message || '获取博客文章列表失败')
    }
  } catch (error) {
    console.error('获取博客文章列表失败:', error)
    setMessage('error', error.response?.data?.message || '获取博客文章列表失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const response = await axios.get('/api/blog/categories')
    if (response.data.success) {
      categories.value = response.data.categories
    }
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

// 获取标签列表
const fetchTags = async () => {
  try {
    const response = await axios.get('/api/blog/tags')
    if (response.data.success) {
      tags.value = response.data.tags
    }
  } catch (error) {
    console.error('获取标签列表失败:', error)
  }
}

// 按分类筛选
const filterByCategory = async (categoryId) => {
  selectedCategory.value = selectedCategory.value === categoryId ? null : categoryId
  selectedTag.value = null
  await fetchBlogPosts()
}

// 按标签筛选
const filterByTag = async (tagId) => {
  selectedTag.value = selectedTag.value === tagId ? null : tagId
  selectedCategory.value = null
  await fetchBlogPosts()
}

// 设置消息并自动消失
const setMessage = (messageType, message) => {
  // 清除之前的定时器
  if (messageTimeout.value) {
    clearTimeout(messageTimeout.value)
  }
  
  // 设置消息
  if (messageType === 'success') {
    successMessage.value = message
    errorMessage.value = ''
  } else if (messageType === 'error') {
    errorMessage.value = message
    successMessage.value = ''
  }
  
  // 设置定时器，3秒后清除消息
  messageTimeout.value = setTimeout(() => {
    if (messageType === 'success') {
      successMessage.value = ''
    } else if (messageType === 'error') {
      errorMessage.value = ''
    }
  }, 3000)
}

// 打开博客文章详情
const openBlogPost = (blogPost) => {
  router.push({ 
    name: 'blog-post-detail', 
    params: { id: blogPost.id } 
  })
}

// 组件加载时获取数据
onMounted(async () => {
  await Promise.all([
    fetchBlogPosts(),
    fetchCategories(),
    fetchTags()
  ])
})
</script>

<template>
  <div class="blog-home-container">
    <header class="header">
      <div class="header-left">
        <h1>📝 个人博客</h1>
      </div>
      <div class="header-right">
        <button class="create-btn" @click="router.push({ name: 'blog-editor' })">撰写文章</button>
      </div>
    </header>
    
    <div class="main-content">
      <!-- 错误消息 -->
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      <!-- 成功消息 -->
      <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
      
      <div class="blog-layout">
        <!-- 侧边栏 -->
        <aside class="sidebar">
          <!-- 分类列表 -->
          <section class="sidebar-section">
            <h3>分类</h3>
            <ul class="category-list">
              <li 
                v-for="category in categories" 
                :key="category.id"
                class="category-item"
                :class="{ active: selectedCategory === category.id }"
                @click="filterByCategory(category.id)"
              >
                {{ category.name }}
              </li>
            </ul>
          </section>
          
          <!-- 标签列表 -->
          <section class="sidebar-section">
            <h3>标签</h3>
            <div class="tag-list">
              <span 
                v-for="tag in tags" 
                :key="tag.id"
                class="tag-item"
                :class="{ active: selectedTag === tag.id }"
                @click="filterByTag(tag.id)"
              >
                {{ tag.name }}
              </span>
            </div>
          </section>
        </aside>
        
        <!-- 主内容区 -->
        <main class="content">
          <section class="blog-posts-section">
            <h2>最新文章</h2>
            <div v-if="isLoading" class="loading">加载中...</div>
            <div v-else-if="blogPosts.length === 0" class="empty-state">
              暂无文章，快来撰写第一篇文章吧！
            </div>
            <div v-else class="blog-posts-container">
              <div 
                v-for="blogPost in blogPosts" 
                :key="blogPost.id" 
                class="blog-post-card"
                @click="openBlogPost(blogPost)"
              >
                <div class="blog-post-header">
                  <h3 class="blog-post-title">{{ blogPost.title }}</h3>
                  <div class="blog-post-meta">
                    <span class="category">{{ getCategoryName(blogPost.categoryId) }}</span>
                    <span class="date">{{ blogPost.createdAt.split('T')[0] }}</span>
                  </div>
                </div>
                <div class="blog-post-summary">
                  {{ blogPost.summary }}
                </div>
              </div>
            </div>
          </section>
        </main>
      </div>
    </div>
  </div>
</template>

<style scoped>
.blog-home-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 错误消息和成功消息 */
.error-message {
  background-color: #f8d7da;
  color: #721c24;
  padding: 1rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  border: 1px solid #f5c6cb;
  width: 100%;
  box-sizing: border-box;
  max-width: 100%;
}

.success-message {
  background-color: #d4edda;
  color: #155724;
  padding: 1rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  border: 1px solid #c3e6cb;
  width: 100%;
  box-sizing: border-box;
  max-width: 100%;
}

/* 加载状态 */
.loading {
  text-align: center;
  padding: 2rem;
  color: #42b883;
  font-size: 1.1rem;
  font-weight: bold;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 3rem;
  color: #666;
  font-size: 1.1rem;
  background-color: #f9f9f9;
  border-radius: 8px;
  border: 1px dashed #ccc;
}

.header {
  background-color: #9c27b0;
  color: white;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(156, 39, 176, 0.3);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.back-btn {
  background-color: transparent;
  color: white;
  border: 1px solid white;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.back-btn:hover {
  background-color: white;
  color: #42b883;
}

.header h1 {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 900;
  color: #ffffff;
  text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5);
  animation: textGlow 2s ease-in-out infinite alternate;
}

@keyframes textGlow {
  from { text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5); }
  to { text-shadow: 3px 3px 10px rgba(0, 0, 0, 0.7), 0 0 30px rgba(255, 255, 255, 0.8); }
}

.create-btn {
  background-color: #673ab7;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.create-btn:hover {
  background-color: #9c27b0;
}

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

.blog-layout {
  display: grid;
  grid-template-columns: 250px 1fr;
  gap: 2rem;
  align-items: start;
}

.sidebar {
  background-color: white;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 2rem;
}

.sidebar-section {
  margin-bottom: 2rem;
}

.sidebar-section h3 {
  color: #333;
  margin-bottom: 1rem;
  font-size: 1.1rem;
  border-bottom: 2px solid #9c27b0;
  padding-bottom: 0.5rem;
}

.category-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.category-item {
  padding: 0.5rem 0;
  cursor: pointer;
  color: #666;
  transition: all 0.3s;
  border-bottom: 1px solid #f0f0f0;
}

.category-item:hover {
  color: #9c27b0;
  padding-left: 0.5rem;
}

.category-item.active {
  color: #9c27b0;
  font-weight: bold;
  padding-left: 0.5rem;
  border-left: 3px solid #9c27b0;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tag-item {
  background-color: #f0f0f0;
  color: #666;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.8rem;
  transition: all 0.3s;
}

.tag-item:hover {
  background-color: #9c27b0;
  color: white;
}

.tag-item.active {
  background-color: #9c27b0;
  color: white;
  font-weight: bold;
}

.content {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.blog-posts-section h2 {
  color: #333;
  margin-bottom: 2rem;
  font-size: 1.8rem;
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 1rem;
}

.blog-posts-container {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.blog-post-card {
  background-color: #f9f9f9;
  padding: 2rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e0e0e0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.blog-post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(156, 39, 176, 0.3);
  border-color: #9c27b0;
}

.blog-post-header {
  margin-bottom: 1rem;
}

.blog-post-title {
  margin: 0 0 0.5rem 0;
  color: #222;
  font-size: 1.5rem;
  line-height: 1.4;
  font-weight: bold;
}

.blog-post-meta {
  display: flex;
  gap: 1rem;
  color: #555;
  font-size: 0.8rem;
  font-weight: 500;
}

.blog-post-meta .category {
  background-color: #9c27b0;
  color: white;
  padding: 0.2rem 0.6rem;
  border-radius: 10px;
  font-size: 0.7rem;
}

.blog-post-summary {
  color: #444;
  line-height: 1.6;
  margin-top: 1rem;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .blog-layout {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    position: static;
  }
}
</style>
