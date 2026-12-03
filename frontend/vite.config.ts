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
  // 生产构建：去掉 console/debugger，压缩体积；CSS 拆分随 chunk，首屏只加载所需部分
  esbuild: {
    drop: process.env.NODE_ENV === 'production' ? ['console', 'debugger'] : []
  },
  build: {
    target: 'es2019',
    cssCodeSplit: true,
    chunkSizeWarningLimit: 900,
    // 分包策略：把稳定的三方库单独拆出，业务代码变更不影响 vendor 缓存
    rollupOptions: {
      output: {
        manualChunks: {
          'vendor-vue': ['vue', 'vue-router', 'pinia'],
          'vendor-ui': ['element-plus'],
          'vendor-icons': ['@element-plus/icons-vue'],
          'vendor-http': ['axios']
        }
      }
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
