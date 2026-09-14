<template>
  <div class="admin-tabs-bar" :style="{ left: menuStore.menuWidth }">
    <el-tabs v-model="activeTab" type="card" class="admin-tabs" @tab-remove="removeTab" @tab-change="tabChange">
      <el-tab-pane
        v-for="item in tabList"
        :key="item.path"
        :label="item.title"
        :name="item.path"
        :closable="item.path !== '/admin'"
      />
    </el-tabs>

    <span class="admin-tabs-menu">
      <el-dropdown @command="handleCloseTab">
        <button type="button" class="admin-tabs-menu-button" aria-label="标签页操作" title="标签页操作">
          <el-icon><ArrowDown /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="closeOthers">关闭其他</el-dropdown-item>
            <el-dropdown-item command="closeAll">关闭全部</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </span>
  </div>
  <div class="admin-tabs-spacer" aria-hidden="true"></div>
</template>

<script setup lang="ts">
import { ArrowDown } from '@element-plus/icons-vue'
import { useMenuStore } from '~/stores/menu'

interface AdminTabItem {
  path: string
  title: string
}

const menuStore = useMenuStore()
const route = useRoute()
const router = useRouter()
const storageKey = 'admin-tab-list'

const pageTitleMap: Record<string, string> = {
  '/admin': '仪表盘',
  '/admin/article/list': '文章',
  '/admin/category/list': '分类',
  '/admin/tag/list': '标签',
  '/admin/wiki/list': '知识库',
  '/admin/memory/list': '碎记',
  '/admin/friend-link/list': '友链',
  '/admin/interaction/list': '互动',
  '/admin/user/list': '用户',
  '/admin/role/list': '角色',
  '/admin/blog-setting': '博客设置'
}

const defaultTab: AdminTabItem = { path: '/admin', title: '仪表盘' }
const activeTab = ref(route.path)
const tabList = ref<AdminTabItem[]>([defaultTab])

const saveTabs = () => {
  if (!import.meta.client) return
  localStorage.setItem(storageKey, JSON.stringify(tabList.value))
}

const ensureCurrentTab = (path: string) => {
  if (!path.startsWith('/admin')) return
  const title = pageTitleMap[path] || '后台'
  const exists = tabList.value.some(item => item.path === path)
  if (!exists) tabList.value.push({ path, title })
  activeTab.value = path
  saveTabs()
}

const initTabs = () => {
  if (!import.meta.client) return
  const stored = localStorage.getItem(storageKey)
  if (stored) {
    try {
      const parsed = JSON.parse(stored) as AdminTabItem[]
      tabList.value = parsed.length ? parsed : [defaultTab]
    } catch { tabList.value = [defaultTab] }
  }
  ensureCurrentTab(route.path)
}

watch(() => route.path, (path) => ensureCurrentTab(path), { immediate: true })
onMounted(() => initTabs())

const tabChange = (path: string | number) => router.push(String(path))

const removeTab = (targetPath: string | number) => {
  const path = String(targetPath)
  const tabs = tabList.value
  let nextActive = activeTab.value
  if (nextActive === path) {
    const index = tabs.findIndex(item => item.path === path)
    nextActive = (tabs[index + 1] || tabs[index - 1] || defaultTab).path
  }
  tabList.value = tabs.filter(item => item.path !== path)
  if (!tabList.value.length) tabList.value = [defaultTab]
  activeTab.value = nextActive
  saveTabs()
  router.push(nextActive)
}
</script>

<style scoped>
.admin-tabs-bar {
  position: fixed;
  top: 60px;
  right: 0;
  z-index: 50;
  display: flex;
  height: 44px;
  align-items: center;
  gap: 8px;
  padding: 0 8px;
  border-bottom: 1px solid #f3f4f6;
  background: #fff;
  box-shadow: 0 2px 8px rgba(15, 23, 42, .05);
  transition: left .3s ease;
}

.admin-tabs-spacer {
  height: 44px;
}

:deep(.admin-tabs) {
  min-width: 0;
  height: 32px;
  flex: 1;
}

:deep(.admin-tabs .el-tabs__header) {
  margin: 0;
  border: 0;
}

:deep(.admin-tabs .el-tabs__nav) {
  border: 0;
}

:deep(.admin-tabs .el-tabs__item) {
  height: 32px;
  padding: 0 12px;
  border: 1px solid #d8dce5 !important;
  border-radius: 3px !important;
  background: #fff;
  color: #606266;
  font-size: 12px;
  line-height: 32px;
}

:deep(.admin-tabs .el-tabs__item + .el-tabs__item) {
  margin-left: 2px;
}

:deep(.admin-tabs .el-tabs__item.is-active) {
  border-color: var(--el-color-primary) !important;
  color: #fff;
  background: var(--el-color-primary);
}

:deep(.admin-tabs .el-tabs__item.is-active::before) {
  display: inline-block;
  width: 8px;
  height: 8px;
  margin-right: 4px;
  border-radius: 50%;
  background: #fff;
  content: '';
}

.admin-tabs-menu {
  display: inline-flex;
  width: 32px;
  height: 32px;
  flex: 0 0 32px;
  align-items: center;
  justify-content: center;
}

.admin-tabs-menu-button {
  display: inline-flex;
  width: 32px;
  height: 32px;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: 6px;
  color: #6b7280;
  background: transparent;
  cursor: pointer;
}

.admin-tabs-menu-button:hover {
  color: var(--el-color-primary);
  background: #f3f4f6;
}

:global(.dark) .admin-tabs-bar {
  border-bottom-color: #374151;
  background: #111827;
}

:global(.dark) :deep(.admin-tabs .el-tabs__item) {
  border-color: #4b5563 !important;
  background: #374151;
  color: #d1d5db;
}

:global(.dark) :deep(.admin-tabs .el-tabs__item.is-active) {
  border-color: var(--el-color-primary) !important;
  color: #fff;
  background: var(--el-color-primary);
}

:global(.dark) .admin-tabs-menu-button {
  color: #d1d5db;
}

:global(.dark) .admin-tabs-menu-button:hover {
  background: #374151;
}
</style>
