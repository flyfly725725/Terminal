<template>
  <div class="flex items-center gap-2 px-4 py-2 bg-white dark:bg-gray-800 border-b border-gray-200 dark:border-gray-700">
    <el-tabs v-model="activeTab" type="card" class="admin-tabs" @tab-remove="removeTab" @tab-change="tabChange">
      <el-tab-pane
        v-for="item in tabList"
        :key="item.path"
        :label="item.title"
        :name="item.path"
        :closable="item.path !== '/admin'"
      />
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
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
  '/admin/friend-link/list': '友链',
  '/admin/blog-setting': '设置'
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
:deep(.admin-tabs .el-tabs__item) {
  font-size: 12px;
  padding: 0 12px;
  height: 28px;
  line-height: 28px;
}
:deep(.admin-tabs .el-tabs__header) {
  margin: 0;
  border: 0;
}
</style>
