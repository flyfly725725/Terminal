<template>
  <el-container class="h-screen bg-gray-50 dark:bg-gray-900">
    <el-aside :width="menuStore.menuWidth" class="transition-[width] duration-300 overflow-hidden border-r border-gray-200 bg-white dark:border-gray-700 dark:bg-gray-800">
      <AdminMenu />
    </el-aside>

    <el-container>
      <el-header class="!px-0 !py-0 border-b border-gray-200 bg-white dark:border-gray-700 dark:bg-gray-800">
        <AdminHeader />
      </el-header>

      <el-main class="admin-main !p-5 bg-gray-50 dark:bg-gray-900">
        <AdminTagList />
        <slot />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useMenuStore } from '~/stores/menu'

const menuStore = useMenuStore()
</script>
