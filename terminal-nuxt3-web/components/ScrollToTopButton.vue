<template>
  <button
    v-if="showButton"
    type="button"
    class="fixed bottom-5 right-5 z-40 flex h-10 w-10 items-center justify-center rounded-full bg-accent text-white shadow-lg transition hover:bg-emerald-600"
    aria-label="返回顶部"
    title="返回顶部"
    @click="scrollToTop"
  >
    <el-icon><ArrowUp /></el-icon>
  </button>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { ArrowUp } from '@element-plus/icons-vue'

const showButton = ref(false)

const handleScroll = () => {
  showButton.value = window.scrollY > 320
}

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => window.addEventListener('scroll', handleScroll, { passive: true }))
onBeforeUnmount(() => window.removeEventListener('scroll', handleScroll))
</script>
