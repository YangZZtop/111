import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 前端开发服务器：默认 5173 端口
// 通过 VITE_API_BASE 环境变量可覆盖后端网关地址（默认 http://localhost:8080）
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    host: true
  }
})
