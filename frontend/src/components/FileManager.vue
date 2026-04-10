<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const files = ref([
  { id: 1, name: '文档.pdf', size: '2.5MB', type: 'PDF', date: '2024-01-25' },
  { id: 2, name: '图片.jpg', size: '1.2MB', type: 'JPG', date: '2024-01-24' },
  { id: 3, name: '视频.mp4', size: '15.3MB', type: 'MP4', date: '2024-01-23' }
])

const uploadFile = () => {
  alert('文件上传功能开发中...')
}

const downloadFile = (file) => {
  alert(`下载文件: ${file.name}`)
}

const deleteFile = (fileId) => {
  files.value = files.value.filter(file => file.id !== fileId)
  alert('文件已删除')
}

const goBack = () => {
  router.push('/home')
}
</script>

<template>
  <div class="file-manager-container">
    <header class="header">
      <h1>📁 文件管理</h1>
      <button class="back-btn" @click="goBack">返回首页</button>
    </header>
    
    <div class="content">
      <div class="toolbar">
        <button class="upload-btn" @click="uploadFile">上传文件</button>
        <div class="search-box">
          <input type="text" placeholder="搜索文件...">
        </div>
      </div>
      
      <div class="file-list">
        <table>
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
              <td>{{ file.name }}</td>
              <td>{{ file.size }}</td>
              <td>{{ file.type }}</td>
              <td>{{ file.date }}</td>
              <td class="actions">
                <button class="action-btn download" @click="downloadFile(file)">下载</button>
                <button class="action-btn delete" @click="deleteFile(file.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="files.length === 0" class="empty-state">
          <p>暂无文件，点击"上传文件"添加文件</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.file-manager-container {
  background-color: rgba(255, 255, 255, 0.95);
  padding: 2rem;
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  animation: fadeIn 0.8s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: rgba(255, 107, 157, 0.9);
  color: white;
  padding: 1.5rem;
  border-radius: 20px;
  margin-bottom: 2rem;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
}

.header h1 {
  margin: 0;
  font-size: 1.8rem;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.2);
}

.back-btn {
  background-color: rgba(255, 255, 255, 0.9);
  color: #ff6b9d;
  border: 2px solid white;
  padding: 0.8rem 1.5rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: bold;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.back-btn:hover {
  background-color: #ff6b9d;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(255, 107, 157, 0.4);
}

.content {
  background-color: rgba(255, 255, 255, 0.9);
  padding: 2rem;
  border-radius: 20px;
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.1);
  border: 2px solid #ffd6e8;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.upload-btn {
  background-color: #ff6b9d;
  color: white;
  border: 2px solid #ff6b9d;
  padding: 1rem 2rem;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: bold;
  box-shadow: 0 6px 12px rgba(255, 107, 157, 0.3);
}

.upload-btn:hover {
  background-color: white;
  color: #ff6b9d;
  transform: translateY(-3px);
  box-shadow: 0 8px 16px rgba(255, 107, 157, 0.4);
}

.search-box input {
  padding: 1rem;
  border: 2px solid #ffd6e8;
  border-radius: 20px;
  width: 350px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background-color: rgba(255, 255, 255, 0.8);
}

.search-box input:focus {
  outline: none;
  border-color: #ff6b9d;
  box-shadow: 0 0 0 3px rgba(255, 107, 157, 0.2);
  transform: translateY(-2px);
}

.file-list table {
  width: 100%;
  border-collapse: collapse;
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

th, td {
  padding: 1.2rem;
  text-align: left;
  border-bottom: 2px solid #ffd6e8;
}

th {
  background-color: rgba(255, 240, 255, 0.5);
  font-weight: bold;
  color: #333;
  font-size: 1.1rem;
}

tr:hover {
  background-color: rgba(255, 240, 255, 0.3);
  transform: translateX(5px);
  transition: all 0.3s ease;
}

.actions {
  display: flex;
  gap: 0.8rem;
}

.action-btn {
  padding: 0.8rem 1.2rem;
  border: 2px solid transparent;
  border-radius: 15px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.action-btn.download {
  background-color: #ff9ec4;
  color: white;
  border-color: #ff9ec4;
}

.action-btn.download:hover {
  background-color: white;
  color: #ff9ec4;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(255, 158, 196, 0.4);
}

.action-btn.delete {
  background-color: #ff6b9d;
  color: white;
  border-color: #ff6b9d;
}

.action-btn.delete:hover {
  background-color: white;
  color: #ff6b9d;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(255, 107, 157, 0.4);
}

.empty-state {
  text-align: center;
  padding: 4rem;
  color: #666;
  font-style: italic;
  background-color: rgba(255, 240, 255, 0.3);
  border-radius: 20px;
  border: 2px dashed #ffd6e8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .file-manager-container {
    padding: 1rem;
  }
  
  .header {
    padding: 1rem;
    flex-direction: column;
    gap: 1rem;
  }
  
  .header h1 {
    font-size: 1.5rem;
  }
  
  .toolbar {
    flex-direction: column;
    gap: 1rem;
    align-items: stretch;
  }
  
  .search-box input {
    width: 100%;
  }
  
  .file-list table {
    font-size: 0.9rem;
  }
  
  th, td {
    padding: 0.8rem;
  }
  
  .actions {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .action-btn {
    padding: 0.6rem;
    font-size: 0.8rem;
  }
}
</style>