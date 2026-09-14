<template>
  <header class="site-header">
    <div class="site-header-inner mx-auto flex h-[60px] max-w-5xl items-center justify-between px-5">
      <NuxtLink to="/creator" class="text-gray-900 dark:text-white hover:text-accent">
        <SiteBrand name="创作者中心" subtitle="CREATOR SPACE" />
      </NuxtLink>

      <div class="flex items-center gap-2">
        <button type="button" class="theme-btn" title="返回前台" aria-label="返回前台" @click="navigateTo('/')">
          <el-icon><HomeFilled /></el-icon>
        </button>
        <button type="button" class="theme-btn" :title="isDark ? '切换浅色模式' : '切换深色模式'" :aria-label="isDark ? '切换浅色模式' : '切换深色模式'" @click="toggleDark">
          <el-icon><Sunny v-if="isDark" /><Moon v-else /></el-icon>
        </button>
        <button type="button" class="theme-btn" title="退出登录" aria-label="退出登录" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
        </button>
        <button type="button" class="theme-btn md:hidden" :aria-expanded="mobileMenuOpen" aria-label="打开创作者菜单" title="创作者菜单" @click="$emit('toggle-mobile-menu')">
          <el-icon><Close v-if="mobileMenuOpen" /><Menu v-else /></el-icon>
        </button>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { Close, HomeFilled, Menu, Moon, Sunny, SwitchButton } from '@element-plus/icons-vue'
import { useCreatorStore } from '~/stores/creator'
import { useDarkMode } from '~/composables/useDarkMode'
import { showMessage } from '~/composables/useUtil'

defineProps<{ mobileMenuOpen: boolean }>()
defineEmits<{ (event: 'toggle-mobile-menu'): void }>()

const creatorStore = useCreatorStore()
const { isDark, toggle: toggleDark } = useDarkMode()

const handleLogout = async () => {
  await creatorStore.logout()
  showMessage('退出登录成功')
  await navigateTo('/')
}
</script>
