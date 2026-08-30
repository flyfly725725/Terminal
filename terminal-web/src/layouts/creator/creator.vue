<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900">
    <!-- 顶栏 -->
    <CreatorHeader @toggle-mobile-menu="mobileMenuOpen = !mobileMenuOpen" />

    <div class="flex">
      <!-- 侧边栏 -->
      <CreatorSidebar
        :mobile-menu-open="mobileMenuOpen"
        @close-mobile-menu="mobileMenuOpen = false"
      />

      <!-- 主内容区 -->
      <main class="flex-1 overflow-x-hidden px-4 py-4 pb-24 sm:p-6 sm:pb-6">
        <router-view v-slot="{ Component, route }">
          <component v-if="Component" :is="Component" :key="route.path"></component>
          <div v-else class="animate-pulse space-y-4" aria-busy="true">
            <div class="h-9 w-1/3 rounded bg-gray-200 dark:bg-gray-700"></div>
            <div class="h-28 rounded bg-gray-200 dark:bg-gray-700"></div>
            <div class="h-56 rounded bg-gray-200 dark:bg-gray-700"></div>
          </div>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import CreatorHeader from './components/CreatorHeader.vue'
import CreatorSidebar from './components/CreatorSidebar.vue'

// 移动端菜单状态
const mobileMenuOpen = ref(false)
</script>
