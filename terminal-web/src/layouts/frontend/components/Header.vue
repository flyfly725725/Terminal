<template>
  <header class="site-header">
    <div class="site-header-inner mx-auto flex h-[60px] max-w-6xl items-center gap-2 px-4 sm:gap-4 sm:px-5">
      <!-- 博客 LOGO、博客名称 -->
      <RouterLink to="/" class="site-header-logo text-lg font-bold tracking-normal text-gray-900 dark:text-white hover:text-accent transition-colors">
        <SiteBrand :name="blogSettingsStore.blogSettings.name || '终端旁的碎语'" />
      </RouterLink>

      <!-- 桌面端导航 -->
      <nav aria-label="主导航" class="site-header-nav hidden min-w-0 items-center gap-2.5 lg:ml-6 lg:flex xl:ml-10">
        <Tabs
          class="site-header-tabs"
          :model-value="currPath"
          :labels="{ list: '前台栏目' }"
          variant="pill"
          icons="selected"
          @value-change="router.push($event)"
        >
          <TabsList>
            <TabsTrigger
              v-for="item in desktopNavItems"
              :key="item.path"
              :value="item.path"
              class="header-nav-tab"
            >
              <template #icon>
                <component :is="item.icon" :size="14" aria-hidden="true" />
              </template>
              {{ item.label }}
            </TabsTrigger>
          </TabsList>
        </Tabs>
        <DropdownMenu>
          <DropdownMenuTrigger>
            <button
              type="button"
              :class="{ active: isMoreActive }"
              class="nav-link header-more-trigger flex shrink-0 items-center gap-1 whitespace-nowrap"
            >
              更多
              <ChevronDown :size="14" class="header-more-chevron" aria-hidden="true" />
            </button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="start" class="header-more-menu">
            <DropdownMenuItem
              :aria-current="currPath.startsWith('/category') ? 'page' : undefined"
              @select="router.push('/category/list')"
            >
              <span :class="{ 'header-menu-selected': currPath.startsWith('/category') }">分类</span>
            </DropdownMenuItem>
            <DropdownMenuItem
              :aria-current="currPath.startsWith('/tag') ? 'page' : undefined"
              @select="router.push('/tag/list')"
            >
              <span :class="{ 'header-menu-selected': currPath.startsWith('/tag') }">标签</span>
            </DropdownMenuItem>
            <DropdownMenuItem
              v-if="aboutPath"
              :aria-current="currPath === aboutPath ? 'page' : undefined"
              @select="router.push(aboutPath)"
            >
              <span :class="{ 'header-menu-selected': currPath === aboutPath }">关于我</span>
            </DropdownMenuItem>
            <DropdownMenuItem
              :aria-current="currPath === '/changelog' ? 'page' : undefined"
              @select="router.push('/changelog')"
            >
              <span :class="{ 'header-menu-selected': currPath === '/changelog' }">更新日志</span>
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </nav>

      <!-- 右侧按钮组 -->
      <div class="ml-auto flex min-w-0 items-center gap-2">
        <div class="header-search" role="search">
          <MorphingSearch
            :items="searchItems"
            placeholder="搜索文章"
            shortcut=""
            empty-message=""
            :labels="{ dialog: '搜索文章', close: '关闭搜索', results: '搜索操作' }"
            @query-change="searchQuery = $event"
            @select="submitSearch"
          />
        </div>
        <button
            type="button"
            class="theme-btn header-random-button desktop-header-control"
            title="随机漫步"
            aria-label="随机阅读一篇文章"
            :aria-busy="randomLoading"
            :disabled="randomLoading"
            @click="goRandomArticle(route.params.articleId)"
        >
            <Dices :size="16" aria-hidden="true" :class="{ 'motion-safe:animate-spin': randomLoading }" />
        </button>
        <!-- 主题切换 -->
        <ThemeToggle
            class="header-theme-toggle desktop-header-control"
            variant="circle"
            start="top-right"
            :labels="themeToggleLabels"
            :title="isDark ? '切换到浅色模式' : '切换到深色模式'"
        />

        <div v-if="isFrontendLogined" ref="notificationRef" class="header-notifications"
             @focusout="closeNotificationFocus" @keydown.esc="closeNotificationOnEscape">
          <div class="notification-trigger">
            <ExpandableControl v-model:expanded="notificationOpen" variant="button" label="通知">
              <template #icon><span /></template>
            </ExpandableControl>
            <NotificationBell
              :count="messageStore.unread.total"
              :max="99"
              class="notification-bell-icon"
              inert
              aria-hidden="true"
            />
          </div>
          <span class="sr-only">{{ messageStore.unread.total }} 条未读通知</span>
          <section v-if="notificationOpen" class="notification-preview" aria-label="最近消息">
            <p v-if="notificationLoading" class="notification-preview-status" role="status">加载中…</p>
            <p v-else-if="notificationError" class="notification-preview-status" role="status">消息加载失败</p>
            <p v-else-if="!recentMessages.length" class="notification-preview-status">暂无消息</p>
            <ul v-else class="notification-preview-list">
              <li v-for="item in recentMessages" :key="item.id">
                <RouterLink :to="{ path: '/user/message', query: { category: item.category } }"
                            class="notification-preview-link" @click="notificationOpen = false">
                  <span class="notification-preview-dot" :class="{ 'is-unread': !item.isRead }">
                    <span v-if="!item.isRead" class="sr-only">未读</span>
                  </span>
                  <span class="min-w-0 break-words line-clamp-2">{{ item.displayText }}</span>
                </RouterLink>
              </li>
            </ul>
            <RouterLink to="/user/message" class="notification-preview-footer" @click="notificationOpen = false">
              查看全部消息
              <ChevronRight :size="16" aria-hidden="true" />
            </RouterLink>
          </section>
        </div>

        <DropdownMenu v-if="canWrite">
          <DropdownMenuTrigger>
            <button type="button" class="theme-btn header-write-trigger flex h-10 w-10 items-center justify-center"
                    aria-label="写作" title="写作">
              <SquarePen :size="19" aria-hidden="true" />
            </button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end">
            <DropdownMenuItem @select="openArticleEditor">
              <FilePenLine :size="16" aria-hidden="true" />
              写文章
            </DropdownMenuItem>
            <DropdownMenuItem @select="openMemoryEditor">
              <NotebookPen :size="16" aria-hidden="true" />
              写碎记
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>

        <!-- 登录/进入后台 -->
        <ButtonBase
          v-if="!isFrontendLogined"
          type="button"
          variant="outline"
          size="md"
          ripple
          class="desktop-header-control"
          aria-label="登录或注册"
          @click="openLoginDialog"
        >
          <LogIn :size="16" aria-hidden="true" />
          <span>登录</span>
        </ButtonBase>
        <div v-else class="desktop-header-control">
          <DropdownMenu v-model:open="accountMenuOpen">
            <DropdownMenuTrigger>
              <button
                type="button"
                class="header-account-trigger"
                aria-label="账户菜单"
                @pointerenter="openAccountMenuOnHover"
                @pointerleave="scheduleAccountMenuClose"
                @click="openAccountWorkspace"
              >
                <img v-if="frontendUserStore.userInfo.avatar" class="h-8 w-8 rounded-full object-cover"
                     :src="frontendUserStore.userInfo.avatar" alt="">
                <UserRound v-else :size="22" aria-hidden="true" />
              </button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end" :side-offset="4" @pointerenter="stopAccountMenuClose"
                                 @pointerleave="scheduleAccountMenuClose">
              <DropdownMenuItem v-if="frontendUserStore.canEnterCreator" @select="router.push('/creator/index')">
                <LayoutDashboard :size="16" aria-hidden="true" />
                创作者中心
              </DropdownMenuItem>
              <DropdownMenuItem v-if="frontendUserStore.isAdmin" @select="router.push('/admin/index')">
                <ShieldCheck :size="16" aria-hidden="true" />
                管理后台
              </DropdownMenuItem>
              <DropdownMenuSeparator v-if="frontendUserStore.canEnterCreator || frontendUserStore.isAdmin" />
              <DropdownMenuItem tone="destructive" @select="logout">
                <LogOut :size="16" aria-hidden="true" />
                退出登录
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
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
        <RouterLink
          to="/changelog"
          :class="currPath === '/changelog' ? 'text-accent font-medium' : 'text-gray-500 dark:text-gray-400'"
          class="block py-2 text-sm transition-colors hover:text-gray-900 dark:hover:text-white"
          @click="mobileMenuOpen = false"
        >更新日志</RouterLink>
      </div>
      <button
          type="button"
          class="mobile-random-button flex min-h-[44px] w-full items-center gap-2 py-3 text-left text-sm"
          :disabled="randomLoading"
          @click="mobileMenuOpen = false; goRandomArticle(route.params.articleId)"
      >
          <Dices :size="16" aria-hidden="true" />
          随机漫步
      </button>
      <button type="button" class="block w-full py-3 text-left text-sm text-gray-500 dark:text-gray-300" @click="toggleDark(); mobileMenuOpen = false">切换主题</button>
      <!-- 移动端登录/用户信息 -->
      <div v-if="!isFrontendLogined" class="pt-2 border-t border-gray-100 dark:border-gray-800">
        <ButtonBase
          type="button"
          variant="outline"
          size="md"
          ripple
          class="min-h-[44px] w-full"
          @click="openLoginDialog(); mobileMenuOpen = false"
        >
          <LogIn :size="16" aria-hidden="true" />
          <span>登录 / 注册</span>
        </ButtonBase>
      </div>
      <div v-else class="pt-2 border-t border-gray-100 dark:border-gray-800">
        <div v-if="canWrite" class="border-b border-gray-100 pb-2 dark:border-gray-800">
          <button type="button" class="block w-full py-3 text-left text-sm text-gray-500 dark:text-gray-300"
                  @click="openArticleEditor">写文章</button>
          <button type="button" class="block w-full py-3 text-left text-sm text-gray-500 dark:text-gray-300"
                  @click="openMemoryEditor">写碎记</button>
        </div>
        <a
          v-if="frontendUserStore.canEnterCreator"
          @click="router.push('/creator/index'); mobileMenuOpen = false"
          class="flex items-center gap-2 py-3 text-sm text-emerald-600 dark:text-emerald-400 font-medium cursor-pointer"
        >
          <img v-if="frontendUserStore.userInfo.avatar" class="w-5 h-5 rounded-full object-cover" :src="frontendUserStore.userInfo.avatar" alt="头像">
          创作者中心
        </a>
        <a
          v-if="frontendUserStore.isAdmin"
          @click="router.push('/admin/index'); mobileMenuOpen = false"
          class="block py-3 text-sm text-gray-500 hover:text-gray-900 dark:hover:text-white cursor-pointer"
        >
          管理后台
        </a>
        <a @click="logout(); mobileMenuOpen = false" class="block py-3 text-sm text-gray-500 hover:text-gray-900 dark:hover:text-white cursor-pointer">退出登录</a>
      </div>
    </div>
  </header>

  <!-- 登录弹窗 -->
  <LoginDialog ref="loginDialogRef" />
  <ArticleEditorDialog v-if="canWrite && articleEditorMounted" ref="articleEditorRef" :scope="writeScope" beui />
  <MemoryEditorDialog v-if="canWrite && memoryEditorMounted" ref="memoryEditorRef" :scope="writeScope" beui />

</template>

<script setup>
import { computed, defineAsyncComponent, inject, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useUserStore } from '@/stores/user'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useRoute, useRouter } from 'vue-router'
import { useDark, useMutationObserver, useTimeoutFn, useToggle } from '@vueuse/core'
import {
    ButtonBase, DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger,
    ExpandableControl, MorphingSearch, NotificationBell, Tabs, TabsList, TabsTrigger, ThemeToggle
} from 'beui-vue'
import {
    Archive, ChevronDown, ChevronRight, Dices, FilePenLine, House, LayoutDashboard, LibraryBig, Link2,
    LogIn, LogOut, Menu, NotebookPen, Search, ShieldCheck, SquarePen, UserRound, X
} from 'lucide-vue-next'
import { getMessagePage } from '@/api/frontend/message'
import { useRandomArticle } from '@/composables/useRandomArticle'
import { useMessageStore } from '@/stores/message'
import SiteBrand from '@/components/SiteBrand.vue'
import LoginDialog from '@/components/LoginDialog.vue'

const ArticleEditorDialog = defineAsyncComponent(() => import('@/components/ArticleEditorDialog.vue'))
const MemoryEditorDialog = defineAsyncComponent(() => import('@/components/MemoryEditorDialog.vue'))

const router = useRouter()
const route = useRoute()
const { randomLoading, goRandomArticle } = useRandomArticle()
const showFrontendAuthToast = inject('showFrontendAuthToast')
const searchQuery = ref('')
const activeSearchWord = computed(() => typeof route.query.q === 'string' ? route.query.q.trim() : '')
const searchItems = computed(() => {
  const word = searchQuery.value.trim() || activeSearchWord.value
  return word ? [{ id: word, title: `搜索“${word}”`, icon: Search }] : []
})
const blogSettingsStore = useBlogSettingsStore()
const messageStore = useMessageStore()
const notificationRef = ref(null)
const notificationOpen = ref(false)
const notificationLoading = ref(false)
const notificationError = ref(false)
const recentMessages = ref([])
const accountMenuOpen = ref(false)
const { start: startAccountMenuClose, stop: stopAccountMenuClose } = useTimeoutFn(() => {
  accountMenuOpen.value = false
}, 180, { immediate: false })
const articleEditorRef = ref(null)
const memoryEditorRef = ref(null)
const articleEditorMounted = ref(false)
const memoryEditorMounted = ref(false)
const pendingArticleOpen = ref(false)
const pendingMemoryOpen = ref(false)
const desktopNavItems = [
  { path: '/', label: '首页', icon: House },
  { path: '/archive/list', label: '归档', icon: Archive },
  { path: '/wiki/list', label: '知识库', icon: LibraryBig },
  { path: '/friend/list', label: '友链', icon: Link2 },
  { path: '/memory/list', label: '碎记', icon: NotebookPen }
]
let notificationTimer = null

watch(notificationOpen, async (open, _, onCleanup) => {
  if (!open) {
    recentMessages.value = []
    return
  }

  let active = true
  onCleanup(() => { active = false })
  notificationLoading.value = true
  notificationError.value = false
  try {
    const result = await getMessagePage({ current: 1, size: 5, category: 'ALL', onlyUnread: false })
    if (!active) return
    if (!result?.success) throw new Error('消息加载失败')
    recentMessages.value = result.data || []
  } catch {
    if (active) notificationError.value = true
  } finally {
    if (active) notificationLoading.value = false
  }
})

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
 * 键盘焦点离开通知按钮和预览后收起面板。
 */
function closeNotificationFocus(event) {
  if (!notificationRef.value?.contains(event.relatedTarget)) notificationOpen.value = false
}

/**
 * 按 Escape 收起通知预览，并将焦点移回通知按钮。
 */
function closeNotificationOnEscape(event) {
  if (!notificationOpen.value) return
  event.stopPropagation()
  notificationRef.value?.querySelector('button')?.focus()
  notificationOpen.value = false
}

/**
 * 鼠标经过头像时打开账户菜单，并取消等待中的收起操作。
 */
function openAccountMenuOnHover(event) {
  if (event.pointerType !== 'mouse') return
  stopAccountMenuClose()
  accountMenuOpen.value = true
}

/**
 * 给鼠标从头像移入浮层的过程留出时间，离开两者后收起菜单。
 */
function scheduleAccountMenuClose(event) {
  if (event.pointerType === 'mouse') startAccountMenuClose()
}

/**
 * 鼠标点击头像时直达当前角色的工作区，键盘和触屏可通过头像打开菜单。
 */
function openAccountWorkspace(event) {
  if (event.detail === 0 || event.pointerType === 'touch') return
  event.preventDefault()
  accountMenuOpen.value = false
  router.push(frontendUserStore.canEnterCreator ? '/creator/index' : '/admin/index')
}

/**
 * 从首页 Header 按需加载并打开当前身份对应的 BeUI 文章编辑器。
 */
function openArticleEditor() {
  mobileMenuOpen.value = false
  if (articleEditorRef.value) {
    articleEditorRef.value.openCreate()
    return
  }
  pendingArticleOpen.value = true
  articleEditorMounted.value = true
}

/**
 * 从首页 Header 按需加载并打开当前身份对应的 BeUI 碎记编辑器。
 */
function openMemoryEditor() {
  mobileMenuOpen.value = false
  if (memoryEditorRef.value) {
    memoryEditorRef.value.openCreate()
    return
  }
  pendingMemoryOpen.value = true
  memoryEditorMounted.value = true
}

watch(articleEditorRef, instance => {
  if (instance && pendingArticleOpen.value) {
    pendingArticleOpen.value = false
    instance.openCreate()
  }
})

watch(memoryEditorRef, instance => {
  if (instance && pendingMemoryOpen.value) {
    pendingMemoryOpen.value = false
    instance.openCreate()
  }
})

// 当前路由地址
const currPath = ref(route.path)
const aboutPath = computed(() => {
  const aboutId = blogSettingsStore.blogSettings.aboutId
  return Number.isInteger(aboutId) && aboutId < 0 ? `/article/${aboutId}` : ''
})
const isMoreActive = computed(() => currPath.value.startsWith('/category')
  || currPath.value.startsWith('/tag') || currPath.value === '/changelog' || currPath.value === aboutPath.value)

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
  notificationTimer = window.setInterval(refreshNotifications, 60000)
  refreshNotifications()
})

onBeforeUnmount(() => {
  window.removeEventListener('open-login-dialog', openLoginDialog)
  window.removeEventListener('focus', refreshNotifications)
  document.removeEventListener('visibilitychange', refreshNotifications)
  document.removeEventListener('pointerdown', closeNotificationOutside)
  window.clearInterval(notificationTimer)
})

watch(() => route.path, (newPath) => {
  currPath.value = newPath
  notificationOpen.value = false
  accountMenuOpen.value = false
  mobileMenuOpen.value = false
  mobileMoreOpen.value = false
})

/**
 * 提交搜索面板中的关键词，并在重复搜索时刷新首页列表。
 */
function submitSearch({ id: word }) {
  if (route.path === '/' && word === activeSearchWord.value) {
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
    accountMenuOpen.value = false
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
  showFrontendAuthToast('已退出登录')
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
const themeToggleLabels = {
    switchToLight: '切换到浅色模式',
    switchToDark: '切换到深色模式'
}

// 等圆形转场更新页面主题后再同步偏好，避免提前变色影响转场截图。
useMutationObserver(document.documentElement, () => {
    const dark = document.documentElement.classList.contains('dark')
    if (dark !== isDark.value) {
        toggleDark(dark)
    }
}, { attributes: true, attributeFilter: ['class'] })
</script>

<style scoped>
.site-header-tabs :deep(.header-nav-tab) { padding-inline: 10px; }
.header-more-trigger { min-height: 36px; }
.header-more-trigger.nav-link { color: var(--beui-muted-foreground); }
.header-more-trigger.nav-link:is(:hover, .active), .header-menu-selected { color: var(--beui-primary); }
.header-more-trigger.nav-link.active::after { background: var(--beui-primary); }
.header-more-chevron { transition: transform 0.2s ease; }
.header-more-trigger[data-state='open'] .header-more-chevron { transform: rotate(180deg); }
.site-header {
  --header-icon-control-size: 36px;
}
.header-theme-toggle.be-theme-toggle,
.header-random-button.theme-btn {
    width: var(--header-icon-control-size);
    height: var(--header-icon-control-size);
    flex-shrink: 0;
    border: 1px solid var(--beui-border);
    border-radius: 50%;
    color: var(--beui-foreground);
    transition: background-color 0.15s ease;
}
.header-random-button.theme-btn {
    background: var(--beui-background);
}
.header-theme-toggle:hover,
.header-random-button.theme-btn:hover {
    background: color-mix(in srgb, var(--beui-muted) 60%, transparent);
}
.header-random-button.theme-btn:hover {
    border-color: var(--beui-border);
    color: var(--beui-foreground);
}
.header-random-button.theme-btn:disabled {
    cursor: wait;
}
.mobile-random-button {
    color: var(--beui-muted-foreground);
}
.mobile-random-button:hover {
    color: var(--beui-foreground);
}
.header-theme-toggle :deep(.be-theme-svg) {
    width: 16px;
    height: 16px;
}
@media (prefers-reduced-motion: reduce) {
  .header-more-chevron { transition: none; }
  .header-theme-toggle.be-theme-toggle,
  .header-random-button.theme-btn { transition: none; }
}
.header-search { width: clamp(120px, 14vw, 210px); min-width: 0; flex: 0 1 auto; }
.header-search :deep(.be-msearch-anchor.is-field) { width: 100%; height: 2.25rem; }
:global(.be-msearch-dialog[aria-label='搜索文章'] .be-msearch-input:focus) {
  outline: none;
  border: 0;
  box-shadow: none;
}
:global(.be-msearch-dialog[aria-label='搜索文章'] .be-msearch-list:has(.be-msearch-empty)) {
  padding: 0;
}
:global(.be-msearch-dialog[aria-label='搜索文章'] .be-msearch-empty) { display: none; }
:global(.be-msearch-overlay:has(.be-msearch-dialog[aria-label='搜索文章']) .be-msearch-shell) {
  max-height: 6.5rem;
}
:global(.be-msearch-overlay:has(.be-msearch-dialog[aria-label='搜索文章'] .be-msearch-empty) .be-msearch-shell) {
  max-height: 3rem;
}
.header-account-trigger {
  @apply flex h-10 w-10 items-center justify-center rounded-full border p-0.5 transition-colors;
}
.header-account-trigger, .header-write-trigger.theme-btn {
  border-color: var(--beui-border);
  color: var(--beui-muted-foreground);
}
.header-write-trigger.theme-btn { background: var(--beui-background); }
.header-account-trigger:is(:hover, [data-state='open']),
.header-write-trigger.theme-btn:is(:hover, [data-state='open']) {
  border-color: var(--beui-border-strong);
  color: var(--beui-foreground);
}
@media (max-width: 1023px) {
  .site-header-logo { max-width: 120px; }
  .header-search { width: clamp(96px, 32vw, 240px); }
  .header-theme-toggle.be-theme-toggle { display: none; }
}
.header-notifications {
  position: relative;
  flex-shrink: 0;
}
.notification-trigger {
  position: relative;
  display: flex;
}
.notification-trigger :deep(.notification-bell-icon) {
  position: absolute;
  inset-block-start: 0;
  inset-inline-start: 0;
  width: var(--header-icon-control-size);
  height: var(--header-icon-control-size);
  border: 0;
  pointer-events: none;
}
.notification-trigger :deep(.be-bell-svg) {
  width: 16px;
  height: 16px;
}
.notification-trigger :deep(.be-bell-badge) {
  inset-inline-end: 0;
}
/* 通知按钮按宽度展开，让铃铛随左边缘移动并保持尺寸。 */
.header-notifications :deep(.be-expandable),
.header-notifications :deep(.be-expandable-button),
.header-notifications :deep(.be-expandable-icon),
.header-notifications :deep(.be-expandable-label) {
  transform: none !important;
}
.header-notifications :deep(.be-expandable-button) {
  inline-size: var(--header-icon-control-size);
  block-size: var(--header-icon-control-size);
  min-inline-size: var(--header-icon-control-size);
  padding: 0;
  border-radius: calc(var(--header-icon-control-size) / 2) !important;
  transition: inline-size 300ms cubic-bezier(0.25, 0.1, 0.25, 1),
    color 150ms ease, background-color 150ms ease, border-color 150ms ease;
}
.header-notifications :deep(.be-expandable-icon) {
  inline-size: calc(var(--header-icon-control-size) - 2px);
  block-size: calc(var(--header-icon-control-size) - 2px);
}
.header-notifications :deep(.be-expandable-button[aria-expanded='true']) {
  inline-size: calc(var(--header-icon-control-size) + 2em + 0.75rem);
}
@media (prefers-reduced-motion: reduce) {
  .header-notifications :deep(.be-expandable-button) { transition: none; }
}
.notification-preview {
  position: absolute;
  z-index: 60;
  top: calc(100% + 8px);
  right: 0;
  width: min(20rem, calc(100vw - 2rem));
  max-height: min(28rem, calc(100dvh - 5rem));
  overflow-y: auto;
  overscroll-behavior: contain;
  padding: 6px;
  border: 1px solid var(--beui-border-strong);
  border-radius: 14px;
  background: var(--beui-background);
  color: var(--beui-foreground);
  box-shadow: var(--beui-overlay-shadow);
}
.notification-preview-list {
  margin: 0;
  padding: 0;
  list-style: none;
}
.notification-preview-status {
  padding: 16px 10px;
  text-align: center;
  color: var(--beui-muted-foreground);
  font-size: 14px;
}
.notification-preview-link, .notification-preview-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 44px;
  padding: 8px 10px;
  border-radius: 8px;
  font-size: 14px;
}
.notification-preview-link:is(:hover, :focus-visible),
.notification-preview-footer:is(:hover, :focus-visible) {
  background: var(--beui-muted);
}
.notification-preview-dot {
  width: 6px;
  height: 6px;
  flex: none;
  border-radius: 50%;
}
.notification-preview-dot.is-unread { background: var(--beui-destructive); }
.notification-preview-footer {
  justify-content: space-between;
  font-weight: 600;
}
@media (max-width: 767px) {
  .header-notifications { position: static; }
  .notification-preview { right: 1rem; }
}
</style>
