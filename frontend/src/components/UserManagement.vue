<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()

const user = ref({
  username: localStorage.getItem('username') || 'Guest',
  email: localStorage.getItem('email') || '',
  phone: localStorage.getItem('phone') || '',
  avatar: localStorage.getItem('avatar') || 'default-avatar.png',
  createdAt: '2024-01-25',
  lastLogin: '2024-01-25'
})

const showEditProfile = ref(false)
const showChangePassword = ref(false)
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const showDeleteConfirm = ref(false)
const deleteCountdown = ref(3)
const deleteCountdownTimer = ref(null)

const editedProfile = ref({ ...user.value })
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const avatarFile = ref(null)

// 从后端获取用户资料
const fetchUserProfile = async () => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      throw new Error('用户未登录')
    }
    
    const response = await axios.get(`/api/user/profile/${username}`)
    if (response.data.success) {
      user.value = {
        ...user.value,
        ...response.data
      }
      editedProfile.value = { ...user.value }
      // 更新localStorage中的用户信息
      localStorage.setItem('username', response.data.username)
      localStorage.setItem('email', response.data.email || '')
      localStorage.setItem('phone', response.data.phone || '')
      localStorage.setItem('avatar', response.data.avatar || 'default-avatar.png')
      localStorage.setItem('role', response.data.role)
    } else {
      errorMessage.value = response.data.message || '获取用户资料失败'
    }
  } catch (error) {
    console.error('获取用户资料失败:', error)
    errorMessage.value = error.response?.data?.message || '获取用户资料失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 组件加载时获取用户资料
onMounted(() => {
  fetchUserProfile()
})

// 处理头像文件选择
const handleAvatarFileChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    avatarFile.value = file
    // 预览头像
    const reader = new FileReader()
    reader.onload = (e) => {
      editedProfile.value.avatar = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

// 上传头像
const uploadAvatar = async () => {
  if (!avatarFile.value) return
  
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const userId = user.value.id
    if (!userId) {
      throw new Error('用户ID不存在')
    }
    
    const formData = new FormData()
    formData.append('file', avatarFile.value)
    formData.append('userId', userId)
    
    const response = await axios.post('/api/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.data.success) {
      const fileId = response.data.file.id
      // 更新用户头像信息
      const username = localStorage.getItem('username')
      if (username) {
        const updateResponse = await axios.put(`/api/user/profile/${username}`, {
          avatar: fileId
        })
        
        if (updateResponse.data.success) {
          user.value.avatar = fileId
          editedProfile.value.avatar = fileId
          localStorage.setItem('avatar', fileId)
          successMessage.value = '头像上传成功'
        } else {
          errorMessage.value = '更新头像信息失败'
        }
      }
    } else {
      errorMessage.value = response.data.message || '头像上传失败'
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    errorMessage.value = error.response?.data?.message || '头像上传失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

const navigateToHome = () => {
  router.push({ name: 'home' })
}

const toggleEditProfile = () => {
  showEditProfile.value = !showEditProfile.value
  if (showEditProfile.value) {
    editedProfile.value = { ...user.value }
    errorMessage.value = ''
    successMessage.value = ''
  }
}

const toggleChangePassword = () => {
  showChangePassword.value = !showChangePassword.value
  passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  errorMessage.value = ''
  successMessage.value = ''
}

const updateProfile = async () => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      throw new Error('用户未登录')
    }
    
    const response = await axios.put(`/api/user/profile/${username}`, editedProfile.value)
    if (response.data.success) {
      user.value = {
        ...user.value,
        ...response.data
      }
      // 更新localStorage中的用户信息
      localStorage.setItem('username', response.data.username)
      localStorage.setItem('email', response.data.email || '')
      localStorage.setItem('phone', response.data.phone || '')
      localStorage.setItem('avatar', response.data.avatar || 'default-avatar.png')
      localStorage.setItem('role', response.data.role)
      showEditProfile.value = false
      successMessage.value = response.data.message || '更新资料成功'
    } else {
      errorMessage.value = response.data.message || '更新资料失败'
    }
  } catch (error) {
    console.error('更新资料失败:', error)
    errorMessage.value = error.response?.data?.message || '更新资料失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

const changePassword = () => {
  if (passwordForm.value.newPassword === passwordForm.value.confirmPassword) {
    // 这里可以添加密码修改的API调用
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    showChangePassword.value = false
  }
}

// 显示删除账户确认对话框
const showDeleteConfirmDialog = () => {
  showDeleteConfirm.value = true
  deleteCountdown.value = 3
  
  // 开始倒计时
  if (deleteCountdownTimer.value) {
    clearInterval(deleteCountdownTimer.value)
  }
  
  deleteCountdownTimer.value = setInterval(() => {
    if (deleteCountdown.value > 0) {
      deleteCountdown.value--
    }
  }, 1000)
}

// 取消删除账户
const cancelDelete = () => {
  showDeleteConfirm.value = false
  if (deleteCountdownTimer.value) {
    clearInterval(deleteCountdownTimer.value)
    deleteCountdownTimer.value = null
  }
}

// 确认删除账户
const confirmDelete = async () => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      throw new Error('用户未登录')
    }
    
    const response = await axios.delete(`/api/user/profile/${username}`)
    if (response.data.success) {
      // 清除localStorage中的用户信息
      localStorage.clear()
      // 跳转到登录页面
      router.push('/login')
    } else {
      errorMessage.value = response.data.message || '删除账户失败'
    }
  } catch (error) {
    console.error('删除账户失败:', error)
    errorMessage.value = error.response?.data?.message || '删除账户失败，请稍后重试'
  } finally {
    isLoading.value = false
    showDeleteConfirm.value = false
    if (deleteCountdownTimer.value) {
      clearInterval(deleteCountdownTimer.value)
      deleteCountdownTimer.value = null
    }
  }
}
</script>

<template>
  <div class="user-management-container">
    <header class="header">
      <div class="header-left">
        <h1>👤 用户管理</h1>
      </div>
    </header>
    
    <div class="main-content">
      <section class="user-profile">
        <div class="profile-header">
          <h2>个人资料</h2>
          <button class="edit-btn" @click="toggleEditProfile" :disabled="isLoading">
            {{ showEditProfile ? '取消' : '编辑资料' }}
          </button>
        </div>
        
        <div class="profile-content">
          <!-- 错误消息 -->
          <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
          <!-- 成功消息 -->
          <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
          <div v-if="!showEditProfile" class="profile-info">
            <div class="avatar-section">
              <img :src="user.avatar.includes('default-avatar.png') ? 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20user%20avatar%20simple%20clean%20design&image_size=square' : `/api/file/download/${user.avatar}?userId=${user.id}`" :alt="user.username + '的头像'" class="avatar">
              <button class="upload-avatar-btn" @click="toggleEditProfile">上传头像</button>
            </div>
            <div class="info-item">
              <label>用户名：</label>
              <span>{{ user.username }}</span>
            </div>
            <div class="info-item">
              <label>邮箱：</label>
              <span>{{ user.email || '未设置' }}</span>
            </div>
            <div class="info-item">
              <label>手机号：</label>
              <span>{{ user.phone || '未设置' }}</span>
            </div>
            <div class="info-item">
              <label>注册时间：</label>
              <span>{{ user.createdAt }}</span>
            </div>
            <div class="info-item">
              <label>最后登录：</label>
              <span>{{ user.lastLogin }}</span>
            </div>
          </div>
          
          <div v-else class="edit-form">
            <div class="avatar-section">
              <img :src="editedProfile.avatar" :alt="editedProfile.username + '的头像'" class="avatar">
              <div class="avatar-upload">
                <input type="file" id="avatar" accept="image/*" class="avatar-input" @change="handleAvatarFileChange">
                <label for="avatar" class="upload-avatar-btn">选择头像</label>
                <button v-if="avatarFile" class="upload-avatar-btn" @click="uploadAvatar" :disabled="isLoading">
                  {{ isLoading ? '上传中...' : '上传头像' }}
                </button>
              </div>
            </div>
            <div class="form-group">
              <label for="username">用户名</label>
              <input 
                type="text" 
                id="username" 
                v-model="editedProfile.username" 
                placeholder="请输入用户名"
              >
            </div>
            <div class="form-group">
              <label for="email">邮箱</label>
              <input 
                type="email" 
                id="email" 
                v-model="editedProfile.email" 
                placeholder="请输入邮箱"
              >
            </div>
            <div class="form-group">
              <label for="phone">手机号</label>
              <input 
                type="tel" 
                id="phone" 
                v-model="editedProfile.phone" 
                placeholder="请输入手机号"
              >
            </div>
            <div class="form-actions">
              <button class="save-btn" @click="updateProfile" :disabled="isLoading">
                {{ isLoading ? '保存中...' : '保存修改' }}
              </button>
            </div>
          </div>
        </div>
      </section>
      
      <section class="password-section">
        <div class="password-header">
          <h2>修改密码</h2>
          <button class="change-btn" @click="toggleChangePassword">
            {{ showChangePassword ? '取消' : '修改密码' }}
          </button>
        </div>
        
        <div v-if="showChangePassword" class="password-form">
          <div class="form-group">
            <label for="oldPassword">旧密码</label>
            <input 
              type="password" 
              id="oldPassword" 
              v-model="passwordForm.oldPassword" 
              placeholder="请输入旧密码"
            >
          </div>
          <div class="form-group">
            <label for="newPassword">新密码</label>
            <input 
              type="password" 
              id="newPassword" 
              v-model="passwordForm.newPassword" 
              placeholder="请输入新密码"
            >
          </div>
          <div class="form-group">
            <label for="confirmPassword">确认新密码</label>
            <input 
              type="password" 
              id="confirmPassword" 
              v-model="passwordForm.confirmPassword" 
              placeholder="请再次输入新密码"
            >
          </div>
          <div class="form-actions">
            <button class="save-btn" @click="changePassword" :disabled="passwordForm.newPassword !== passwordForm.confirmPassword">
              保存密码
            </button>
          </div>
        </div>
      </section>
      
      <section class="account-actions">
        <h2>账户操作</h2>
        <div class="action-buttons">
          <button class="action-btn warning-btn">清除缓存</button>
          <button class="action-btn danger-btn" @click="showDeleteConfirmDialog">删除账户</button>
          <!-- 删除账户确认对话框 -->
          <div v-if="showDeleteConfirm" class="delete-confirm-dialog">
            <div class="dialog-overlay">
              <div class="dialog-content">
                <h3>是否注销账户</h3>
                <p>您确定要注销您的账户吗？此操作不可撤销，所有数据将被删除。</p>
                <p>倒计时: {{ deleteCountdown }}秒</p>
                <div class="dialog-buttons">
                  <button class="cancel-btn" @click="cancelDelete">取消</button>
                  <button class="confirm-btn" @click="confirmDelete">确定</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.user-management-container {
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

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 800px;
  margin: 0 auto;
  width: 100%;
}

.user-profile,
.password-section,
.account-actions {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.profile-header,
.password-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.profile-header h2,
.password-header h2,
.account-actions h2 {
  color: #333;
  margin: 0;
  font-size: 1.5rem;
}

.edit-btn,
.change-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.6rem 1.2rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.edit-btn:hover,
.change-btn:hover {
  background-color: #673ab7;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 1.5rem;
  padding: 1rem;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #9c27b0;
  margin-bottom: 1rem;
  box-shadow: 0 4px 8px rgba(156, 39, 176, 0.3);
}

.upload-avatar-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.6rem 1.2rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.upload-avatar-btn:hover {
  background-color: #673ab7;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.avatar-input {
  display: none;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.8rem 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item label {
  color: #666;
  font-weight: bold;
  font-size: 0.9rem;
}

.info-item span {
  color: #333;
  font-size: 0.9rem;
}

.edit-form,
.password-form {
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

.form-group input {
  padding: 0.8rem;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #9c27b0;
  box-shadow: 0 0 0 2px rgba(156, 39, 176, 0.1);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 1rem;
}

.save-btn {
  background-color: #9c27b0;
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.save-btn:hover:not(:disabled) {
  background-color: #673ab7;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

.save-btn:disabled {
  background-color: #d1b3e6;
  cursor: not-allowed;
  box-shadow: none;
}

.account-actions h2 {
  margin-bottom: 1.5rem;
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

.action-btn {
  padding: 0.8rem 1.5rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 0.9rem;
  font-weight: bold;
}

.warning-btn {
  background-color: #ffc107;
  color: #333;
}

.warning-btn:hover {
  background-color: #e0a800;
}

.danger-btn {
  background-color: #dc3545;
  color: white;
}

.danger-btn:hover {
  background-color: #c82333;
}

/* 删除账户确认对话框样式 */
.delete-confirm-dialog {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1000;
}

.dialog-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
}

.dialog-content {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  max-width: 400px;
  width: 90%;
  text-align: center;
}

.dialog-content h3 {
  margin-top: 0;
  color: #dc3545;
}

.dialog-content p {
  margin: 1rem 0;
  color: #333;
}

.dialog-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 2rem;
}

.cancel-btn {
  padding: 0.8rem 1.5rem;
  border: 1px solid #ced4da;
  border-radius: 4px;
  background-color: white;
  color: #333;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 0.9rem;
}

.cancel-btn:hover {
  background-color: #f8f9fa;
  border-color: #adb5bd;
}

.confirm-btn {
  padding: 0.8rem 1.5rem;
  border: none;
  border-radius: 4px;
  background-color: #dc3545;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 0.9rem;
}

.confirm-btn:hover {
  background-color: #c82333;
}
</style>