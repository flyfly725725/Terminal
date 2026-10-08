<template>
  <header class="creator-header">
    <div class="creator-header-inner">
      <router-link class="creator-brand" to="/creator/index">
        <SiteBrand name="创作者中心" subtitle="CREATOR SPACE" />
      </router-link>

      <div class="creator-header-content">
        <div class="creator-location hidden md:flex" aria-label="当前位置">
          <span>创作者中心</span>
          <span class="creator-location-divider">/</span>
          <strong>{{ route.meta.title || '首页' }}</strong>
        </div>

        <div class="creator-header-actions">
          <el-tooltip content="返回前台" placement="bottom">
            <button class="creator-tool-button creator-desktop-only" type="button" aria-label="返回前台"
                    @click="router.push('/')">
              <Home :size="18" />
            </button>
          </el-tooltip>
          <el-tooltip content="切换主题" placement="bottom">
            <button class="creator-tool-button" type="button" aria-label="切换主题" @click="toggleDark()">
              <Sun v-if="isDark" :size="18" />
              <Moon v-else :size="18" />
            </button>
          </el-tooltip>
          <el-dropdown trigger="click" @command="handleCommand">
            <button class="creator-account-button" type="button" aria-label="账户菜单">
              <span class="creator-avatar">{{ (creatorStore.creatorInfo.nickName || '创').slice(0, 1) }}</span>
              <span class="creator-account-name hidden sm:inline">
                {{ creatorStore.creatorInfo.nickName || '创作者' }}
              </span>
              <ChevronDown class="hidden sm:block" :size="15" />
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="frontend">返回前台</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <button class="creator-tool-button creator-mobile-only" type="button" aria-label="打开导航菜单"
                  @click="$emit('toggle-mobile-menu')">
            <Menu :size="20" />
          </button>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { ChevronDown, Home, Menu, Moon, Sun } from 'lucide-vue-next'
import { showMessage } from '@/composables/util'
import { useCreatorStore } from '@/stores/creator'
import { useDark, useToggle } from '@vueuse/core'
import SiteBrand from '@/components/SiteBrand.vue'

const router = useRouter()
const route = useRoute()
const creatorStore = useCreatorStore()

// 暗色模式
const isDark = useDark({
  onChanged(dark) {
    if (dark) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  },
})
const toggleDark = useToggle(isDark)

/**
 * 处理账户菜单中的前台跳转与退出操作。
 */
const handleCommand = (command) => {
  if (command === 'frontend') router.push('/')
  if (command === 'logout') handleLogout()
}

/**
 * 清除创作者会话并返回前台。
 */
const handleLogout = () => {
  creatorStore.logout()
  showMessage('退出登录成功')
  router.push('/')
}

defineEmits(['toggle-mobile-menu'])
</script>

<style scoped>
.creator-header {
  position: sticky;
  top: 0;
  z-index: 40;
  height: 61px;
  border-bottom: 1px solid #e3e8ea;
  background: #fff;
}

.creator-header-inner {
  display: flex;
  height: 60px;
}

.creator-brand {
  display: flex;
  width: 240px;
  flex: 0 0 240px;
  align-items: center;
  padding: 0 18px;
  border-right: 1px solid #e3e8ea;
  color: #1f2933;
  text-decoration: none;
}

.creator-header-content {
  display: flex;
  min-width: 0;
  flex: 1;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 24px;
}

.creator-location {
  min-width: 0;
  align-items: center;
  gap: 10px;
  color: #66727c;
  font-size: 13px;
  white-space: nowrap;
}

.creator-location strong {
  overflow: hidden;
  color: #1f2933;
  font-weight: 600;
  text-overflow: ellipsis;
}

.creator-location-divider {
  color: #a4afb5;
}

.creator-header-actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.creator-tool-button,
.creator-account-button {
  display: inline-flex;
  height: 36px;
  align-items: center;
  justify-content: center;
  border: 1px solid transparent;
  border-radius: 6px;
  color: #52616b;
  transition: background-color 150ms ease, color 150ms ease;
}

.creator-tool-button {
  width: 36px;
}

.creator-account-button {
  gap: 8px;
  padding: 0 5px;
}

.creator-tool-button:hover,
.creator-account-button:hover {
  background: #f1f5f4;
  color: #047857;
}

.creator-avatar {
  display: flex;
  width: 28px;
  height: 28px;
  flex: 0 0 28px;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #e5f4ed;
  color: #047857;
  font-size: 12px;
  font-weight: 700;
}

.creator-account-name {
  max-width: 112px;
  overflow: hidden;
  color: #1f2933;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.creator-mobile-only {
  display: none;
}

:global(.dark .creator-header) {
  border-color: #384148;
  background: #20262b;
}

:global(.dark .creator-brand) {
  border-color: #384148;
  color: #edf1f2;
}

:global(.dark .creator-location),
:global(.dark .creator-tool-button),
:global(.dark .creator-account-button) {
  color: #a5b0b8;
}

:global(.dark .creator-location strong),
:global(.dark .creator-account-name) {
  color: #edf1f2;
}

:global(.dark .creator-location-divider) {
  color: #718089;
}

:global(.dark .creator-avatar) {
  background: #264538;
  color: #96e8c0;
}

:global(.dark .creator-tool-button:hover),
:global(.dark .creator-account-button:hover) {
  background: #303a40;
  color: #74e0b7;
}

@media (max-width: 767px) {
  .creator-desktop-only {
    display: none;
  }

  .creator-mobile-only {
    display: inline-flex;
  }

  .creator-brand {
    width: auto;
    min-width: 0;
    flex: 1;
    padding: 0 14px;
    border-right: 0;
  }

  .creator-header-content {
    flex: 0 0 auto;
    padding: 0 12px 0 0;
  }
}
</style>
