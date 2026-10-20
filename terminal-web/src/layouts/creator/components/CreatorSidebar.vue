<template>
  <aside class="creator-sidebar hidden md:block">
    <nav class="creator-nav" aria-label="创作者导航">
      <router-link to="/" class="creator-nav-link"
                   @mouseenter="preloadRoute('/')" @focus="preloadRoute('/')">
        <Home :size="17" aria-hidden="true" />
        <span>首页</span>
      </router-link>
      <router-link to="/creator/index" class="creator-nav-link"
                   :class="{ active: currPath === '/creator/index' }"
                   @mouseenter="preloadRoute('/creator/index')" @focus="preloadRoute('/creator/index')">
        <LayoutDashboard :size="17" aria-hidden="true" />
        <span>数据看板</span>
      </router-link>
      <router-link to="/creator/profile" class="creator-nav-link" :class="{ active: currPath === '/creator/profile' }"
                   @mouseenter="preloadRoute('/creator/profile')" @focus="preloadRoute('/creator/profile')">
        <UserRound :size="17" aria-hidden="true" />
        <span>个人信息</span>
      </router-link>
      <div v-for="group in menuGroups" :key="group.key" class="creator-nav-group">
        <button type="button" class="creator-group-toggle" :aria-expanded="expanded[group.key]"
                :aria-controls="`creator-desktop-${group.key}`" @click="toggleGroup(group.key)">
          <component :is="group.icon" :size="17" aria-hidden="true" />
          <span>{{ group.title }}</span>
          <ChevronDown :size="15" class="creator-group-chevron" :class="{ collapsed: !expanded[group.key] }"
                       aria-hidden="true" />
        </button>
        <div v-show="expanded[group.key]" :id="`creator-desktop-${group.key}`" class="creator-subnav">
          <router-link v-for="item in group.items" :key="item.path" :to="item.path"
                       class="creator-nav-link creator-subnav-link" :class="{ active: currPath === item.path }"
                       @mouseenter="preloadRoute(item.path)" @focus="preloadRoute(item.path)">
            <component :is="item.icon" :size="16" aria-hidden="true" />
            <span>{{ item.title }}</span>
          </router-link>
        </div>
      </div>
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
        <router-link to="/" class="creator-nav-link"
                     @focus="preloadRoute('/')" @click="$emit('close-mobile-menu')">
          <Home :size="18" aria-hidden="true" />
          <span>首页</span>
        </router-link>
        <router-link to="/creator/index" class="creator-nav-link"
                     :class="{ active: currPath === '/creator/index' }"
                     @focus="preloadRoute('/creator/index')" @click="$emit('close-mobile-menu')">
          <LayoutDashboard :size="18" aria-hidden="true" />
          <span>数据看板</span>
        </router-link>
        <router-link to="/creator/profile" class="creator-nav-link"
                     :class="{ active: currPath === '/creator/profile' }"
                     @focus="preloadRoute('/creator/profile')" @click="$emit('close-mobile-menu')">
          <UserRound :size="18" aria-hidden="true" />
          <span>个人信息</span>
        </router-link>
        <div v-for="group in menuGroups" :key="group.key" class="creator-nav-group">
          <button type="button" class="creator-group-toggle" :aria-expanded="expanded[group.key]"
                  :aria-controls="`creator-mobile-${group.key}`" @click="toggleGroup(group.key)">
            <component :is="group.icon" :size="18" aria-hidden="true" />
            <span>{{ group.title }}</span>
            <ChevronDown :size="15" class="creator-group-chevron" :class="{ collapsed: !expanded[group.key] }"
                         aria-hidden="true" />
          </button>
          <div v-show="expanded[group.key]" :id="`creator-mobile-${group.key}`" class="creator-subnav">
            <router-link v-for="item in group.items" :key="item.path" :to="item.path"
                         class="creator-nav-link creator-subnav-link" :class="{ active: currPath === item.path }"
                         @focus="preloadRoute(item.path)" @click="$emit('close-mobile-menu')">
              <component :is="item.icon" :size="18" aria-hidden="true" />
              <span>{{ item.title }}</span>
            </router-link>
          </div>
        </div>
      </nav>
    </aside>
  </div>
</template>

<script setup>
import { computed, reactive } from 'vue'
import { useRoute } from 'vue-router'
import {
    BookOpen, ChevronDown, CircleHelp, FileText, FolderOpen, Home, LayoutDashboard,
    MessageSquare, MessageSquarePlus, NotebookPen, UserRound, X
} from 'lucide-vue-next'
import { preloadRoute } from '@/router'
import { useFrontendUserStore } from '@/stores/frontend-user'

const route = useRoute()
const frontendUserStore = useFrontendUserStore()
const currPath = computed(() => route.path)
const expanded = reactive({ content: true, help: true })
const groups = [
    {
        key: 'content', title: '内容管理', icon: FolderOpen, creatorOnly: true,
        items: [
            { path: '/creator/article/list', title: '文章管理', icon: FileText },
            { path: '/creator/memory/list', title: '碎记管理', icon: NotebookPen },
            { path: '/creator/wiki/list', title: '知识库管理', icon: BookOpen }
        ]
    },
    {
        key: 'help', title: '帮助中心', icon: CircleHelp,
        items: [
            { path: '/creator/interaction/list', title: '互动中心', icon: MessageSquare },
            { path: '/creator/feedback/list', title: '反馈中心', icon: MessageSquarePlus }
        ]
    }
]
const menuGroups = computed(() => groups.filter(group => !group.creatorOnly || frontendUserStore.isCreator))

/**
 * 手动切换创作者导航分组的展开状态，首次进入时两个分组均展开。
 */
function toggleGroup(key) {
    expanded[key] = !expanded[key]
}

defineProps({
    mobileMenuOpen: { type: Boolean, default: false }
})
defineEmits(['close-mobile-menu'])
</script>

<style scoped>
.creator-sidebar {
  position: sticky;
  top: 81px;
  width: 184px;
  flex: 0 0 184px;
  padding: 10px;
  border: 1px solid #e9edeb;
  border-radius: 6px;
  background: #fff;
  box-shadow: 0 5px 16px rgba(22, 49, 35, .05);
}
.creator-nav { display: grid; align-content: start; gap: 4px; }
.creator-nav-group { margin-top: 12px; }
.creator-group-toggle {
  display: flex;
  width: 100%;
  min-height: 42px;
  align-items: center;
  gap: 12px;
  padding: 0 12px;
  border-radius: 6px;
  color: #444;
  font-size: 14px;
  font-weight: 600;
  text-align: left;
}
.creator-group-toggle:hover, .creator-group-toggle:focus-visible { background: #f3f7f5; color: #047857; }
.creator-group-chevron { margin-left: auto; transition: transform 150ms ease; }
.creator-group-chevron.collapsed { transform: rotate(-90deg); }
.creator-subnav { display: grid; gap: 2px; padding: 2px 0 0 12px; }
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
.creator-nav > .creator-nav-link { color: #444; font-weight: 600; }
.creator-nav-link:hover, .creator-nav-link.active { background: #edf7f2; color: #047857; }
.creator-nav-link.active { font-weight: 600; box-shadow: inset 3px 0 #10b981; }
.creator-mobile-menu { position: fixed; inset: 0; z-index: 50; }
.creator-menu-backdrop { position: absolute; inset: 0; background: rgba(0, 0, 0, .45); }
.creator-mobile-panel {
  position: absolute;
  inset: 0 auto 0 0;
  width: min(280px, 85vw);
  padding: 16px;
  overflow-y: auto;
  background: #fff;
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
:global(.dark .creator-sidebar) { border-color: #29312d; background: #171b19; box-shadow: 0 5px 16px rgba(0, 0, 0, .18); }
:global(.dark .creator-group-toggle) { color: #d1d5d3; }
:global(.dark .creator-group-toggle:hover), :global(.dark .creator-group-toggle:focus-visible) {
  background: #1d3027;
  color: #34d399;
}
:global(.dark .creator-nav-link) { color: #b6bfba; }
:global(.dark .creator-nav > .creator-nav-link) { color: #d1d5d3; }
:global(.dark .creator-nav-link:hover), :global(.dark .creator-nav-link.active) {
  background: #123428;
  color: #6ee7b7;
}
:global(.dark .creator-mobile-panel) { background: #171b19; }
:global(.dark .creator-mobile-heading) { color: #e5e5e5; }
:global(.dark .creator-mobile-heading button) { color: #d1d5d3; }
</style>
