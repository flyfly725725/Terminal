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
    importStyle: 'css'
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
    },
    pageTransition: { name: 'page', mode: 'out-in' },
    layoutTransition: { name: 'layout', mode: 'out-in' }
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
