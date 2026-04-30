<template>
  <div>
    <div
      class="fixed right-0 top-16 z-50 flex h-11 items-center bg-white px-2 shadow transition-all duration-300 dark:border-gray-600 dark:bg-gray-900"
      :style="{ left: menuStore.menuWidth }"
    >
      <el-tabs v-model="activeTab" type="card" class="admin-tabs min-w-[10px]" @tab-remove="removeTab" @tab-change="tabChange">
        <el-tab-pane
          v-for="item in tabList"
          :key="item.path"
          :label="item.title"
          :name="item.path"
          :closable="item.path !== '/admin/index'"
        />
      </el-tabs>

      <span class="ml-auto flex h-8 w-8 items-center justify-center">
        <el-dropdown @command="handleCloseTab">
          <span class="cursor-pointer">
            <el-icon>
              <ArrowDown class="dark:text-white" />
            </el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="closeOthers">关闭其他</el-dropdown-item>
              <el-dropdown-item command="closeAll">关闭全部</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </span>
    </div>
    <div class="h-11" />
  </div>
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
  '/admin/index': '仪表盘',
  '/admin/article/list': '文章管理',
  '/admin/category/list': '分类管理',
  '/admin/tag/list': '标签管理',
  '/admin/wiki/list': '知识库管理',
  '/admin/friend-link/list': '友链管理',
  '/admin/blog-setting': '博客设置'
}

const defaultTab: AdminTabItem = {
  path: '/admin/index',
  title: '仪表盘'
}

const activeTab = ref(route.path)
const tabList = ref<AdminTabItem[]>([defaultTab])

const saveTabs = () => {
  if (!import.meta.client) return
  localStorage.setItem(storageKey, JSON.stringify(tabList.value))
}

const ensureCurrentTab = (path: string) => {
  if (!path.startsWith('/admin')) return

  const title = pageTitleMap[path] || '管理后台'
  const exists = tabList.value.some(item => item.path === path)
  if (!exists) {
    tabList.value.push({ path, title })
  }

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
    } catch {
      tabList.value = [defaultTab]
    }
  }

  ensureCurrentTab(route.path)
}

watch(
  () => route.path,
  (path) => {
    ensureCurrentTab(path)
  },
  { immediate: true }
)

onMounted(() => {
  initTabs()
})

const tabChange = (path: string | number) => {
  router.push(String(path))
}

const removeTab = (targetPath: string | number) => {
  const path = String(targetPath)
  const tabs = tabList.value
  let nextActive = activeTab.value

  if (nextActive === path) {
    const index = tabs.findIndex(item => item.path === path)
    const nextTab = tabs[index + 1] || tabs[index - 1] || defaultTab
    nextActive = nextTab.path
  }

  tabList.value = tabs.filter(item => item.path !== path)
  if (!tabList.value.length) {
    tabList.value = [defaultTab]
  }

  activeTab.value = nextActive
  saveTabs()
  router.push(nextActive)
}

const handleCloseTab = (command: string) => {
  if (command === 'closeOthers') {
    const current = tabList.value.find(item => item.path === activeTab.value)
    tabList.value = [defaultTab]
    if (current && current.path !== defaultTab.path) {
      tabList.value.push(current)
    }
    saveTabs()
    return
  }

  if (command === 'closeAll') {
    tabList.value = [defaultTab]
    activeTab.value = defaultTab.path
    saveTabs()
    router.push(defaultTab.path)
  }
}
</script>

<style scoped>
:deep(.admin-tabs .el-tabs__item) {
  font-size: 12px;
  border: 1px solid #d8dce5 !important;
  border-radius: 3px !important;
}

:deep(.admin-tabs.el-tabs--card > .el-tabs__header .el-tabs__item) {
  margin-left: 0.1rem !important;
  margin-right: 0.1rem !important;
  height: 32px;
  line-height: 32px;
  border: 0;
  background: #fff;
}

:deep(.admin-tabs .el-tabs__item.is-active) {
  background-color: var(--el-color-primary) !important;
  color: #fff;
}

:deep(.admin-tabs .el-tabs__item.is-active::before) {
  content: '';
  background-color: #fff;
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  position: relative;
  margin-right: 4px;
}

:deep(.admin-tabs) {
  height: 32px;
}

:deep(.admin-tabs .el-tabs__header) {
  margin-bottom: 0;
  border: 0;
}

:deep(.admin-tabs.el-tabs--card > .el-tabs__header .el-tabs__nav) {
  border: 0;
}

:deep(.dark .admin-tabs.el-tabs--card > .el-tabs__header .el-tabs__item) {
  background: #374151;
  color: #d1d5db;
}

:deep(.dark .admin-tabs .el-tabs__item.is-active) {
  background-color: var(--el-color-primary) !important;
  color: #fff;
}

:deep(.dark .admin-tabs .el-tabs__item) {
  border: 1px solid #4b5563 !important;
}
</style>
