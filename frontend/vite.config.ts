import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  test: { environment: 'jsdom' },
  server: {
    proxy: {
      '/transactions': process.env.TRANSACTIONS_API_TARGET ?? 'http://127.0.0.1:8080',
    },
  },
})
