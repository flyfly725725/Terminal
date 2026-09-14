export default defineNuxtConfig({
  devtools: { enabled: false },

  ssr: true,

  experimental: {
    appManifest: false
  },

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
    pageTransition: { name: 'page', mode: 'out-in' },
    layoutTransition: { name: 'layout', mode: 'out-in' },
    head: {
      htmlAttrs: {
        lang: 'zh-CN'
      },
      title: '终端旁的碎语',
      titleTemplate: '%s · 终端旁的碎语',
      meta: [
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: '终端旁的碎语，记录技术实践、阅读思考与日常碎记。' },
        { name: 'theme-color', content: '#fafafa' },
        { property: 'og:site_name', content: '终端旁的碎语' },
        { property: 'og:locale', content: 'zh_CN' }
      ],
      link: [
        { rel: 'icon', type: 'image/svg+xml', href: '/favicon.svg' }
      ],
      script: [
        {
          children: `(function(){try{var t=localStorage.getItem('terminal-theme');var d=t==='dark'||(!t&&window.matchMedia('(prefers-color-scheme: dark)').matches);if(d)document.documentElement.classList.add('dark')}catch(e){}})()`
        }
      ]
    }
  },

  css: ['~/assets/main.css'],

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
    apiServerBase: process.env.NUXT_API_SERVER_BASE || 'http://localhost:8881/blog',
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || '/api',
      siteUrl: process.env.NUXT_PUBLIC_SITE_URL || ''
    }
  },

  routeRules: {
    '/admin/index': { redirect: '/admin' },
    '/admin/login': { redirect: '/login' },
    '/admin/blog/setting': { redirect: '/admin/blog-setting' },
    '/creator/index': { redirect: '/creator' }
  },

  typescript: {
    strict: true
  },

  compatibilityDate: '2024-04-03',

  devServer: {
    port: 3001
  }
})
