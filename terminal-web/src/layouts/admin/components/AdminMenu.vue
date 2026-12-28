<template>
    <AnimatedSidebarPanel class="admin-sidebar-panel" panel-class="admin-sidebar-surface"
                          variant="sidebar" collapsible="icon" aria-label="管理后台导航">
        <AnimatedSidebarHeader class="admin-sidebar-header">
            <div class="admin-brand-row" :class="{ 'is-collapsed': isIconRail }">
                <router-link to="/admin/index" class="admin-brand" aria-label="Terminal 管理后台"
                             @click="handleBrandClick">
                    Terminal
                </router-link>
                <AnimatedSidebarClose class="be-asb-mobile-only" aria-label="关闭导航">
                    <X :size="18" aria-hidden="true" />
                </AnimatedSidebarClose>
            </div>
        </AnimatedSidebarHeader>

        <AnimatedSidebarContent class="admin-sidebar-content" @pointerover="schedulePreload"
                                @pointerout="leavePreload" @focusin="schedulePreload" @focusout="leavePreload">
            <AnimatedSidebarGroup class="admin-sidebar-group">
                <AnimatedSidebarGroupContent>
                    <AnimatedSidebarMenu>
                        <AnimatedSidebarMenuItem>
                            <AnimatedSidebarMenuButton :is-active="route.path === '/admin/index'" label="仪表盘"
                                                       data-menu-path="/admin/index"
                                                       @select="navigate('/admin/index')">
                                <template #icon>
                                    <LayoutDashboard :size="17" aria-hidden="true" />
                                </template>
                                仪表盘
                            </AnimatedSidebarMenuButton>
                        </AnimatedSidebarMenuItem>

                        <AnimatedSidebarMenuItem v-for="group in menuGroups" :key="group.id">
                            <AnimatedSidebarMenuButton :aria-expanded="isGroupOpen(group.id)"
                                                       :is-active="activeGroup === group.id && !isGroupOpen(group.id)"
                                                       :label="group.label" :close-on-select="false"
                                                       @select="toggleGroup(group.id)">
                                <template #icon>
                                    <component :is="group.icon" :size="17" aria-hidden="true" />
                                </template>
                                {{ group.label }}
                            </AnimatedSidebarMenuButton>
                            <div class="admin-sub-collapse" :class="{ 'is-open': isGroupOpen(group.id) }"
                                 :inert="!isGroupOpen(group.id)" :aria-hidden="!isGroupOpen(group.id)">
                                <div class="admin-sub-inner">
                                    <ul class="be-asb-sub" data-slot="sidebar-menu-sub">
                                        <li v-for="item in group.items" :key="item.path" class="be-asb-sub-item">
                                            <AnimatedSidebarMenuSubButton :is-active="route.path === item.path"
                                                                          :data-menu-path="item.path"
                                                                          @select="navigate(item.path)">
                                                <template #icon>
                                                    <component :is="item.icon" :size="15" aria-hidden="true" />
                                                </template>
                                                {{ item.label }}
                                            </AnimatedSidebarMenuSubButton>
                                        </li>
                                    </ul>
                                </div>
                            </div>
                        </AnimatedSidebarMenuItem>
                    </AnimatedSidebarMenu>
                </AnimatedSidebarGroupContent>
            </AnimatedSidebarGroup>
        </AnimatedSidebarContent>

        <AnimatedSidebarFooter class="admin-sidebar-footer">
            <DropdownMenu>
                <DropdownMenuTrigger>
                    <button type="button" class="admin-sidebar-account" :class="{ 'is-collapsed': isIconRail }"
                            :aria-label="accountName + '，账户菜单'" :title="isIconRail ? accountName : undefined">
                        <span class="admin-account-avatar">
                            <img v-if="userStore.userInfo.avatar && !avatarFailed"
                                 :src="userStore.userInfo.avatar" :alt="accountName + '的头像'"
                                 @error="avatarFailed = true" />
                            <span v-else>{{ accountName.slice(0, 1).toUpperCase() }}</span>
                        </span>
                        <span v-if="!isIconRail" class="admin-account-name">{{ accountName }}</span>
                        <ChevronsUpDown v-if="!isIconRail" :size="15" class="admin-account-arrow" aria-hidden="true" />
                    </button>
                </DropdownMenuTrigger>
                <DropdownMenuContent side="top" align="center" :side-offset="6">
                    <DropdownMenuItem @select="emit('account-command', 'updatePassword')">
                        <Lock :size="15" aria-hidden="true" />
                        修改密码
                    </DropdownMenuItem>
                    <DropdownMenuSeparator />
                    <DropdownMenuItem tone="destructive" @select="emit('account-command', 'logout')">
                        <LogOut :size="15" aria-hidden="true" />
                        退出登录
                    </DropdownMenuItem>
                </DropdownMenuContent>
            </DropdownMenu>
        </AnimatedSidebarFooter>

        <AnimatedSidebarRail aria-label="切换侧栏" />
    </AnimatedSidebarPanel>
</template>

<script setup>
import { computed, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
    AnimatedSidebarClose, AnimatedSidebarContent, AnimatedSidebarFooter, AnimatedSidebarGroup,
    AnimatedSidebarGroupContent, AnimatedSidebarHeader, AnimatedSidebarMenu, AnimatedSidebarMenuButton,
    AnimatedSidebarMenuItem, AnimatedSidebarMenuSubButton, AnimatedSidebarPanel, AnimatedSidebarRail,
    DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger,
    useAnimatedSidebar
} from 'beui-vue'
import {
    Activity, AlertTriangle, Ban, BookOpen, ChevronsUpDown, FileText, FolderTree, Gauge, Globe, History,
    LayoutDashboard, Link2, ListChecks, Lock, LogOut, MessageSquare, MessageSquarePlus,
    MonitorSmartphone, Notebook, NotebookPen, Settings, Shield, SlidersHorizontal, Tags, TrendingUp, Users, X
} from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'
import { preloadRoute } from '@/router'

const emit = defineEmits(['account-command'])
const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const sidebar = useAnimatedSidebar()
const avatarFailed = ref(false)

const menuGroups = [
    {
        id: 'blog',
        label: '博客管理',
        icon: Notebook,
        items: [
            { label: '文章管理', icon: FileText, path: '/admin/article/list' },
            { label: '分类管理', icon: FolderTree, path: '/admin/category/list' },
            { label: '标签管理', icon: Tags, path: '/admin/tag/list' },
            { label: '知识库管理', icon: BookOpen, path: '/admin/wiki/list' }
        ]
    },
    {
        id: 'site',
        label: '站点管理',
        icon: Globe,
        items: [
            { label: '碎记管理', icon: NotebookPen, path: '/admin/memory/list' },
            { label: '更新日志', icon: History, path: '/admin/changelog/list' },
            { label: '友链管理', icon: Link2, path: '/admin/friend-link/list' },
            { label: '互动管理', icon: MessageSquare, path: '/admin/interaction/list' },
            { label: '反馈中心', icon: MessageSquarePlus, path: '/admin/feedback/list' },
            { label: '博客设置', icon: SlidersHorizontal, path: '/admin/blog/setting' }
        ]
    },
    {
        id: 'system',
        label: '系统管理',
        icon: Settings,
        items: [
            { label: '用户管理', icon: Users, path: '/admin/user/list' },
            { label: '在线会话', icon: MonitorSmartphone, path: '/admin/session/list' },
            { label: '角色管理', icon: Shield, path: '/admin/role/list' }
        ]
    },
    {
        id: 'monitor',
        label: '系统监控',
        icon: Activity,
        items: [
            { label: '流量分析', icon: TrendingUp, path: '/admin/monitor/traffic' },
            { label: '性能指标', icon: Gauge, path: '/admin/monitor/performance' },
            { label: '错误日志', icon: AlertTriangle, path: '/admin/monitor/errors' },
            { label: '访问明细', icon: ListChecks, path: '/admin/monitor/visits' },
            { label: 'IP 黑名单', icon: Ban, path: '/admin/monitor/blacklist' },
            { label: '可用性', icon: Activity, path: '/admin/monitor/uptime' }
        ]
    }
]

const openGroups = reactive({ blog: false, site: false, system: false, monitor: false })
const isIconRail = computed(() => !sidebar.isMobile.value && !sidebar.open.value)
const accountName = computed(() => userStore.userInfo.nickName || userStore.userInfo.username || '管理员')
const activeGroup = computed(() => menuGroups.find(group => group.items.some(item => item.path === route.path))?.id)
let preloadTimer = null
let preloadPath = ''

watch(() => userStore.userInfo.avatar, () => { avatarFailed.value = false })
watch(() => route.path, () => {
    if (activeGroup.value) openGroups[activeGroup.value] = true
    cancelPreload()
}, { immediate: true })
watch(isIconRail, cancelPreload)
onBeforeUnmount(cancelPreload)

/**
 * 仅在侧栏展开态或移动端抽屉内显示二级菜单，避免折叠图标栏被挤压。
 */
function isGroupOpen(id) {
    return Boolean(openGroups[id]) && !isIconRail.value
}

/**
 * 切换分组展开状态；图标折叠态下点击分组图标随侧栏一同展开。
 */
function toggleGroup(id) {
    if (isIconRail.value) {
        openGroups[id] = true
        return
    }
    openGroups[id] = !openGroups[id]
}

/**
 * 跳转到目标后台路由并取消待执行的悬停预加载。
 */
function navigate(path) {
    cancelPreload()
    if (route.path !== path) router.push(path)
}

/**
 * 移动端点击品牌标识返回仪表盘时同步关闭抽屉。
 */
function handleBrandClick() {
    if (sidebar.isMobile.value) sidebar.setOpenMobile(false)
}

/**
 * 用户持续悬停或聚焦时预加载目标页面，同时只保留一个待执行任务。
 */
function schedulePreload(event) {
    const path = event.target?.closest?.('[data-menu-path]')?.dataset?.menuPath
    if (path === preloadPath) return
    cancelPreload()
    if (!path || path === route.path || navigator.connection?.saveData) return
    preloadPath = path
    preloadTimer = window.setTimeout(() => {
        preloadTimer = null
        preloadRoute(path)
    }, 320)
}

/**
 * 离开菜单按钮时取消预加载，按钮内部指针移动不重置计时。
 */
function leavePreload(event) {
    const target = event.target?.closest?.('[data-menu-path]')
    if (target?.contains(event.relatedTarget)) return
    cancelPreload()
}

/**
 * 清理尚未执行的预加载任务，防止离开侧栏后继续加载旧目标。
 */
function cancelPreload() {
    if (preloadTimer !== null) window.clearTimeout(preloadTimer)
    preloadTimer = null
    preloadPath = ''
}
</script>

<style scoped>
.admin-sidebar-panel :deep(.admin-sidebar-surface) {
    border-right: 1px solid var(--beui-border);
    background: var(--beui-card);
}

.admin-sidebar-header {
    padding: 0;
    border-bottom: 1px solid var(--beui-border);
}

.admin-brand-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: var(--admin-header-height);
    padding: 0 12px 0 22px;
}

.admin-brand-row.is-collapsed {
    justify-content: center;
    padding: 0 4px;
}

.admin-brand {
    display: inline-flex;
    align-items: center;
    color: var(--admin-accent);
    font-size: 26px;
    font-weight: 700;
    font-style: italic;
    letter-spacing: -1.4px;
    line-height: 1;
    white-space: nowrap;
    text-decoration: none;
    transition: font-size 180ms ease, letter-spacing 180ms ease;
}

.admin-brand-row.is-collapsed .admin-brand {
    font-size: 14px;
    letter-spacing: -0.6px;
}

.admin-sidebar-content {
    gap: 4px;
    padding: 10px 8px;
}

.admin-sidebar-group {
    padding: 0;
}

.admin-sidebar-panel :deep(.be-asb-button) {
    min-height: 42px;
    padding: 0 16px;
    border-radius: 10px;
    color: var(--admin-body);
    font-size: 15px;
}

.admin-sidebar-panel :deep(.be-asb-button:hover) {
    color: var(--admin-text);
}

.admin-sidebar-panel :deep(.be-asb-pill-track) {
    height: 42px;
}

.admin-sidebar-panel :deep(.be-asb-pill) {
    border-radius: 10px;
    background: var(--admin-hover);
}

.admin-sidebar-panel :deep(.be-asb-active-bg) {
    border-radius: 10px;
    background: var(--admin-active-bg);
}

.admin-sidebar-panel :deep(.be-asb-button-active) {
    color: var(--beui-foreground);
    font-weight: 600;
}

.admin-sidebar-panel :deep(.be-asb-item) {
    transform: none !important;
}

.admin-sub-collapse {
    display: grid;
    grid-template-rows: 0fr;
    opacity: 0;
    transition: grid-template-rows 220ms cubic-bezier(0.22, 1, 0.36, 1), opacity 160ms ease;
}

.admin-sub-collapse.is-open {
    grid-template-rows: 1fr;
    opacity: 1;
}

.admin-sub-inner {
    display: flex;
    flex-direction: column;
    overflow: hidden;
    min-height: 0;
}

.admin-sidebar-panel :deep(.be-asb-sub) {
    gap: 2px;
    margin: 4px 0 4px 24px;
    padding: 0 0 0 10px;
    border-left-color: var(--beui-border-strong);
}

@media (prefers-reduced-motion: reduce) {
    .admin-sub-collapse {
        transition: none;
    }
}

.admin-sidebar-panel :deep(.be-asb-sub-button) {
    min-height: 38px;
    border-radius: 8px;
    color: var(--beui-muted-foreground);
    font-size: 14px;
}

.admin-sidebar-panel :deep(.be-asb-sub-button:hover) {
    background: var(--admin-hover);
    color: var(--beui-foreground);
}

.admin-sidebar-panel :deep(.be-asb-sub-button-active) {
    background: var(--admin-active-bg);
    color: var(--beui-foreground);
    font-weight: 600;
}

.admin-sidebar-footer {
    padding: 10px 8px;
    border-top: 1px solid var(--beui-border);
}

.admin-sidebar-account {
    display: flex;
    align-items: center;
    gap: 12px;
    width: 100%;
    padding: 8px 10px;
    border: 0;
    border-radius: 10px;
    background: transparent;
    color: var(--beui-foreground);
    text-align: left;
    cursor: pointer;
    transition: background-color 150ms ease;
}

.admin-sidebar-account:hover {
    background: var(--admin-hover);
}

.admin-sidebar-account:focus-visible {
    outline: 2px solid var(--admin-accent);
    outline-offset: -2px;
}

.admin-sidebar-account.is-collapsed {
    justify-content: center;
    padding: 8px 0;
}

.admin-account-avatar {
    display: inline-flex;
    width: 34px;
    height: 34px;
    flex: none;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    border-radius: 50%;
    background: var(--admin-accent-soft);
    color: var(--admin-accent);
    font-size: 14px;
    font-weight: 600;
}

.admin-account-avatar img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.admin-account-name {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-size: 15px;
    font-weight: 500;
    line-height: 22px;
}

.admin-account-arrow {
    flex: none;
    color: var(--admin-muted);
}
</style>
