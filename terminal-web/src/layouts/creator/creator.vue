<template>
  <div class="creator-shell min-h-screen">
    <!-- 顶栏 -->
    <CreatorHeader @toggle-mobile-menu="mobileMenuOpen = !mobileMenuOpen" />

    <div class="creator-workspace mx-auto flex w-full max-w-6xl">
      <!-- 侧边栏 -->
      <CreatorSidebar
        :mobile-menu-open="mobileMenuOpen"
        @close-mobile-menu="mobileMenuOpen = false"
      />

      <!-- 主内容区 -->
      <main class="creator-main min-w-0 flex-1 overflow-x-hidden px-5 py-8 pb-24 sm:px-8 sm:py-10"
            :class="{ 'creator-list-main': listPagePaths.includes(currentRoute.path) }">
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
import { useRoute } from 'vue-router'
import CreatorHeader from './components/CreatorHeader.vue'
import CreatorSidebar from './components/CreatorSidebar.vue'

// 移动端菜单状态
const mobileMenuOpen = ref(false)
const currentRoute = useRoute()
const listPagePaths = [
    '/creator/article/list', '/creator/memory/list', '/creator/feedback/list', '/creator/interaction/list'
]
</script>

<style>
.creator-shell {
  min-height: 100vh;
  background: #f4f6f5;
  color: #1a1a1a;
  --el-color-primary: #10b981;
  --el-color-primary-light-3: #34d399;
  --el-color-primary-light-9: #ecfdf5;
}

.creator-workspace {
  min-height: calc(100vh - 61px);
  align-items: flex-start;
  gap: 24px;
  padding-top: 20px;
}

.creator-main {
  min-height: calc(100vh - 81px);
  background: #fff;
}

.creator-main.creator-list-main {
  height: calc(100dvh - 81px);
  min-height: 0;
  overflow: hidden;
  padding-bottom: 24px;
}

.creator-main h1 {
  letter-spacing: 0;
}

.creator-main .rounded-xl {
  border-radius: 6px;
}

.creator-main .border-gray-100 {
  border-color: #ececec;
}

.creator-main .bg-white {
  background-color: #fff;
}

.creator-main .hover\:shadow-lg:hover {
  box-shadow: none;
  border-color: #b8e9d3;
}

.creator-main .el-table {
  --el-table-border-color: #eee;
  --el-table-header-bg-color: #fff;
  --el-table-tr-bg-color: #fff;
  --el-table-row-hover-bg-color: #f7faf8;
}

.dark .creator-shell {
  background: #101412;
  color: #e5e5e5;
  --el-color-primary-light-9: #123428;
}

.dark .creator-main {
  background: #171b19;
}

.dark .creator-main .dark\:bg-gray-800 {
  background-color: #141414;
}

.dark .creator-main .dark\:border-gray-700 {
  border-color: #252525;
}

.dark .creator-main .el-table {
  --el-table-header-bg-color: #141414;
  --el-table-tr-bg-color: #141414;
  --el-table-row-hover-bg-color: #1c2822;
}

@media (max-width: 767px) {
  .creator-workspace {
    display: block;
    padding-top: 0;
  }

  .creator-main {
    min-height: calc(100vh - 61px);
  }

  .creator-main.creator-list-main {
    height: calc(100dvh - 61px);
  }
}
</style>
