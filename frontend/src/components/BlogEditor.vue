<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'
import Quill from 'quill'
import 'quill/dist/quill.snow.css'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

const router = useRouter()
const route = useRoute()

// 从登录状态获取用户名，实际项目中应该从store或localStorage获取
const userName = ref('zzk') // 模拟登录用户

const blogPostId = ref(route.params.id)
const isEditing = ref(!!blogPostId.value)
const title = ref('')
const summary = ref('')
const content = ref('')
const selectedCategoryId = ref(null)
const selectedTagIds = ref(new Set())
const categories = ref([])
const tags = ref([])
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const messageTimeout = ref(null)
const quillEditor = ref(null)
const quillInstance = ref(null)

const navigateToHome = () => {
  router.push({ name: 'home' })
}

// 初始化富文本编辑器
const initQuillEditor = () => {
  nextTick(() => {
    if (!quillEditor.value) return
    
    quillInstance.value = new Quill(quillEditor.value, {
      theme: 'snow',
      modules: {
        toolbar: [
          ['bold', 'italic', 'underline', 'strike'],
          ['blockquote', 'code-block'],
          [{ 'header': 1 }, { 'header': 2 }],
          [{ 'list': 'ordered' }, { 'list': 'bullet' }],
          [{ 'script': 'sub' }, { 'script': 'super' }],
          [{ 'indent': '-1' }, { 'indent': '+1' }],
          [{ 'direction': 'rtl' }],
          [{ 'size': ['small', false, 'large', 'huge'] }],
          [{ 'header': [1, 2, 3, 4, 5, 6, false] }],
          [{ 'color': [] }, { 'background': [] }],
          [{ 'font': [] }],
          [{ 'align': [] }],
          ['clean'],
          ['link', 'image', 'video']
        ]
      },
      placeholder: '请输入文章内容...'
    })
    
    // 监听内容变化
    quillInstance.value.on('text-change', () => {
      content.value = quillInstance.value.root.innerHTML
      // 应用代码高亮
      highlightCodeBlocks()
    })
    
    // 初始化时也应用代码高亮
    highlightCodeBlocks()
    
    // 代码高亮函数
    function highlightCodeBlocks() {
      nextTick(() => {
        const codeBlocks = quillEditor.value.querySelectorAll('pre.ql-code-block code')
        codeBlocks.forEach(block => {
          hljs.highlightElement(block)
        })
      })
    }
    
    // 如果是编辑模式，设置编辑器内容
    if (isEditing.value && content.value) {
      // 使用Quill的API设置内容，而不是直接操作innerHTML
      quillInstance.value.clipboard.dangerouslyPasteHTML(content.value)
    }
  })
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const response = await axios.get('/api/blog/categories')
    if (response.data.success) {
      categories.value = response.data.categories
      // 如果是新建文章，默认选择第一个分类
      if (!isEditing.value && categories.value.length > 0) {
        selectedCategoryId.value = categories.value[0].id
      }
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

// 获取博客文章详情（编辑模式）
const fetchBlogPostDetail = async () => {
  if (!blogPostId.value) return
  
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await axios.get(`/api/blog/posts/${blogPostId.value}`)
    if (response.data.success) {
      const blogPost = response.data.blogPost
      title.value = blogPost.title
      summary.value = blogPost.summary
      content.value = blogPost.content
      selectedCategoryId.value = blogPost.category.id
      
      // 设置选中的标签
      if (blogPost.tags) {
        selectedTagIds.value = new Set(blogPost.tags.map(tag => tag.id))
      }
      
      // 初始化富文本编辑器内容
      initQuillEditor()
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

// 保存博客文章
const saveBlogPost = async () => {
  // 验证表单
  if (!title.value || !title.value.trim()) {
    setMessage('error', '标题不能为空')
    return
  }
  
  if (!content.value || !content.value.trim()) {
    setMessage('error', '内容不能为空')
    return
  }
  
  if (!summary.value || !summary.value.trim()) {
    setMessage('error', '摘要不能为空')
    return
  }
  
  if (!selectedCategoryId.value) {
    setMessage('error', '请选择分类')
    return
  }
  
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const requestData = {
      title: title.value.trim(),
      content: content.value,
      summary: summary.value.trim(),
      categoryId: selectedCategoryId.value,
      tagIds: Array.from(selectedTagIds.value),
      author: userName.value // 传递作者信息
    }
    
    let response
    if (isEditing.value) {
      // 更新文章
      response = await axios.put(`/api/blog/posts/${blogPostId.value}`, requestData)
    } else {
      // 创建文章
      response = await axios.post('/api/blog/posts', requestData)
    }
    
    if (response.data.success) {
      setMessage('success', isEditing.value ? '文章更新成功' : '文章创建成功')
      
      // 跳转到文章详情页
      setTimeout(() => {
        router.push({ 
          name: 'blog-post-detail', 
          params: { id: response.data.blogPost.id } 
        })
      }, 1500)
    } else {
      setMessage('error', response.data.message || (isEditing.value ? '文章更新失败' : '文章创建失败'))
    }
  } catch (error) {
    console.error(isEditing.value ? '更新文章失败:' : '创建文章失败:', error)
    setMessage('error', error.response?.data?.message || (isEditing.value ? '文章更新失败，请稍后重试' : '文章创建失败，请稍后重试'))
  } finally {
    isLoading.value = false
  }
}

// 返回博客首页
const backToBlogHome = () => {
  router.push({ name: 'personalBlog' })
}

// 切换标签选择
const toggleTagSelection = (tagId) => {
  if (selectedTagIds.value.has(tagId)) {
    selectedTagIds.value.delete(tagId)
  } else {
    selectedTagIds.value.add(tagId)
  }
}

// 组件加载时初始化
onMounted(async () => {
  await Promise.all([
    fetchCategories(),
    fetchTags()
  ])
  
  if (isEditing.value) {
    await fetchBlogPostDetail()
  } else {
    initQuillEditor()
  }
})
</script>

<template>
  <div class="blog-editor-container">
    <header class="header">
      <div class="header-left">
        <button class="back-btn" @click="backToBlogHome">← 返回博客首页</button>
        <h1>{{ isEditing ? '📝 编辑文章' : '📝 撰写文章' }}</h1>
      </div>
    </header>
    
    <div class="main-content">
      <!-- 错误消息 -->
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      <!-- 成功消息 -->
      <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
      
      <div v-if="isLoading" class="loading">加载中...</div>
      <div v-else class="blog-editor-form">
        <div class="form-group">
          <label for="title">标题</label>
          <input 
            type="text" 
            id="title" 
            v-model="title" 
            placeholder="请输入文章标题" 
            required
            class="form-control"
          >
        </div>
        
        <div class="form-group">
          <label for="summary">摘要</label>
          <textarea 
            id="summary" 
            v-model="summary" 
            placeholder="请输入文章摘要" 
            rows="3" 
            required
            class="form-control"
          ></textarea>
        </div>
        
        <div class="form-group">
          <label for="category">分类</label>
          <select 
            id="category" 
            v-model="selectedCategoryId" 
            required
            class="form-control"
          >
            <option value="">请选择分类</option>
            <option 
              v-for="category in categories" 
              :key="category.id" 
              :value="category.id"
            >
              {{ category.name }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label>标签</label>
          <div class="tag-selection">
            <span 
              v-for="tag in tags" 
              :key="tag.id"
              class="tag-item"
              :class="{ active: selectedTagIds.has(tag.id) }"
              @click="toggleTagSelection(tag.id)"
            >
              {{ tag.name }}
            </span>
          </div>
        </div>
        
        <div class="form-group">
          <label for="content">内容</label>
          <div id="quill-editor" ref="quillEditor"></div>
        </div>
        
        <div class="form-actions">
          <button class="cancel-btn" @click="backToBlogHome" :disabled="isLoading">取消</button>
          <button class="save-btn" @click="saveBlogPost" :disabled="isLoading">
            {{ isLoading ? '保存中...' : (isEditing ? '更新文章' : '发布文章') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.blog-editor-container {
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

.blog-editor-form {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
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

.form-control {
  padding: 0.8rem;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-control:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 2px rgba(156, 39, 176, 0.1);
}

#quill-editor {
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  min-height: 400px;
  transition: border-color 0.3s;
}

#quill-editor:focus-within {
  border-color: #9c27b0;
  box-shadow: 0 0 0 2px rgba(156, 39, 176, 0.1);
}

.ql-editor {
  min-height: 400px;
  font-size: 1rem;
  line-height: 1.6;
}

.tag-selection {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tag-item {
  background-color: #f0f0f0;
  color: #666;
  padding: 0.4rem 0.9rem;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.8rem;
  transition: all 0.3s;
  border: 1px solid #e0e0e0;
}

.tag-item:hover {
  background-color: #9c27b0;
  color: white;
  border-color: #9c27b0;
}

.tag-item.active {
  background-color: #9c27b0;
  color: white;
  border-color: #9c27b0;
  font-weight: bold;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
  padding-top: 1.5rem;
  border-top: 2px solid #f0f0f0;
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

.cancel-btn:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.save-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.save-btn:hover:not(:disabled) {
  background-color: #7b1fa2;
}

.cancel-btn:disabled,
.save-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 1rem;
  }
  
  .blog-editor-form {
    padding: 1.5rem;
  }
  
  .ql-editor {
    min-height: 300px;
  }
}
</style>
