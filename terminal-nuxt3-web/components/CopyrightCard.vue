<template>
  <section class="card p-5">
    <h2 class="mb-3 text-sm font-semibold text-gray-900 dark:text-white">关于</h2>

    <div class="space-y-3 text-xs text-gray-500 dark:text-gray-400">
      <div class="flex items-center gap-2">
        <svg class="h-4 w-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"/>
        </svg>
        <span>© 2026 ByFly · 终端旁的碎语</span>
      </div>

      <div class="border-t border-gray-100 dark:border-gray-800"></div>

      <div class="space-y-2">
        <a
          href="https://beian.miit.gov.cn"
          target="_blank"
          rel="noreferrer"
          class="group flex items-center gap-2 transition-colors hover:text-accent"
        >
          <svg class="h-4 w-4 text-gray-400 group-hover:text-accent" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 12a9 9 0 01-9 9m9-9a9 9 0 00-9-9m9 9H3m9 9a9 9 0 01-9-9m9 9c1.657 0 3-4.03 3-9s-1.343-9-3-9m0 18c-1.657 0-3-4.03-3-9s1.343-9 3-9m-9 9a9 9 0 019-9"/>
          </svg>
          <span>蜀ICP备2026002273号-1</span>
        </a>

        <a
          href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598"
          target="_blank"
          rel="noreferrer"
          class="group flex items-center gap-2 transition-colors hover:text-accent"
        >
          <img :src="filingIcon" alt="公安备案" width="16" height="16" class="opacity-60 transition-opacity group-hover:opacity-100">
          <span>川公网安备51012402001598号</span>
        </a>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import filingIcon from '~/assets/filingicon.png'
</script>
