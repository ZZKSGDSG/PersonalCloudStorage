<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const form = ref({
  username: '',
  password: ''
})
const errorMessage = ref('')
const successMessage = ref('')
const isLoading = ref(false)

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    errorMessage.value = '请填写所有字段'
    return
  }

  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const response = await axios.post('/api/user/login', form.value)
    if (response.data.success) {
      successMessage.value = response.data.message
      // 保存完整用户信息到localStorage
      localStorage.setItem('username', response.data.username)
      localStorage.setItem('role', response.data.role)
      localStorage.setItem('email', response.data.email || '')
      localStorage.setItem('phone', response.data.phone || '')
      localStorage.setItem('avatar', response.data.avatar || 'default-avatar.png')
      localStorage.setItem('user', JSON.stringify(response.data))
      console.log('登录成功，保存用户信息:', response.data)
      setTimeout(() => {
        router.push('/app/file-manager')
      }, 1500)
    } else {
      errorMessage.value = response.data.message
      console.log('登录失败:', response.data.message)
    }
  } catch (error) {
    errorMessage.value = error.response?.data?.message || '登录失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div class="auth-container">
    <h2>用户登录</h2>
    <form @submit.prevent="handleLogin" class="auth-form">
      <div class="form-group">
        <label for="username">用户名</label>
        <input
          type="text"
          id="username"
          v-model="form.username"
          placeholder="请输入用户名"
          required
        >
      </div>
      <div class="form-group">
        <label for="password">密码</label>
        <input
          type="password"
          id="password"
          v-model="form.password"
          placeholder="请输入密码"
          required
        >
      </div>
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
      <button type="submit" class="auth-button" :disabled="isLoading">
        {{ isLoading ? '登录中...' : '登录' }}
      </button>
      <div class="auth-link">
        没有账号？<a href="#" @click.prevent="router.push('/register')">去注册</a>
      </div>
    </form>
  </div>
</template>

<style scoped>
.auth-container {
  max-width: 450px;
  margin: 3rem auto;
  padding: 3rem;
  border: 2px solid #ffd6e8;
  border-radius: 30px;
  box-shadow: 0 12px 30px rgba(255, 107, 157, 0.2);
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  animation: fadeIn 0.8s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

h2 {
  text-align: center;
  color: #ff6b9d;
  margin-bottom: 2rem;
  font-size: 2rem;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
  animation: textGlow 2s ease-in-out infinite alternate;
}

@keyframes textGlow {
  from { text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1); }
  to { text-shadow: 0 0 20px rgba(255, 107, 157, 0.5); }
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  position: relative;
}

label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #666;
  font-size: 1.1rem;
}

input {
  width: 100%;
  padding: 1rem;
  border: 2px solid #ffd6e8;
  border-radius: 20px;
  font-size: 1rem;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background-color: rgba(255, 255, 255, 0.8);
}

input:focus {
  outline: none;
  border-color: #ff6b9d;
  box-shadow: 0 0 0 3px rgba(255, 107, 157, 0.2);
  transform: translateY(-2px);
}

.auth-button {
  background-color: #ff6b9d;
  color: white;
  border: 2px solid #ff6b9d;
  padding: 1rem;
  border-radius: 25px;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 1rem;
  box-shadow: 0 6px 12px rgba(255, 107, 157, 0.3);
}

.auth-button:hover:not(:disabled) {
  background-color: white;
  color: #ff6b9d;
  transform: translateY(-3px);
  box-shadow: 0 8px 16px rgba(255, 107, 157, 0.4);
}

.auth-button:disabled {
  background-color: #ffd6e8;
  border-color: #ffd6e8;
  color: #ff6b9d;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.error-message {
  color: #e74c3c;
  margin: 0.5rem 0;
  font-size: 0.9rem;
  text-align: center;
  padding: 0.5rem;
  border-radius: 10px;
  background-color: rgba(231, 76, 60, 0.1);
  border: 1px solid #e74c3c;
}

.success-message {
  color: #2ecc71;
  margin: 0.5rem 0;
  font-size: 0.9rem;
  text-align: center;
  padding: 0.5rem;
  border-radius: 10px;
  background-color: rgba(46, 204, 113, 0.1);
  border: 1px solid #2ecc71;
}

.auth-link {
  text-align: center;
  margin-top: 1.5rem;
  font-size: 1rem;
  color: #666;
}

.auth-link a {
  color: #ff6b9d;
  text-decoration: none;
  font-weight: bold;
  transition: all 0.3s ease;
}

.auth-link a:hover {
  text-decoration: underline;
  text-shadow: 0 0 10px rgba(255, 107, 157, 0.5);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .auth-container {
    margin: 2rem 1rem;
    padding: 2rem;
  }
  
  h2 {
    font-size: 1.8rem;
  }
}
</style>