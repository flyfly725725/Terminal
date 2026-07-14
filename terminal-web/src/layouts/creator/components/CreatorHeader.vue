<template>
  <header class="site-header">
    <div class="max-w-7xl mx-auto flex items-center justify-between px-5 py-3">
      <!-- 博客 LOGO、博客名称 -->
      <a @click="router.push('/creator/index')" class="text-lg font-bold tracking-tight text-gray-900 dark:text-white hover:text-accent transition-colors cursor-pointer">
        创作者中心
      </a>

      <!-- 右侧按钮组 -->
      <div class="flex items-center gap-2">
        <!-- 返回前台 -->
        <button class="theme-btn" @click="router.push('/')" title="返回前台">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"/>
          </svg>
        </button>

        <!-- 主题切换 -->
        <button class="theme-btn" @click="toggleDark()" title="切换主题">
          <svg class="w-4 h-4 dark:hidden" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z"/>
          </svg>
          <svg class="w-4 h-4 hidden dark:block" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z"/>
          </svg>
        </button>

        <!-- 退出登录 -->
        <button class="theme-btn" @click="handleLogout" title="退出登录">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
          </svg>
        </button>

        <!-- 移动端菜单按钮 -->
        <button class="theme-btn md:hidden" @click="$emit('toggle-mobile-menu')">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16"/>
          </svg>
        </button>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { showMessage } from '@/composables/util'
import { useCreatorStore } from '@/stores/creator'
import { useDark, useToggle } from '@vueuse/core'

const router = useRouter()
const creatorStore = useCreatorStore()

// 暗色模式
const isDark = useDark({
  onChanged(dark) {
    if (dark) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  },
})
const toggleDark = useToggle(isDark)

// 退出登录
const handleLogout = () => {
  creatorStore.logout().then(() => {
    showMessage('退出登录成功')
    router.push('/')
  })
}

defineEmits(['toggle-mobile-menu'])
</script>

<style scoped>
.site-header {
  @apply bg-white dark:bg-gray-800 border-b border-gray-100 dark:border-gray-700 sticky top-0 z-40 backdrop-blur-sm bg-opacity-90 dark:bg-opacity-90;
}

.theme-btn {
  @apply flex items-center justify-center w-9 h-9 rounded-lg text-gray-500 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors;
}
</style>
