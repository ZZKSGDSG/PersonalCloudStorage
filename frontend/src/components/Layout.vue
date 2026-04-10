<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const user = ref({
  username: localStorage.getItem('username') || 'Guest',
  role: localStorage.getItem('role') || 'user'
})

const isAdmin = computed(() => {
  return user.value.role === 'admin'
})

const currentRoute = ref('fileManager')

// 监听路由变化，更新当前选中的导航项
watch(() => route.path, (newPath) => {
  if (newPath.includes('file-manager')) {
    currentRoute.value = 'fileManager'
  } else if (newPath.includes('file-share')) {
    currentRoute.value = 'fileShare'
  } else if (newPath.includes('personal-blog')) {
    currentRoute.value = 'personalBlog'
  } else if (newPath.includes('online-reading')) {
    currentRoute.value = 'onlineReading'
  } else if (newPath.includes('forum')) {
    currentRoute.value = 'forum'
  } else if (newPath.includes('user-management')) {
    currentRoute.value = 'userManagement'
  } else if (newPath.includes('admin')) {
    currentRoute.value = 'admin'
  }
}, { immediate: true })

const navigateTo = (routeName) => {
  currentRoute.value = routeName
  if (routeName === 'personalBlog') {
    router.push('/app/personal-blog')
  } else if (routeName === 'fileManager') {
    router.push('/app/file-manager')
  } else if (routeName === 'fileShare') {
    router.push('/app/file-share')
  } else if (routeName === 'onlineReading') {
    router.push('/app/online-reading')
  } else if (routeName === 'userManagement') {
    router.push('/app/user-management')
  } else {
    router.push(`/app/${routeName}`)
  }
}

const logout = () => {
  localStorage.removeItem('username')
  localStorage.removeItem('role')
  router.push('/')
}
</script>

<template>
  <div class="layout-container">
    <header class="header">
      <h1>Personal Cloud Storage</h1>
      <div class="user-info">
        <span class="username">欢迎, {{ user.username }}</span>
        <button class="logout-btn" @click="logout">退出登录</button>
      </div>
    </header>
    
    <div class="main-layout">
      <!-- 侧边栏 -->
      <aside class="sidebar">
        <nav class="sidebar-nav">
          <div :class="['nav-item', { 'active': currentRoute === 'fileManager' }]" @click="navigateTo('fileManager')">
            <span class="nav-icon">📁</span>
            <span class="nav-text">文件管理</span>
          </div>
          <div :class="['nav-item', { 'active': currentRoute === 'fileShare' }]" @click="navigateTo('fileShare')">
            <span class="nav-icon">🔗</span>
            <span class="nav-text">文件分享</span>
          </div>
          <div :class="['nav-item', { 'active': currentRoute === 'personalBlog' }]" @click="navigateTo('personalBlog')">
            <span class="nav-icon">✍️</span>
            <span class="nav-text">个人博客</span>
          </div>
          <div :class="['nav-item', { 'active': currentRoute === 'onlineReading' }]" @click="navigateTo('onlineReading')">
            <span class="nav-icon">📚</span>
            <span class="nav-text">在线阅读</span>
          </div>
          <div :class="['nav-item', { 'active': currentRoute === 'forum' }]" @click="navigateTo('forum')">
            <span class="nav-icon">💬</span>
            <span class="nav-text">论坛交流</span>
          </div>
          <div :class="['nav-item', { 'active': currentRoute === 'userManagement' }]" @click="navigateTo('userManagement')">
            <span class="nav-icon">👤</span>
            <span class="nav-text">用户管理</span>
          </div>
          <div v-if="isAdmin" :class="['nav-item', { 'active': currentRoute === 'admin' }]" @click="navigateTo('admin')">
            <span class="nav-icon">⚙️</span>
            <span class="nav-text">管理员模块</span>
          </div>
        </nav>
      </aside>
      
      <!-- 主内容区域 -->
      <main class="content">
        <router-view></router-view>
      </main>
    </div>
  </div>
</template>

<style scoped>
.layout-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: rgba(245, 240, 255, 0.8);
  backdrop-filter: blur(10px);
}

.header {
  background-color: rgba(156, 39, 176, 0.9);
  color: white;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(156, 39, 176, 0.3);
  border-bottom-left-radius: 30px;
  border-bottom-right-radius: 30px;
  margin-bottom: 0;
}

.header h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 900;
  color: #ffffff;
  text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5);
  animation: textGlow 2s ease-in-out infinite alternate;
}

@keyframes textGlow {
  from { text-shadow: 3px 3px 6px rgba(0, 0, 0, 0.5), 0 0 20px rgba(255, 255, 255, 0.5); }
  to { text-shadow: 3px 3px 10px rgba(0, 0, 0, 0.7), 0 0 30px rgba(255, 255, 255, 0.8); }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.username {
  font-weight: bold;
  font-size: 1.1rem;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.2);
}

.logout-btn {
  background-color: rgba(255, 255, 255, 0.9);
  color: #9c27b0;
  border: 2px solid white;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: bold;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.logout-btn:hover {
  background-color: #9c27b0;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(156, 39, 176, 0.4);
}

/* 主布局 */
.main-layout {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 侧边栏 */
.sidebar {
  width: 280px;
  background-color: rgba(255, 255, 255, 0.95);
  border-right: 2px solid #e6d6ff;
  box-shadow: 2px 0 10px rgba(224, 64, 251, 0.1);
  padding: 2rem 0;
  height: calc(100vh - 80px);
  overflow-y: auto;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 0 1rem;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem 1.5rem;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  background-color: rgba(255, 240, 255, 0.5);
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.nav-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(224, 64, 251, 0.1), transparent);
  transition: left 0.6s ease;
  pointer-events: none;
}

.nav-item:hover {
  background-color: rgba(224, 64, 251, 0.1);
  border-color: #e6d6ff;
  transform: translateX(8px) translateY(-2px);
  box-shadow: 0 6px 12px rgba(224, 64, 251, 0.3);
}

.nav-item:hover::before {
  left: 100%;
}

.nav-item.active {
  background-color: #9c27b0;
  color: white;
  border-color: #673ab7;
  box-shadow: 0 8px 16px rgba(156, 39, 176, 0.4);
  transform: translateX(12px);
}

.nav-item.active .nav-text {
  color: white;
  font-weight: bold;
}

.nav-item.active::before {
  left: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
}

.nav-item.active:hover {
  background-color: #673ab7;
  transform: translateX(12px) translateY(-2px);
  box-shadow: 0 10px 20px rgba(103, 58, 183, 0.5);
}

.nav-icon {
  font-size: 1.5rem;
  width: 2rem;
  text-align: center;
}

.nav-text {
  font-size: 1.1rem;
  font-weight: 500;
  color: #333;
}

/* 主内容区域 */
.content {
  flex: 1;
  padding: 2rem;
  overflow-y: auto;
  height: calc(100vh - 80px);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.7), rgba(240, 230, 255, 0.7));
  animation: contentPulse 4s ease-in-out infinite;
}

@keyframes contentPulse {
  0%, 100% { background: linear-gradient(135deg, rgba(255, 255, 255, 0.7), rgba(240, 230, 255, 0.7)); }
  50% { background: linear-gradient(135deg, rgba(240, 230, 255, 0.7), rgba(255, 255, 255, 0.7)); }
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
  
  .main-layout {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    height: auto;
    border-right: none;
    border-bottom: 2px solid #e6d6ff;
    padding: 1rem 0;
  }
  
  .sidebar-nav {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .nav-item {
    flex-direction: column;
    gap: 0.5rem;
    padding: 1rem;
    min-width: 80px;
    text-align: center;
  }
  
  .nav-icon {
    font-size: 1.2rem;
  }
  
  .nav-text {
    font-size: 0.9rem;
  }
  
  .content {
    padding: 1rem;
    height: calc(100vh - 200px);
  }
}
</style>