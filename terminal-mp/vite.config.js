import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'
import { fileURLToPath } from 'node:url'

export default defineConfig({
  plugins: [
    uni()
  ],
    css: {
        preprocessorOptions: {
            scss: {
                includePaths: [fileURLToPath(new URL('./src', import.meta.url))]
            }
        }
    },
  server: {
    port: 5174,
    proxy: {
      '/api': {
        //target: 'http://localhost:8881/blog',
        target: 'https://byfly.top/api',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
