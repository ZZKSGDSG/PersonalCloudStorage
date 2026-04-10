<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const form = ref({
  username: '',
  password: '',
  email: '',
  phone: ''
})
const errorMessage = ref('')
const successMessage = ref('')
const isLoading = ref(false)

// 验证规则
const validationRules = {
  username: {
    minLength: 3,
    maxLength: 20
  },
  password: {
    minLength: 4,
    maxLength: 20
  },
  email: {
    pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  },
  phone: {
    pattern: /^1[3-9]\d{9}$/
  }
}

// 计算属性：验证状态
const validationStatus = computed(() => {
  return {
    username: {
      valid: form.value.username.length >= validationRules.username.minLength && 
             form.value.username.length <= validationRules.username.maxLength,
      message: `用户名长度必须在${validationRules.username.minLength}-${validationRules.username.maxLength}个字符之间`
    },
    password: {
      valid: form.value.password.length >= validationRules.password.minLength && 
             form.value.password.length <= validationRules.password.maxLength,
      message: `密码长度必须在${validationRules.password.minLength}-${validationRules.password.maxLength}个字符之间`
    },
    email: {
      valid: !form.value.email || validationRules.email.pattern.test(form.value.email),
      message: '请输入有效的邮箱格式'
    },
    phone: {
      valid: !form.value.phone || validationRules.phone.pattern.test(form.value.phone),
      message: '请输入有效的手机号格式'
    }
  }
})

// 计算属性：表单是否有效
const isFormValid = computed(() => {
  return validationStatus.value.username.valid && 
         validationStatus.value.password.valid && 
         validationStatus.value.email.valid &&
         validationStatus.value.phone.valid &&
         form.value.username &&
         form.value.password &&
         (form.value.email || form.value.phone)
})

const handleRegister = async () => {
  console.log('=== 开始注册流程 ===')
  console.log('当前时间:', new Date().toISOString())
  console.log('表单数据:', form.value)
  console.log('验证状态:', validationStatus.value)
  console.log('表单是否有效:', isFormValid.value)
  
  if (!isFormValid.value) {
    console.error('表单验证失败')
    errorMessage.value = '请检查表单输入是否符合要求'
    return
  }

  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    console.log('=== 发送注册请求 ===')
    console.log('请求URL:', '/api/user/register')
    console.log('请求方法:', 'POST')
    console.log('请求数据:', JSON.stringify(form.value))
    
    const response = await axios.post('/api/user/register', form.value, {
      headers: {
        'Content-Type': 'application/json'
      }
    })
    
    console.log('=== 收到注册响应 ===')
    console.log('响应状态码:', response.status)
    console.log('响应数据:', JSON.stringify(response.data))
    
    console.log('=== 详细响应数据分析 ===')
    console.log('response.data:', response.data)
    console.log('response.data.success:', response.data.success)
    console.log('typeof response.data.success:', typeof response.data.success)
    console.log('response.data.message:', response.data.message)
    
    if (response.data.success === true) {
      console.log('注册成功')
      successMessage.value = response.data.message
      errorMessage.value = ''
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      console.error('注册失败，后端返回:', response.data)
      console.error('失败原因:', response.data.message)
      errorMessage.value = response.data.message || '注册失败，请稍后重试'
      successMessage.value = ''
    }
  } catch (error) {
    console.error('=== 注册请求异常 ===')
    console.error('错误类型:', error.name)
    console.error('错误消息:', error.message)
    if (error.response) {
      console.error('响应状态码:', error.response.status)
      console.error('响应数据:', JSON.stringify(error.response.data))
      console.error('响应头:', JSON.stringify(error.response.headers))
      errorMessage.value = error.response?.data?.message || '注册失败，请稍后重试'
    } else if (error.request) {
      console.error('请求已发送，但没有收到响应:', error.request)
      errorMessage.value = '网络错误，没有收到服务器响应'
    } else {
      console.error('请求配置错误:', error.config)
      errorMessage.value = '请求配置错误，请稍后重试'
    }
  } finally {
    console.log('=== 注册流程结束 ===')
    isLoading.value = false
  }
}
</script>

<template>
  <div class="auth-container">
    <h2>用户注册</h2>
    <form @submit.prevent="handleRegister" class="auth-form">
      <div class="form-group">
        <label for="username">用户名</label>
        <input
          type="text"
          id="username"
          v-model="form.username"
          placeholder="请输入用户名"
          required
        >
        <div class="validation-hint" :class="{ 'valid': validationStatus.username.valid, 'invalid': form.username && !validationStatus.username.valid }">
          {{ validationStatus.username.message }}
        </div>
      </div>
      <div class="form-group">
        <label for="email">邮箱（选填，邮箱或手机号至少填一项）</label>
        <input
          type="email"
          id="email"
          v-model="form.email"
          placeholder="请输入邮箱"
        >
        <div class="validation-hint" :class="{ 'valid': validationStatus.email.valid, 'invalid': form.email && !validationStatus.email.valid }">
          {{ validationStatus.email.message }}
        </div>
      </div>
      <div class="form-group">
        <label for="phone">手机号（选填，邮箱或手机号至少填一项）</label>
        <input
          type="tel"
          id="phone"
          v-model="form.phone"
          placeholder="请输入手机号"
        >
        <div class="validation-hint" :class="{ 'valid': validationStatus.phone.valid, 'invalid': form.phone && !validationStatus.phone.valid }">
          {{ validationStatus.phone.message }}
        </div>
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
        <div class="validation-hint" :class="{ 'valid': validationStatus.password.valid, 'invalid': form.password && !validationStatus.password.valid }">
          {{ validationStatus.password.message }}
        </div>
      </div>
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
      <button type="submit" class="auth-button" :disabled="isLoading || !isFormValid">
        {{ isLoading ? '注册中...' : '注册' }}
      </button>
      <div class="auth-link">
        已有账号？<a href="#" @click.prevent="router.push('/login')">去登录</a>
      </div>
    </form>
  </div>
</template>

<style scoped>
.auth-container {
  max-width: 500px;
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
  text-align: left;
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

.validation-hint {
  font-size: 0.9rem;
  margin-top: 0.5rem;
  color: #999;
  padding-left: 1rem;
  border-left: 3px solid #ffd6e8;
  transition: all 0.3s ease;
}

.validation-hint.valid {
  color: #2ecc71;
  border-left-color: #2ecc71;
}

.validation-hint.invalid {
  color: #e74c3c;
  border-left-color: #e74c3c;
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