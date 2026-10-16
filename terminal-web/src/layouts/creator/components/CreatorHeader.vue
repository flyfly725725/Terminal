<template>
  <header class="creator-header">
    <div class="creator-header-inner">
      <router-link class="creator-brand" to="/creator/index">
        <SiteBrand :name="blogSettingsStore.blogSettings.name || '终端旁的碎语'" />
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
import { Home, Menu, Moon, Sun } from 'lucide-vue-next'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useDark, useToggle } from '@vueuse/core'
import SiteBrand from '@/components/SiteBrand.vue'

const router = useRouter()
const route = useRoute()
const blogSettingsStore = useBlogSettingsStore()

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

defineEmits(['toggle-mobile-menu'])
</script>

<style scoped>
.creator-header {
  position: sticky;
  top: 0;
  z-index: 40;
  height: 61px;
  border-bottom: 1px solid #eee;
  background: rgba(250, 250, 250, .88);
  backdrop-filter: blur(12px);
}

.creator-header-inner {
  display: flex;
  height: 60px;
  max-width: 1152px;
  margin: 0 auto;
}

.creator-brand {
  display: flex;
  width: 184px;
  flex: 0 0 184px;
  align-items: center;
  padding: 0 18px;
  color: #1a1a1a;
  text-decoration: none;
}

.creator-header-content {
  display: flex;
  min-width: 0;
  flex: 1;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 20px 0 32px;
}

.creator-location {
  min-width: 0;
  align-items: center;
  gap: 10px;
  color: #888;
  font-size: 13px;
  white-space: nowrap;
}

.creator-location strong {
  overflow: hidden;
  color: #1a1a1a;
  font-weight: 600;
  text-overflow: ellipsis;
}

.creator-location-divider {
  color: #bbb;
}

.creator-header-actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.creator-tool-button {
  display: inline-flex;
  height: 36px;
  align-items: center;
  justify-content: center;
  border: 1px solid #eee;
  border-radius: 10px;
  background: #fff;
  color: #777;
  transition: border-color 150ms ease, color 150ms ease;
}

.creator-tool-button {
  width: 36px;
}

.creator-tool-button:hover {
  border-color: #10b981;
  color: #059669;
}

.creator-mobile-only {
  display: none;
}

:global(.dark .creator-header) {
  border-color: #222;
  background: rgba(10, 10, 10, .88);
}

:global(.dark .creator-brand) {
  color: #edf1f2;
}

:global(.dark .creator-location),
:global(.dark .creator-tool-button) {
  color: #a5b0b8;
}

:global(.dark .creator-tool-button) {
  border-color: #222;
  background: #141414;
}

:global(.dark .creator-location strong) {
  color: #edf1f2;
}

:global(.dark .creator-location-divider) {
  color: #718089;
}

:global(.dark .creator-tool-button:hover) {
  border-color: #10b981;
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
    padding: 0 12px;
    border-right: 0;
  }

  .creator-header-content {
    flex: 0 0 auto;
    padding: 0 8px 0 0;
  }
}
</style>
