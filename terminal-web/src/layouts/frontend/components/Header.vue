<template>
  <header class="site-header">
    <div class="site-header-inner mx-auto flex h-[60px] max-w-6xl items-center gap-2 px-4 sm:gap-4 sm:px-5">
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
      <div class="ml-auto flex min-w-0 items-center gap-2">
        <form class="header-search flex h-9 min-w-0 items-center overflow-hidden rounded border border-gray-200 bg-white transition-colors focus-within:border-emerald-500 dark:border-gray-700 dark:bg-gray-900"
              role="search" @submit.prevent="submitSearch">
          <input v-model="searchInput" type="search" aria-label="搜索文章" placeholder="搜索文章"
                 class="header-search-input min-w-0 flex-1 border-0 bg-transparent px-2 text-sm text-gray-800 placeholder-gray-400 dark:text-gray-100">
          <button type="submit" class="flex h-9 w-9 shrink-0 items-center justify-center text-gray-500 transition-colors hover:text-emerald-600 dark:text-gray-300 dark:hover:text-emerald-400"
                  aria-label="搜索" title="搜索">
            <Search :size="18" aria-hidden="true" />
          </button>
        </form>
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

        <div v-if="canWrite" ref="writeRef" class="relative"
             @mouseenter="writeOpen = true" @mouseleave="writeOpen = false"
             @focusout="closeWriteFocus" @keydown.esc.stop="writeOpen = false">
          <button type="button" class="theme-btn flex h-10 w-10 items-center justify-center"
                  aria-label="写作" title="写作" :aria-expanded="writeOpen"
                  @keydown.enter.prevent="writeOpen = true" @keydown.down.prevent="writeOpen = true">
            <SquarePen :size="19" aria-hidden="true" />
          </button>
          <div v-if="writeOpen" class="notification-menu write-menu" role="menu" aria-label="写作选项">
            <button type="button" role="menuitem" @click="openArticleEditor">写文章</button>
            <button type="button" role="menuitem" @click="openMemoryEditor">写碎记</button>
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
        <div v-if="canWrite" class="border-b border-gray-100 pb-2 dark:border-gray-800">
          <button type="button" class="block w-full py-3 text-left text-sm text-gray-500 dark:text-gray-300"
                  @click="openArticleEditor">写文章</button>
          <button type="button" class="block w-full py-3 text-left text-sm text-gray-500 dark:text-gray-300"
                  @click="openMemoryEditor">写碎记</button>
        </div>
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
  <ArticleEditorDialog v-if="canWrite" ref="articleEditorRef" :scope="writeScope" />
  <MemoryEditorDialog v-if="canWrite" ref="memoryEditorRef" :scope="writeScope" />

</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useUserStore } from '@/stores/user'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useRoute, useRouter } from 'vue-router'
import { showMessage } from '@/composables/util'
import { useDark, useToggle } from '@vueuse/core'
import { Bell, LogIn, Menu, Search, SquarePen, UserRound, X } from 'lucide-vue-next'
import { useMessageStore } from '@/stores/message'
import SiteBrand from '@/components/SiteBrand.vue'
import LoginDialog from '@/components/LoginDialog.vue'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'
import MemoryEditorDialog from '@/components/MemoryEditorDialog.vue'

const router = useRouter()
const route = useRoute()
const searchInput = ref('')
const blogSettingsStore = useBlogSettingsStore()
const messageStore = useMessageStore()
const notificationRef = ref(null)
const notificationOpen = ref(false)
const writeRef = ref(null)
const writeOpen = ref(false)
const articleEditorRef = ref(null)
const memoryEditorRef = ref(null)
const notificationCategories = [
  { value: 'ALL', label: '全部消息', key: 'total' },
  { value: 'LIKE', label: '点赞', key: 'like' },
  { value: 'FAVORITE', label: '收藏', key: 'favorite' },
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

/**
 * 关闭离开写作入口的键盘焦点对应的菜单。
 */
function closeWriteFocus(event) {
  if (!writeRef.value?.contains(event.relatedTarget)) writeOpen.value = false
}

/**
 * 从首页 Header 直接打开当前身份对应的文章编辑器。
 */
function openArticleEditor() {
  writeOpen.value = false
  mobileMenuOpen.value = false
  articleEditorRef.value?.openCreate()
}

/**
 * 从首页 Header 直接打开当前身份对应的碎记编辑器。
 */
function openMemoryEditor() {
  writeOpen.value = false
  mobileMenuOpen.value = false
  memoryEditorRef.value?.openCreate()
}

/**
 * 点击写作菜单之外的区域时收起菜单。
 */
function closeWriteOutside(event) {
  if (!writeRef.value?.contains(event.target)) writeOpen.value = false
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

// 初始化
onMounted(() => {
  window.addEventListener('open-login-dialog', openLoginDialog)
  window.addEventListener('focus', refreshNotifications)
  document.addEventListener('visibilitychange', refreshNotifications)
  document.addEventListener('pointerdown', closeNotificationOutside)
  document.addEventListener('pointerdown', closeWriteOutside)
  notificationTimer = window.setInterval(refreshNotifications, 60000)
  refreshNotifications()
})

onBeforeUnmount(() => {
  window.removeEventListener('open-login-dialog', openLoginDialog)
  window.removeEventListener('focus', refreshNotifications)
  document.removeEventListener('visibilitychange', refreshNotifications)
  document.removeEventListener('pointerdown', closeNotificationOutside)
  document.removeEventListener('pointerdown', closeWriteOutside)
  window.clearInterval(notificationTimer)
})

watch(() => route.path, (newPath) => {
  currPath.value = newPath
})

watch(() => route.query.q, word => {
  searchInput.value = typeof word === 'string' ? word.trim() : ''
}, { immediate: true })

/**
 * 从前台任意页面提交非空文章关键词，并在重复搜索时刷新首页列表。
 */
function submitSearch() {
  const word = searchInput.value.trim()
  if (!word) return
  const currentWord = typeof route.query.q === 'string' ? route.query.q.trim() : ''
  if (route.path === '/' && word === currentWord) {
    window.dispatchEvent(new Event('frontend-search-refresh'))
    return
  }
  router.push({ path: '/', query: { q: word } })
}

// 创作者登录状态（使用 computed 自动响应 store 变化）
const creatorStore = useCreatorStore()
const frontendUserStore = useFrontendUserStore()
const isFrontendLogined = computed(() => frontendUserStore.isLoggedIn)
const canWrite = computed(() => isFrontendLogined.value && (frontendUserStore.isCreator || frontendUserStore.isAdmin))
const writeScope = computed(() => frontendUserStore.isAdmin ? 'admin' : 'creator')

watch(isFrontendLogined, (loggedIn) => {
  if (loggedIn) refreshNotifications()
  else {
    notificationOpen.value = false
    writeOpen.value = false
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
.header-search { width: clamp(120px, 14vw, 210px); flex: 0 1 auto; border-radius: 10px; }
.header-search-input:focus { outline: none; box-shadow: none; }
@media (max-width: 1023px) {
  .site-header-logo { max-width: 120px; }
  .header-search { width: clamp(96px, 32vw, 240px); }
}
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
  gap: 10px;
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
.write-menu { width: 106px; }
</style>
