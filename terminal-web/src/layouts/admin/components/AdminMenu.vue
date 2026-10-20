<template>
    <div class="admin-nav-shell flex flex-col h-full">
        <div :class="{ 'is-collapsed': isCollapse }" class="admin-brand-wrap">
            <span :class="{ 'is-collapsed': isCollapse }"
                  class="admin-brand font-bold text-3xl text-blue-600 italic dark:text-blue-400">Terminal</span>
        </div>

        <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :collapse-transition="false"
            :style="!isCollapse && !isMobile ? { width: menuStore.menuWidth } : undefined"
            class="admin-menu flex-1 !border-0"
            @select="handleSelect"
        >
            <!-- 仪表盘 -->
            <el-menu-item index="/admin/index" @mouseenter="scheduleRoutePreload('/admin/index')"
                          @mouseleave="cancelRoutePreload('/admin/index')"
                          @focus="scheduleRoutePreload('/admin/index')"
                          @blur="cancelRoutePreload('/admin/index')">
                <el-icon><Monitor /></el-icon>
                <template #title>
                    <span>仪表盘</span>
                </template>
            </el-menu-item>

            <!-- 博客管理 -->
            <el-sub-menu index="/admin/blog">
                <template #title>
                    <el-icon><Notebook /></el-icon>
                    <span>博客管理</span>
                </template>
                <el-menu-item
                    v-for="item in blogMenus"
                    :key="item.path"
                    :index="item.path"
                    @mouseenter="scheduleRoutePreload(item.path)"
                    @mouseleave="cancelRoutePreload(item.path)"
                    @focus="scheduleRoutePreload(item.path)"
                    @blur="cancelRoutePreload(item.path)"
                >
                    <el-icon>
                        <component :is="item.icon"></component>
                    </el-icon>
                    <template #title>
                        <span>{{ item.name }}</span>
                    </template>
                </el-menu-item>
            </el-sub-menu>

            <!-- 站点管理 -->
            <el-sub-menu index="/admin/site">
                <template #title>
                    <el-icon><Globe /></el-icon>
                    <span>站点管理</span>
                </template>
                <el-menu-item
                    v-for="item in siteMenus"
                    :key="item.path"
                    :index="item.path"
                    @mouseenter="scheduleRoutePreload(item.path)"
                    @mouseleave="cancelRoutePreload(item.path)"
                    @focus="scheduleRoutePreload(item.path)"
                    @blur="cancelRoutePreload(item.path)"
                >
                    <el-icon>
                        <component :is="item.icon"></component>
                    </el-icon>
                    <template #title>
                        <span>{{ item.name }}</span>
                    </template>
                </el-menu-item>
            </el-sub-menu>

            <!-- 系统管理 -->
            <el-sub-menu index="/admin/system">
                <template #title>
                    <el-icon><Setting /></el-icon>
                    <span>系统管理</span>
                </template>
                <el-menu-item
                    v-for="item in systemMenus"
                    :key="item.path"
                    :index="item.path"
                    @mouseenter="scheduleRoutePreload(item.path)"
                    @mouseleave="cancelRoutePreload(item.path)"
                    @focus="scheduleRoutePreload(item.path)"
                    @blur="cancelRoutePreload(item.path)"
                >
                    <el-icon>
                        <component :is="item.icon"></component>
                    </el-icon>
                    <template #title>
                        <span>{{ item.name }}</span>
                    </template>
                </el-menu-item>
            </el-sub-menu>
            <!-- 系统监控 -->
            <el-sub-menu index="/admin/monitor">
                <template #title>
                    <el-icon><Monitor /></el-icon>
                    <span>系统监控</span>
                </template>
                <el-menu-item
                    v-for="item in monitorMenus"
                    :key="item.path"
                    :index="item.path"
                    @mouseenter="scheduleRoutePreload(item.path)"
                    @mouseleave="cancelRoutePreload(item.path)"
                    @focus="scheduleRoutePreload(item.path)"
                    @blur="cancelRoutePreload(item.path)"
                >
                    <el-icon><component :is="item.icon" /></el-icon>
                    <template #title><span>{{ item.name }}</span></template>
                </el-menu-item>
            </el-sub-menu>
        </el-menu>
    </div>
</template>

<script setup>
import { computed, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { DataLine, Stopwatch, Tickets, TrendCharts, Warning } from '@element-plus/icons-vue'
import { Globe } from 'lucide-vue-next'
import { useMenuStore } from '@/stores/menu'
import { preloadRoute } from '@/router'

const props = defineProps({ isMobile: Boolean })
const emit = defineEmits(['navigate'])
const menuStore = useMenuStore()
const route = useRoute()
const router = useRouter()

const isCollapse = computed(() => menuStore.isCollapsed && !props.isMobile)
const activeMenu = computed(() => route.path)
const preloadTimers = new Map()

const blogMenus = [
    { name: '文章管理', icon: 'Document', path: '/admin/article/list' },
    { name: '分类管理', icon: 'FolderOpened', path: '/admin/category/list' },
    { name: '标签管理', icon: 'PriceTag', path: '/admin/tag/list' },
    { name: '知识库管理', icon: 'Collection', path: '/admin/wiki/list' },
]

const siteMenus = [
    { name: '碎记管理', icon: 'DocumentCopy', path: '/admin/memory/list' },
    { name: '友链管理', icon: 'Link', path: '/admin/friend-link/list' },
    { name: '互动管理', icon: 'ChatDotRound', path: '/admin/interaction/list' },
    { name: '反馈中心', icon: 'ChatDotRound', path: '/admin/feedback/list' },
    { name: '博客设置', icon: 'Setting', path: '/admin/blog/setting' },
]

const systemMenus = [
    { name: '用户管理', icon: 'User', path: '/admin/user/list' },
    { name: '角色管理', icon: 'UserFilled', path: '/admin/role/list' },
]

const monitorMenus = [
    { name: '流量分析', icon: TrendCharts, path: '/admin/monitor/traffic' },
    { name: '性能指标', icon: Stopwatch, path: '/admin/monitor/performance' },
    { name: '错误日志', icon: Warning, path: '/admin/monitor/errors' },
    { name: '访问明细', icon: Tickets, path: '/admin/monitor/visits' },
    { name: '可用性', icon: DataLine, path: '/admin/monitor/uptime' },
]

/**
 * 延迟预加载用户正在查看的菜单页面，避免菜单初始化时占用主线程。
 */
function scheduleRoutePreload(path) {
    if (preloadTimers.has(path)) return
    const timer = window.setTimeout(() => {
        preloadTimers.delete(path)
        preloadRoute(path)
    }, 320)
    preloadTimers.set(path, timer)
}

/**
 * 用户快速移开菜单项时取消尚未开始的页面预加载。
 */
function cancelRoutePreload(path) {
    const timer = preloadTimers.get(path)
    if (timer === undefined) return
    window.clearTimeout(timer)
    preloadTimers.delete(path)
}

onBeforeUnmount(() => {
    preloadTimers.forEach(timer => window.clearTimeout(timer))
    preloadTimers.clear()
})

/**
 * 选择页面后通知移动端关闭菜单，并仅在目标不同时切换路由。
 */
function handleSelect(path) {
    emit('navigate')
    if (route.path !== path) {
        router.push(path)
    }
}
</script>

<style scoped>
.admin-nav-shell {
    background: var(--admin-surface);
}

.el-menu {
    border-right: none;
    overflow-y: auto !important;
    min-height: 0;
    overflow-anchor: none;
}

.admin-menu {
    padding: 10px 0 16px;
    background: transparent;
    --el-menu-text-color: var(--admin-muted);
    --el-menu-hover-text-color: var(--admin-text);
    --el-menu-hover-bg-color: transparent;
    --el-menu-active-color: #2563eb;
}

.admin-menu:not(.el-menu--collapse) {
    scrollbar-gutter: stable;
}

.admin-brand-wrap {
    display: flex;
    height: 60px;
    flex: none;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid var(--admin-border);
    contain: layout paint;
    overflow: hidden;
}

.admin-brand {
    display: inline-block;
    max-width: 100%;
    overflow: hidden;
    text-align: center;
    text-overflow: clip;
    transform-origin: center;
    transition: transform 160ms ease-out, opacity 160ms ease-out;
    white-space: nowrap;
}

.admin-brand.is-collapsed {
    opacity: 0.92;
    transform: scale(0.58);
}

@media (prefers-reduced-motion: reduce) {
    .admin-brand {
        transition: none;
    }
}

.el-menu-item,
:deep(.el-sub-menu .el-menu-item) {
    height: 42px;
    margin: 3px 10px;
    border-radius: 6px;
    line-height: 42px;
    font-size: 13px;
}

.el-menu-item:not(.is-active):hover,
:deep(.el-sub-menu .el-menu-item:not(.is-active):hover) {
    background: var(--admin-background);
    color: var(--admin-text);
}

.el-menu-item.is-active,
:deep(.el-sub-menu .el-menu-item.is-active) {
    background: #edf3ff;
    color: #1d4ed8;
    font-weight: 600;
}

.el-menu-item.is-active::before,
:deep(.el-sub-menu .el-menu-item.is-active::before) {
    position: absolute;
    top: 8px;
    bottom: 8px;
    left: 0;
    width: 3px;
    border-radius: 3px;
    background: #2563eb;
    content: '';
}

:global(.dark .admin-menu .el-menu-item.is-active),
:global(.dark .admin-menu .el-sub-menu .el-menu-item.is-active) {
    background: #273850;
    color: #b9d0ff;
}

:deep(.el-sub-menu__title) {
    height: 42px;
    margin: 3px 10px;
    border-radius: 6px;
    line-height: 42px;
    font-size: 13px;
}

:deep(.el-sub-menu__title:hover) {
    background: var(--admin-background);
    color: var(--admin-text);
}

:deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
    color: var(--admin-text);
    font-weight: 600;
}

/* 展开高度与箭头使用同一时长，避免子菜单内容突然挤动下方菜单。 */
:deep(.el-collapse-transition-enter-active),
:deep(.el-collapse-transition-leave-active) {
    transition: max-height 220ms cubic-bezier(0.22, 1, 0.36, 1),
        padding-top 220ms cubic-bezier(0.22, 1, 0.36, 1),
        padding-bottom 220ms cubic-bezier(0.22, 1, 0.36, 1) !important;
}

/* 箭头动画 */
:deep(.el-sub-menu__icon-arrow) {
    transition: transform 220ms cubic-bezier(0.22, 1, 0.36, 1) !important;
}

:deep(.el-sub-menu.is-opened .el-sub-menu__icon-arrow) {
    transform: rotateZ(180deg);
}

@media (prefers-reduced-motion: reduce) {
    .admin-brand-name,
    :deep(.el-collapse-transition-enter-active),
    :deep(.el-collapse-transition-leave-active),
    :deep(.el-sub-menu__icon-arrow) {
        transition: none !important;
    }
}
</style>
