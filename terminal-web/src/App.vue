
<template>
  <!-- 设置语言为中文 -->
  <el-config-provider :locale="locale">
    <div class="flex flex-col min-h-screen">
      <!-- 自定义丝滑进度条 -->
      <div class="page-loading-bar"></div>
      <router-view v-slot="{ Component }">
        <component :is="Component" v-if="Component"></component>
        <div v-else class="min-h-screen bg-gray-50 dark:bg-gray-900 p-6" aria-busy="true">
          <div class="mx-auto max-w-7xl animate-pulse space-y-5">
            <div class="h-14 rounded bg-gray-200 dark:bg-gray-800"></div>
            <div class="h-8 w-1/3 rounded bg-gray-200 dark:bg-gray-800"></div>
            <div class="h-56 rounded bg-gray-200 dark:bg-gray-800"></div>
          </div>
        </div>
      </router-view>
      <AnimatedToastStack
        :toasts="frontendToasts"
        position="bottom-center"
        placement="fixed"
        :on-dismiss="dismissToast"
        :labels="{ region: '操作提示' }"
        @pause="pause"
        @resume="resume"
      />
    </div>
  </el-config-provider>
</template>

<script setup>
import { onBeforeUnmount, provide } from 'vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import { AnimatedToastStack, useAnimatedToastStack } from 'beui-vue'
import 'beui-vue/style.css'
import '@/assets/beui-theme.css'
import { registerFrontendToast } from '@/composables/frontendToast'

const locale = zhCn
const { toasts: frontendToasts, showToast, dismissToast, pause, resume } = useAnimatedToastStack({ limit: 1 })

/**
 * 使用同一组 BeUI 提示显示前台操作结果，允许提示跨页面保留。
 */
function showFrontendToast(title, type = 'success') {
    showToast({ title, status: type === 'warning' ? 'info' : type, dismissible: false })
}

registerFrontendToast(showFrontendToast)
onBeforeUnmount(() => registerFrontendToast(null))

provide('showFrontendAuthToast', showFrontendToast)
provide('showFrontendToast', showFrontendToast)
</script>

<style>
/* 自定义丝滑进度条 */
.page-loading-bar {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
  z-index: 10000;
  pointer-events: none;
  background: var(--beui-primary);
  transform: scaleX(0);
  transform-origin: left;
  opacity: 0;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1),
              opacity 0.2s ease;
}

.page-loading-bar.active {
  opacity: 1;
  transform: scaleX(0.7);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-loading-bar.done {
  opacity: 0;
  transform: scaleX(1);
  transition: transform 0.15s ease-out,
              opacity 0.15s ease-out 0.1s;
}

/* 暗黑模式 body 背景色 */
.dark body {
  --tw-bg-opacity: 1;
  background-color: rgb(20 20 20 / var(--tw-bg-opacity));
}
</style>
