<template>
  <aside class="hidden h-[calc(100vh-61px)] w-60 shrink-0 flex-col border-r border-gray-100 bg-white dark:border-gray-700 dark:bg-gray-800 md:sticky md:top-[61px] md:flex md:overflow-hidden">
    <nav class="min-h-0 flex-1 space-y-1 overflow-y-auto px-3 py-4" aria-label="创作者导航">
      <NuxtLink
        v-for="item in menuItems"
        :key="item.path"
        :to="item.path"
        class="creator-nav-link"
        :class="{ active: isActive(item.path) }"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.title }}</span>
      </NuxtLink>
    </nav>
    <div class="flex shrink-0 flex-col items-center gap-1 border-t border-gray-100 px-4 py-4 text-xs text-gray-400 dark:border-gray-700">
      <span>创作者中心 v1.0</span>
      <span class="flex items-center gap-1"><el-icon><CircleCheck /></el-icon>2026 ByFly · 终端旁的碎语</span>
    </div>
  </aside>

  <div v-if="mobileMenuOpen" class="fixed inset-0 z-[70] md:hidden">
    <div class="absolute inset-0 bg-black/50" aria-hidden="true" @click="$emit('close-mobile-menu')"></div>
    <aside class="relative h-full w-64 bg-white shadow-xl dark:bg-gray-800">
      <div class="flex items-center justify-between border-b border-gray-100 px-4 py-4 dark:border-gray-800">
        <span class="font-semibold text-gray-900 dark:text-white">创作者中心</span>
        <button type="button" class="theme-btn !h-8 !w-8 !rounded-md" aria-label="关闭创作者菜单" title="关闭菜单" @click="$emit('close-mobile-menu')">
          <el-icon><Close /></el-icon>
        </button>
      </div>
      <nav class="space-y-1 px-3 py-4" aria-label="移动端创作者导航">
        <NuxtLink
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="creator-nav-link"
          :class="{ active: isActive(item.path) }"
          @click="$emit('close-mobile-menu')"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </NuxtLink>
      </nav>
    </aside>
  </div>
</template>

<script setup lang="ts">
import { ChatDotRound, CircleCheck, Close, Document, DocumentCopy, HomeFilled, Reading } from '@element-plus/icons-vue'
import { useFrontendUserStore } from '~/stores/frontend-user'

defineProps<{ mobileMenuOpen: boolean }>()
defineEmits<{ (event: 'close-mobile-menu'): void }>()

const route = useRoute()
const userStore = useFrontendUserStore()
const allItems = [
  { path: '/creator', title: '首页', icon: HomeFilled },
  { path: '/creator/article/list', title: '文章管理', icon: Document },
  { path: '/creator/wiki/list', title: '知识库管理', icon: Reading },
  { path: '/creator/memory/list', title: '碎记管理', icon: DocumentCopy },
  { path: '/creator/interaction/list', title: '互动管理', icon: ChatDotRound }
]
const menuItems = computed(() => userStore.isCreator ? allItems : allItems.filter(item => ['/creator', '/creator/interaction/list'].includes(item.path)))
const isActive = (path: string) => path === '/creator' ? route.path === '/creator' : route.path.startsWith(path)
</script>

<style scoped>
.creator-nav-link { display: flex; align-items: center; gap: 12px; padding: 10px 12px; color: #4b5563; border-radius: 8px; font-size: 14px; font-weight: 500; transition: color .2s, background-color .2s; }
.creator-nav-link:hover { color: #111827; background: #f3f4f6; }
.creator-nav-link.active { color: #059669; background: #ecfdf5; font-weight: 600; }
:global(.dark) .creator-nav-link { color: #9ca3af; }
:global(.dark) .creator-nav-link:hover { color: #f3f4f6; background: #1f2937; }
:global(.dark) .creator-nav-link.active { color: #6ee7b7; background: rgba(16, 185, 129, .12); }
</style>
