export default defineNuxtConfig({
  devtools: { enabled: false },

  ssr: false,

  modules: [
    '@element-plus/nuxt',
    '@pinia/nuxt',
    '@vueuse/nuxt'
  ],

  elementPlus: {
    icon: 'ElIcon',
    importStyle: 'css',
    locales: {
      zhCn: {
        el: {
          pagination: {
            total: '共 {total} 条',
            pagesize: '条/页',
            prev: '上一页',
            next: '下一页',
            pager: '{pager}',
            jumper: '跳至'
          }
        }
      }
    }
  },

  app: {
    head: {
      title: 'Terminal 博客',
      meta: [
        { name: 'description', content: '一个现代化的博客系统' }
      ],
      link: [
        { rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' }
      ]
    }
  },

  css: ['~/assets/css/main.css'],

  postcss: {
    plugins: {
      tailwindcss: {},
      autoprefixer: {}
    }
  },

  build: {
    transpile: ['element-plus', 'pinia-plugin-persistedstate']
  },

  vite: {
    optimizeDeps: {
      include: ['element-plus', 'pinia-plugin-persistedstate']
    },
    server: {
      proxy: {
        '/api': {
          target: 'http://localhost:8881/blog',
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api/, '')
        }
      }
    }
  },

  runtimeConfig: {
    public: {
      apiBase: '/api'
    }
  },

  typescript: {
    strict: true
  },

  compatibilityDate: '2024-04-03',

  devServer: {
    port: 3001
  }
})
