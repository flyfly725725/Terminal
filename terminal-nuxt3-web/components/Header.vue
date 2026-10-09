<template>
  <header class="site-header">
    <div class="site-header-inner mx-auto flex h-[60px] max-w-5xl items-center justify-between px-5">
      <NuxtLink to="/" class="site-header-logo text-lg font-bold tracking-normal text-gray-900 dark:text-white hover:text-accent">
        <SiteBrand :name="blogSettingsStore.blogSettings.name || '终端旁的碎语'" />
      </NuxtLink>

      <nav class="site-header-nav hidden items-center gap-6 md:flex" aria-label="主导航">
        <NuxtLink
          v-for="item in desktopNavItems"
          :key="item.to"
          :to="item.to"
          class="nav-link"
          :class="{ active: isActive(item.to) }"
        >
          {{ item.label }}
        </NuxtLink>
        <div class="relative group">
          <button type="button" class="nav-link flex items-center gap-1" :class="{ active: isMoreActive }">
            更多
            <el-icon class="transition-transform group-hover:rotate-180"><ArrowDown /></el-icon>
          </button>
          <div class="absolute left-0 top-full z-50 hidden pt-2 group-hover:block">
            <div class="min-w-[96px] rounded-lg border border-gray-100 bg-white py-1 shadow-lg dark:border-gray-700 dark:bg-gray-800">
              <NuxtLink to="/memory/list" class="block px-4 py-2 text-sm text-gray-600 transition-colors hover:bg-gray-50 hover:text-accent dark:text-gray-300 dark:hover:bg-gray-700">
                碎记
              </NuxtLink>
              <NuxtLink v-if="aboutPath" :to="aboutPath" class="block px-4 py-2 text-sm text-gray-600 transition-colors hover:bg-gray-50 hover:text-accent dark:text-gray-300 dark:hover:bg-gray-700">
                关于我
              </NuxtLink>
            </div>
          </div>
        </div>
      </nav>

      <div class="flex items-center gap-2">
        <button type="button" class="search-btn" title="搜索文章（Ctrl K）" aria-label="搜索文章" @click="openSearch">
          <el-icon><Search /></el-icon>
        </button>
        <button type="button" class="theme-btn" :title="isDark ? '切换浅色模式' : '切换深色模式'" :aria-label="isDark ? '切换浅色模式' : '切换深色模式'" @click="toggleDark">
          <el-icon><Sunny v-if="isDark" /><Moon v-else /></el-icon>
        </button>

        <button v-if="!userStore.isLoggedIn" type="button" class="theme-btn" title="登录" aria-label="登录" @click="openLogin">
          <el-icon><User /></el-icon>
        </button>
        <div v-else class="relative hidden md:block">
          <button type="button" class="user-menu-trigger" title="打开用户菜单" @click="userMenuOpen = !userMenuOpen">
            <img v-if="userStore.userInfo.avatar" :src="userStore.userInfo.avatar" :alt="`${userStore.userInfo.nickname || '用户'}头像`" class="h-6 w-6 rounded-full object-cover">
            <span class="max-w-20 truncate">{{ userStore.userInfo.nickname || '用户' }}</span>
            <el-icon><ArrowDown /></el-icon>
          </button>
          <div v-if="userMenuOpen" class="absolute right-0 top-full z-50 w-40 pt-2">
            <div class="rounded-lg border border-gray-100 bg-white py-1 shadow-lg dark:border-gray-700 dark:bg-gray-800">
              <NuxtLink to="/user/interaction" class="user-menu-item" @click="userMenuOpen = false">我的互动</NuxtLink>
              <NuxtLink v-if="userStore.canEnterCreator" to="/creator" class="user-menu-item" @click="userMenuOpen = false">创作者中心</NuxtLink>
              <NuxtLink v-if="userStore.isAdmin" to="/admin" class="user-menu-item" @click="userMenuOpen = false">管理后台</NuxtLink>
              <button type="button" class="user-menu-item w-full text-left" @click="logout">退出登录</button>
            </div>
          </div>
        </div>
        <button type="button" class="theme-btn md:hidden" :aria-expanded="mobileMenuOpen" aria-label="打开导航菜单" title="导航菜单" @click="mobileMenuOpen = !mobileMenuOpen">
          <el-icon><Close v-if="mobileMenuOpen" /><Menu v-else /></el-icon>
        </button>
      </div>
    </div>

    <nav v-show="mobileMenuOpen" class="space-y-2 px-5 pb-4 md:hidden" aria-label="移动端导航">
      <NuxtLink v-for="item in desktopNavItems" :key="item.to" :to="item.to" class="mobile-nav-link" :class="{ active: isActive(item.to) }" @click="mobileMenuOpen = false">
        {{ item.label }}
      </NuxtLink>
      <button type="button" class="mobile-nav-link flex w-full items-center justify-between text-left"
              :class="{ active: isMoreActive }" :aria-expanded="mobileMoreOpen" @click="mobileMoreOpen = !mobileMoreOpen">
        更多
        <el-icon><ArrowDown /></el-icon>
      </button>
      <div v-show="mobileMoreOpen" class="border-l border-gray-200 pl-4 dark:border-gray-700">
        <NuxtLink to="/memory/list" class="mobile-nav-link" @click="mobileMenuOpen = false">碎记</NuxtLink>
        <NuxtLink v-if="aboutPath" :to="aboutPath" class="mobile-nav-link" @click="mobileMenuOpen = false">关于我</NuxtLink>
      </div>
      <div class="border-t border-gray-100 pt-2 dark:border-gray-800">
        <button v-if="!userStore.isLoggedIn" type="button" class="mobile-nav-link text-accent" @click="openLogin">登录 / 注册</button>
        <template v-else>
          <NuxtLink to="/user/interaction" class="mobile-nav-link text-accent" @click="mobileMenuOpen = false">我的互动</NuxtLink>
          <NuxtLink v-if="userStore.canEnterCreator" to="/creator" class="mobile-nav-link" @click="mobileMenuOpen = false">创作者中心</NuxtLink>
          <NuxtLink v-if="userStore.isAdmin" to="/admin" class="mobile-nav-link" @click="mobileMenuOpen = false">管理后台</NuxtLink>
          <button type="button" class="mobile-nav-link text-left" @click="logout">退出登录</button>
        </template>
      </div>
    </nav>
  </header>

  <LoginDialog ref="loginDialogRef" />

  <div v-if="searchModalOpen" class="search-modal active" role="dialog" aria-modal="true" aria-label="搜索文章" @click.self="closeSearch">
    <div class="search-box">
      <div class="flex items-center gap-3 border-b border-gray-100 px-5 py-4 dark:border-gray-800">
        <el-icon class="text-gray-400"><Search /></el-icon>
        <input ref="searchInputRef" v-model="searchWord" type="search" class="flex-1 bg-transparent text-gray-900 outline-none placeholder:text-gray-400 dark:text-white" placeholder="搜索文章、标签、分类..." autocomplete="off">
        <kbd class="hidden rounded bg-gray-100 px-2 py-0.5 text-xs text-gray-400 sm:inline-block">ESC</kbd>
        <button type="button" class="theme-btn !h-8 !w-8 !rounded-md" aria-label="关闭搜索" title="关闭搜索" @click="closeSearch">
          <el-icon><Close /></el-icon>
        </button>
      </div>
      <div class="max-h-80 overflow-y-auto p-2">
        <p v-if="searchLoading" class="px-4 py-8 text-center text-sm text-gray-400">正在搜索...</p>
        <template v-else-if="searchArticles.length">
          <p class="px-4 py-2 text-sm text-gray-500">共搜索到 {{ total }} 篇相关文章</p>
          <NuxtLink v-for="article in searchArticles" :key="article.id" :to="`/article/${article.id}`" class="flex items-center gap-3 rounded-lg p-3 transition-colors hover:bg-gray-50 dark:hover:bg-gray-800" @click="closeSearch">
            <img :src="article.cover || defaultImage" :alt="`${article.title}封面`" class="h-12 w-20 shrink-0 rounded object-cover" loading="lazy">
            <span class="min-w-0">
              <span class="block truncate text-sm font-medium text-gray-900 dark:text-white">{{ article.title }}</span>
              <time class="text-xs text-gray-400">{{ article.createDate || article.createTime }}</time>
            </span>
          </NuxtLink>
          <div class="flex justify-center gap-2 px-3 py-3">
            <button v-if="current > 1" type="button" class="search-page-button" @click="searchPage(current - 1)">上一页</button>
            <button v-if="current < pages" type="button" class="search-page-button" @click="searchPage(current + 1)">下一页</button>
          </div>
        </template>
        <p v-else class="px-4 py-8 text-center text-sm text-gray-400">{{ searchWord ? '未查询到结果，换个关键词试试' : '输入关键词开始搜索' }}</p>
      </div>
      <div class="flex items-center border-t border-gray-100 px-5 py-3 text-xs text-gray-400 dark:border-gray-800">
        <span class="rounded border px-2 py-0.5">Esc</span>
        <span class="ml-2">关闭</span>
        <span class="ml-auto hidden sm:inline">基于 Apache Lucene 全文检索</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ArrowDown, Close, Menu, Moon, Search, Sunny, User } from '@element-plus/icons-vue'
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useFrontendUserStore } from '~/stores/frontend-user'
import { getArticleSearchPageList } from '~/composables/useSearch'
import { useDarkMode } from '~/composables/useDarkMode'
import { showMessage } from '~/composables/useUtil'
import defaultImage from '~/assets/no-image.png'

const router = useRouter()
const route = useRoute()
const blogSettingsStore = useBlogSettingsStore()
const userStore = useFrontendUserStore()
const { isDark, toggle: toggleDark } = useDarkMode()

const desktopNavItems = [
  { label: '首页', to: '/' },
  { label: '分类', to: '/category/list' },
  { label: '标签', to: '/tag/list' },
  { label: '归档', to: '/archive/list' },
  { label: '知识库', to: '/wiki/list' },
  { label: '友链', to: '/friend/list' }
]
const mobileMenuOpen = ref(false)
const mobileMoreOpen = ref(false)
const userMenuOpen = ref(false)
const loginDialogRef = ref<{ open: () => void } | null>(null)

const isActive = (path: string) => path === '/' ? route.path === '/' : route.path.startsWith(path)
const aboutPath = computed(() => {
  const aboutId = blogSettingsStore.blogSettings.aboutId
  return Number.isInteger(aboutId) && aboutId < 0 ? `/article/${aboutId}` : ''
})
const isMoreActive = computed(() => route.path.startsWith('/memory') || route.path === aboutPath.value)

const searchInputRef = ref<HTMLInputElement | null>(null)
const searchModalOpen = ref(false)
const searchWord = ref('')
const searchLoading = ref(false)
const searchArticles = ref<any[]>([])
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pages = ref(0)
let searchTimer: ReturnType<typeof setTimeout> | null = null

const openLogin = () => {
  mobileMenuOpen.value = false
  loginDialogRef.value?.open()
}

const logout = async () => {
  await userStore.logout()
  userMenuOpen.value = false
  mobileMenuOpen.value = false
  showMessage('退出登录成功')
  await router.push('/')
}

const openSearch = () => {
  searchModalOpen.value = true
  nextTick(() => searchInputRef.value?.focus())
}

const closeSearch = () => {
  searchModalOpen.value = false
  searchWord.value = ''
  searchArticles.value = []
}

const searchPage = (page: number) => {
  if (!searchWord.value) return
  searchArticles.value = []
  searchLoading.value = true
  getArticleSearchPageList({ current: page, size: size.value, word: searchWord.value }).then((res: any) => {
    if (res?.success) {
      searchArticles.value = res.data || []
      current.value = res.current || page
      size.value = res.size || size.value
      total.value = res.total || 0
      pages.value = res.pages || 0
    }
  }).finally(() => {
    searchLoading.value = false
  })
}

watch(searchWord, (value) => {
  if (searchTimer) clearTimeout(searchTimer)
  if (!value.trim()) {
    searchArticles.value = []
    searchLoading.value = false
    return
  }
  searchLoading.value = true
  searchTimer = setTimeout(() => searchPage(1), 300)
})

const handleKeyDown = (event: KeyboardEvent) => {
  if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    searchModalOpen.value ? closeSearch() : openSearch()
  }
  if (event.key === 'Escape') {
    if (searchModalOpen.value) closeSearch()
    userMenuOpen.value = false
  }
}

const handleOpenLogin = () => openLogin()

onMounted(() => {
  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('open-login-dialog', handleOpenLogin)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleKeyDown)
  window.removeEventListener('open-login-dialog', handleOpenLogin)
  if (searchTimer) clearTimeout(searchTimer)
})
</script>

<style scoped>
.user-menu-trigger { display: inline-flex; align-items: center; gap: 7px; height: 36px; padding: 0 9px; color: #555; background: #fff; border: 1px solid #eee; border-radius: 10px; cursor: pointer; font-size: 13px; }
.dark .user-menu-trigger { color: #ddd; background: #141414; border-color: #222; }
.user-menu-trigger:hover { border-color: #10b981; color: #10b981; }
.user-menu-item { display: block; padding: 8px 14px; color: #666; font-size: 13px; transition: color .2s, background .2s; }
.dark .user-menu-item { color: #bbb; }
.user-menu-item:hover { color: #10b981; background: #f5f5f5; }
.dark .user-menu-item:hover { background: #1a1a1a; }
.mobile-nav-link { display: block; width: 100%; padding: 8px 0; color: #777; font-size: 14px; transition: color .2s; }
.dark .mobile-nav-link { color: #aaa; }
.mobile-nav-link:hover, .mobile-nav-link.active { color: #10b981; }
.search-page-button { padding: 5px 12px; color: #666; background: #f5f5f5; border: 0; border-radius: 6px; cursor: pointer; font-size: 12px; }
.dark .search-page-button { color: #bbb; background: #222; }
.search-page-button:hover { color: #10b981; }
</style>
