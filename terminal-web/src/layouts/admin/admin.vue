<template>
    <el-container class="h-screen">
        <el-aside :width="menuStore.menuWidth" class="transition-all duration-300 border-r border-gray-200 dark:border-gray-700">
            <AdminMenu></AdminMenu>
        </el-aside>

        <el-container>
            <el-header class="!px-0 !py-0 border-b border-gray-200 dark:border-gray-700">
                <AdminHeader></AdminHeader>
            </el-header>

            <el-main class="!p-5 bg-gray-50 dark:bg-gray-900">
                <router-view v-slot="{ Component, route }">
                    <keep-alive include="AdminIndex">
                        <component :is="Component" :key="route.path"></component>
                    </keep-alive>
                </router-view>
            </el-main>
        </el-container>
    </el-container>
</template>

<script setup>
import AdminHeader from './components/AdminHeader.vue'
import AdminMenu from './components/AdminMenu.vue'
import { useMenuStore } from '@/stores/menu'

const menuStore = useMenuStore()
</script>
