<template>
  <div class="card p-5">
    <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">关于</h3>

    <!-- 站点信息 -->
    <div class="space-y-3 text-xs text-gray-500 dark:text-gray-400">
      <!-- 版权信息 -->
      <div class="flex items-center gap-2">
        <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"/>
        </svg>
        <span>© 2026 ByFly · 终端旁的碎语</span>
      </div>
      <div class="flex items-center gap-2">
        <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M12 8v4l3 2m6-2a9 9 0 11-18 0 9 9 0 0118 0z"/>
        </svg>
        <span>本站已运行 {{ runtime.days }} 天 {{ runtime.hours }} 小时</span>
      </div>
      <!-- 分隔线 -->
      <div class="border-t border-gray-100 dark:border-gray-800"></div>

      <!-- 备案信息 -->
      <div class="space-y-2">
        <!-- ICP备案 -->
        <a href="https://beian.miit.gov.cn" target="_blank" rel="noreferrer"
           class="flex items-center gap-2 hover:text-accent transition-colors group">
          <svg class="w-4 h-4 text-gray-400 group-hover:text-accent" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 12a9 9 0 01-9 9m9-9a9 9 0 00-9-9m9 9H3m9 9a9 9 0 01-9-9m9 9c1.657 0 3-4.03 3-9s-1.343-9-3-9m0 18c-1.657 0-3-4.03-3-9s1.343-9 3-9m-9 9a9 9 0 019-9"/>
          </svg>
          <span>蜀ICP备2026002273号-1</span>
        </a>

        <!-- 公安备案 -->
        <a href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598" target="_blank" rel="noreferrer"
           class="flex items-center gap-2 hover:text-accent transition-colors group">
          <img :src="Filingicon" alt="公安备案" width="16" height="16" class="opacity-60 group-hover:opacity-100 transition-opacity">
          <span>川公网安备51012402001598号</span>
        </a>
      </div>
    </div>
  </div>
  <!-- 微信搜一搜 -->
  <img :src="WxImage" alt="微信搜一搜终端旁的碎语" class="block w-auto h-auto mx-auto rounded">
</template>

<script setup>
import {onMounted, onUnmounted, ref} from 'vue'
import Filingicon from '@/assets/filingicon.png'
import WxImage from '@/assets/wx.png'

const runtime = ref({days: 0, hours: 0})
const siteLaunchTime = new Date('2025-06-09T00:00:00+08:00').getTime()
let runtimeTimer = null

onMounted(() => {
  updateRuntime()
  runtimeTimer = setInterval(updateRuntime, 60 * 1000)
})

onUnmounted(() => {
  clearInterval(runtimeTimer)
})

/**
 * 根据本站上线时间更新已运行的整天数和剩余小时数。
 */
function updateRuntime() {
  const elapsedHours = Math.floor(Math.max(0, Date.now() - siteLaunchTime) / (60 * 60 * 1000))
  runtime.value = {
    days: Math.floor(elapsedHours / 24),
    hours: elapsedHours % 24
  }
}
</script>
