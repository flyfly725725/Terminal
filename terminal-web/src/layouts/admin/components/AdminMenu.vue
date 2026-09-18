<template>
    <div class="flex flex-col h-full bg-white dark:bg-gray-800">
        <div class="h-[60px] flex items-center justify-center border-b border-gray-100 dark:border-gray-700">
            <span :class="isCollapse ? 'text-sm' : 'text-3xl'" class="font-bold text-blue-600 italic dark:text-blue-400 transition-[font-size] duration-200 whitespace-nowrap">Terminal</span>
        </div>

        <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :collapse-transition="false"
            class="flex-1 !border-0 dark:bg-gray-800 pb-4"
            @select="handleSelect"
        >
            <!-- 仪表盘 -->
            <el-menu-item index="/admin/index" @mouseenter="preloadRoute('/admin/index')">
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
                    @mouseenter="preloadRoute(item.path)"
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
            <el-menu-item index="/admin/blog/setting" @mouseenter="preloadRoute('/admin/blog/setting')">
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
                    @mouseenter="preloadRoute(item.path)"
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useMenuStore } from '@/stores/menu'
import { preloadRoute, preloadRoutes } from '@/router'

const menuStore = useMenuStore()
const route = useRoute()
const router = useRouter()

const isCollapse = computed(() => menuStore.menuWidth === '64px')
const activeMenu = ref(route.path)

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

onMounted(() => {
    preloadRoutes([
        '/admin/index',
        '/admin/blog/setting',
        ...blogMenus.map(item => item.path),
        ...systemMenus.map(item => item.path)
    ])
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

/* 子菜单容器 - 直接显示，不使用动画避免卡顿 */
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
</style>
