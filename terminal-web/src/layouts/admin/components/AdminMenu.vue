<template>
    <div class="flex flex-col h-full bg-white dark:bg-gray-800">
        <div class="admin-brand-wrap h-[60px] flex items-center justify-center border-b border-gray-100 dark:border-gray-700">
            <span :class="{'is-collapsed': isCollapse}"
                  class="admin-brand font-bold text-3xl text-blue-600 italic dark:text-blue-400">Terminal</span>
        </div>

        <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :collapse-transition="false"
            class="admin-menu flex-1 !border-0 dark:bg-gray-800 pb-4"
            @select="handleSelect"
        >
            <!-- 仪表盘 -->
            <el-menu-item index="/admin/index" @mouseenter="scheduleRoutePreload('/admin/index')"
                          @mouseleave="cancelRoutePreload('/admin/index')">
                <el-icon><Monitor /></el-icon>
                <template #title>
                    <span class="dark:text-gray-200">仪表盘</span>
                </template>
            </el-menu-item>

            <!-- 博客管理 -->
            <el-sub-menu index="/admin/blog">
                <template #title>
                    <el-icon><Notebook /></el-icon>
                    <span class="dark:text-gray-200">博客管理</span>
                </template>
                <el-menu-item
                    v-for="item in blogMenus"
                    :key="item.path"
                    :index="item.path"
                    @mouseenter="scheduleRoutePreload(item.path)"
                    @mouseleave="cancelRoutePreload(item.path)"
                >
                    <el-icon>
                        <component :is="item.icon"></component>
                    </el-icon>
                    <template #title>
                        <span class="dark:text-gray-200">{{ item.name }}</span>
                    </template>
                </el-menu-item>
            </el-sub-menu>

            <!-- 博客设置 -->
            <el-menu-item index="/admin/blog/setting" @mouseenter="scheduleRoutePreload('/admin/blog/setting')"
                          @mouseleave="cancelRoutePreload('/admin/blog/setting')">
                <el-icon><Setting /></el-icon>
                <template #title>
                    <span class="dark:text-gray-200">博客设置</span>
                </template>
            </el-menu-item>

            <!-- 系统管理 -->
            <el-sub-menu index="/admin/system">
                <template #title>
                    <el-icon><Setting /></el-icon>
                    <span class="dark:text-gray-200">系统管理</span>
                </template>
                <el-menu-item
                    v-for="item in systemMenus"
                    :key="item.path"
                    :index="item.path"
                    @mouseenter="scheduleRoutePreload(item.path)"
                    @mouseleave="cancelRoutePreload(item.path)"
                >
                    <el-icon>
                        <component :is="item.icon"></component>
                    </el-icon>
                    <template #title>
                        <span class="dark:text-gray-200">{{ item.name }}</span>
                    </template>
                </el-menu-item>
            </el-sub-menu>
        </el-menu>
    </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useMenuStore } from '@/stores/menu'
import { preloadRoute } from '@/router'

const menuStore = useMenuStore()
const route = useRoute()
const router = useRouter()

const isCollapse = computed(() => menuStore.isCollapsed)
const activeMenu = ref(route.path)
const preloadTimers = new Map()

watch(() => route.path, (path) => {
    activeMenu.value = path
})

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
    }, 180)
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

const handleSelect = (path) => {
    if (route.path !== path) {
        router.push(path)
    }
}
</script>

<style scoped>
.el-menu {
    border-right: none;
    /* 菜单容器可以滚动 */
    overflow-y: auto !important;
}

.admin-brand-wrap,
.admin-menu {
    contain: layout paint;
}

.admin-brand-wrap {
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

/* 菜单项基础样式 */
.el-menu-item,
:deep(.el-sub-menu .el-menu-item) {
    @apply my-1 mx-2 rounded-lg;
}

.el-menu-item:not(.is-active):hover,
:deep(.el-sub-menu .el-menu-item:not(.is-active):hover) {
    @apply bg-gray-50 dark:bg-gray-700;
}

.el-menu-item.is-active,
:deep(.el-sub-menu .el-menu-item.is-active) {
    @apply bg-blue-50 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400;
}

:deep(.el-sub-menu__title) {
    @apply my-1 mx-2 rounded-lg;
}

:deep(.el-sub-menu__title:hover) {
    @apply bg-gray-50 dark:bg-gray-700;
}

/* 缩短子菜单展开动画，避免默认 300ms 高度动画拖慢菜单操作 */
:deep(.el-collapse-transition-enter-active),
:deep(.el-collapse-transition-leave-active) {
    transition: max-height 120ms ease-out, padding-top 120ms ease-out, padding-bottom 120ms ease-out !important;
}

:deep(.el-sub-menu .el-menu--inline) {
    overflow: hidden !important;
}

/* 箭头动画 */
:deep(.el-sub-menu__icon-arrow) {
    transition: transform 0.15s ease !important;
}

:deep(.el-sub-menu.is-opened .el-sub-menu__icon-arrow) {
    transform: rotateZ(180deg);
}

@media (prefers-reduced-motion: reduce) {
    .admin-brand,
    :deep(.el-collapse-transition-enter-active),
    :deep(.el-collapse-transition-leave-active),
    :deep(.el-sub-menu__icon-arrow) {
        transition: none !important;
    }
}
</style>
