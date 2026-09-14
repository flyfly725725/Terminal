<template>
  <footer class="border-t border-gray-100 py-6 text-center transition-colors duration-400 dark:border-gray-800">
    <div class="space-y-2 text-xs text-gray-400">
      <p>© {{ year }} {{ siteName }}</p>
      <div class="flex items-center justify-center gap-4">
        <a href="https://beian.miit.gov.cn" target="_blank" rel="noreferrer" class="transition-colors hover:text-accent">
          蜀ICP备2026002273号-1
        </a>
        <a
          href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598"
          target="_blank"
          rel="noreferrer"
          class="flex items-center transition-colors hover:text-accent"
        >
          <img :src="filingIcon" alt="公安备案" width="13" height="13" class="mr-1">
          川公网安备51012402001598号
        </a>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useBlogSettingsStore } from '~/stores/blogsettings'
import filingIcon from '~/assets/filingicon.png'

const blogSettingsStore = useBlogSettingsStore()
const siteName = computed(() => blogSettingsStore.blogSettings?.name || '终端旁的碎语')
const year = new Date().getFullYear()
</script>
