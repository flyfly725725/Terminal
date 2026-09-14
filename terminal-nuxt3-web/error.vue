<template>
  <div class="flex min-h-screen items-center justify-center bg-[#fafafa] dark:bg-[#0a0a0a]">
    <div class="text-center">
      <h1 class="text-6xl font-bold text-gray-800 dark:text-white">{{ error?.statusCode || 404 }}</h1>
      <p class="text-xl text-gray-600 dark:text-gray-400 mt-4">{{ error?.message || '页面不存在' }}</p>
      <button
        class="mt-6 px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
        @click="handleError"
      >
        返回首页
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  error?: {
    statusCode?: number
    message?: string
  }
}>()

const handleError = () => clearError({ redirect: '/' })
</script>
