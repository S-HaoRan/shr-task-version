import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// Vite 配置：参考 RuoYi-Vue-Plus(plus-ui) 的前端工程约定，使用路径别名 @ -> src，
// 并通过 dev 代理把 /api 转发到后端 8080，规避浏览器跨域。
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    open: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 后端接口无前缀（/auth、/tasks、/admin），故去掉 /api
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
