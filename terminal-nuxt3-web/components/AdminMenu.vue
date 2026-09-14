<template>
  <div class="admin-menu">
    <div class="admin-menu-logo">
      <span v-if="!isCollapse" class="admin-menu-wordmark">Terminal</span>
      <span v-else class="admin-menu-monogram">T</span>
    </div>

    <el-menu
      :default-active="activeMenu"
      :default-openeds="openGroups"
      :collapse="isCollapse"
      :collapse-transition="false"
      class="admin-navigation"
      @select="handleSelect"
    >
      <el-menu-item index="/admin">
        <el-icon><Monitor /></el-icon>
        <template #title>仪表盘</template>
      </el-menu-item>

      <el-sub-menu index="/admin/blog">
        <template #title>
          <el-icon><Notebook /></el-icon>
          <span>博客管理</span>
        </template>
        <el-menu-item v-for="item in blogMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.name }}</template>
        </el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/admin/blog-setting">
        <el-icon><Setting /></el-icon>
        <template #title>博客设置</template>
      </el-menu-item>

      <el-sub-menu index="/admin/system">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统管理</span>
        </template>
        <el-menu-item v-for="item in systemMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.name }}</template>
        </el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { ChatDotRound, Collection, Document, DocumentCopy, FolderOpened, Link, Monitor, Notebook, PriceTag, Setting, User, UserFilled } from '@element-plus/icons-vue'
import { useMenuStore } from '~/stores/menu'

const route = useRoute()
const router = useRouter()
const menuStore = useMenuStore()

const isCollapse = computed(() => menuStore.menuWidth === '64px')
const activeMenu = ref(route.path)
const blogMenus = [
  { name: '文章管理', icon: Document, path: '/admin/article/list' },
  { name: '分类管理', icon: FolderOpened, path: '/admin/category/list' },
  { name: '标签管理', icon: PriceTag, path: '/admin/tag/list' },
  { name: '知识库', icon: Collection, path: '/admin/wiki/list' },
  { name: '碎记管理', icon: DocumentCopy, path: '/admin/memory/list' },
  { name: '友链管理', icon: Link, path: '/admin/friend-link/list' },
  { name: '互动管理', icon: ChatDotRound, path: '/admin/interaction/list' }
]
const systemMenus = [
  { name: '用户管理', icon: User, path: '/admin/user/list' },
  { name: '角色管理', icon: UserFilled, path: '/admin/role/list' }
]
const openGroups = computed(() => {
  const groups: string[] = []
  if (blogMenus.some(item => route.path === item.path)) groups.push('/admin/blog')
  if (systemMenus.some(item => route.path === item.path)) groups.push('/admin/system')
  return groups
})

watch(() => route.path, (path) => { activeMenu.value = path })

const handleSelect = (path: string) => {
  if (route.path !== path) {
    activeMenu.value = path
    router.push(path)
  }
}
</script>

<style scoped>
.admin-menu {
  display: flex;
  height: 100%;
  flex-direction: column;
  overflow: hidden;
  background: #fff;
}

.admin-menu-logo {
  display: flex;
  height: 60px;
  flex: 0 0 60px;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-bottom: 1px solid #f3f4f6;
}

.admin-menu-wordmark,
.admin-menu-monogram {
  color: #2563eb;
  font-weight: 700;
  font-style: italic;
  white-space: nowrap;
}

.admin-menu-wordmark { font-size: 30px; }
.admin-menu-monogram { font-size: 18px; }

:deep(.admin-navigation) {
  min-height: 0;
  flex: 1;
  overflow-y: auto;
  border-right: 0;
  background: transparent;
  padding: 8px 0 12px;
}

:deep(.admin-navigation .el-menu-item),
:deep(.admin-navigation .el-sub-menu__title),
:deep(.admin-navigation .el-sub-menu .el-menu-item) {
  height: 40px;
  margin: 4px 8px;
  border-radius: 8px;
  line-height: 40px;
}

:deep(.admin-navigation .el-menu-item),
:deep(.admin-navigation .el-sub-menu__title) {
  color: #4b5563;
}

:deep(.admin-navigation .el-menu-item:hover),
:deep(.admin-navigation .el-sub-menu__title:hover) {
  color: #111827;
  background: #f9fafb;
}

:deep(.admin-navigation .el-menu-item.is-active),
:deep(.admin-navigation .el-sub-menu .el-menu-item.is-active) {
  color: #2563eb;
  background: #eff6ff;
}

:deep(.admin-navigation .el-sub-menu .el-menu-item) {
  min-width: 0;
  padding-left: 48px !important;
}

:deep(.admin-navigation .el-menu--collapse .el-menu-item),
:deep(.admin-navigation .el-menu--collapse .el-sub-menu__title) {
  justify-content: center;
  padding: 0 !important;
}

:deep(.admin-navigation .el-menu--collapse .el-menu-item .el-icon),
:deep(.admin-navigation .el-menu--collapse .el-sub-menu__title .el-icon) {
  margin: 0;
}

:global(.dark) .admin-menu {
  background: #1f2937;
}

:global(.dark) .admin-menu-logo {
  border-bottom-color: #374151;
}

:global(.dark) .admin-menu-wordmark,
:global(.dark) .admin-menu-monogram {
  color: #60a5fa;
}

:global(.dark) :deep(.admin-navigation .el-menu-item),
:global(.dark) :deep(.admin-navigation .el-sub-menu__title) {
  color: #d1d5db;
}

:global(.dark) :deep(.admin-navigation .el-menu-item:hover),
:global(.dark) :deep(.admin-navigation .el-sub-menu__title:hover) {
  color: #f9fafb;
  background: #374151;
}

:global(.dark) :deep(.admin-navigation .el-menu-item.is-active),
:global(.dark) :deep(.admin-navigation .el-sub-menu .el-menu-item.is-active) {
  color: #60a5fa;
  background: rgba(30, 64, 175, .35);
}
</style>
