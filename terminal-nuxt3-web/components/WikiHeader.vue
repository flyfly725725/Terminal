<template>
  <header class="sticky top-0 z-50 bg-white dark:bg-gray-900 border-b border-gray-200 dark:border-gray-700">
    <div class="container max-w-screen-xl mx-auto p-4 flex items-center justify-between">
      <a href="/wiki/list" class="flex items-center">
        <span class="text-xl font-bold text-gray-900 dark:text-white">知识库</span>
      </a>
      <button @click="router.push('/')" class="text-gray-600 dark:text-gray-300 hover:text-blue-600">
        返回首页
      </button>
    </div>
  </header>
</template>

<script setup lang="ts">
const router = useRouter()
</script>
