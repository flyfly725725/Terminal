<template>
  <div class="flex items-center justify-center min-h-screen bg-gray-100">
    <div class="text-center">
      <h1 class="text-6xl font-bold text-gray-800">{{ error?.statusCode }}</h1>
      <p class="text-xl text-gray-600 mt-4">{{ error?.message }}</p>
      <button
        class="mt-6 px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
        @click="handleError"
      >
        返回首页
      </button>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  error: Object
})

const handleError = () => clearError({ redirect: '/' })
</script>
