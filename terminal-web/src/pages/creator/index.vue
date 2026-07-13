<template>
  <div class="space-y-6">
    <!-- 欢迎区域 -->
    <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-6">
      <h1 class="text-2xl font-bold text-gray-900 dark:text-white mb-2">
        欢迎回来，{{ creatorStore.creatorInfo.nickname || '创作者' }}
      </h1>
      <p class="text-gray-500 dark:text-gray-400">
        在这里管理您的文章、知识库和碎记
      </p>
    </div>

    <!-- 统计卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <!-- 文章统计 -->
      <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-6 hover:shadow-lg transition-shadow cursor-pointer" @click="router.push('/creator/article/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="w-12 h-12 bg-blue-50 dark:bg-blue-900/20 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
            </svg>
          </div>
          <span class="text-xs text-gray-400">文章</span>
        </div>
        <div class="text-3xl font-bold text-gray-900 dark:text-white mb-1">{{ stats.articleCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">篇文章</div>
      </div>

      <!-- 知识库统计 -->
      <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-6 hover:shadow-lg transition-shadow cursor-pointer" @click="router.push('/creator/wiki/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="w-12 h-12 bg-emerald-50 dark:bg-emerald-900/20 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
            </svg>
          </div>
          <span class="text-xs text-gray-400">知识库</span>
        </div>
        <div class="text-3xl font-bold text-gray-900 dark:text-white mb-1">{{ stats.wikiCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">个知识库</div>
      </div>

      <!-- 碎记统计 -->
      <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-6 hover:shadow-lg transition-shadow cursor-pointer" @click="router.push('/creator/memory/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="w-12 h-12 bg-purple-50 dark:bg-purple-900/20 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-purple-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
            </svg>
          </div>
          <span class="text-xs text-gray-400">碎记</span>
        </div>
        <div class="text-3xl font-bold text-gray-900 dark:text-white mb-1">{{ stats.memoryCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">条碎记</div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-6">
      <h2 class="text-lg font-semibold text-gray-900 dark:text-white mb-4">快捷操作</h2>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <button
          @click="router.push('/creator/article/list')"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400 group-hover:text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">写文章</span>
        </button>
        <button
          @click="router.push('/creator/wiki/list')"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">新建知识库</span>
        </button>
        <button
          @click="router.push('/creator/memory/list')"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">写碎记</span>
        </button>
        <button
          @click="router.push('/')"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/>
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">预览博客</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCreatorStore } from '@/stores/creator'
import { getCreatorArticlePageList } from '@/api/creator/article'
import { getCreatorWikiPageList } from '@/api/creator/wiki'
import { getCreatorMemoryPageList } from '@/api/creator/memory'

const router = useRouter()
const creatorStore = useCreatorStore()

// 统计数据
const stats = ref({
  articleCount: 0,
  wikiCount: 0,
  memoryCount: 0
})

// 获取统计数据
onMounted(() => {
  // 获取文章数量
  getCreatorArticlePageList({ current: 1, size: 1 }).then(res => {
    if (res.success) {
      stats.value.articleCount = res.total || 0
    }
  })

  // 获取知识库数量
  getCreatorWikiPageList({ current: 1, size: 1 }).then(res => {
    if (res.success) {
      stats.value.wikiCount = res.total || 0
    }
  })

  // 获取碎记数量
  getCreatorMemoryPageList({ current: 1, size: 1, type: 1 }).then(res => {
    if (res.success) {
      stats.value.memoryCount = res.total || 0
    }
  })
})
</script>
