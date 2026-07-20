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
        <router-view></router-view>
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
