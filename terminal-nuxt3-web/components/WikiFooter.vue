<template>
  <footer class="border-t border-gray-100 py-6 text-center dark:border-gray-800">
    <p class="text-xs text-gray-400">知识库 · {{ siteName }}</p>
  </footer>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useBlogSettingsStore } from '~/stores/blogsettings'

const blogSettingsStore = useBlogSettingsStore()
const siteName = computed(() => blogSettingsStore.blogSettings?.name || '终端旁的碎语')
</script>
