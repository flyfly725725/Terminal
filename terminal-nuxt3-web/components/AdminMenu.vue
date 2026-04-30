<template>
  <div class="h-full flex flex-col bg-white dark:bg-gray-800">
    <div class="h-14 flex items-center justify-center border-b border-gray-200 dark:border-gray-700 overflow-hidden">
      <span v-if="!isCollapse" class="text-2xl font-bold italic text-gray-700 dark:text-white truncate px-2">Terminal</span>
      <span v-else class="text-lg font-bold text-gray-700 dark:text-white">T</span>
    </div>

    <el-menu
      :default-active="activeMenu"
      :collapse="isCollapse"
      :collapse-transition="false"
      class="flex-1 border-r-0"
      @select="handleSelect"
    >
      <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
        <el-icon><component :is="item.icon" /></el-icon>
        <template #title>{{ item.name }}</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { Collection, Document, FolderOpened, Link, Monitor, PriceTag, Setting } from '@element-plus/icons-vue'
import { useMenuStore } from '~/stores/menu'

const route = useRoute()
const router = useRouter()
const menuStore = useMenuStore()

const isCollapse = computed(() => menuStore.menuWidth !== '250px')
const activeMenu = ref(route.path)

watch(() => route.path, (path) => { activeMenu.value = path })

const menus = [
  { name: '仪表盘', icon: Monitor, path: '/admin' },
  { name: '文章', icon: Document, path: '/admin/article/list' },
  { name: '分类', icon: FolderOpened, path: '/admin/category/list' },
  { name: '标签', icon: PriceTag, path: '/admin/tag/list' },
  { name: '知识库', icon: Collection, path: '/admin/wiki/list' },
  { name: '友链', icon: Link, path: '/admin/friend-link/list' },
  { name: '设置', icon: Setting, path: '/admin/blog-setting' }
]

const handleSelect = (path: string) => {
  if (route.path !== path) {
    activeMenu.value = path
    router.push(path)
  }
}
</script>

<style scoped>
:deep(.el-menu) {
  background-color: transparent;
  contain: layout style;
}
:deep(.el-menu-item) {
  color: #666;
  padding-left: 20px !important;
  padding-right: 20px !important;
  will-change: transform;
}
:deep(.el-menu-item:hover) {
  background-color: #f5f7fa;
  color: #409eff;
}
:deep(.el-menu-item.is-active) {
  background-color: #ecf5ff;
  color: #409eff;
}
:deep(.el-menu--collapse .el-menu-item) {
  padding-left: 20px !important;
  padding-right: 20px !important;
  justify-content: center;
}
:deep(.el-menu--collapse .el-menu-item .el-icon) {
  margin: 0;
}
:deep(.el-menu-item__title) {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  will-change: opacity;
}
:deep(.el-menu--collapse .el-menu-item__title) {
  display: none;
}
:deep(.dark .el-menu-item) {
  color: #999;
}
:deep(.dark .el-menu-item:hover) {
  background-color: #2d3748;
}
:deep(.dark .el-menu-item.is-active) {
  background-color: #1e3a5f;
}
</style>
