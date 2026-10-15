<template>
  <aside class="creator-sidebar hidden md:block">
    <nav class="creator-nav" aria-label="创作者导航">
      <router-link v-for="item in menuItems" :key="item.path" :to="item.path"
                   class="creator-nav-link" :class="{ active: currPath === item.path }"
                   @mouseenter="preloadRoute(item.path)" @focus="preloadRoute(item.path)">
        <component :is="item.icon" :size="17" aria-hidden="true" />
        <span>{{ item.title }}</span>
      </router-link>
    </nav>
  </aside>
  <div v-if="mobileMenuOpen" class="creator-mobile-menu md:hidden">
    <div class="creator-menu-backdrop" @click="$emit('close-mobile-menu')"></div>
    <aside class="creator-mobile-panel" aria-label="创作者导航">
      <div class="creator-mobile-heading">
        <span>创作者中心</span>
        <button type="button" aria-label="关闭导航菜单" @click="$emit('close-mobile-menu')">
          <X :size="20" />
        </button>
      </div>
      <nav class="creator-nav">
        <router-link v-for="item in menuItems" :key="item.path" :to="item.path"
                     class="creator-nav-link" :class="{ active: currPath === item.path }"
                     @focus="preloadRoute(item.path)" @click="$emit('close-mobile-menu')">
          <component :is="item.icon" :size="18" aria-hidden="true" />
          <span>{{ item.title }}</span>
        </router-link>
      </nav>
    </aside>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { BookOpen, FileText, House, MessageSquare, MessageSquarePlus, NotebookPen, X } from 'lucide-vue-next'
import { preloadRoute } from '@/router'
import { useFrontendUserStore } from '@/stores/frontend-user'

const route = useRoute()
const frontendUserStore = useFrontendUserStore()
const currPath = computed(() => route.path)
const creatorMenuItems = [
    { path: '/creator/index', title: '首页', icon: House },
    { path: '/creator/article/list', title: '文章管理', icon: FileText },
    { path: '/creator/wiki/list', title: '知识库管理', icon: BookOpen },
    { path: '/creator/memory/list', title: '碎记管理', icon: NotebookPen },
    { path: '/creator/interaction/list', title: '互动管理', icon: MessageSquare },
    { path: '/creator/feedback/list', title: '反馈中心', icon: MessageSquarePlus }
]
const readerMenuPaths = ['/creator/index', '/creator/interaction/list', '/creator/feedback/list']
const menuItems = computed(() => frontendUserStore.isCreator
    ? creatorMenuItems
    : creatorMenuItems.filter(item => readerMenuPaths.includes(item.path)))

defineProps({
    mobileMenuOpen: { type: Boolean, default: false }
})
defineEmits(['close-mobile-menu'])
</script>

<style scoped>
.creator-sidebar {
  position: sticky;
  top: 61px;
  width: 184px;
  height: calc(100vh - 61px);
  flex: 0 0 184px;
  padding: 31px 16px 24px 0;
  border-right: 1px solid #eee;
}
.creator-nav { display: grid; align-content: start; gap: 4px; }
.creator-nav-link {
  display: flex;
  min-height: 42px;
  align-items: center;
  gap: 12px;
  padding: 0 12px;
  border-radius: 6px;
  color: #777;
  font-size: 14px;
  text-decoration: none;
  transition: color 150ms ease, background-color 150ms ease;
}
.creator-nav-link:hover, .creator-nav-link.active { background: #eef8f3; color: #059669; }
.creator-nav-link.active { font-weight: 600; }
.creator-mobile-menu { position: fixed; inset: 0; z-index: 50; }
.creator-menu-backdrop { position: absolute; inset: 0; background: rgba(0, 0, 0, .45); }
.creator-mobile-panel {
  position: absolute;
  inset: 0 auto 0 0;
  width: min(280px, 85vw);
  padding: 16px;
  overflow-y: auto;
  background: #fafafa;
}
.creator-mobile-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px 20px;
  color: #1a1a1a;
  font-size: 16px;
  font-weight: 600;
}
.creator-mobile-heading button {
  display: flex;
  width: 44px;
  height: 44px;
  align-items: center;
  justify-content: center;
}
:global(.dark) .creator-sidebar { border-color: #252525; }
:global(.dark) .creator-nav-link { color: #aaa; }
:global(.dark) .creator-nav-link:hover, :global(.dark) .creator-nav-link.active {
  background: #123428;
  color: #34d399;
}
:global(.dark) .creator-mobile-panel { background: #0a0a0a; }
:global(.dark) .creator-mobile-heading { color: #e5e5e5; }
</style>
