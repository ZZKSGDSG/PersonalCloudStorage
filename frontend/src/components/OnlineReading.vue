<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()

const books = ref([])
const selectedBook = ref(null)
const showUploadForm = ref(false)
const uploadForm = ref({
  title: '',
  author: '',
  file: null
})

// 从localStorage获取当前登录用户信息
const currentUser = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : null
})

// 获取用户ID
const userId = computed(() => {
  return currentUser.value ? currentUser.value.id : 1 // 默认值为1
})

// 获取用户名
const username = computed(() => {
  return currentUser.value ? currentUser.value.username : 'zzk' // 默认值为zzk
})
const currentPage = ref(1)
const totalPages = ref(1)
const showPageList = ref(false)
const fontSize = ref(16) // 默认字体大小
const theme = ref('light') // 默认主题

// 页码列表
const pages = ref([])

// 获取用户书籍列表
const fetchBooks = async () => {
  try {
    const response = await axios.get(`/api/books?userId=${userId.value}`)
    books.value = response.data
  } catch (error) {
    console.error('获取书籍列表失败:', error)
  }
}

// 上传书籍
const uploadBook = async () => {
  try {
    console.log('开始上传书籍')
    console.log('表单数据:', uploadForm.value)
    
    const formData = new FormData()
    formData.append('title', uploadForm.value.title)
    formData.append('author', uploadForm.value.author)
    formData.append('userId', userId.value.toString()) // 确保userId是一个字符串
    formData.append('username', username.value) // 传递用户名
    formData.append('file', uploadForm.value.file)
    
    console.log('FormData创建成功，准备发送请求')
    
    const response = await axios.post('/api/books', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress: (progressEvent) => {
        const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        console.log('上传进度:', percentCompleted, '%')
      }
    })
    
    console.log('上传成功，响应数据:', response.data)
    
    // 添加新书籍到列表
    if (response.data.book) {
      books.value.push(response.data.book)
      console.log('书籍添加到列表成功')
    } else if (response.data.error) {
      console.error('上传失败:', response.data.error)
    }
    // 重置表单
    uploadForm.value = {
      title: '',
      author: '',
      file: null
    }
    showUploadForm.value = false
    console.log('表单重置成功')
  } catch (error) {
    console.error('上传书籍失败:', error)
    if (error.response) {
      console.error('错误状态:', error.response.status)
      console.error('错误数据:', error.response.data)
      console.error('错误头:', error.response.headers)
    } else if (error.request) {
      console.error('请求发送但没有收到响应:', error.request)
    } else {
      console.error('请求配置错误:', error.message)
    }
  }
}

const bookContent = ref('')

const openBook = async (book) => {
  selectedBook.value = book
  currentPage.value = 1
  // 获取书籍内容（第一页）
  await loadPage(1)
}

const loadPage = async (page) => {
  if (!selectedBook.value) return
  
  try {
    const response = await axios.get(`/api/books/content/${selectedBook.value.id}/page/${page}`)
    bookContent.value = response.data.content
    currentPage.value = response.data.currentPage
    totalPages.value = response.data.totalPages
    
    // 生成页码列表
    generatePageList()
  } catch (error) {
    console.error('获取书籍内容失败:', error)
    if (error.response) {
      console.error('错误状态:', error.response.status)
      console.error('错误数据:', error.response.data)
      console.error('错误头:', error.response.headers)
    } else if (error.request) {
      console.error('请求发送但没有收到响应:', error.request)
    } else {
      console.error('请求配置错误:', error.message)
    }
    bookContent.value = '无法加载书籍内容'
  }
}

const generatePageList = () => {
  pages.value = []
  for (let i = 1; i <= totalPages.value; i++) {
    pages.value.push(i)
  }
}

const closeBook = async () => {
  // 保存阅读进度
  if (selectedBook.value) {
    try {
      await axios.put(`/api/books/${selectedBook.value.id}`, selectedBook.value)
    } catch (error) {
      console.error('更新阅读进度失败:', error)
    }
  }
  selectedBook.value = null
}

const handleFileChange = (event) => {
  uploadForm.value.file = event.target.files[0]
}

// 删除书籍
const deleteBook = async (bookId) => {
  if (confirm('确定要删除这本书吗？')) {
    try {
      await axios.delete(`/api/books/${bookId}`)
      // 从列表中移除
      books.value = books.value.filter(book => book.id !== bookId)
    } catch (error) {
      console.error('删除书籍失败:', error)
    }
  }
}

// 切换到上一页
const previousPage = async () => {
  if (currentPage.value > 1) {
    await loadPage(currentPage.value - 1)
  }
}

// 切换到下一页
const nextPage = async () => {
  if (currentPage.value < totalPages.value) {
    await loadPage(currentPage.value + 1)
  }
}

// 选择页码
const selectPage = async (page) => {
  await loadPage(page)
  showPageList.value = false
}

// 减小字体大小
const decreaseFontSize = () => {
  if (fontSize.value > 12) {
    fontSize.value--
  }
}

// 增大字体大小
const increaseFontSize = () => {
  if (fontSize.value < 24) {
    fontSize.value++
  }
}

// 切换主题
const changeTheme = (newTheme) => {
  theme.value = newTheme
}

// 组件挂载时获取书籍列表
onMounted(() => {
  fetchBooks()
})
</script>

<template>
  <div class="online-reading-container">
    <header class="header">
      <div class="header-left">
        <h1>📚 在线阅读</h1>
      </div>
      <div class="header-right">
        <button class="upload-btn" @click="showUploadForm = !showUploadForm">
          {{ showUploadForm ? '取消上传' : '上传书籍' }}
        </button>
      </div>
    </header>
    
    <div class="main-content">
      <!-- 上传表单 -->
      <section v-if="showUploadForm" class="upload-form">
        <h2>上传书籍</h2>
        <form @submit.prevent="uploadBook">
          <div class="form-group">
            <label for="title">书名</label>
            <input 
              type="text" 
              id="title" 
              v-model="uploadForm.title" 
              required 
              placeholder="请输入书名"
            >
          </div>
          <div class="form-group">
            <label for="author">作者</label>
            <input 
              type="text" 
              id="author" 
              v-model="uploadForm.author" 
              required 
              placeholder="请输入作者"
            >
          </div>
          <div class="form-group">
            <label for="file">选择文件</label>
            <input 
              type="file" 
              id="file" 
              @change="handleFileChange" 
              required
            >
          </div>
          <div class="form-actions">
            <button type="submit" class="submit-btn">上传</button>
            <button type="button" class="cancel-btn" @click="showUploadForm = false">取消</button>
          </div>
        </form>
      </section>
      
      <!-- 书籍列表 -->
      <section v-else-if="!selectedBook" class="book-list">
        <h2>我的书架</h2>
        <div class="book-grid">
          <div 
            v-for="book in books" 
            :key="book.id" 
            class="book-card"
          >
            <div class="book-info" @click="openBook(book)">
              <h3 class="book-title">{{ book.title }}</h3>
              <p class="book-author">{{ book.author }}</p>
            </div>
            <button 
              class="delete-btn" 
              @click.stop="deleteBook(book.id)"
              title="删除书籍"
            >
              ×
            </button>
          </div>
        </div>
      </section>
      
      <section v-else class="reading-view" :class="theme">
        <div class="reading-header">
          <button class="close-btn" @click="closeBook">× 关闭</button>
          <h2>{{ selectedBook.title }}</h2>
          <p class="book-author">{{ selectedBook.author }}</p>
        </div>
        
        <div class="reading-content">
          <div class="book-navigation">
            <button class="nav-btn" @click="previousPage">上一页</button>
            <div class="chapter-control">
              <button class="chapter-select-btn" @click="showPageList = !showPageList">
                第 {{ currentPage }} 页 / 共 {{ totalPages }} 页
              </button>
              <div v-if="showPageList" class="chapter-list">
                <div 
                  v-for="page in pages" 
                  :key="page"
                  class="chapter-item"
                  :class="{ active: page === currentPage }"
                  @click="selectPage(page)"
                >
                  第 {{ page }} 页
                </div>
              </div>
            </div>
            <button class="nav-btn" @click="nextPage">下一页</button>
          </div>
          
          <div class="content-text" :style="{ fontSize: fontSize + 'px' }">
            <h3>{{ selectedBook?.title }}</h3>
            <div v-if="bookContent" v-html="bookContent"></div>
            <div v-else>加载中...</div>
          </div>
          
          <div class="reading-controls">
            <div class="font-size-control">
              <button class="control-btn" @click="decreaseFontSize">A-</button>
              <span>字体大小: {{ fontSize }}px</span>
              <button class="control-btn" @click="increaseFontSize">A+</button>
            </div>
            <div class="theme-control">
              <span>主题：</span>
              <button 
                class="theme-btn light" 
                :class="{ active: theme === 'light' }"
                @click="changeTheme('light')"
              >
                浅色
              </button>
              <button 
                class="theme-btn sepia" 
                :class="{ active: theme === 'sepia' }"
                @click="changeTheme('sepia')"
              >
                护眼
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.online-reading-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f5f5;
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

.upload-btn {
  background-color: #673ab7;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.upload-btn:hover {
  background-color: #9c27b0;
}

/* 上传表单样式 */
.upload-form {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.upload-form h2 {
  color: #333;
  margin-bottom: 1.5rem;
  font-size: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #555;
  font-weight: 500;
}

.form-group input[type="text"] {
  width: 100%;
  padding: 0.8rem;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-group input[type="text"]:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 2px rgba(156, 39, 176, 0.1);
}

.form-group input[type="file"] {
  width: 100%;
  padding: 0.8rem;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  background-color: #f9f9f9;
  transition: border-color 0.3s;
}

.form-group input[type="file"]:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 2px rgba(156, 39, 176, 0.1);
}

.form-actions {
  display: flex;
  gap: 1rem;
  margin-top: 2rem;
}

.submit-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #7b1fa2;
}

.cancel-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s;
}

.cancel-btn:hover {
  background-color: #e0e0e0;
}

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.book-list h2 {
  color: #333;
  margin-bottom: 2rem;
  font-size: 1.8rem;
}

.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 2rem;
}

.book-card {
  background-color: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e0e0e0;
  position: relative;
  overflow: hidden;
}

.book-card::before {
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

.book-card:hover::before {
  opacity: 1;
}

.book-card {
  position: relative;
}

.book-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(156, 39, 176, 0.3);
  border-color: #9c27b0;
}

.book-info {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  cursor: pointer;
}

.delete-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: rgba(255, 0, 0, 0.1);
  color: #ff4444;
  border: none;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  font-size: 1.2rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  z-index: 10;
}

.delete-btn:hover {
  background-color: #ff4444;
  color: white;
  transform: scale(1.1);
}

.book-title {
  margin: 0;
  color: #222;
  font-size: 1.2rem;
  line-height: 1.4;
  font-weight: bold;
}

.book-author {
  margin: 0;
  color: #555;
  font-size: 0.9rem;
  font-weight: 500;
}

.progress-bar {
  height: 8px;
  background-color: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.progress {
  height: 100%;
  background-color: #9c27b0;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 0.8rem;
  color: #555;
  text-align: right;
  font-weight: 500;
}

.reading-view {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  min-height: 600px;
}

.reading-header {
  background-color: #f9f9f9;
  padding: 1.5rem 2rem;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.close-btn {
  background-color: transparent;
  color: #666;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  align-self: flex-end;
  padding: 0;
  margin-bottom: -1rem;
}

.close-btn:hover {
  color: #333;
}

.reading-header h2 {
  margin: 0;
  color: #333;
  font-size: 1.5rem;
}

.reading-content {
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.book-navigation {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid #e0e0e0;
  position: relative;
}

.nav-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.nav-btn:hover {
  background-color: #e0e0e0;
}

.chapter-control {
  position: relative;
  display: inline-block;
}

.chapter-select-btn {
  background-color: #f9f9f9;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
  min-width: 150px;
  text-align: center;
}

.chapter-select-btn:hover {
  background-color: #f0f0f0;
}

.chapter-list {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background-color: white;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  z-index: 100;
  max-height: 300px;
  overflow-y: auto;
  margin-top: 5px;
}

.chapter-item {
  padding: 0.8rem 1rem;
  cursor: pointer;
  transition: background-color 0.3s;
  border-bottom: 1px solid #f0f0f0;
}

.chapter-item:last-child {
  border-bottom: none;
}

.chapter-item:hover {
  background-color: #f5f5f5;
}

.chapter-item.active {
  background-color: #f3e5f5;
  color: #9c27b0;
  font-weight: 500;
}

.content-text {
  flex: 1;
  line-height: 1.8;
  color: #333;
}

.content-text h3 {
  color: #9c27b0;
  margin-top: 0;
  font-size: 1.3rem;
}

.content-text p {
  margin-bottom: 1.5rem;
}

.content-text ul {
  margin-bottom: 1.5rem;
  padding-left: 1.5rem;
}

.content-text li {
  margin-bottom: 0.5rem;
}

.reading-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
  border-top: 1px solid #e0e0e0;
}

.font-size-control {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.control-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.3rem 0.6rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.control-btn:hover {
  background-color: #e0e0e0;
}

.theme-control {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.theme-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.3rem 0.6rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.theme-btn:hover {
  background-color: #e0e0e0;
}

.theme-btn.light {
  background-color: white;
}

.theme-btn.sepia {
  background-color: #f4ecd8;
}

.theme-btn.active {
  border: 2px solid #9c27b0;
  font-weight: 500;
}

/* 主题样式 */
.reading-view.light {
  background-color: white;
  color: #333;
}

.reading-view.sepia {
  background-color: #f4ecd8;
  color: #5c4b37;
}

.reading-view.sepia .reading-header {
  background-color: #f0e6d2;
  border-bottom-color: #e6d7b8;
}

.reading-view.sepia .book-navigation {
  border-bottom-color: #e6d7b8;
}

.reading-view.sepia .nav-btn {
  background-color: #e6d7b8;
  color: #5c4b37;
  border-color: #d7c8a8;
}

.reading-view.sepia .nav-btn:hover {
  background-color: #d7c8a8;
}

.reading-view.sepia .chapter-select-btn {
  background-color: #e6d7b8;
  color: #5c4b37;
  border-color: #d7c8a8;
}

.reading-view.sepia .chapter-select-btn:hover {
  background-color: #d7c8a8;
}

.reading-view.sepia .chapter-list {
  background-color: #f4ecd8;
  border-color: #e6d7b8;
  box-shadow: 0 2px 8px rgba(92, 75, 55, 0.2);
}

.reading-view.sepia .chapter-item {
  border-bottom-color: #e6d7b8;
  color: #5c4b37;
}

.reading-view.sepia .chapter-item:hover {
  background-color: #e6d7b8;
}

.reading-view.sepia .chapter-item.active {
  background-color: #d7c8a8;
  color: #5c4b37;
}

.reading-view.sepia .reading-controls {
  border-top-color: #e6d7b8;
}

.reading-view.sepia .control-btn {
  background-color: #e6d7b8;
  color: #5c4b37;
  border-color: #d7c8a8;
}

.reading-view.sepia .control-btn:hover {
  background-color: #d7c8a8;
}
</style>