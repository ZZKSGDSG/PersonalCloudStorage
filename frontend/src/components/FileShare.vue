<script setup>
import { ref, onMounted, computed } from 'vue'

const sharedFiles = ref([])
const userFiles = ref([])
const showFileSelect = ref(false)
const selectedFileId = ref(null)
const sharePassword = ref('')
const shareExpiry = ref('')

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

// 获取已分享文件列表
const getSharedFiles = async () => {
  try {
    const response = await fetch(`http://localhost:8081/api/file/shared/list?userId=${userId.value}&page=0&size=10`)
    const data = await response.json()
    if (data.success) {
      sharedFiles.value = data.files.map(file => ({
        id: file.id,
        name: file.filename,
        size: formatFileSize(file.size),
        shareLink: `http://localhost:5173/share/${file.shareLink}`
      }))
    }
  } catch (error) {
    console.error('获取已分享文件失败:', error)
  }
}

// 获取用户文件列表（用于选择要分享的文件）
const getUserFiles = async () => {
  try {
    const response = await fetch(`http://localhost:8081/api/file/list?userId=${userId.value}&page=0&size=20`)
    const data = await response.json()
    if (data.success) {
      userFiles.value = data.files
    }
  } catch (error) {
    console.error('获取用户文件失败:', error)
  }
}

// 生成分享链接
const generateShareLink = async () => {
  if (!selectedFileId.value) {
    alert('请选择要分享的文件')
    return
  }
  
  try {
    const response = await fetch('http://localhost:8081/api/file/share', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      },
      body: new URLSearchParams({
        fileId: selectedFileId.value,
        userId: userId.value,
        password: sharePassword.value,
        expiry: shareExpiry.value
      })
    })
    
    const data = await response.json()
    if (data.success) {
      alert('分享链接生成成功')
      showFileSelect.value = false
      selectedFileId.value = null
      sharePassword.value = ''
      shareExpiry.value = ''
      getSharedFiles()
    } else {
      alert('生成分享链接失败: ' + data.message)
    }
  } catch (error) {
    console.error('生成分享链接失败:', error)
    alert('生成分享链接失败，请稍后重试')
  }
}

// 取消分享
const cancelShare = async (fileId) => {
  if (confirm('确定要取消分享该文件吗？')) {
    try {
      const response = await fetch(`http://localhost:8081/api/file/share/${fileId}?userId=${userId.value}`, {
        method: 'DELETE'
      })
      
      const data = await response.json()
      if (data.success) {
        alert('取消分享成功')
        getSharedFiles()
      } else {
        alert('取消分享失败: ' + data.message)
      }
    } catch (error) {
      console.error('取消分享失败:', error)
      alert('取消分享失败，请稍后重试')
    }
  }
}

// 复制链接
const copyLink = (link) => {
  navigator.clipboard.writeText(link)
  alert('链接已复制到剪贴板')
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (size < 1024) {
    return size + 'B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + 'KB'
  } else if (size < 1024 * 1024 * 1024) {
    return (size / (1024 * 1024)).toFixed(2) + 'MB'
  } else {
    return (size / (1024 * 1024 * 1024)).toFixed(2) + 'GB'
  }
}

// 打开文件选择对话框
const openFileSelect = async () => {
  try {
    console.log('开始获取用户文件')
    await getUserFiles()
    console.log('获取用户文件成功，文件数量:', userFiles.value.length)
    if (userFiles.value.length > 0) {
      console.log('显示文件选择对话框')
      showFileSelect.value = true
    } else {
      alert('没有可分享的文件')
    }
  } catch (error) {
    console.error('打开文件选择对话框失败:', error)
    alert('获取文件列表失败，请稍后重试')
  }
}

// 生命周期钩子，组件挂载时获取已分享文件列表
onMounted(() => {
  getSharedFiles()
})
</script>

<template>
  <div class="file-share-container">
    <header class="header">
      <h1>🔗 文件分享</h1>
    </header>
    
    <div class="content">
      <div class="toolbar">
        <button class="share-btn" @click="openFileSelect">生成分享链接</button>
      </div>
      
      <div class="share-list">
        <h2>已分享文件</h2>
        <div class="share-items">
          <div v-for="file in sharedFiles" :key="file.id" class="share-item">
            <div class="file-info">
              <h3>{{ file.name }}</h3>
              <p>大小: {{ file.size }}</p>
            </div>
            <div class="share-link-section">
              <input type="text" :value="file.shareLink" readonly>
              <button class="copy-btn" @click="copyLink(file.shareLink)">复制链接</button>
              <button class="cancel-btn" @click="cancelShare(file.id)">取消分享</button>
            </div>
          </div>
        </div>
        <div v-if="sharedFiles.length === 0" class="empty-state">
          <p>暂无分享文件，点击"生成分享链接"创建分享</p>
        </div>
      </div>
    </div>
    
    <!-- 文件选择对话框 -->
    <div v-if="showFileSelect" style="position: fixed; top: 0; left: 0; right: 0; bottom: 0; background-color: rgba(0, 0, 0, 0.5); display: flex; justify-content: center; align-items: center; z-index: 9999; position: fixed; top: 0; left: 0; right: 0; bottom: 0; background-color: rgba(0, 0, 0, 0.5); display: flex; justify-content: center; align-items: center; z-index: 9999; z-index: 9999; position: fixed; top: 0; left: 0; right: 0; bottom: 0; background-color: rgba(0, 0, 0, 0.5); display: flex; justify-content: center; align-items: center; z-index: 9999;">
      <div style="background-color: white; padding: 2rem; border-radius: 8px; width: 90%; max-width: 600px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); z-index: 10000; position: relative; z-index: 10000;">
        <h3>选择要分享的文件</h3>
        <div class="file-select-list" style="max-height: 300px; overflow-y: auto; margin-bottom: 1.5rem; border: 1px solid #ddd; border-radius: 4px;">
          <div v-for="file in userFiles" :key="file.id" class="file-select-item" @click="selectedFileId = file.id" :class="{ active: selectedFileId === file.id }" style="padding: 1rem; border-bottom: 1px solid #eee; cursor: pointer; display: flex; justify-content: space-between; align-items: center;">
            <span>{{ file.filename }}</span>
            <span class="file-size">{{ formatFileSize(file.size) }}</span>
          </div>
        </div>
        <div class="share-options">
          <div class="form-group">
            <label>分享密码（可选）</label>
            <input type="text" v-model="sharePassword" placeholder="设置分享密码">
          </div>
          <div class="form-group">
            <label>过期时间（可选）</label>
            <input type="datetime-local" v-model="shareExpiry">
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn cancel" @click="showFileSelect = false">取消</button>
          <button class="btn confirm" @click="generateShareLink">确认分享</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.file-share-container {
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
  font-weight: 900;
  color: #ffffff;
  text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5);
  animation: textGlow 2s ease-in-out infinite alternate;
}

@keyframes textGlow {
  from { text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5); }
  to { text-shadow: 3px 3px 10px rgba(0, 0, 0, 0.7), 0 0 30px rgba(255, 255, 255, 0.8); }
}

.back-btn {
  background-color: #35495e;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.back-btn:hover {
  background-color: #2c3e50;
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

.share-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.share-btn:hover {
  background-color: #673ab7;
}

.share-list h2 {
  margin-top: 0;
  font-size: 1.2rem;
  color: #333;
  margin-bottom: 1rem;
}

.share-items {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.share-item {
  background-color: #f9f9f9;
  padding: 1.5rem;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  border: 1px solid #eee;
}

.file-info h3 {
  margin: 0;
  color: #333;
}

.file-info p {
  margin: 0.5rem 0 0 0;
  color: #666;
  font-size: 0.9rem;
}

.share-link-section {
  display: flex;
  gap: 0.5rem;
}

.share-link-section input {
  flex: 1;
  padding: 0.8rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.copy-btn {
  background-color: #e040fb;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.copy-btn:hover {
  background-color: #9c27b0;
}

.cancel-btn {
  background-color: #f44336;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.cancel-btn:hover {
  background-color: #d32f2f;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: #666;
  font-style: italic;
}

/* 模态框样式 */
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
  z-index: 9999;
}

.modal-content {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.modal-content h3 {
  margin-top: 0;
  color: #333;
  margin-bottom: 1.5rem;
}

.file-select-list {
  max-height: 300px;
  overflow-y: auto;
  margin-bottom: 1.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.file-select-item {
  padding: 1rem;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.file-select-item:last-child {
  border-bottom: none;
}

.file-select-item:hover {
  background-color: #f5f5f5;
}

.file-select-item.active {
  background-color: #e3f2fd;
  border-left: 4px solid #2196f3;
}

.file-size {
  color: #666;
  font-size: 0.9rem;
}

.share-options {
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #333;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 0.8rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
}

.btn {
  padding: 0.8rem 1.5rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 1rem;
}

.btn.cancel {
  background-color: #9e9e9e;
  color: white;
}

.btn.cancel:hover {
  background-color: #757575;
}

.btn.confirm {
  background-color: #4caf50;
  color: white;
}

.btn.confirm:hover {
  background-color: #388e3c;
}
</style>