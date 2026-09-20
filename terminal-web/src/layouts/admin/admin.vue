<template>
    <el-container class="h-screen">
        <el-aside :width="menuStore.menuWidth"
                  class="admin-sidebar relative z-50 shrink-0 border-r border-gray-200 dark:border-gray-700">
            <AdminMenu></AdminMenu>
        </el-aside>

        <el-container class="min-w-0">
            <el-header class="!px-0 !py-0 border-b border-gray-200 dark:border-gray-700">
                <AdminHeader></AdminHeader>
            </el-header>

            <el-main class="admin-main min-w-0 !p-5 bg-gray-50 dark:bg-gray-900">
                <AdminTagList></AdminTagList>
                <router-view v-slot="{ Component, route }">
                    <KeepAlive include="AdminIndex">
                        <component v-if="Component" :is="Component" :key="route.path"></component>
                    </KeepAlive>
                    <div v-if="!Component" class="animate-pulse space-y-4" aria-busy="true">
                        <div class="h-9 w-1/3 rounded bg-gray-200 dark:bg-gray-700"></div>
                        <div class="h-12 rounded bg-gray-200 dark:bg-gray-700"></div>
                        <div class="h-64 rounded bg-gray-200 dark:bg-gray-700"></div>
                    </div>
                </router-view>
            </el-main>
        </el-container>
    </el-container>
</template>

<script setup>
import AdminHeader from './components/AdminHeader.vue'
import AdminMenu from './components/AdminMenu.vue'
import AdminTagList from './components/AdminTagList.vue'
import { useMenuStore } from '@/stores/menu'

const menuStore = useMenuStore()
</script>

<style>
.admin-sidebar {
    overflow: hidden;
    contain: layout paint;
    transition: width 180ms cubic-bezier(0.22, 1, 0.36, 1);
    will-change: width;
}

.admin-main {
    position: relative;
}

@media (prefers-reduced-motion: reduce) {
    .admin-sidebar {
        transition: none;
    }
}
</style>
