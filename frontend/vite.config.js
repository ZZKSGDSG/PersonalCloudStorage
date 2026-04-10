import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
    },
    // 开发服务器优化
    hmr: {
      overlay: false
    }
  },
  build: {
    // 生产构建优化
    target: 'esnext',
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: true,
        drop_debugger: true
      }
    },
    rollupOptions: {
      output: {
        // 代码分割
        manualChunks: {
          'vendor': ['vue', 'vue-router', 'axios'],
          'editor': ['quill'],
          'highlight': ['highlight.js']
        },
        // 静态资源优化
        chunkFileNames: 'assets/js/[name]-[hash].js',
        entryFileNames: 'assets/js/[name]-[hash].js',
        assetFileNames: (assetInfo) => {
          const info = assetInfo.name.split('.')
          const ext = info[info.length - 1]
          if (/\.(png|jpe?g|gif|svg|webp|ico)$/i.test(assetInfo.name)) {
            return 'assets/images/[name]-[hash][extname]'
          }
          if (/\.(woff2?|eot|ttf|otf)$/i.test(assetInfo.name)) {
            return 'assets/fonts/[name]-[hash][extname]'
          }
          if (ext === 'css') {
            return 'assets/css/[name]-[hash][extname]'
          }
          return 'assets/[name]-[hash][extname]'
        }
      }
    },
    // 压缩报告
    reportCompressedSize: false,
    // 源映射（生产环境关闭）
    sourcemap: false
  },
  // 依赖优化
  optimizeDeps: {
    include: ['vue', 'vue-router', 'axios', 'quill', 'highlight.js'],
    exclude: []
  },
  // 预览配置
  preview: {
    port: 4173,
    host: true
  }
})
