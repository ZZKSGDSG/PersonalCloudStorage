<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()

const posts = ref([])
const myPosts = ref([])
const selectedPost = ref(null)
const showCreatePost = ref(false)
const newPost = ref({ title: '', content: '' })
const comments = ref([])
const newComment = ref('')
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const activeTab = ref('all') // 'all' 或 'my'
const likedPosts = ref(new Set()) // 存储用户已点赞的帖子ID
const messageTimeout = ref(null) // 消息超时定时器



// 获取帖子列表
const fetchPosts = async () => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await axios.get('/api/forum/posts')
    if (response.data.success) {
      posts.value = response.data.posts
    } else {
      setMessage('error', response.data.message || '获取帖子列表失败')
    }
  } catch (error) {
    console.error('获取帖子列表失败:', error)
    setMessage('error', error.response?.data?.message || '获取帖子列表失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 获取我的帖子
const fetchMyPosts = async () => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const author = localStorage.getItem('username') || '匿名用户'
    const response = await axios.get('/api/forum/posts')
    if (response.data.success) {
      myPosts.value = response.data.posts.filter(post => post.author === author)
    } else {
      setMessage('error', response.data.message || '获取我的帖子失败')
    }
  } catch (error) {
    console.error('获取我的帖子失败:', error)
    setMessage('error', error.response?.data?.message || '获取我的帖子失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 切换标签
const switchTab = async (tab) => {
  activeTab.value = tab
  if (tab === 'my') {
    await fetchMyPosts()
  } else {
    await fetchPosts()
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

// 获取帖子详情
const fetchPostDetails = async (postId) => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await axios.get(`/api/forum/posts/${postId}`)
    if (response.data.success) {
      selectedPost.value = response.data.post
    } else {
      setMessage('error', response.data.message || '获取帖子详情失败')
    }
  } catch (error) {
    console.error('获取帖子详情失败:', error)
    setMessage('error', error.response?.data?.message || '获取帖子详情失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 获取评论列表
const fetchComments = async (postId) => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await axios.get(`/api/forum/comments/post/${postId}`)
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

// 打开帖子详情
const openPost = async (post) => {
  // 创建帖子对象的副本，避免引用同一个对象
  selectedPost.value = { ...post }
  await fetchComments(post.id)
}

const closePost = () => {
  selectedPost.value = null
  comments.value = []
  newComment.value = ''
}

const toggleCreatePost = () => {
  showCreatePost.value = !showCreatePost.value
  if (showCreatePost.value) {
    newPost.value = { title: '', content: '' }
    errorMessage.value = ''
    successMessage.value = ''
  }
}

// 创建帖子
const createPost = async () => {
  if (!newPost.value.title || !newPost.value.content) {
    setMessage('error', '标题和内容不能为空')
    return
  }
  
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const author = localStorage.getItem('username') || '匿名用户'
    const response = await axios.post('/api/forum/posts', {
      title: newPost.value.title,
      content: newPost.value.content,
      author: author
    })
    
    if (response.data.success) {
      posts.value.unshift(response.data.post)
      newPost.value = { title: '', content: '' }
      showCreatePost.value = false
      setMessage('success', response.data.message || '帖子创建成功')
    } else {
      setMessage('error', response.data.message || '帖子创建失败')
    }
  } catch (error) {
    console.error('创建帖子失败:', error)
    setMessage('error', error.response?.data?.message || '帖子创建失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

// 点赞帖子
const likePost = async (postId) => {
  try {
    let response
    if (likedPosts.value.has(postId)) {
      // 取消点赞
      response = await axios.post(`/api/forum/posts/${postId}/unlike`)
      if (response.data.success) {
        // 更新本地帖子的点赞数
        const post = posts.value.find(p => p.id === postId)
        if (post && post.likesCount > 0) {
          post.likesCount -= 1
        }
        if (selectedPost.value && selectedPost.value.id === postId && selectedPost.value.likesCount > 0) {
          selectedPost.value.likesCount -= 1
        }
        // 从已点赞集合中移除
        likedPosts.value.delete(postId)
        setMessage('success', '取消点赞成功')
      } else {
        setMessage('error', response.data.message || '取消点赞失败')
      }
    } else {
      // 点赞
      response = await axios.post(`/api/forum/posts/${postId}/like`)
      if (response.data.success) {
        // 更新本地帖子的点赞数
        const post = posts.value.find(p => p.id === postId)
        if (post) {
          post.likesCount += 1
        }
        if (selectedPost.value && selectedPost.value.id === postId) {
          selectedPost.value.likesCount += 1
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
  
  if (!selectedPost.value) return
  
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const author = localStorage.getItem('username') || '匿名用户'
    const response = await axios.post('/api/forum/comments', {
      postId: selectedPost.value.id,
      content: newComment.value,
      author: author
    })
    
    if (response.data.success) {
      comments.value.unshift(response.data.comment)
      newComment.value = ''
      // 更新本地帖子的评论数
      const post = posts.value.find(p => p.id === selectedPost.value.id)
      if (post) {
        post.commentsCount += 1
      }
      if (selectedPost.value) {
        selectedPost.value.commentsCount += 1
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

// 组件加载时获取帖子列表
onMounted(() => {
  fetchPosts()
})
</script>

<template>
  <div class="forum-container">
    <header class="header">
      <div class="header-left">
        <h1>💬 论坛交流</h1>
      </div>
      <div class="header-right">
        <button class="create-btn" @click="toggleCreatePost">发布新帖子</button>
      </div>
    </header>
    
    <div class="main-content">
      <!-- 错误消息 -->
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      <!-- 成功消息 -->
      <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
      
      <!-- 创建帖子表单 -->
      <section v-if="showCreatePost" class="create-post-section">
        <h2>发布新帖子</h2>
        <div class="create-post-form">
          <div class="form-group">
            <label for="title">标题</label>
            <input 
              type="text" 
              id="title" 
              v-model="newPost.title" 
              placeholder="请输入帖子标题" 
              required
            >
          </div>
          <div class="form-group">
            <label for="content">内容</label>
            <textarea 
              id="content" 
              v-model="newPost.content" 
              placeholder="请输入帖子内容" 
              rows="8" 
              required
            ></textarea>
          </div>
          <div class="form-actions">
            <button class="cancel-btn" @click="toggleCreatePost" :disabled="isLoading">取消</button>
            <button class="submit-btn" @click="createPost" :disabled="isLoading">
              {{ isLoading ? '发布中...' : '发布' }}
            </button>
          </div>
        </div>
      </section>
      
      <!-- 帖子列表 -->
      <section v-if="!selectedPost && !showCreatePost" class="posts-list">
        <div class="tabs">
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'all' }"
            @click="switchTab('all')"
            :disabled="isLoading"
          >
            全部帖子
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'my' }"
            @click="switchTab('my')"
            :disabled="isLoading"
          >
            我的发布
          </button>
        </div>
        <h2>{{ activeTab === 'all' ? '论坛帖子' : '我的发布' }}</h2>
        <div v-if="isLoading" class="loading">加载中...</div>
        <div v-else-if="(activeTab === 'all' && posts.length === 0) || (activeTab === 'my' && myPosts.length === 0)" class="empty-state">
          {{ activeTab === 'all' ? '暂无帖子，快来发布第一条帖子吧！' : '您还没有发布过帖子，快来发布第一条帖子吧！' }}
        </div>
        <div v-else class="posts-container">
          <div 
            v-for="post in (activeTab === 'all' ? posts : myPosts)" 
            :key="post.id" 
            class="post-card"
            @click="openPost(post)"
          >
            <div class="post-header">
              <h3 class="post-title">{{ post.title }}</h3>
              <div class="post-meta">
                <span class="author">{{ post.author }}</span>
                <span class="date">{{ post.createdAt.split('T')[0] }}</span>
              </div>
            </div>
            <div class="post-preview">
              {{ post.content.substring(0, 100) }}...
            </div>
            <div class="post-stats">
              <span class="stat-item">💬 {{ post.commentsCount }} 评论</span>
              <span class="stat-item" @click.stop="likePost(post.id)">
                <span :class="{ 'liked': likedPosts.has(post.id) }">
                  {{ likedPosts.has(post.id) ? '💔' : '❤️' }}
                </span> {{ post.likesCount }} 点赞
              </span>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 帖子详情 -->
      <section v-if="selectedPost" class="post-detail">
        <button class="close-btn" @click="closePost">× 关闭</button>
        <div class="post-content">
          <h2>{{ selectedPost.title }}</h2>
          <div class="post-meta">
            <span class="author">{{ selectedPost.author }}</span>
            <span class="date">{{ selectedPost.createdAt.split('T')[0] }}</span>
          </div>
          <div class="post-body">
            {{ selectedPost.content }}
          </div>
          <div class="post-actions">
            <button class="like-btn" @click="likePost(selectedPost.id)" :class="{ liked: likedPosts.has(selectedPost.id) }">
              {{ likedPosts.has(selectedPost.id) ? '💔' : '❤️' }} {{ likedPosts.has(selectedPost.id) ? '取消点赞' : '点赞' }} ({{ selectedPost.likesCount }})
            </button>
            <button class="comment-btn">
              💬 评论 ({{ selectedPost.commentsCount }})
            </button>
          </div>
          
          <div class="comments-section">
            <h3>评论 ({{ selectedPost.commentsCount }})</h3>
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
      </section>
    </div>
  </div>
</template>

<style scoped>
.forum-container {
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

.create-post-section {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.create-post-section h2 {
  color: #333;
  margin-bottom: 2rem;
  font-size: 1.8rem;
}

.create-post-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  color: #333;
  font-weight: bold;
  font-size: 0.9rem;
}

.form-group input,
.form-group textarea {
  padding: 0.8rem;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 2px rgba(156, 39, 176, 0.1);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
}

.cancel-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn:hover {
  background-color: #e0e0e0;
}

.submit-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #673ab7;
}

/* 标签切换 */
.tabs {
  display: flex;
  gap: 1rem;
  margin-bottom: 2rem;
  border-bottom: 1px solid #e0e0e0;
}

.tab-btn {
  background-color: transparent;
  color: #666;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px 4px 0 0;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 1rem;
  border-bottom: 3px solid transparent;
}

.tab-btn:hover:not(:disabled) {
  color: #9c27b0;
  border-bottom-color: #9c27b0;
}

.tab-btn.active {
  color: #9c27b0;
  border-bottom-color: #9c27b0;
  font-weight: bold;
}

.tab-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.posts-list h2 {
  color: #333;
  margin-bottom: 2rem;
  font-size: 1.8rem;
}

.posts-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  width: 100%;
  box-sizing: border-box;
}

.post-card {
  background-color: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e0e0e0;
  width: 100%;
  box-sizing: border-box;
  margin: 0 auto;
  max-width: 100%;
  position: relative;
  overflow: hidden;
}

.post-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #9c27b0, #e040fb);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.post-card:hover::before {
  opacity: 1;
}

.post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(156, 39, 176, 0.3);
  border-color: #9c27b0;
}

.post-header {
  margin-bottom: 1rem;
}

.post-title {
  margin: 0 0 0.5rem 0;
  color: #222;
  font-size: 1.3rem;
  line-height: 1.4;
  font-weight: bold;
}

.post-meta {
  display: flex;
  gap: 1rem;
  color: #555;
  font-size: 0.8rem;
  font-weight: 500;
}

.post-preview {
  color: #444;
  line-height: 1.6;
  margin-bottom: 1rem;
  font-weight: 500;
}

.post-stats {
  display: flex;
  gap: 1.5rem;
  color: #555;
  font-size: 0.9rem;
  padding-top: 1rem;
  border-top: 1px solid #f0f0f0;
  font-weight: 500;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-item:hover {
  color: #9c27b0;
}

/* 点赞状态 */
.stat-item .liked {
  color: #ff4757;
}

/* 点赞按钮样式 */
.like-btn.liked {
  background-color: #ffe6e6;
  color: #ff4757;
  border-color: #ff4757;
}

.like-btn.liked:hover {
  background-color: #ffd6d6;
}

.post-detail {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: relative;
}

.close-btn {
  background-color: transparent;
  color: #666;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  position: absolute;
  top: 1rem;
  right: 1rem;
  padding: 0;
}

.close-btn:hover {
  color: #333;
}

.post-content {
  max-width: 800px;
  margin: 0 auto;
}

.post-content h2 {
  color: #333;
  margin-top: 0;
  font-size: 1.8rem;
  line-height: 1.4;
}

.post-body {
  margin: 2rem 0;
  line-height: 1.8;
  color: #333;
}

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
</style>