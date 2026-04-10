<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const shareLink = ref('')
const password = ref('')
const errorMessage = ref('')
const loading = ref(false)
const showPasswordInput = ref(false)
const fileInfo = ref(null)

// 从路由参数中获取分享链接
onMounted(() => {
  shareLink.value = route.params.shareLink
  if (shareLink.value) {
    checkShareLink()
  }
})

// 检查分享链接是否需要密码
const checkShareLink = async () => {
  loading.value = true
  errorMessage.value = ''
  
  try {
    // 先尝试不带密码访问，看看是否需要密码
    const response = await fetch(`http://localhost:8081/api/file/share/${shareLink.value}`)
    
    if (response.ok) {
      // 不需要密码，直接下载文件
      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      // 从响应头中获取文件名
      const contentDisposition = response.headers.get('content-disposition')
      if (contentDisposition) {
        const filenameMatch = contentDisposition.match(/filename="([^"]+)"/)
        if (filenameMatch) {
          a.download = filenameMatch[1]
        } else {
          // 如果没有从响应头中获取到文件名，使用默认文件名
          a.download = 'downloaded_file'
        }
      } else {
        // 如果没有Content-Disposition头，使用默认文件名
        a.download = 'downloaded_file'
      }
      // 强制设置download属性，确保浏览器提示下载
      a.setAttribute('download', a.download)
      document.body.appendChild(a)
      a.click()
      // 延迟清理，确保下载完成
      setTimeout(() => {
        window.URL.revokeObjectURL(url)
        document.body.removeChild(a)
      }, 100)
    } else {
      const data = await response.json()
      if (data.message.includes('分享密码错误')) {
        // 需要密码，显示密码输入框
        showPasswordInput.value = true
      } else {
        // 其他错误
        errorMessage.value = data.message
      }
    }
  } catch (error) {
    console.error('检查分享链接失败:', error)
    errorMessage.value = '检查分享链接失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 提交密码
const submitPassword = async () => {
  loading.value = true
  errorMessage.value = ''
  
  try {
    const response = await fetch(`http://localhost:8081/api/file/share/${shareLink.value}?password=${encodeURIComponent(password.value)}`)
    
    if (response.ok) {
      // 密码正确，下载文件
      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      // 从响应头中获取文件名
      const contentDisposition = response.headers.get('content-disposition')
      if (contentDisposition) {
        const filenameMatch = contentDisposition.match(/filename="([^"]+)"/)
        if (filenameMatch) {
          a.download = filenameMatch[1]
        } else {
          // 如果没有从响应头中获取到文件名，使用默认文件名
          a.download = 'downloaded_file'
        }
      } else {
        // 如果没有Content-Disposition头，使用默认文件名
        a.download = 'downloaded_file'
      }
      // 强制设置download属性，确保浏览器提示下载
      a.setAttribute('download', a.download)
      document.body.appendChild(a)
      a.click()
      // 延迟清理，确保下载完成
      setTimeout(() => {
        window.URL.revokeObjectURL(url)
        document.body.removeChild(a)
      }, 100)
    } else {
      const data = await response.json()
      errorMessage.value = data.message
    }
  } catch (error) {
    console.error('提交密码失败:', error)
    errorMessage.value = '提交密码失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="file-share-access-container">
    <header class="header">
      <h1>🔗 文件分享</h1>
    </header>
    
    <div class="content">
      <div v-if="loading" class="loading">
        <p>加载中...</p>
      </div>
      
      <div v-else-if="errorMessage" class="error">
        <p>{{ errorMessage }}</p>
        <button class="back-btn" @click="$router.push('/app/file-share')">返回文件分享</button>
      </div>
      
      <div v-else-if="showPasswordInput" class="password-form">
        <h2>请输入分享密码</h2>
        <p>此文件需要密码才能访问</p>
        
        <div class="form-group">
          <label>密码</label>
          <input type="password" v-model="password" placeholder="请输入分享密码" @keyup.enter="submitPassword">
        </div>
        
        <div class="form-actions">
          <button class="cancel-btn" @click="$router.push('/app/file-share')">取消</button>
          <button class="submit-btn" @click="submitPassword" :disabled="!password">提交</button>
        </div>
      </div>
      
      <div v-else class="loading">
        <p>正在处理...</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.file-share-access-container {
  max-width: 600px;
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

.content {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.loading, .error {
  text-align: center;
  padding: 3rem;
}

.error {
  color: #f44336;
}

.password-form h2 {
  margin-top: 0;
  color: #333;
  margin-bottom: 1rem;
}

.password-form p {
  color: #666;
  margin-bottom: 2rem;
}

.form-group {
  margin-bottom: 1.5rem;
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

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
}

.back-btn, .cancel-btn, .submit-btn {
  padding: 0.8rem 1.5rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 1rem;
}

.back-btn {
  background-color: #35495e;
  color: white;
}

.back-btn:hover {
  background-color: #2c3e50;
}

.cancel-btn {
  background-color: #9e9e9e;
  color: white;
}

.cancel-btn:hover {
  background-color: #757575;
}

.submit-btn {
  background-color: #4caf50;
  color: white;
}

.submit-btn:hover {
  background-color: #388e3c;
}

.submit-btn:disabled {
  background-color: #bdbdbd;
  cursor: not-allowed;
}
</style>