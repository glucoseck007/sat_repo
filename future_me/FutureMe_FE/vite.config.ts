import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react-swc'

export default defineConfig({
  plugins: [
    react()
  ],
  css: {
    preprocessorOptions: {
      scss: {
        api: 'modern-compiler' 
      }
    }
  },
  build: {
    assetsDir: 'assets',
  },

  server: {
    strictPort: true
  },

  preview: {
    allowedHosts: ['1.phamanh.id.vn', 'futureme.com.vn', 'futureme.phamanh.id.vn']
  }
})
