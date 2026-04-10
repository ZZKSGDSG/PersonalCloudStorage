import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router'
import axios from 'axios'

// 设置axios的基础URL
axios.defaults.baseURL = 'http://localhost:8081'

const app = createApp(App)
app.use(router)
app.mount('#app')
