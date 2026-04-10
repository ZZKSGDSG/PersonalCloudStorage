<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const activeTab = ref('latest') // 'my' 或 'latest'
const myArticles = ref([])
const latestArticles = ref([])
const isLoading = ref(false)
const errorMessage = ref('')

// 从localStorage获取当前登录用户信息
const currentUser = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : null
})

// 获取用户名
const userName = computed(() => {
  return currentUser.value ? currentUser.value.username : ''
})

// 获取我的文章
const fetchMyArticles = async () => {
  isLoading.value = true
  errorMessage.value = ''
  
  try {
    if (!userName.value) {
      errorMessage.value = '请先登录'
      return
    }
    const response = await axios.get(`/api/blog/posts/author/${userName.value}`)
    if (response.data.success) {
      myArticles.value = response.data.blogPosts
    } else {
      errorMessage.value = response.data.message || '获取我的文章失败'
    }
  } catch (error) {
    console.error('获取我的文章失败:', error)
    errorMessage.value = error.response?.data?.message || '获取我的文章失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 获取最新文章
const fetchLatestArticles = async () => {
  isLoading.value = true
  errorMessage.value = ''
  
  try {
    const response = await axios.get(`/api/blog/posts`)
    if (response.data.success) {
      latestArticles.value = response.data.blogPosts
    } else {
      errorMessage.value = response.data.message || '获取最新文章失败'
    }
  } catch (error) {
    console.error('获取最新文章失败:', error)
    errorMessage.value = error.response?.data?.message || '获取最新文章失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 切换标签
const switchTab = (tab) => {
  activeTab.value = tab
  if (tab === 'my' && myArticles.value.length === 0) {
    fetchMyArticles()
  } else if (tab === 'latest' && latestArticles.value.length === 0) {
    fetchLatestArticles()
  }
}

// 创建文章
const createArticle = () => {
  router.push({ name: 'blog-editor' })
}

// 查看文章
const viewArticle = (article) => {
  router.push({ 
    name: 'blog-post-detail', 
    params: { id: article.id } 
  })
}

// 编辑文章
const editArticle = (article) => {
  router.push({ 
    name: 'blog-editor', 
    params: { id: article.id } 
  })
}

// 删除文章
const deleteArticle = async (article) => {
  if (confirm('确定要删除这篇文章吗？')) {
    try {
      const response = await axios.delete(`/api/blog/posts/${article.id}`)
      if (response.data.success) {
        // 重新获取我的文章列表
        await fetchMyArticles()
      } else {
        errorMessage.value = response.data.message || '删除文章失败'
      }
    } catch (error) {
      console.error('删除文章失败:', error)
      errorMessage.value = error.response?.data?.message || '删除文章失败，请稍后重试'
    }
  }
}


// 组件加载时获取数据
onMounted(async () => {
  await fetchLatestArticles()
  if (userName.value) {
    await fetchMyArticles()
  }
})
</script>

<template>
  <div class="personal-blog-container">
    <header class="header">
      <h1>✍️ 个人博客</h1>
    </header>
    
    <div class="content">
      <div class="toolbar">
        <button class="create-btn" @click="createArticle">写文章</button>
      </div>
      
      <!-- 标签页 -->
      <div class="tabs">
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'latest' }" 
          @click="switchTab('latest')"
        >
          最新文章
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'my' }" 
          @click="switchTab('my')"
        >
          我的文章
        </button>
      </div>
      
      <!-- 错误消息 -->
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      
      <!-- 最新文章 -->
      <div v-if="activeTab === 'latest'" class="articles">
        <div v-if="isLoading" class="loading">加载中...</div>
        <div v-else>
          <div class="article-list">
            <div v-for="article in latestArticles" :key="article.id" class="article-item" @click="viewArticle(article)">
              <div class="article-header">
                <h3 class="article-title">{{ article.title }}</h3>
                <div class="article-meta">
                  <span>{{ article.createdAt.split('T')[0] }}</span>
                  <span> | </span>
                  <span>{{ article.author }}</span>
                </div>
              </div>
            </div>
          </div>
          <div v-if="latestArticles.length === 0" class="empty-state">
            <p>暂无文章</p>
          </div>
        </div>
      </div>
      
      <!-- 我的文章 -->
      <div v-if="activeTab === 'my'" class="articles">
        <div v-if="isLoading" class="loading">加载中...</div>
        <div v-else>
          <div class="article-list">
            <div v-for="article in myArticles" :key="article.id" class="article-item">
              <div class="article-content" @click="viewArticle(article)">
                <div class="article-header">
                  <h3 class="article-title">{{ article.title }}</h3>
                  <div class="article-meta">
                    <span>{{ article.createdAt.split('T')[0] }}</span>
                    <span> | </span>
                    <span>{{ article.author }}</span>
                  </div>
                </div>
              </div>
              <div class="article-actions">
                <button class="edit-btn" @click.stop="editArticle(article)">编辑</button>
                <button class="delete-btn" @click.stop="deleteArticle(article)">删除</button>
              </div>
            </div>
          </div>
          <div v-if="myArticles.length === 0" class="empty-state">
            <p>暂无文章，点击"写文章"创建第一篇博客</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.personal-blog-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 1rem;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #9c27b0;
  color: white;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  box-shadow: 0 2px 4px rgba(156, 39, 176, 0.3);
}

.header h1 {
  margin: 0;
  font-size: 1.5rem;
}

.back-btn {
  background-color: #673ab7;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.back-btn:hover {
  background-color: #9c27b0;
}

.content {
  background-color: white;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.toolbar {
  margin-bottom: 1.5rem;
}

.create-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.create-btn:hover {
  background-color: #673ab7;
}

/* 标签页样式 */
.tabs {
  display: flex;
  margin-bottom: 1.5rem;
  border-bottom: 1px solid #e0e0e0;
}

.tab-btn {
  background-color: transparent;
  border: none;
  padding: 0.8rem 1.5rem;
  font-size: 1rem;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 3px solid transparent;
}

.tab-btn:hover {
  color: #9c27b0;
}

.tab-btn.active {
  color: #9c27b0;
  border-bottom-color: #9c27b0;
  font-weight: bold;
}

/* 错误消息样式 */
.error-message {
  background-color: #f8d7da;
  color: #721c24;
  padding: 1rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  border: 1px solid #f5c6cb;
}

/* 加载状态样式 */
.loading {
  text-align: center;
  padding: 2rem;
  color: #9c27b0;
  font-size: 1.1rem;
  font-weight: bold;
}

.articles {
  margin-top: 1rem;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.article-item {
  background-color: #f9f9f9;
  padding: 1.5rem;
  border-radius: 8px;
  transition: all 0.3s;
  border: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.article-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.article-content {
  flex: 1;
  cursor: pointer;
}

.article-actions {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin-left: 1rem;
}

.edit-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 0.9rem;
}

.edit-btn:hover {
  background-color: #673ab7;
}

.delete-btn {
  background-color: #f44336;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 0.9rem;
}

.delete-btn:hover {
  background-color: #d32f2f;
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.article-title {
  margin: 0;
  color: #333;
  font-size: 1.1rem;
  flex: 1;
}

.article-meta {
  margin: 0;
  color: #666;
  font-size: 0.9rem;
  white-space: nowrap;
  margin-left: 1rem;
}

.article-content-preview {
  margin: 0;
  color: #555;
  line-height: 1.5;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: #666;
  font-style: italic;
}
</style>
