<template>
    <div class="fixed overflow-y-auto bg-slate-800 h-screen text-white menu-container transition-all duration-300" :style="{ width: menuStore.menuWidth }">

        <div class="flex items-center justify-center h-[64px]">
            <img v-if="menuStore.menuWidth == '250px'" src="@/assets/weblog-logo.png" class="w-full h-full object-cover">
            <img v-else src="@/assets/weblog-logo-mini.png" class="w-full h-full object-cover">
        </div>

        <!-- 下方菜单 -->
        <el-menu :default-active="activeMenu" @select="handleSelect" :collapse="isCollapse" :collapse-transition="false">
            <template v-for="(item, index) in menus" :key="index">
                <el-menu-item :index="item.path" @mouseenter="preloadRoute(item.path)">
                    <el-icon>
                        <!-- 动态图标 -->
                        <component :is="item.icon"></component>
                    </el-icon>
                    <span>{{ item.name }}</span>
                </el-menu-item>
            </template>
        </el-menu>
</div></template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useMenuStore } from '@/stores/menu'

const menuStore = useMenuStore()

const route = useRoute()
const router = useRouter()

// 是否折叠
const isCollapse = computed(() =>  !(menuStore.menuWidth == '250px'))

// 当前被选中的菜单项
const activeMenu = ref(route.path)

watch(
    () => route.path,
    (path) => {
        activeMenu.value = path
    }
)

const preloadMap = {
    '/admin/index': () => import('@/pages/admin/index.vue'),
    '/admin/article/list': () => import('@/pages/admin/article-list.vue'),
    '/admin/category/list': () => import('@/pages/admin/category-list.vue'),
    '/admin/tag/list': () => import('@/pages/admin/tag-list.vue'),
    '/admin/wiki/list': () => import('@/pages/admin/wiki-list.vue'),
    '/admin/friend-link/list': () => import('@/pages/admin/friend-link-list.vue'),
    '/admin/blog/setting': () => import('@/pages/admin/blog-setting.vue'),
}

const preloadRoute = (path) => {
    const loader = preloadMap[path]
    if (loader) {
        loader()
    }
}

// 菜单选择事件
const handleSelect = (path) => {
    if (route.path !== path) {
        activeMenu.value = path
        router.push(path)
    }
}

const menus = [
    {
        'name': '仪表盘',
        'icon': 'Monitor',
        'path': '/admin/index'
    },
    {
        'name': '文章管理',
        'icon': 'Document',
        'path': '/admin/article/list',
    },
    {
        'name': '分类管理',
        'icon': 'FolderOpened',
        'path': '/admin/category/list',
    },
    {
        'name': '标签管理',
        'icon': 'PriceTag',
        'path': '/admin/tag/list',
    },
    {
        'name': '知识库管理',
        'icon': 'Collection',
        'path': '/admin/wiki/list',
    },
    {
        'name': '友链管理',
        'icon': 'Link',
        'path': '/admin/friend-link/list',
    },
    {
        'name': '博客设置',
        'icon': 'Setting',
        'path': '/admin/blog/setting',
    },
]
</script>

<style>
.el-menu {
    background-color: rgb(30 41 59 / 1);
    border-right: 0;
}

.el-sub-menu__title {
    color: #fff;
}

.el-sub-menu__title:hover {
    background-color: #ffffff10;
}


.el-menu-item.is-active {
    background-color: #409eff10;
    color: #fff;
}

.el-menu-item.is-active:before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 2px;
    height: 100%;
    background-color: var(--el-color-primary);
}

.el-menu-item {
    color: #fff;
}

.el-menu-item:hover {
    background-color: #ffffff10;
}

</style>