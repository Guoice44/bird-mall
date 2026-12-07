import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

/**
 * 开发环境配置：
 * - 前端所有接口请求统一以 `/api` 开头，由 Vite 去掉前缀后转发到后端（8080）；
 * - 这样页面路由（/cart、/orders、/product/1）与接口路径（/cart/list、/order/list）不会互相抢占；
 * - 上传目录 /uploads、/avatars 单独代理，保证图片能正常显示。
 */
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      '/uploads': { target: 'http://localhost:8080', changeOrigin: true },
      '/avatars': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
  build: {
    chunkSizeWarningLimit: 1200,
    rollupOptions: {
      output: {
        manualChunks: {
          'element-plus': ['element-plus'],
          vue: ['vue', 'vue-router', 'axios'],
        },
      },
    },
  },
})
