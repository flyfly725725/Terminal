<template>
  <div class="bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5 transition-colors duration-300">
    <div class="text-xs text-gray-400 space-y-2 text-center">
      <span>© 2026 ByFly · 终端旁的碎语</span>
      <div class="flex items-center justify-center gap-4">
        <a href="https://beian.miit.gov.cn" class="hover:text-accent transition-colors">蜀ICP备2026002273号-1</a>
        <a href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598" rel="noreferrer" target="_blank" class="flex items-center hover:text-accent transition-colors">
          <img :src="Filingicon" alt="公安备案" width="13" height="13" class="mr-1">
          川公网安备51012402001598号
        </a>
      </div>
    </div>
  </div>
</template>

<script setup>
import Filingicon from '@/assets/filingicon.png'
</script>
