<template>
    <div class="flex flex-col h-full bg-white dark:bg-gray-800">
        <div class="h-[60px] flex items-center justify-center border-b border-gray-100 dark:border-gray-700">
            <span :class="isCollapse ? 'text-sm' : 'text-3xl'" class="font-bold text-blue-600 italic dark:text-blue-400 transition-all duration-300 whitespace-nowrap">Terminal</span>
        </div>

        <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :collapse-transition="false"
            class="flex-1 !border-0 dark:bg-gray-800"
            @select="handleSelect"
        >
            <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
                <el-icon>
                    <component :is="item.icon"></component>
                </el-icon>
                <template #title>
                    <span class="dark:text-gray-200">{{ item.name }}</span>
                </template>
            </el-menu-item>
            <el-sub-menu index="/admin/system">
                <template #title>
                    <el-icon><Setting /></el-icon>
                    <span class="dark:text-gray-200">系统管理</span>
                </template>
                <el-menu-item v-for="item in systemMenus" :key="item.path" :index="item.path">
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
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useMenuStore } from '@/stores/menu'

const menuStore = useMenuStore()
const route = useRoute()
const router = useRouter()

const isCollapse = computed(() => menuStore.menuWidth === '64px')
const activeMenu = ref(route.path)

watch(() => route.path, (path) => {
    activeMenu.value = path
})

const menus = [
    { name: '仪表盘', icon: 'Monitor', path: '/admin/index' },
    { name: '文章管理', icon: 'Document', path: '/admin/article/list' },
    { name: '分类管理', icon: 'FolderOpened', path: '/admin/category/list' },
    { name: '标签管理', icon: 'PriceTag', path: '/admin/tag/list' },
    { name: '知识库', icon: 'Collection', path: '/admin/wiki/list' },
    { name: '友链管理', icon: 'Link', path: '/admin/friend-link/list' },
    { name: '碎记管理', icon: 'Document', path: '/admin/memory/list' },
    { name: '博客设置', icon: 'Setting', path: '/admin/blog/setting' },
]

const systemMenus = [
    { name: '用户管理', icon: 'User', path: '/admin/user/list' },
    { name: '角色管理', icon: 'UserFilled', path: '/admin/role/list' },
]

const handleSelect = (path) => {
    if (route.path !== path) {
        router.push(path)
    }
}
</script>

<style scoped>
.el-menu {
    border-right: none;
}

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
</style>
