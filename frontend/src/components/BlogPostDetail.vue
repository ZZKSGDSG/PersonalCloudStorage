<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

const router = useRouter()
const route = useRoute()

const blogPost = ref(null)
const categories = ref([])
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const messageTimeout = ref(null)
const comments = ref([])
const newComment = ref('')
const likedPosts = ref(new Set()) // 存储用户已点赞的文章ID

const navigateToHome = () => {
  router.push({ name: 'home' })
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

// 根据分类ID获取分类名称
const getCategoryName = (categoryId) => {
  const category = categories.value.find(cat => cat.id === categoryId)
  return category ? category.name : '未知分类'
}

// 获取博客文章详情
const fetchBlogPostDetail = async () => {
  const id = route.params.id
  if (!id) {
    setMessage('error', '文章ID不存在')
    return
  }
  
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await axios.get(`/api/blog/posts/${id}`)
    if (response.data.success) {
      blogPost.value = response.data.blogPost
    } else {
      setMessage('error', response.data.message || '获取文章详情失败')
    }
  } catch (error) {
    console.error('获取文章详情失败:', error)
    setMessage('error', error.response?.data?.message || '获取文章详情失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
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

// 返回博客首页
const backToBlogHome = () => {
  router.push({ name: 'personalBlog' })
}



// 应用代码高亮
const applyCodeHighlighting = () => {
  nextTick(() => {
    const codeBlocks = document.querySelectorAll('pre code')
    codeBlocks.forEach(block => {
      hljs.highlightElement(block)
    })
  })
}

// 获取评论列表
const fetchComments = async (postId) => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await axios.get(`/api/blog/comments/post/${postId}`)
    if (response.data.success) {
      comments.value = response.data.comments
    } else {
      setMessage('error', response.data.message || '获取评论列表失败')
    }
  } catch (error) {
    console.error('获取评论列表失败:', error)
    setMessage('error', error.response?.data?.message || '获取评论列表失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 检查用户是否已点赞
const checkUserLike = async (postId) => {
  try {
    const userName = localStorage.getItem('username') || '匿名用户'
    const response = await axios.get(`/api/blog/likes/check/${postId}/${userName}`)
    if (response.data.success) {
      if (response.data.hasLiked) {
        likedPosts.value.add(postId)
      }
    }
  } catch (error) {
    console.error('检查点赞状态失败:', error)
  }
}

// 点赞文章
const likePost = async (postId) => {
  try {
    const userName = localStorage.getItem('username') || '匿名用户'
    let response
    if (likedPosts.value.has(postId)) {
      // 取消点赞
      response = await axios.post(`/api/blog/likes/${postId}/unlike`, { userName })
      if (response.data.success) {
        // 更新本地文章的点赞数
        if (blogPost.value && blogPost.value.likesCount > 0) {
          blogPost.value.likesCount -= 1
        }
        // 从已点赞集合中移除
        likedPosts.value.delete(postId)
        setMessage('success', '取消点赞成功')
      } else {
        setMessage('error', response.data.message || '取消点赞失败')
      }
    } else {
      // 点赞
      response = await axios.post(`/api/blog/likes/${postId}/like`, { userName })
      if (response.data.success) {
        // 更新本地文章的点赞数
        if (blogPost.value) {
          blogPost.value.likesCount += 1
        }
        // 添加到已点赞集合
        likedPosts.value.add(postId)
        setMessage('success', '点赞成功')
      } else {
        setMessage('error', response.data.message || '点赞失败')
      }
    }
  } catch (error) {
    console.error('点赞操作失败:', error)
    setMessage('error', error.response?.data?.message || '点赞操作失败，请稍后重试')
  }
}

// 发表评论
const submitComment = async () => {
  if (!newComment.value.trim()) {
    setMessage('error', '评论内容不能为空')
    return
  }
  
  if (!blogPost.value) return
  
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const author = localStorage.getItem('username') || '匿名用户'
    const response = await axios.post('/api/blog/comments', {
      blogPostId: blogPost.value.id,
      content: newComment.value,
      author: author
    })
    
    if (response.data.success) {
      comments.value.unshift(response.data.comment)
      newComment.value = ''
      // 更新本地文章的评论数
      if (blogPost.value) {
        blogPost.value.commentsCount += 1
      }
      setMessage('success', '评论发表成功')
    } else {
      setMessage('error', response.data.message || '评论发表失败')
    }
  } catch (error) {
    console.error('发表评论失败:', error)
    setMessage('error', error.response?.data?.message || '评论发表失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 组件加载时获取文章详情和分类列表
onMounted(async () => {
  await fetchCategories()
  await fetchBlogPostDetail()
  
  // 获取评论列表和检查点赞状态
  if (blogPost.value) {
    await fetchComments(blogPost.value.id)
    await checkUserLike(blogPost.value.id)
  }
  
  // 应用代码高亮
  applyCodeHighlighting()
})
</script>

<template>
  <div class="blog-post-detail-container">
    <header class="header">
      <div class="header-left">
        <button class="back-btn" @click="backToBlogHome">← 返回博客首页</button>
        <h1>📝 文章详情</h1>
      </div>
    </header>
    
    <div class="main-content">
      <!-- 错误消息 -->
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      <!-- 成功消息 -->
      <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
      
      <div v-if="isLoading" class="loading">加载中...</div>
      <div v-else-if="!blogPost" class="empty-state">
        文章不存在或已被删除
      </div>
      <div v-else class="blog-post-content">
        <div class="blog-post-header">
          <h2 class="blog-post-title">{{ blogPost.title }}</h2>
          <div class="blog-post-meta">
            <span class="category">{{ getCategoryName(blogPost.categoryId) }}</span>
            <span class="date">{{ blogPost.createdAt.split('T')[0] }}</span>
          </div>
          <div class="blog-post-tags">
            <!-- 暂时不显示标签，因为后端API没有返回标签信息 -->
          </div>
        </div>
        <div class="blog-post-body">
          <div v-html="blogPost.content"></div>
        </div>
        <div class="blog-post-actions">
          <button class="like-btn" @click="likePost(blogPost.id)" :class="{ liked: likedPosts.has(blogPost.id) }">
            {{ likedPosts.has(blogPost.id) ? '💔' : '❤️' }} {{ likedPosts.has(blogPost.id) ? '取消点赞' : '点赞' }} ({{ blogPost.likesCount || 0 }})
          </button>
          <button class="comment-btn">
            💬 评论 ({{ blogPost.commentsCount || 0 }})
          </button>
        </div>
        
        <div class="comments-section">
          <h3>评论 ({{ blogPost.commentsCount || 0 }})</h3>
          <div v-if="isLoading" class="loading">加载中...</div>
          <div v-else-if="comments.length === 0" class="empty-state">
            暂无评论，快来发表第一条评论吧！
          </div>
          <div v-else class="comments-list">
            <div 
              v-for="comment in comments" 
              :key="comment.id" 
              class="comment-item"
            >
              <div class="comment-header">
                <span class="comment-author">{{ comment.author }}</span>
                <span class="comment-date">{{ comment.createdAt.split('T')[0] }}</span>
              </div>
              <div class="comment-content">
                {{ comment.content }}
              </div>
            </div>
          </div>
          <div class="add-comment">
            <textarea 
              v-model="newComment" 
              placeholder="写下你的评论..." 
              rows="3"
            ></textarea>
            <button 
              class="submit-comment-btn" 
              @click="submitComment" 
              :disabled="isLoading"
            >
              {{ isLoading ? '提交中...' : '提交评论' }}
            </button>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
.blog-post-detail-container {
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
  color: #9c27b0;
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
  color: #9c27b0;
}

.header h1 {
  margin: 0;
  font-size: 1.5rem;
}

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 800px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

.blog-post-content {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(156, 39, 176, 0.3);
  border: 1px solid rgba(156, 39, 176, 0.2);
}

.blog-post-header {
  margin-bottom: 2rem;
  padding-bottom: 2rem;
  border-bottom: 2px solid rgba(156, 39, 176, 0.2);
}

.blog-post-title {
  color: #333;
  margin: 0 0 1rem 0;
  font-size: 2rem;
  line-height: 1.4;
}

.blog-post-meta {
  display: flex;
  gap: 1rem;
  color: #666;
  font-size: 0.9rem;
  margin-bottom: 1rem;
}

.blog-post-meta .category {
  background-color: #9c27b0;
  color: white;
  padding: 0.3rem 0.8rem;
  border-radius: 15px;
  font-size: 0.8rem;
}

.blog-post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: 1rem;
}

.tag-item {
  background-color: #f0f0f0;
  color: #666;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.8rem;
}

.blog-post-body {
  line-height: 1.8;
  color: #333;
  margin-bottom: 2rem;
}

.blog-post-body h1, h2, h3, h4, h5, h6 {
  margin-top: 2rem;
  margin-bottom: 1rem;
  color: #333;
}

.blog-post-body p {
  margin-bottom: 1rem;
}

.blog-post-body img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 1rem 0;
}

.blog-post-body ul, ol {
  margin-bottom: 1rem;
  padding-left: 2rem;
}

.blog-post-body li {
  margin-bottom: 0.5rem;
}

.blog-post-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 2rem;
  border-top: 2px solid rgba(156, 39, 176, 0.2);
}

.edit-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.edit-btn:hover {
  background-color: #7b1fa2;
}

/* 点赞和评论功能样式 */
.post-actions {
  display: flex;
  gap: 1rem;
  margin: 2rem 0;
  padding: 1.5rem 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
}

.like-btn,
.comment-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.like-btn:hover,
.comment-btn:hover {
  background-color: #e0e0e0;
}

/* 点赞状态 */
.like-btn.liked {
  background-color: #ffe6e6;
  color: #ff4757;
  border-color: #ff4757;
}

.like-btn.liked:hover {
  background-color: #ffd6d6;
}

.comments-section {
  margin-top: 3rem;
}

.comments-section h3 {
  color: #333;
  margin-bottom: 1.5rem;
  font-size: 1.3rem;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.comment-item {
  padding: 1.5rem;
  background-color: #f9f9f9;
  border-radius: 6px;
  border-left: 3px solid #9c27b0;
}

.comment-header {
  display: flex;
  gap: 1rem;
  color: #666;
  font-size: 0.8rem;
  margin-bottom: 0.5rem;
}

.comment-content {
  color: #333;
  line-height: 1.6;
}

.add-comment {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.add-comment textarea {
  padding: 0.8rem;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 1rem;
  resize: vertical;
  min-height: 100px;
  transition: border-color 0.3s;
}

.add-comment textarea:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 2px rgba(156, 39, 176, 0.1);
}

.submit-comment-btn {
  align-self: flex-end;
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.submit-comment-btn:hover {
  background-color: #673ab7;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 1rem;
  }
  
  .blog-post-content {
    padding: 1.5rem;
  }
  
  .blog-post-title {
    font-size: 1.5rem;
  }
  
  .post-actions {
    flex-direction: column;
  }
  
  .like-btn,
  .comment-btn {
    width: 100%;
    justify-content: center;
  }
  
  .submit-comment-btn {
    align-self: stretch;
  }
}
</style>
