import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // 개발 중 /api 요청은 Spring Boot(8081)로 전달 → CORS 설정 없이 호출 가능
    proxy: {
      // 기본 8081. 다른 백엔드로 붙이려면 API_TARGET 환경변수 사용
      '/api': process.env.API_TARGET ?? 'http://localhost:8081',
    },
  },
})
