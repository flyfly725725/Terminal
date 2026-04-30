<template>
  <div class="flex h-14 items-center justify-between px-4 bg-white dark:bg-gray-800">
    <div class="flex items-center gap-3">
      <el-icon class="cursor-pointer text-lg text-gray-600 dark:text-gray-300" @click="menuStore.handleMenuWidth()">
        <Fold v-if="menuStore.menuWidth === '250px'" />
        <Expand v-else />
      </el-icon>
      <span class="text-sm font-medium text-gray-700 dark:text-gray-200">{{ pageTitle }}</span>
    </div>

    <div class="flex items-center gap-1">
      <el-tooltip content="刷新" placement="bottom">
        <el-icon class="cursor-pointer p-2 text-gray-500 hover:bg-gray-100 dark:hover:bg-gray-700 dark:text-gray-300 rounded" @click="handleRefresh">
          <Refresh />
        </el-icon>
      </el-tooltip>
      <el-tooltip content="跳转前台" placement="bottom">
        <el-icon class="cursor-pointer p-2 text-gray-500 hover:bg-gray-100 dark:hover:bg-gray-700 dark:text-gray-300 rounded" @click="router.push('/')">
          <HomeFilled />
        </el-icon>
      </el-tooltip>
      <el-tooltip :content="isDark ? '切换白天' : '切换黑夜'" placement="bottom">
        <el-icon class="cursor-pointer p-2 text-gray-500 hover:bg-gray-100 dark:hover:bg-gray-700 dark:text-gray-300 rounded" @click="toggleDark">
          <Moon v-if="!isDark" />
          <Sunny v-else />
        </el-icon>
      </el-tooltip>
      <el-dropdown @command="handleCommand">
        <div class="flex items-center gap-2 cursor-pointer p-2 hover:bg-gray-100 dark:hover:bg-gray-700 rounded">
          <el-avatar :size="24" :src="blogSettingsStore.blogSettings.avatar || '/favicon.ico'" />
          <span class="text-sm text-gray-700 dark:text-gray-200">{{ userStore.userInfo.username || '管理员' }}</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Expand, Fold, HomeFilled, Moon, Refresh, Sunny } from '@element-plus/icons-vue'
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useMenuStore } from '~/stores/menu'
import { useUserStore } from '~/stores/user'

const menuStore = useMenuStore()
const blogSettingsStore = useBlogSettingsStore()
const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

const isDark = ref(false)

const toggleDark = () => {
  isDark.value = !isDark.value
  if (isDark.value) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
}

onMounted(() => {
  isDark.value = document.documentElement.classList.contains('dark')
})

const pageTitle = computed(() => {
  const titles: Record<string, string> = {
    '/admin': '仪表盘',
    '/admin/article/list': '文章',
    '/admin/category/list': '分类',
    '/admin/tag/list': '标签',
    '/admin/wiki/list': '知识库',
    '/admin/friend-link/list': '友链',
    '/admin/blog-setting': '设置'
  }
  return titles[route.path] || '后台'
})

const handleRefresh = () => location.reload()

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>
