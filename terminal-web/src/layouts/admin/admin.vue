<template>
    <el-container class="h-screen">
        <el-aside :width="menuStore.menuWidth" class="transition-[width] duration-300 border-r border-gray-200 dark:border-gray-700 will-change-[width]">
            <AdminMenu></AdminMenu>
        </el-aside>

        <el-container>
            <el-header class="!px-0 !py-0 border-b border-gray-200 dark:border-gray-700">
                <AdminHeader></AdminHeader>
            </el-header>

            <el-main class="admin-main !p-5 bg-gray-50 dark:bg-gray-900">
                <AdminTagList></AdminTagList>
                <router-view v-slot="{ Component, route }">
                    <KeepAlive include="AdminIndex">
                        <component :is="Component" :key="route.fullPath"></component>
                    </KeepAlive>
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
.admin-main {
    position: relative;
}
</style>
