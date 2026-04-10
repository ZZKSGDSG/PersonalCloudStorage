<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()

// 响应式数据
const files = ref([])
const currentPage = ref(0)
const pageSize = ref(5)
const totalPages = ref(0)
const totalElements = ref(0)
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const searchKeyword = ref('')
const showSearch = ref(false)
const showUploadForm = ref(false)
const selectedFile = ref(null)
const showDeleteConfirm = ref(false)
const fileToDelete = ref(null)
const showDownloadConfirm = ref(false)
const fileToDownload = ref(null)
const showExcelPreview = ref(false)
const excelData = ref([])
const excelFilename = ref('')

// 从localStorage获取当前登录用户信息
const currentUser = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : null
})

// 获取用户ID
const userId = computed(() => {
  return currentUser.value ? currentUser.value.id : null
})

// 获取用户名
const username = computed(() => {
  return currentUser.value ? currentUser.value.username : 'zzk' // 默认值为zzk
})



// 格式化文件大小
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString()
}

// 获取文件类型图标
const getFileIcon = (mimeType) => {
  const iconMap = {
    // 文本文件
    'text/plain': '📄',
    'text/csv': '📊',
    'text/html': '🌐',
    
    // 图片文件
    'image/jpeg': '🖼️',
    'image/png': '🖼️',
    'image/gif': '🖼️',
    'image/webp': '🖼️',
    
    // 文档文件
    'application/pdf': '📑',
    'application/msword': '📄',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document': '📄',
    'application/vnd.ms-excel': '📊',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': '📊',
    'application/vnd.ms-powerpoint': '📺',
    'application/vnd.openxmlformats-officedocument.presentationml.presentation': '📺',
    
    // 压缩文件
    'application/zip': '📦',
    'application/rar': '📦',
    'application/x-7z-compressed': '📦',
    
    // 音频文件
    'audio/mpeg': '🎵',
    'audio/wav': '🎵',
    'audio/ogg': '🎵',
    'audio/m4a': '🎵',
    
    // 视频文件
    'video/mp4': '🎬',
    'video/avi': '🎬',
    'video/mkv': '🎬',
    'video/webm': '🎬',
    
    // 其他文件
    'application/json': '📄',
    'application/xml': '📄',
    'application/javascript': '💻',
    'text/css': '🎨',
    'text/markdown': '📄'
  }
  
  return iconMap[mimeType] || '📄'
}

// 格式化文件类型
const formatFileType = (mimeType) => {
  const typeMap = {
    // 文本文件
    'text/plain': '文本文件(.txt)',
    'text/csv': 'CSV文件(.csv)',
    'text/html': 'HTML文件(.html)',
    
    // 图片文件
    'image/jpeg': 'JPEG图片(.jpg)',
    'image/png': 'PNG图片(.png)',
    'image/gif': 'GIF图片(.gif)',
    'image/webp': 'WebP图片(.webp)',
    
    // 文档文件
    'application/pdf': 'PDF文件(.pdf)',
    'application/msword': 'Word文件(.doc)',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document': 'Word文件(.docx)',
    'application/vnd.ms-excel': 'Excel文件(.xls)',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': 'Excel文件(.xlsx)',
    'application/vnd.ms-powerpoint': 'PowerPoint文件(.ppt)',
    'application/vnd.openxmlformats-officedocument.presentationml.presentation': 'PowerPoint文件(.pptx)',
    
    // 压缩文件
    'application/zip': 'ZIP压缩包(.zip)',
    'application/rar': 'RAR压缩包(.rar)',
    'application/x-7z-compressed': '7Z压缩包(.7z)',
    
    // 音频文件
    'audio/mpeg': 'MP3音频(.mp3)',
    'audio/wav': 'WAV音频(.wav)',
    'audio/ogg': 'OGG音频(.ogg)',
    'audio/m4a': 'M4A音频(.m4a)',
    
    // 视频文件
    'video/mp4': 'MP4视频(.mp4)',
    'video/avi': 'AVI视频(.avi)',
    'video/mkv': 'MKV视频(.mkv)',
    'video/webm': 'WebM视频(.webm)',
    
    // 其他文件
    'application/json': 'JSON文件(.json)',
    'application/xml': 'XML文件(.xml)',
    'application/javascript': 'JavaScript文件(.js)',
    'text/css': 'CSS文件(.css)',
    'text/markdown': 'Markdown文件(.md)'
  }
  
  return typeMap[mimeType] || mimeType.split('/').pop() || '未知文件'
}

// 获取文件列表
const fetchFiles = async () => {
  if (!userId.value) {
    errorMessage.value = '请先登录'
    return
  }

  isLoading.value = true

  try {
    const response = await axios.get('/api/file/list', {
      params: {
        userId: userId.value,
        page: currentPage.value,
        size: pageSize.value
      }
    })

    if (response.data.success) {
      files.value = response.data.files
      totalElements.value = response.data.totalElements
      totalPages.value = response.data.totalPages
    } else {
      errorMessage.value = response.data.message
    }
  } catch (error) {
    console.error('获取文件列表失败:', error)
    errorMessage.value = '获取文件列表失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 搜索文件
const searchFiles = async () => {
  if (!userId.value) {
    errorMessage.value = '请先登录'
    return
  }

  if (!searchKeyword.value.trim()) {
    // 如果搜索关键词为空，显示所有文件
    await fetchFiles()
    return
  }

  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const response = await axios.get('/api/file/search', {
      params: {
        userId: userId.value,
        filename: searchKeyword.value,
        page: 0, // 搜索时从第一页开始
        size: pageSize.value
      }
    })

    if (response.data.success) {
      files.value = response.data.files
      totalElements.value = response.data.totalElements
      totalPages.value = response.data.totalPages
      currentPage.value = 0 // 重置当前页码
    } else {
      errorMessage.value = response.data.message
    }
  } catch (error) {
    console.error('搜索文件失败:', error)
    errorMessage.value = '搜索文件失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 上传文件
const handleFileUpload = async (event) => {
  if (!userId.value) {
    errorMessage.value = '请先登录'
    setTimeout(() => {
      errorMessage.value = ''
    }, 3000)
    return
  }

  const file = event.target.files[0]
  if (!file) return

  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId.value)
    formData.append('username', username.value)

    const response = await axios.post('/api/file/upload', formData)

    if (response.data.success) {
      successMessage.value = '文件上传成功'
      await fetchFiles() // 重新获取文件列表
      showUploadForm.value = false
      event.target.value = '' // 清空文件输入
      // 3秒后自动清除成功提示
      setTimeout(() => {
        successMessage.value = ''
      }, 3000)
    } else {
      errorMessage.value = response.data.message
      // 3秒后自动清除错误提示
      setTimeout(() => {
        errorMessage.value = ''
      }, 3000)
    }
  } catch (error) {
    console.error('文件上传失败:', error)
    errorMessage.value = '文件上传失败，请稍后重试'
    // 3秒后自动清除错误提示
    setTimeout(() => {
      errorMessage.value = ''
    }, 3000)
  } finally {
    isLoading.value = false
  }
}

// 确认下载文件
const confirmDownload = (file) => {
  fileToDownload.value = file
  showDownloadConfirm.value = true
}

// 取消下载
const cancelDownload = () => {
  showDownloadConfirm.value = false
  fileToDownload.value = null
}

// 执行下载文件
const downloadFile = async () => {
  if (!userId.value || !fileToDownload.value) return

  try {
    const file = fileToDownload.value
    const response = await axios.get(`/api/file/download/${file.id}`, {
      params: { userId: userId.value },
      responseType: 'blob'
    })

    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', file.filename)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    // 关闭确认对话框
    showDownloadConfirm.value = false
    fileToDownload.value = null
    

  } catch (error) {
    console.error('文件下载失败:', error)
    errorMessage.value = '文件下载失败，请稍后重试'
    // 关闭确认对话框
    showDownloadConfirm.value = false
    fileToDownload.value = null
    // 3秒后自动清除错误提示
    setTimeout(() => {
      errorMessage.value = ''
    }, 3000)
  }
}

// 预览文件
const previewFile = async (file) => {
  if (!userId.value) return

  // 检查是否为Excel文件
  if (file.type && (file.type.includes('excel') || file.type.includes('spreadsheet'))) {
    await previewExcelFile(file)
    return
  }

  try {
    // 检查是否为文本文件
    if (file.type && file.type.startsWith('text/')) {
      // 对于文本文件，使用arraybuffer并手动解码
      const response = await axios.get(`/api/file/preview/${file.id}`, {
        params: { userId: userId.value },
        responseType: 'arraybuffer'
      })

      // 使用UTF-8解码
      const decoder = new TextDecoder('utf-8')
      const text = decoder.decode(response.data)
      
      // 创建一个包含文本内容的HTML页面
      const html = `
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="UTF-8">
          <title>${file.filename}</title>
          <style>
            body {
              font-family: Arial, sans-serif;
              margin: 20px;
              background-color: #f5f5f5;
            }
            .container {
              background-color: white;
              padding: 20px;
              border-radius: 5px;
              box-shadow: 0 2px 4px rgba(0,0,0,0.1);
              white-space: pre-wrap;
              word-break: break-all;
            }
          </style>
        </head>
        <body>
          <div class="container">${text}</div>
        </body>
        </html>
      `
      
      // 创建预览链接
      const url = window.URL.createObjectURL(new Blob([html], { type: 'text/html' }))
      window.open(url, '_blank')
    } else {
      // 对于其他文件类型，使用blob
      const response = await axios.get(`/api/file/preview/${file.id}`, {
        params: { userId: userId.value },
        responseType: 'blob'
      })

      // 使用响应中的Content-Type
      const contentType = response.headers['content-type'] || file.type
      
      // 创建预览链接
      const url = window.URL.createObjectURL(new Blob([response.data], { type: contentType }))
      window.open(url, '_blank')
    }
  } catch (error) {
    console.error('文件预览失败:', error)
    errorMessage.value = '文件预览失败，请稍后重试'
    // 3秒后自动清除错误提示
    setTimeout(() => {
      errorMessage.value = ''
    }, 3000)
  }
}

// 预览Excel文件
const previewExcelFile = async (file) => {
  try {
    const response = await axios.get(`/api/file/preview/excel/${file.id}`, {
      params: { userId: userId.value }
    })

    if (response.data.success) {
      excelData.value = response.data.data
      excelFilename.value = response.data.filename
      showExcelPreview.value = true
    } else {
      errorMessage.value = response.data.message || 'Excel文件预览失败'
      setTimeout(() => {
        errorMessage.value = ''
      }, 3000)
    }
  } catch (error) {
    console.error('Excel文件预览失败:', error)
    errorMessage.value = 'Excel文件预览失败，请稍后重试'
    setTimeout(() => {
      errorMessage.value = ''
    }, 3000)
  }
}

// 关闭Excel预览
const closeExcelPreview = () => {
  showExcelPreview.value = false
  excelData.value = []
  excelFilename.value = ''
}

// 删除文件
const confirmDelete = (file) => {
  fileToDelete.value = file
  showDeleteConfirm.value = true
}

const deleteFile = async () => {
  if (!userId.value || !fileToDelete.value) return

  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const response = await axios.delete(`/api/file/delete/${fileToDelete.value.id}`, {
      params: { userId: userId.value }
    })

    if (response.data.success) {
      successMessage.value = '文件删除成功'
      await fetchFiles() // 重新获取文件列表
      showDeleteConfirm.value = false
      fileToDelete.value = null
      // 3秒后自动清除成功提示
      setTimeout(() => {
        successMessage.value = ''
      }, 3000)
    } else {
      errorMessage.value = response.data.message
      // 3秒后自动清除错误提示
      setTimeout(() => {
        errorMessage.value = ''
      }, 3000)
    }
  } catch (error) {
    console.error('文件删除失败:', error)
    errorMessage.value = '文件删除失败，请稍后重试'
    // 3秒后自动清除错误提示
    setTimeout(() => {
      errorMessage.value = ''
    }, 3000)
  } finally {
    isLoading.value = false
  }
}

// 取消删除
const cancelDelete = () => {
  showDeleteConfirm.value = false
  fileToDelete.value = null
}

// 分页处理
const goToPage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page
    fetchFiles()
  }
}

// 组件加载时获取文件列表
onMounted(() => {
  fetchFiles()
})
</script>

<template>
  <div class="file-management-container">
    <!-- 消息提示 -->
    <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
    <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
    
    <header class="header">
      <div class="header-left">
        <h1>📁 文件管理</h1>
      </div>
      <div class="header-right">
        <button class="upload-btn" @click="showUploadForm = !showUploadForm">+ 上传文件</button>
        <button class="search-btn" @click="showSearch = !showSearch">🔍 搜索文件</button>
      </div>
    </header>

    <div class="main-content">

      <!-- 上传文件表单 -->
      <div v-if="showUploadForm" class="upload-form">
        <h2>上传文件</h2>
        <input type="file" @change="handleFileUpload" class="file-input" />
        <button @click="showUploadForm = false" class="cancel-btn">取消</button>
      </div>

      <!-- 搜索表单 -->
      <div v-if="showSearch" class="search-form">
        <h2>搜索文件</h2>
        <div class="search-input-group">
          <input 
            type="text" 
            v-model="searchKeyword" 
            placeholder="输入文件名搜索..."
            class="search-input"
          />
          <button @click="searchFiles" class="search-submit-btn">搜索</button>
          <button @click="showSearch = false" class="cancel-btn">取消</button>
        </div>
      </div>

      <!-- 文件列表 -->
      <div class="files-section">
        <h2>我的文件</h2>
        <div v-if="isLoading" class="loading">加载中...</div>
        <div v-else-if="files.length === 0" class="empty-files">
          <p>暂无文件</p>
          <button @click="showUploadForm = true" class="upload-btn">上传文件</button>
        </div>
        <div v-else class="files-table-container">
          <table class="files-table">
            <thead>
              <tr>
                <th>文件名</th>
                <th>大小</th>
                <th>类型</th>
                <th>修改日期</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="file in files" :key="file.id">
                <td class="file-name-cell">
                  <span class="file-icon">{{ getFileIcon(file.type) }}</span>
                  <span class="file-name">{{ file.filename }}</span>
                </td>
                <td>{{ formatFileSize(file.size) }}</td>
                <td>{{ formatFileType(file.type) }}</td>
                <td>{{ formatDate(file.lastModified) }}</td>
                <td class="file-actions">
                  <button class="download-btn" @click="confirmDownload(file)">下载</button>
                  <button class="preview-btn" @click="previewFile(file)">在线预览</button>
                  <button class="delete-btn" @click="confirmDelete(file)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- 分页控件 -->
          <div class="pagination">
            <button 
              @click="goToPage(currentPage - 1)" 
              :disabled="currentPage === 0"
              class="page-btn"
            >
              上一页
            </button>
            <span class="page-info">
              第 {{ currentPage + 1 }} 页，共 {{ totalPages }} 页
            </span>
            <button 
              @click="goToPage(currentPage + 1)" 
              :disabled="currentPage >= totalPages - 1"
              class="page-btn"
            >
              下一页
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 删除确认对话框 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click="cancelDelete">
      <div class="modal-content" @click.stop>
        <h3>确认删除</h3>
        <p>确定要删除文件 "{{ fileToDelete?.filename }}" 吗？</p>
        <div class="modal-actions">
          <button @click="cancelDelete" class="cancel-btn">取消</button>
          <button @click="deleteFile" class="confirm-btn">删除</button>
        </div>
      </div>
    </div>
    
    <!-- 下载确认对话框 -->
    <div v-if="showDownloadConfirm" class="modal-overlay" @click="cancelDownload">
      <div class="modal-content" @click.stop>
        <h3>确认下载</h3>
        <p>确定要下载文件 "{{ fileToDownload?.filename }}" 吗？</p>
        <p class="file-info">文件大小：{{ fileToDownload ? formatFileSize(fileToDownload.size) : '' }}</p>
        <p class="file-info">文件类型：{{ fileToDownload ? formatFileType(fileToDownload.type) : '' }}</p>
        <div class="modal-actions">
          <button @click="cancelDownload" class="cancel-btn">取消</button>
          <button @click="downloadFile" class="confirm-btn">确认下载</button>
        </div>
      </div>
    </div>

    <!-- Excel预览对话框 -->
    <div v-if="showExcelPreview" class="modal-overlay" @click="closeExcelPreview">
      <div class="modal-content excel-preview-modal" @click.stop>
        <div class="excel-preview-header">
          <h3>Excel预览 - {{ excelFilename }}</h3>
          <button @click="closeExcelPreview" class="close-btn">&times;</button>
        </div>
        <div class="excel-preview-content">
          <table class="excel-table" v-if="excelData.length > 0">
            <tbody>
              <tr v-for="(row, rowIndex) in excelData" :key="rowIndex">
                <td v-for="(cell, cellIndex) in row" :key="cellIndex" :class="{ 'header-cell': rowIndex === 0 }">
                  {{ cell }}
                </td>
              </tr>
            </tbody>
          </table>
          <div v-else class="empty-excel">暂无数据</div>
        </div>
        <div class="modal-actions">
          <button @click="closeExcelPreview" class="cancel-btn">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.file-management-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(156, 39, 176, 0.2);
  animation: fadeIn 0.8s ease-in-out;
  overflow: hidden;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.header {
  background-color: rgba(156, 39, 176, 0.9);
  color: white;
  padding: 1.5rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(156, 39, 176, 0.3);
  border-radius: 20px 20px 0 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.back-btn {
  background-color: rgba(255, 255, 255, 0.9);
  color: #9c27b0;
  border: 2px solid white;
  padding: 0.8rem 1.5rem;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.back-btn:hover {
  background-color: #9c27b0;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.header h1 {
  margin: 0;
  font-size: 1.8rem;
  font-weight: 900;
  color: #ffffff;
  text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5);
  animation: textGlow 2s ease-in-out infinite alternate;
}

@keyframes textGlow {
  from { text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5); }
  to { text-shadow: 3px 3px 10px rgba(0, 0, 0, 0.7), 0 0 30px rgba(255, 255, 255, 0.8); }
}

.header-right {
  display: flex;
  gap: 1rem;
}

.upload-btn, .search-btn {
  background-color: #9c27b0;
  color: white;
  border: 2px solid #9c27b0;
  padding: 0.8rem 1.5rem;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.upload-btn:hover, .search-btn:hover {
  background-color: white;
  color: #9c27b0;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.error-message {
  position: fixed;
  top: 20px;
  right: 20px;
  background-color: rgba(156, 39, 176, 0.1);
  color: #9c27b0;
  padding: 1rem 1.5rem;
  border-radius: 20px;
  border-left: 4px solid #9c27b0;
  box-shadow: 0 6px 20px rgba(156, 39, 176, 0.3);
  z-index: 9999;
  animation: slideIn 0.3s ease-out;
  font-weight: 500;
  min-width: 250px;
  text-align: center;
}

.success-message {
  position: fixed;
  top: 20px;
  right: 20px;
  background-color: rgba(224, 64, 251, 0.1);
  color: #9c27b0;
  padding: 1rem 1.5rem;
  border-radius: 20px;
  border-left: 4px solid #e040fb;
  box-shadow: 0 6px 20px rgba(224, 64, 251, 0.3);
  z-index: 9999;
  animation: slideIn 0.3s ease-out;
  font-weight: 500;
  min-width: 250px;
  text-align: center;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

.upload-form, .search-form {
  background-color: rgba(255, 255, 255, 0.9);
  padding: 2rem;
  border-radius: 20px;
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
  border: 2px solid #e6d6ff;
}

.upload-form h2, .search-form h2 {
  margin-top: 0;
  color: #9c27b0;
  font-size: 1.4rem;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
}

.file-input {
  margin: 1rem 0;
  padding: 1rem;
  border: 2px solid #e6d6ff;
  border-radius: 15px;
  width: 100%;
  transition: all 0.3s ease;
  background-color: rgba(255, 255, 255, 0.8);
}

.file-input:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 3px rgba(156, 39, 176, 0.2);
  transform: translateY(-2px);
}

.search-input-group {
  display: flex;
  gap: 1rem;
  margin: 1rem 0;
}

.search-input {
  flex: 1;
  padding: 1rem;
  border: 2px solid #e6d6ff;
  border-radius: 15px;
  transition: all 0.3s ease;
  background-color: rgba(255, 255, 255, 0.8);
}

.search-input:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 3px rgba(156, 39, 176, 0.2);
  transform: translateY(-2px);
}

.search-submit-btn, .cancel-btn {
  padding: 1rem 1.5rem;
  border: 2px solid transparent;
  border-radius: 15px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.search-submit-btn {
  background-color: #9c27b0;
  color: white;
  border-color: #9c27b0;
}

.search-submit-btn:hover {
  background-color: white;
  color: #9c27b0;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.cancel-btn {
  background-color: rgba(245, 240, 255, 0.5);
  color: #333;
  border-color: #e6d6ff;
}

.cancel-btn:hover {
  background-color: #e6d6ff;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.2);
}

.files-section {
  background-color: rgba(255, 255, 255, 0.9);
  padding: 2rem;
  border-radius: 20px;
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.1);
  border: 2px solid #e6d6ff;
}

.files-section h2 {
  margin-top: 0;
  color: #9c27b0;
  font-size: 1.8rem;
  margin-bottom: 1.5rem;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.loading {
  text-align: center;
  padding: 3rem;
  color: #666;
  font-size: 1.1rem;
}

.empty-files {
  text-align: center;
  padding: 4rem;
  color: #666;
  background-color: rgba(245, 240, 255, 0.3);
  border-radius: 20px;
  border: 2px dashed #e6d6ff;
}

.empty-files .upload-btn {
  margin-top: 1.5rem;
}

.files-table-container {
  overflow-x: auto;
  border-radius: 15px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  background-color: white;
}

.files-table {
  width: 100%;
  border-collapse: collapse;
}

.files-table th, .files-table td {
  padding: 1.2rem;
  text-align: left;
  border-bottom: 2px solid #e6d6ff;
  border-right: 2px solid #e6d6ff;
}

.files-table th:last-child, .files-table td:last-child {
  border-right: none;
}

.files-table th {
  background-color: rgba(245, 240, 255, 0.5);
  color: #333;
  font-weight: bold;
  font-size: 1rem;
}

.files-table td {
  color: #333;
  font-size: 0.9rem;
}

.file-name-cell {
  display: table-cell;
  align-items: center;
  vertical-align: middle;
}

.file-name-cell .file-icon {
  margin-right: 0.8rem;
}

.file-icon {
  font-size: 1.5rem;
  width: 2rem;
  text-align: center;
  animation: bounce 2s ease-in-out infinite;
}

.file-name {
  font-weight: 500;
  transition: all 0.3s ease;
}

.files-table tr:hover .file-name {
  color: #9c27b0;
  text-shadow: 0 0 5px rgba(156, 39, 176, 0.3);
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% { transform: translateY(0); }
  40% { transform: translateY(-5px); }
  60% { transform: translateY(-3px); }
}

.files-table tr:hover {
  background-color: rgba(245, 240, 255, 0.3);
  transform: translateX(5px);
  transition: all 0.3s ease;
}

.file-actions {
  display: flex;
  gap: 0.8rem;
}

.download-btn, .preview-btn, .delete-btn {
  padding: 0.8rem 1.2rem;
  border: 2px solid transparent;
  border-radius: 15px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.download-btn {
  background-color: #e040fb;
  color: white;
  border-color: #e040fb;
}

.download-btn:hover {
  background-color: white;
  color: #e040fb;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(224, 64, 251, 0.4);
}

.preview-btn {
  background-color: #ba68c8;
  color: white;
  border-color: #ba68c8;
}

.preview-btn:hover {
  background-color: white;
  color: #ba68c8;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(186, 104, 200, 0.4);
}

.delete-btn {
  background-color: #9c27b0;
  color: white;
  border-color: #9c27b0;
}

.delete-btn:hover {
  background-color: white;
  color: #9c27b0;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 2rem;
  gap: 1rem;
}

.page-btn {
  background-color: rgba(245, 240, 255, 0.5);
  color: #333;
  border: 2px solid #e6d6ff;
  padding: 0.8rem 1.5rem;
  border-radius: 15px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.page-btn:hover:not(:disabled) {
  background-color: #e6d6ff;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.2);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.page-info {
  color: #666;
  font-size: 0.9rem;
  font-weight: 500;
}

/* 模态框 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.modal-content {
  background-color: white;
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(156, 39, 176, 0.3);
  width: 90%;
  max-width: 450px;
  padding: 2rem;
  border: 2px solid #e6d6ff;
  animation: modalFadeIn 0.3s ease-out;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: scale(0.8) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.modal-content h3 {
  margin-top: 0;
  color: #9c27b0;
  font-size: 1.4rem;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
}

.modal-content p {
  color: #666;
  margin-bottom: 1.5rem;
  font-size: 1.1rem;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
}

.confirm-btn {
  background-color: #9c27b0;
  color: white;
  border: 2px solid #9c27b0;
  padding: 0.8rem 1.5rem;
  border-radius: 15px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.confirm-btn:hover {
  background-color: white;
  color: #9c27b0;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.file-info {
  color: #666;
  font-size: 1rem;
  margin: 0.8rem 0;
  padding: 0.5rem;
  background-color: rgba(245, 240, 255, 0.3);
  border-radius: 10px;
}

/* Excel预览对话框样式 */
.excel-preview-modal {
  max-width: 90%;
  width: 800px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}

.excel-preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #e6d6ff;
}

.excel-preview-header h3 {
  margin: 0;
  color: #9c27b0;
  font-size: 1.2rem;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #666;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background-color: rgba(156, 39, 176, 0.1);
  color: #9c27b0;
}

.excel-preview-content {
  flex: 1;
  overflow: auto;
  max-height: 60vh;
  margin-bottom: 1rem;
}

.excel-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.excel-table td {
  border: 1px solid #e6d6ff;
  padding: 0.5rem;
  text-align: left;
  white-space: nowrap;
}

.excel-table tr:first-child td {
  background-color: rgba(156, 39, 176, 0.1);
  font-weight: bold;
  color: #9c27b0;
}

.excel-table tr:hover td {
  background-color: rgba(245, 240, 255, 0.5);
}

.header-cell {
  background-color: rgba(156, 39, 176, 0.1);
  font-weight: bold;
  color: #9c27b0;
}

.empty-excel {
  text-align: center;
  padding: 3rem;
  color: #666;
  font-size: 1rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 1rem;
    flex-direction: column;
    gap: 1rem;
  }
  
  .header h1 {
    font-size: 1.5rem;
  }
  
  .header-right {
    flex-direction: column;
    width: 100%;
  }
  
  .upload-btn, .search-btn {
    width: 100%;
    text-align: center;
  }
  
  .main-content {
    padding: 1rem;
  }
  
  .upload-form, .search-form, .files-section {
    padding: 1.5rem;
  }
  
  .search-input-group {
    flex-direction: column;
  }
  
  .file-actions {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .download-btn, .preview-btn, .delete-btn {
    width: 100%;
    text-align: center;
  }
  
  .pagination {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .page-btn {
    width: 100%;
    max-width: 200px;
    text-align: center;
  }
  
  .modal-content {
    padding: 1.5rem;
  }
  
  .modal-actions {
    flex-direction: column;
  }
  
  .confirm-btn, .cancel-btn {
    width: 100%;
  }
}
</style>