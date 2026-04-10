<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()

const users = ref([])
const currentPage = ref(0)
const pageSize = ref(5)
const totalPages = ref(0)
const totalUsers = ref(0)
const activeUsers = ref(0)
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const showUserDetails = ref(false)
const selectedUser = ref(null)

const systemStats = ref({
  totalUsers: 0,
  activeUsers: 0,
  totalFiles: 15,
  totalStorage: '2.5 GB'
})

const navigateToHome = () => {
  router.push({ name: 'home' })
}

// 获取用户列表
const fetchUsers = async () => {
  isLoading.value = true
  errorMessage.value = ''
  
  try {
    const response = await axios.get(`/api/user/all`, {
      params: {
        page: currentPage.value,
        size: pageSize.value
      }
    })
    
    users.value = response.data.content || []
    totalPages.value = response.data.totalPages || 0
    totalUsers.value = response.data.totalElements || 0
    systemStats.value.totalUsers = totalUsers.value
  } catch (error) {
    console.error('获取用户列表失败:', error)
    errorMessage.value = error.response?.data?.message || '获取用户列表失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 获取用户统计
const fetchUserStats = async () => {
  try {
    const response = await axios.get('/api/user/stats')
    activeUsers.value = response.data.activeUsers || 0
    systemStats.value.activeUsers = activeUsers.value
    systemStats.value.totalUsers = response.data.totalUsers || 0
  } catch (error) {
    console.error('获取用户统计失败:', error)
  }
}

// 切换用户状态
const toggleUserStatus = async (user) => {
  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await axios.put(`/api/user/toggle-status/${user.username}`)
    if (response.data.success) {
      // 更新本地用户状态
      user.status = response.data.status
      successMessage.value = '用户状态更新成功'
      // 刷新用户统计
      fetchUserStats()
    } else {
      errorMessage.value = response.data.message || '更新用户状态失败'
    }
  } catch (error) {
    console.error('更新用户状态失败:', error)
    errorMessage.value = error.response?.data?.message || '更新用户状态失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 获取用户详情
const getUserDetails = async (user) => {
  isLoading.value = true
  errorMessage.value = ''
  
  try {
    const response = await axios.get(`/api/user/details/${user.username}`)
    if (response.data.success) {
      selectedUser.value = response.data
      showUserDetails.value = true
    } else {
      errorMessage.value = response.data.message || '获取用户详情失败'
    }
  } catch (error) {
    console.error('获取用户详情失败:', error)
    errorMessage.value = error.response?.data?.message || '获取用户详情失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 关闭用户详情
const closeUserDetails = () => {
  showUserDetails.value = false
  selectedUser.value = null
}

// 分页处理
const goToPage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page
    fetchUsers()
  }
}

// 获取文件统计
const fetchFileStats = async () => {
  try {
    const response = await axios.get('/api/file/stats')
    if (response.data.success) {
      const stats = response.data.stats
      systemStats.value.totalFiles = stats.totalFiles || 0
      systemStats.value.totalStorage = formatStorage(stats.totalStorage || 0)
    }
  } catch (error) {
    console.error('获取文件统计失败:', error)
  }
}

// 格式化存储量
const formatStorage = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i]
}

// 组件加载时获取数据
onMounted(() => {
  fetchUsers()
  fetchUserStats()
  fetchFileStats()
})
</script>

<template>
  <div class="admin-container">
    <header class="header">
      <div class="header-left">
        <h1>⚙️ 管理员模块</h1>
      </div>
      <div class="header-right">
        <span class="admin-badge">管理员</span>
      </div>
    </header>
    
    <div class="main-content">
      <!-- 系统统计 -->
      <section class="system-stats">
        <h2>系统统计</h2>
        <div class="stats-grid">
          <div class="stat-card">
            <h3>总用户数</h3>
            <p class="stat-value">{{ systemStats.totalUsers }}</p>
          </div>
          <div class="stat-card">
            <h3>活跃用户</h3>
            <p class="stat-value">{{ systemStats.activeUsers }}</p>
          </div>
          <div class="stat-card">
            <h3>总文件数</h3>
            <p class="stat-value">{{ systemStats.totalFiles }}</p>
          </div>
          <div class="stat-card">
            <h3>总存储量</h3>
            <p class="stat-value">{{ systemStats.totalStorage }}</p>
          </div>
        </div>
      </section>
      
      <!-- 用户管理 -->
      <section class="user-management">
        <h2>用户管理</h2>
        <div class="users-table-container">
          <table class="users-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>邮箱</th>
                <th>角色</th>
                <th>状态</th>
                <th>注册时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in users" :key="user.id">
                <td>{{ user.id }}</td>
                <td>{{ user.username }}</td>
                <td>{{ user.email }}</td>
                <td>
                  <span :class="`role-badge ${user.role}`">{{ user.role }}</span>
                </td>
                <td>
                  <span :class="`status-badge ${user.status}`">{{ user.status }}</span>
                </td>
                <td>{{ user.createdAt }}</td>
                <td>
                  <button 
                    class="toggle-status-btn" 
                    @click="toggleUserStatus(user)"
                  >
                    {{ user.status === 'active' ? '禁用' : '启用' }}
                  </button>
                  <button 
                    class="details-btn" 
                    @click="getUserDetails(user)"
                  >
                    详情
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          
          <!-- 分页控件 -->
          <div class="pagination-container">
            <button 
              class="page-btn"
              @click="goToPage(currentPage - 1)"
              :disabled="currentPage === 0"
            >
              上一页
            </button>
            <span class="page-info">
              第 {{ currentPage + 1 }} 页，共 {{ totalPages }} 页
            </span>
            <button 
              class="page-btn"
              @click="goToPage(currentPage + 1)"
              :disabled="currentPage >= totalPages - 1"
            >
              下一页
            </button>
          </div>
        </div>
      </section>
      

    </div>
    
    <!-- 用户详情模态框 -->
    <div v-if="showUserDetails" class="modal-overlay" @click="closeUserDetails">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>用户详情</h3>
          <button class="close-btn" @click="closeUserDetails">×</button>
        </div>
        <div class="modal-body">
          <div class="user-detail-item">
            <label>ID:</label>
            <span>{{ selectedUser.id }}</span>
          </div>
          <div class="user-detail-item">
            <label>用户名:</label>
            <span>{{ selectedUser.username }}</span>
          </div>
          <div class="user-detail-item">
            <label>邮箱:</label>
            <span>{{ selectedUser.email || '未设置' }}</span>
          </div>
          <div class="user-detail-item">
            <label>手机号:</label>
            <span>{{ selectedUser.phone || '未设置' }}</span>
          </div>
          <div class="user-detail-item">
            <label>角色:</label>
            <span>{{ selectedUser.role }}</span>
          </div>
          <div class="user-detail-item">
            <label>状态:</label>
            <span>{{ selectedUser.status }}</span>
          </div>
          <div class="user-detail-item">
            <label>头像:</label>
            <span>{{ selectedUser.avatar }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-container {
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

.admin-badge {
  background-color: #ff6b6b;
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
}

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.system-stats,
.user-management,
.system-settings {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.system-stats h2,
.user-management h2,
.system-settings h2 {
  color: #333;
  margin-top: 0;
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.stat-card {
  background-color: #f9f9f9;
  padding: 1.5rem;
  border-radius: 8px;
  text-align: center;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(156, 39, 176, 0.3);
  border-color: #9c27b0;
}

.stat-card h3 {
  color: #666;
  margin: 0 0 0.5rem 0;
  font-size: 0.9rem;
  font-weight: normal;
}

.stat-value {
  color: #9c27b0;
  font-size: 2rem;
  font-weight: bold;
  margin: 0;
}

.users-table-container {
  overflow-x: auto;
}

.users-table {
  width: 100%;
  border-collapse: collapse;
}

.users-table th,
.users-table td {
  padding: 1rem;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.users-table th {
  background-color: #f9f9f9;
  color: #333;
  font-weight: bold;
  font-size: 0.9rem;
}

.users-table td {
  color: #333;
  font-size: 0.9rem;
}

.role-badge,
.status-badge {
  padding: 0.3rem 0.6rem;
  border-radius: 12px;
  font-size: 0.7rem;
  font-weight: bold;
}

.role-badge.admin {
  background-color: #ff6b6b;
  color: white;
}

.role-badge.user {
  background-color: #9c27b0;
  color: white;
}

.status-badge.active {
  background-color: #9c27b0;
  color: white;
}

.status-badge.inactive {
  background-color: #ffc107;
  color: #333;
}

.toggle-status-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.8rem;
  transition: all 0.3s;
}

.toggle-status-btn:hover {
  background-color: #e0e0e0;
}

.details-btn {
  background-color: #4285f4;
  color: white;
  border: none;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.8rem;
  transition: all 0.3s;
  margin-left: 0.5rem;
}

.details-btn:hover {
  background-color: #3367d6;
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
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  width: 90%;
  max-width: 500px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h3 {
  margin: 0;
  color: #333;
  font-size: 1.2rem;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.3s;
}

.close-btn:hover {
  background-color: #f0f0f0;
  color: #333;
}

.modal-body {
  padding: 1.5rem;
}

.user-detail-item {
  display: flex;
  justify-content: space-between;
  padding: 0.8rem 0;
  border-bottom: 1px solid #f0f0f0;
}

.user-detail-item:last-child {
  border-bottom: none;
}

.user-detail-item label {
  color: #666;
  font-weight: bold;
  font-size: 0.9rem;
}

.user-detail-item span {
  color: #333;
  font-size: 0.9rem;
}

/* 分页控件样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 1.5rem;
  gap: 1rem;
}

.page-btn {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #e0e0e0;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 0.9rem;
}

@keyframes textGlow {
  from { text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5); }
  to { text-shadow: 3px 3px 10px rgba(0, 0, 0, 0.7), 0 0 30px rgba(255, 255, 255, 0.8); }
}
</style>