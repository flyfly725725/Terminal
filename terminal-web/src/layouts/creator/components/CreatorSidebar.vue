<template>
  <!-- 桌面端侧边栏 -->
  <aside class="hidden md:flex flex-col w-60 h-[calc(100vh-61px)] bg-white dark:bg-gray-800 border-r border-gray-100 dark:border-gray-700 sticky top-[61px] overflow-hidden">
    <!-- 导航菜单 -->
    <nav class="flex-1 min-h-0 overflow-y-auto px-3 py-4 space-y-1">
      <a
        v-for="item in menuItems"
        :key="item.path"
        @click="router.push(item.path)"
        @mouseenter="preloadRoute(item.path)"
        @focus="preloadRoute(item.path)"
        :class="[
          currPath === item.path
            ? 'bg-emerald-50 dark:bg-emerald-900/20 text-emerald-600 dark:text-emerald-400'
            : 'text-gray-600 dark:text-gray-400 hover:bg-gray-50 dark:hover:bg-gray-700/50 hover:text-gray-900 dark:hover:text-white'
        ]"
        class="flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors cursor-pointer"
      >
        <svg class="w-5 h-5 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24" v-html="item.icon"></svg>
        <span>{{ item.title }}</span>
      </a>
    </nav>

    <!-- 底部信息 -->
    <div class="flex-shrink-0 px-4 py-4 border-t border-gray-100 dark:border-gray-700">
      <div class="text-xs text-gray-400 text-center">
        创作者中心 v1.0
      </div>
      <div class="flex items-center justify-center gap-2 text-xs text-gray-400">
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"/>
        </svg>
        <span>2026 ByFly · 终端旁的碎语</span>
      </div>
    </div>
  </aside>

  <!-- 移动端侧边栏遮罩 -->
  <div v-if="mobileMenuOpen" class="md:hidden fixed inset-0 z-50">
    <!-- 遮罩层 -->
    <div class="absolute inset-0 bg-black/50" @click="$emit('close-mobile-menu')"></div>
    <!-- 侧边栏 -->
    <aside class="absolute left-0 top-0 bottom-0 w-64 bg-white dark:bg-gray-800 shadow-xl overflow-y-auto">
      <!-- 关闭按钮 -->
      <div class="flex items-center justify-between px-4 py-3 border-b border-gray-100 dark:border-gray-700">
        <span class="font-bold text-gray-900 dark:text-white">创作者中心</span>
        <button @click="$emit('close-mobile-menu')" class="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
          </svg>
        </button>
      </div>
      <!-- 菜单 -->
      <nav class="px-3 py-4 space-y-1">
        <a
          v-for="item in menuItems"
          :key="item.path"
          @click="router.push(item.path); $emit('close-mobile-menu')"
          @focus="preloadRoute(item.path)"
          :class="[
            currPath === item.path
              ? 'bg-emerald-50 dark:bg-emerald-900/20 text-emerald-600 dark:text-emerald-400'
              : 'text-gray-600 dark:text-gray-400 hover:bg-gray-50 dark:hover:bg-gray-700/50 hover:text-gray-900 dark:hover:text-white'
          ]"
          class="flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors cursor-pointer"
        >
          <svg class="w-5 h-5 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24" v-html="item.icon"></svg>
          <span>{{ item.title }}</span>
        </a>
      </nav>
    </aside>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { preloadRoute, preloadRoutes } from '@/router'
import { useFrontendUserStore } from '@/stores/frontend-user'

const route = useRoute()
const router = useRouter()

// 当前路由
const currPath = computed(() => route.path)

// 创作者菜单项
const creatorMenuItems = [
  {
    path: '/creator/index',
    title: '首页',
    icon: '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"/>'
  },
  {
    path: '/creator/article/list',
    title: '文章管理',
    icon: '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>'
  },
  {
    path: '/creator/wiki/list',
    title: '知识库管理',
    icon: '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>'
  },
  {
    path: '/creator/memory/list',
    title: '碎记管理',
    icon: '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>'
  },
  {
    path: '/creator/interaction/list',
    title: '互动管理',
    icon: '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 8h10M7 12h6m-7 9l-3-3V5a2 2 0 012-2h14a2 2 0 012 2v11a2 2 0 01-2 2H9l-3 3z"/>'
  }
]

const readerMenuPaths = ['/creator/index', '/creator/interaction/list']
const frontendUserStore = useFrontendUserStore()
const menuItems = computed(() => frontendUserStore.isCreator
  ? creatorMenuItems
  : creatorMenuItems.filter(item => readerMenuPaths.includes(item.path)))

onMounted(() => {
  preloadRoutes(menuItems.value.map(item => item.path))
})

defineProps({
  mobileMenuOpen: {
    type: Boolean,
    default: false
  }
})

defineEmits(['close-mobile-menu'])
</script>
