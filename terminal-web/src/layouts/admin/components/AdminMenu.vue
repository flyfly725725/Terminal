<template>
    <div class="admin-nav-shell flex flex-col h-full">
        <div :class="{ 'is-collapsed': isCollapse }" class="admin-brand-wrap">
            <span class="admin-brand-mark" aria-hidden="true">T</span>
            <span class="admin-brand-name">Terminal</span>
        </div>

        <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :collapse-transition="false"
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

            <!-- 博客设置 -->
            <el-menu-item index="/admin/blog/setting" @mouseenter="scheduleRoutePreload('/admin/blog/setting')"
                          @mouseleave="cancelRoutePreload('/admin/blog/setting')"
                          @focus="scheduleRoutePreload('/admin/blog/setting')"
                          @blur="cancelRoutePreload('/admin/blog/setting')">
                <el-icon><Setting /></el-icon>
                <template #title>
                    <span>博客设置</span>
                </template>
            </el-menu-item>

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
        </el-menu>
    </div>
</template>

<script setup>
import { computed, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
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
    { name: '知识库', icon: 'Collection', path: '/admin/wiki/list' },
    { name: '碎记管理', icon: 'DocumentCopy', path: '/admin/memory/list' },
    { name: '友链管理', icon: 'Link', path: '/admin/friend-link/list' },
    { name: '互动管理', icon: 'ChatDotRound', path: '/admin/interaction/list' },
]

const systemMenus = [
    { name: '用户管理', icon: 'User', path: '/admin/user/list' },
    { name: '角色管理', icon: 'UserFilled', path: '/admin/role/list' },
    { name: '系统监控', icon: 'Monitor', path: '/admin/monitor/index' },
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
    gap: 10px;
    padding: 0 16px;
    border-bottom: 1px solid var(--admin-border);
    contain: layout paint;
    overflow: hidden;
}

.admin-brand-wrap.is-collapsed {
    justify-content: center;
    gap: 0;
    padding: 0;
}

.admin-brand-mark {
    display: grid;
    width: 32px;
    height: 32px;
    flex: none;
    place-items: center;
    border-radius: 7px;
    background: #e8efff;
    color: #1d4ed8;
    font-size: 18px;
    font-weight: 750;
    line-height: 1;
}

.admin-brand-name {
    color: var(--admin-text);
    font-size: 16px;
    font-weight: 700;
    white-space: nowrap;
    transition: opacity 120ms ease-out;
}

.admin-brand-wrap.is-collapsed .admin-brand-name {
    width: 0;
    opacity: 0;
}

:global(.dark) .admin-brand-mark {
    background: #263a5b;
    color: #a9c4ff;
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

:global(.dark) .el-menu-item.is-active,
:global(.dark) :deep(.el-sub-menu .el-menu-item.is-active) {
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
