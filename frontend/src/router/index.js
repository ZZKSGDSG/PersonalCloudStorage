import { createRouter, createWebHistory } from 'vue-router'
import Register from '../components/Register.vue'
import Login from '../components/Login.vue'
import Home from '../components/Home.vue'
import Layout from '../components/Layout.vue'
import FileManager from '../components/FileManagement.vue'
import FileShare from '../components/FileShare.vue'
import FileShareAccess from '../components/FileShareAccess.vue'
import PersonalBlog from '../components/PersonalBlog.vue'
import OnlineReading from '../components/OnlineReading.vue'
import Forum from '../components/Forum.vue'
import UserManagement from '../components/UserManagement.vue'
import Admin from '../components/Admin.vue'
import BlogHome from '../components/BlogHome.vue'
import BlogPostDetail from '../components/BlogPostDetail.vue'
import BlogEditor from '../components/BlogEditor.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'login',
      component: Login
    },
    {
      path: '/share/:shareLink',
      name: 'fileShareAccess',
      component: FileShareAccess
    },
    {
      path: '/login',
      name: 'login2',
      component: Login
    },
    {
      path: '/register',
      name: 'register',
      component: Register
    },
    {
      path: '/home',
      name: 'home',
      component: Home
    },
    {
      path: '/app',
      component: Layout,
      children: [
        {
          path: 'file-manager',
          name: 'fileManager',
          component: FileManager
        },
        {
          path: 'file-share',
          name: 'fileShare',
          component: FileShare
        },
        {
          path: 'personal-blog',
          name: 'personalBlog',
          component: PersonalBlog
        },
        {
          path: 'online-reading',
          name: 'onlineReading',
          component: OnlineReading
        },
        {
          path: 'forum',
          name: 'forum',
          component: Forum
        },
        {
          path: 'user-management',
          name: 'userManagement',
          component: UserManagement
        },
        {
          path: 'admin',
          name: 'admin',
          component: Admin
        },
        {
          path: 'blog',
          name: 'blog-home',
          component: BlogHome
        },
        {
          path: 'blog/post/:id',
          name: 'blog-post-detail',
          component: BlogPostDetail
        },
        {
          path: 'blog/editor',
          name: 'blog-editor',
          component: BlogEditor
        },
        {
          path: 'blog/editor/:id',
          name: 'blog-editor-edit',
          component: BlogEditor
        }
      ]
    }
  ]
})

export default router