<template>
  <header class="site-header">
    <div class="site-header-inner mx-auto flex h-[60px] max-w-6xl items-center gap-4 px-4 sm:px-5">
      <!-- 博客 LOGO、博客名称 -->
      <a href="/" class="site-header-logo text-lg font-bold tracking-normal text-gray-900 dark:text-white hover:text-accent transition-colors">
        <SiteBrand :name="blogSettingsStore.blogSettings.name || '终端旁的碎语'" />
      </a>

      <!-- 桌面端导航 -->
      <div class="site-header-nav hidden items-center gap-5 lg:ml-10 lg:flex">
        <a @click="router.push('/')" :class="[currPath == '/' ? 'nav-link active' : 'nav-link']" class="cursor-pointer">首页</a>
        <a @click="router.push('/archive/list')" :class="[currPath == '/archive/list' ? 'nav-link active' : 'nav-link']" class="cursor-pointer">归档</a>
        <a @click="router.push('/wiki/list')" :class="[currPath == '/wiki/list' ? 'nav-link active' : 'nav-link']" class="cursor-pointer">知识库</a>
        <a @click="router.push('/friend/list')" :class="[currPath == '/friend/list' ? 'nav-link active' : 'nav-link']" class="cursor-pointer">友链</a>
        <a @click="router.push('/memory/list')" :class="[currPath == '/memory/list' ? 'nav-link active' : 'nav-link']" class="cursor-pointer">碎记</a>
        <!-- 更多下拉菜单 -->
        <div class="relative group">
          <a :class="[isMoreActive ? 'nav-link active' : 'nav-link']" class="flex items-center gap-1 cursor-pointer">
            更多
            <svg class="w-3 h-3 transition-transform group-hover:rotate-180" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"/></svg>
          </a>
          <div class="absolute left-0 top-full pt-2 hidden group-hover:block z-50">
            <div class="bg-white dark:bg-gray-800 border border-gray-100 dark:border-gray-700 rounded-lg shadow-lg py-1 whitespace-nowrap">
              <a @click="router.push('/category/list')" :class="[currPath.startsWith('/category') ? 'text-accent' : 'text-gray-600 dark:text-gray-300']" class="block px-4 py-2 text-sm hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer">分类</a>
              <a @click="router.push('/tag/list')" :class="[currPath.startsWith('/tag') ? 'text-accent' : 'text-gray-600 dark:text-gray-300']" class="block px-4 py-2 text-sm hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer">标签</a>
              <a v-if="aboutPath" @click="router.push(aboutPath)" :class="[currPath === aboutPath ? 'text-accent' : 'text-gray-600 dark:text-gray-300']" class="block px-4 py-2 text-sm hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer">关于我</a>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧按钮组 -->
      <div class="ml-auto flex shrink-0 items-center gap-2">
        <!-- 搜索按钮 -->
        <button class="search-btn" @click="clickSearchBtn" aria-label="搜索" title="搜索 (Ctrl+K)">
          <Search :size="18" aria-hidden="true" />
        </button>

        <!-- 主题切换 -->
        <button class="theme-btn desktop-header-control" @click="toggleDark()" title="切换主题">
          <svg class="w-4 h-4 dark:hidden" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z"/></svg>
          <svg class="w-4 h-4 hidden dark:block" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z"/></svg>
        </button>

        <div v-if="isFrontendLogined" ref="notificationRef" class="relative"
             @mouseenter="notificationOpen = true" @mouseleave="notificationOpen = false"
             @focusout="closeNotificationFocus" @keydown.esc.stop="notificationOpen = false">
          <button type="button" class="theme-btn relative flex h-10 w-10 items-center justify-center"
                  :aria-label="`通知，${messageStore.unread.total} 条未读`"
                  :aria-expanded="notificationOpen" title="通知"
                  @keydown.enter.prevent="notificationOpen = true"
                  @keydown.down.prevent="notificationOpen = true"
                  @keydown.esc="notificationOpen = false">
            <Bell :size="19" aria-hidden="true" />
            <span v-if="messageStore.unread.total" class="notification-badge">
              {{ messageStore.unread.total > 99 ? '99+' : messageStore.unread.total }}
            </span>
          </button>
          <div v-if="notificationOpen" class="notification-menu" role="menu" aria-label="通知分类">
            <button v-for="item in notificationCategories" :key="item.value" type="button" role="menuitem"
                    @click="openMessageCategory(item.value)">
              <span>{{ item.label }}</span>
              <span v-if="messageStore.unread[item.key]" class="notification-menu-count">
                {{ messageStore.unread[item.key] }}
              </span>
            </button>
          </div>
        </div>

        <!-- 登录/进入后台 -->
        <button
          v-if="!isFrontendLogined"
          type="button"
          class="desktop-header-control inline-flex h-9 items-center gap-1.5 rounded-md border border-emerald-300 px-3 text-sm font-medium text-emerald-700 transition-colors hover:border-emerald-500 hover:bg-emerald-50 dark:border-emerald-700 dark:text-emerald-300 dark:hover:bg-emerald-950"
          aria-label="登录或注册"
          @click="openLoginDialog"
        >
          <LogIn :size="18" aria-hidden="true" />
          <span>登录</span>
        </button>
        <div v-else class="relative group desktop-header-control">
          <button
            @click="router.push(frontendUserStore.canEnterCreator ? '/creator/index' : '/admin/index')"
            class="flex h-10 w-10 items-center justify-center rounded-full border border-gray-200 p-0.5 transition-colors hover:border-emerald-500 dark:border-gray-700"
            :title="frontendUserStore.canEnterCreator ? '创作者中心' : '管理后台'"
            :aria-label="frontendUserStore.canEnterCreator ? '进入创作者中心' : '进入管理后台'"
          >
            <img v-if="frontendUserStore.userInfo.avatar" class="h-8 w-8 rounded-full object-cover" :src="frontendUserStore.userInfo.avatar" alt="">
            <UserRound v-else :size="22" class="text-gray-600 dark:text-gray-300" aria-hidden="true" />
          </button>
          <div class="absolute right-0 top-full pt-2 hidden group-hover:block z-50">
            <div class="bg-white dark:bg-gray-800 border border-gray-100 dark:border-gray-700 rounded-lg shadow-lg py-1 min-w-[140px]">
              <a v-if="frontendUserStore.canEnterCreator" @click="router.push('/creator/index')" class="block px-4 py-2 text-sm text-gray-600 dark:text-gray-300 hover:text-accent hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer">创作者中心</a>
              <a v-if="frontendUserStore.isAdmin" @click="router.push('/admin/index')" class="block px-4 py-2 text-sm text-gray-600 dark:text-gray-300 hover:text-accent hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer">管理后台</a>
              <a @click="logout" class="block px-4 py-2 text-sm text-gray-600 dark:text-gray-300 hover:text-accent hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer">退出登录</a>
            </div>
          </div>
        </div>

        <!-- 移动端菜单按钮 -->
        <button class="theme-btn mobile-menu-trigger" :aria-label="mobileMenuOpen ? '关闭菜单' : '打开菜单'"
                :aria-expanded="mobileMenuOpen" aria-controls="mobileSiteMenu" title="菜单" @click="toggleMobileMenu">
          <X v-if="mobileMenuOpen" :size="20" aria-hidden="true" />
          <Menu v-else :size="20" aria-hidden="true" />
        </button>
      </div>
    </div>

    <!-- 移动端菜单 -->
    <div v-show="mobileMenuOpen" id="mobileSiteMenu" class="mobile-site-menu px-5 pb-4">
      <a @click="router.push('/'); mobileMenuOpen = false" :class="[currPath == '/' ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:hover:text-white']" class="block py-3 text-sm transition-colors cursor-pointer">首页</a>
      <a @click="router.push('/archive/list'); mobileMenuOpen = false" :class="[currPath == '/archive/list' ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:hover:text-white']" class="block py-3 text-sm transition-colors cursor-pointer">归档</a>
      <a @click="router.push('/wiki/list'); mobileMenuOpen = false" :class="[currPath == '/wiki/list' ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:hover:text-white']" class="block py-3 text-sm transition-colors cursor-pointer">知识库</a>
      <a @click="router.push('/friend/list'); mobileMenuOpen = false" :class="[currPath == '/friend/list' ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:hover:text-white']" class="block py-3 text-sm transition-colors cursor-pointer">友链</a>
      <a @click="router.push('/memory/list'); mobileMenuOpen = false" :class="[currPath == '/memory/list' ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:hover:text-white']" class="block py-3 text-sm transition-colors cursor-pointer">碎记</a>
      <button type="button" :class="[isMoreActive ? 'text-accent font-medium' : 'text-gray-500 dark:text-gray-300']" class="flex w-full items-center justify-between py-3 text-left text-sm" @click="mobileMoreOpen = !mobileMoreOpen">
        更多
        <svg class="h-4 w-4 transition-transform" :class="{ 'rotate-180': mobileMoreOpen }" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"/></svg>
      </button>
      <div v-show="mobileMoreOpen" class="border-l border-gray-200 pl-4 dark:border-gray-700">
        <a @click="router.push('/category/list'); mobileMenuOpen = false" :class="[currPath.startsWith('/category') ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:text-gray-400 dark:hover:text-white']" class="block py-2 text-sm transition-colors cursor-pointer">分类</a>
        <a @click="router.push('/tag/list'); mobileMenuOpen = false" :class="[currPath.startsWith('/tag') ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:text-gray-400 dark:hover:text-white']" class="block py-2 text-sm transition-colors cursor-pointer">标签</a>
        <a v-if="aboutPath" @click="router.push(aboutPath); mobileMenuOpen = false" :class="[currPath === aboutPath ? 'text-accent font-medium' : 'text-gray-500 hover:text-gray-900 dark:text-gray-400 dark:hover:text-white']" class="block py-2 text-sm transition-colors cursor-pointer">关于我</a>
      </div>
      <button type="button" class="block w-full py-3 text-left text-sm text-gray-500 dark:text-gray-300" @click="toggleDark(); mobileMenuOpen = false">切换主题</button>
      <!-- 移动端登录/用户信息 -->
      <div v-if="!isFrontendLogined" class="pt-2 border-t border-gray-100 dark:border-gray-800">
        <a @click="openLoginDialog(); mobileMenuOpen = false" class="block py-3 text-sm text-emerald-500 font-medium cursor-pointer">登录 / 注册</a>
      </div>
      <div v-else class="pt-2 border-t border-gray-100 dark:border-gray-800">
        <a
          @click="router.push(frontendUserStore.canEnterCreator ? '/creator/index' : '/admin/index'); mobileMenuOpen = false"
          class="flex items-center gap-2 py-3 text-sm text-emerald-600 dark:text-emerald-400 font-medium cursor-pointer"
        >
          <img v-if="frontendUserStore.userInfo.avatar" class="w-5 h-5 rounded-full object-cover" :src="frontendUserStore.userInfo.avatar" alt="头像">
          {{ frontendUserStore.canEnterCreator ? '创作者中心' : '管理后台' }}
        </a>
        <a v-if="frontendUserStore.isAdmin" @click="router.push('/admin/index'); mobileMenuOpen = false" class="block py-3 text-sm text-gray-500 cursor-pointer">管理后台</a>
        <a @click="logout(); mobileMenuOpen = false" class="block py-3 text-sm text-gray-500 hover:text-gray-900 dark:hover:text-white cursor-pointer">退出登录</a>
      </div>
    </div>
  </header>

  <!-- 登录弹窗 -->
  <LoginDialog ref="loginDialogRef" />

  <!-- 站内搜索弹窗 -->
  <div id="searchModal" class="search-modal" :class="{ active: searchModalOpen }">
    <div class="search-box">
      <div class="flex items-center gap-3 px-5 py-4 border-b border-gray-100 dark:border-gray-800">
        <svg class="w-5 h-5 text-gray-400 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/></svg>
        <input ref="searchInputRef" type="text" v-model="searchWord" placeholder="搜索文章、标签、分类..." class="flex-1 bg-transparent text-gray-900 dark:text-white placeholder-gray-400 outline-none text-base" autocomplete="off">
        <kbd class="hidden sm:inline-block px-2 py-0.5 text-xs text-gray-400 bg-gray-100 dark:bg-gray-800 rounded">ESC</kbd>
        <button
          type="button"
          class="search-close-btn flex h-8 w-8 shrink-0 items-center justify-center rounded-md text-gray-400 transition-colors hover:bg-gray-100 hover:text-gray-900 dark:hover:bg-gray-800 dark:hover:text-white"
          aria-label="关闭搜索"
          title="关闭搜索"
          @click="closeSearchModal"
        >
          <X class="h-4 w-4" />
        </button>
      </div>
      <div class="max-h-80 overflow-y-auto p-2">
        <!-- 搜索结果 -->
        <div v-if="searchArticles && searchArticles.length > 0">
          <p class="px-4 py-2 text-sm text-gray-500">共搜索到 {{ total }} 篇相关文章</p>
          <div v-for="article in searchArticles" :key="article.id" @click="jumpToArticleDetailPage(article.id)" class="flex items-center gap-3 p-3 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-800 cursor-pointer transition-colors">
            <img class="w-20 h-12 rounded object-cover flex-shrink-0" :src="article.cover || defaultImage">
            <div class="flex-1 min-w-0">
              <h2 class="text-sm font-medium text-gray-900 dark:text-white truncate" v-html="article.title"></h2>
              <span class="text-xs text-gray-400">{{ article.createDate }}</span>
            </div>
          </div>
          <!-- 分页 -->
          <div class="flex justify-center gap-2 mt-4">
            <button v-if="current > 1" @click="prePage" class="px-3 py-1 text-xs text-gray-500 bg-gray-100 dark:bg-gray-800 rounded hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors">上一页</button>
            <button v-if="current < pages" @click="nextPage" class="px-3 py-1 text-xs text-gray-500 bg-gray-100 dark:bg-gray-800 rounded hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors">下一页</button>
          </div>
        </div>
        <!-- 未搜索到结果 -->
        <div v-else-if="searchWord && searchArticles && searchArticles.length === 0" class="px-4 py-8 text-center text-sm text-gray-400">
          未查询到结果，换个姿势搜索吧~
        </div>
        <!-- 默认提示 -->
        <div v-else class="px-4 py-8 text-center text-sm text-gray-400">
          输入关键词开始搜索...
        </div>
      </div>
      <!-- 底部提示 -->
      <div class="px-5 py-3 border-t border-gray-100 dark:border-gray-800 text-xs flex items-center text-gray-400">
        <span class="px-2 py-0.5 border rounded">Esc</span>
        <span class="ml-2">关闭</span>
        <span class="ml-auto">基于 <a href="https://lucene.apache.org/" target="_blank" class="underline hover:text-accent">Apache Lucene</a> 全文检索引擎</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch, toRef } from 'vue'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useUserStore } from '@/stores/user'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useRoute, useRouter } from 'vue-router'
import { showMessage } from '@/composables/util'
import { getArticleSearchPageList } from "@/api/frontend/search"
import { useDark, useToggle } from '@vueuse/core'
import { Bell, LogIn, Menu, Search, UserRound, X } from 'lucide-vue-next'
import { useMessageStore } from '@/stores/message'
import defaultImage from '@/assets/no-image.png'
import SiteBrand from '@/components/SiteBrand.vue'
import LoginDialog from '@/components/LoginDialog.vue'

const router = useRouter()
const route = useRoute()
const blogSettingsStore = useBlogSettingsStore()
const messageStore = useMessageStore()
const notificationRef = ref(null)
const notificationOpen = ref(false)
const notificationCategories = [
  { value: 'ALL', label: '全部消息', key: 'total' },
  { value: 'LIKE', label: '点赞', key: 'like' },
  { value: 'COMMENT', label: '评论', key: 'comment' },
  { value: 'SYSTEM', label: '系统', key: 'system' }
]
let notificationTimer = null

/**
 * 进入单个消息中心并预选用户点击的分类。
 */
function openMessageCategory(category) {
  notificationOpen.value = false
  router.push({ path: '/user/message', query: { category } })
}

/**
 * 仅在登录且页面可见时刷新服务端未读数。
 */
function refreshNotifications() {
  if (isFrontendLogined.value && document.visibilityState === 'visible') {
    messageStore.refresh().catch(() => {})
  }
}

/**
 * 点击通知菜单之外的区域时收起菜单。
 */
function closeNotificationOutside(event) {
  if (!notificationRef.value?.contains(event.target)) notificationOpen.value = false
}

/**
 * 键盘焦点离开通知按钮和菜单后收起分类列表。
 */
function closeNotificationFocus(event) {
  if (!notificationRef.value?.contains(event.relatedTarget)) notificationOpen.value = false
}

// 当前路由地址
const currPath = ref(route.path)
const aboutPath = computed(() => {
  const aboutId = blogSettingsStore.blogSettings.aboutId
  return Number.isInteger(aboutId) && aboutId < 0 ? `/article/${aboutId}` : ''
})
const isMoreActive = computed(() => currPath.value.startsWith('/category')
  || currPath.value.startsWith('/tag') || currPath.value === aboutPath.value)

// 移动端菜单
const mobileMenuOpen = ref(false)
const mobileMoreOpen = ref(false)
const toggleMobileMenu = () => {
  mobileMenuOpen.value = !mobileMenuOpen.value
}

// 搜索相关
const searchInputRef = ref(null)
const searchModalOpen = ref(false)
let searchTimer = null

const clickSearchBtn = () => {
  searchModalOpen.value = true
  setTimeout(() => searchInputRef.value?.focus(), 100)
}

const closeSearchModal = () => {
  searchModalOpen.value = false
  searchInputRef.value?.blur()
}

// 键盘监听
const handleKeyDown = (event) => {
  if (event.ctrlKey && event.key === 'k') {
    event.preventDefault()
    searchModalOpen.value = !searchModalOpen.value
    if (searchModalOpen.value) {
      setTimeout(() => searchInputRef.value?.focus(), 100)
    }
  }
  if (event.key === 'Escape') {
    closeSearchModal()
  }
}

// 初始化
onMounted(() => {
  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('open-login-dialog', openLoginDialog)
  window.addEventListener('focus', refreshNotifications)
  document.addEventListener('visibilitychange', refreshNotifications)
  document.addEventListener('pointerdown', closeNotificationOutside)
  notificationTimer = window.setInterval(refreshNotifications, 60000)
  refreshNotifications()
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleKeyDown)
  window.removeEventListener('open-login-dialog', openLoginDialog)
  window.removeEventListener('focus', refreshNotifications)
  document.removeEventListener('visibilitychange', refreshNotifications)
  document.removeEventListener('pointerdown', closeNotificationOutside)
  window.clearInterval(notificationTimer)
  if (searchTimer) {
    clearTimeout(searchTimer)
    searchTimer = null
  }
})

watch(() => route.path, (newPath) => {
  currPath.value = newPath
})

// 创作者登录状态（使用 computed 自动响应 store 变化）
const creatorStore = useCreatorStore()
const frontendUserStore = useFrontendUserStore()
const isFrontendLogined = computed(() => frontendUserStore.isLoggedIn)

watch(isFrontendLogined, (loggedIn) => {
  if (loggedIn) refreshNotifications()
  else {
    notificationOpen.value = false
    messageStore.clear()
  }
}, { immediate: true })

// 登录弹窗
const loginDialogRef = ref(null)
const openLoginDialog = (event) => {
  const action = typeof event?.detail === 'object' ? event.detail.action : ''
  loginDialogRef.value?.open(action)
}

// 退出登录
const logout = async () => {
  await frontendUserStore.logout()
  creatorStore.clearSession()
  showMessage('退出登录成功')
  // 跳转到首页
  router.push('/')
}

// 搜索文章
const searchArticles = ref([])
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pages = ref(0)
const searchWord = ref('')

watch(searchWord, (newText, oldText) => {
  if (searchTimer) {
    clearTimeout(searchTimer)
    searchTimer = null
  }

  if (newText && newText !== oldText) {
    searchTimer = setTimeout(() => {
      current.value = 1
      renderSearchArticles({ current: current.value, size: size.value, word: newText })
    }, 300)
  } else if (newText == '') {
    searchArticles.value = []
  }
})

// 请求后台检索接口
function renderSearchArticles(data) {
  getArticleSearchPageList(data).then(res => {
    if (res.success) {
      searchArticles.value = res.data
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages
    }
  })
}

const nextPage = () => {
  renderSearchArticles({ current: current.value + 1, size: size.value, word: searchWord.value })
}

const prePage = () => {
  renderSearchArticles({ current: current.value - 1, size: size.value, word: searchWord.value })
}

const jumpToArticleDetailPage = (articleId) => {
  searchModalOpen.value = false
  router.push('/article/' + articleId)
}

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
</script>

<style scoped>
.notification-badge {
  position: absolute;
  top: -2px;
  right: -6px;
  min-width: 17px;
  height: 17px;
  padding: 0 3px;
  border-radius: 9px;
  background: #dc2626;
  color: white;
  font-size: 10px;
  line-height: 17px;
  text-align: center;
}
.notification-menu {
  position: absolute;
  z-index: 60;
  top: 100%;
  right: 0;
  width: 176px;
  padding: 5px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 6px;
  background: var(--el-bg-color-overlay);
  box-shadow: var(--el-box-shadow-light);
}
.notification-menu button {
  display: flex;
  width: 100%;
  min-height: 38px;
  align-items: center;
  justify-content: space-between;
  padding: 0 9px;
  border-radius: 4px;
  color: var(--el-text-color-primary);
  font-size: 13px;
  text-align: left;
}
.notification-menu button:hover, .notification-menu button:focus-visible {
  background: var(--el-fill-color-light);
}
.notification-menu-count { color: #dc2626; font-weight: 600; }
</style>
