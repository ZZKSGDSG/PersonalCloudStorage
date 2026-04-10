<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const user = ref({
  username: localStorage.getItem('username') || 'Guest',
  role: localStorage.getItem('role') || 'user'
})

const isAdmin = computed(() => {
  return user.value.role === 'admin'
})

const navigateTo = (routeName) => {
  if (routeName === 'blog-home') {
    router.push('/app/blog')
  } else if (routeName === 'fileManager') {
    router.push('/app/file-manager')
  } else if (routeName === 'fileShare') {
    router.push('/app/file-share')
  } else if (routeName === 'personalBlog') {
    router.push('/app/personal-blog')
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
  <div class="home-container">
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
          <div class="nav-item" @click="navigateTo('fileManager')">
            <span class="nav-icon">📁</span>
            <span class="nav-text">文件管理</span>
          </div>
          <div class="nav-item" @click="navigateTo('fileShare')">
            <span class="nav-icon">🔗</span>
            <span class="nav-text">文件分享</span>
          </div>
          <div class="nav-item" @click="navigateTo('blog-home')">
            <span class="nav-icon">✍️</span>
            <span class="nav-text">个人博客</span>
          </div>
          <div class="nav-item" @click="navigateTo('onlineReading')">
            <span class="nav-icon">📚</span>
            <span class="nav-text">在线阅读</span>
          </div>
          <div class="nav-item" @click="navigateTo('forum')">
            <span class="nav-icon">💬</span>
            <span class="nav-text">论坛交流</span>
          </div>
          <div class="nav-item" @click="navigateTo('userManagement')">
            <span class="nav-icon">👤</span>
            <span class="nav-text">用户管理</span>
          </div>
          <div v-if="isAdmin" class="nav-item" @click="navigateTo('admin')">
            <span class="nav-icon">⚙️</span>
            <span class="nav-text">管理员模块</span>
          </div>
        </nav>
      </aside>
      
      <!-- 主内容区域 -->
      <main class="content">
        <section class="dashboard">
          <h2>欢迎使用个人云存储系统</h2>
          <p>这是一个功能完整的个人云存储平台，提供以下功能：</p>
          <div class="feature-grid">
            <div class="feature-card" @click="navigateTo('fileManager')">
              <h3>📁 文件管理</h3>
              <p>上传、下载、管理您的文件，支持多种文件类型</p>
            </div>
            <div class="feature-card" @click="navigateTo('fileShare')">
              <h3>🔗 文件分享</h3>
              <p>生成分享链接，与他人分享您的文件</p>
            </div>
            <div class="feature-card" @click="navigateTo('blog-home')">
              <h3>✍️ 个人博客</h3>
              <p>记录生活，分享知识，创建您的个人博客</p>
            </div>
            <div class="feature-card" @click="navigateTo('onlineReading')">
              <h3>📚 在线阅读</h3>
              <p>在线阅读电子书，支持多种格式</p>
            </div>
            <div class="feature-card" @click="navigateTo('forum')">
              <h3>💬 论坛交流</h3>
              <p>参与讨论，与其他用户交流</p>
            </div>
            <div class="feature-card" @click="navigateTo('userManagement')">
              <h3>👤 用户管理</h3>
              <p>管理您的个人信息和账户设置</p>
            </div>
            <div v-if="isAdmin" class="feature-card" @click="navigateTo('admin')">
              <h3>⚙️ 管理员模块</h3>
              <p>管理系统用户和设置（仅限管理员）</p>
            </div>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: rgba(249, 240, 255, 0.8);
  backdrop-filter: blur(10px);
}

.header {
  background-color: rgba(255, 107, 157, 0.9);
  color: white;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
  border-bottom-left-radius: 30px;
  border-bottom-right-radius: 30px;
  margin-bottom: 0;
}

.header h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
  animation: textGlow 2s ease-in-out infinite alternate;
}

@keyframes textGlow {
  from { text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2); }
  to { text-shadow: 0 0 20px rgba(255, 255, 255, 0.8); }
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
  color: #ff6b9d;
  border: 2px solid white;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: bold;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.logout-btn:hover {
  background-color: #ff6b9d;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(255, 107, 157, 0.4);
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
  border-right: 2px solid #ffd6e8;
  box-shadow: 2px 0 10px rgba(255, 107, 157, 0.1);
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
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: rgba(255, 240, 255, 0.5);
  border: 2px solid transparent;
}

.nav-item:hover {
  background-color: rgba(255, 107, 157, 0.1);
  border-color: #ffd6e8;
  transform: translateX(5px);
  box-shadow: 0 4px 8px rgba(255, 107, 157, 0.2);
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
}

.dashboard {
  background-color: rgba(255, 255, 255, 0.95);
  padding: 3rem;
  border-radius: 30px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  animation: fadeIn 0.8s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.dashboard h2 {
  margin-top: 0;
  color: #ff6b9d;
  font-size: 2.2rem;
  text-align: center;
  margin-bottom: 1.5rem;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
}

.dashboard p {
  color: #666;
  margin-bottom: 3rem;
  text-align: center;
  font-size: 1.1rem;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
}

.feature-card {
  background-color: rgba(255, 255, 255, 0.9);
  padding: 2rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid #ffd6e8;
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(45deg, transparent, rgba(255, 107, 157, 0.1), transparent);
  transform: rotate(45deg);
  animation: shine 3s ease-in-out infinite;
  opacity: 0;
}

.feature-card:hover::before {
  opacity: 1;
}

@keyframes shine {
  0% { transform: translateX(-100%) rotate(45deg); }
  100% { transform: translateX(100%) rotate(45deg); }
}

.feature-card:hover {
  transform: translateY(-10px) scale(1.03);
  box-shadow: 0 12px 24px rgba(255, 107, 157, 0.3);
  border-color: #ff6b9d;
}

.feature-card h3 {
  margin-top: 0;
  color: #ff6b9d;
  font-size: 1.4rem;
  margin-bottom: 1rem;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
}

.feature-card p {
  margin-bottom: 0;
  color: #666;
  font-size: 1rem;
  text-align: left;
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
    border-bottom: 2px solid #ffd6e8;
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
  
  .dashboard {
    padding: 2rem;
  }
  
  .feature-grid {
    grid-template-columns: 1fr;
  }
}
</style>