<template>
  <el-container class="h-screen bg-gray-50 dark:bg-gray-900">
    <el-aside :width="menuStore.menuWidth" class="transition-all duration-300 overflow-hidden bg-white dark:bg-gray-800 border-r border-gray-200 dark:border-gray-700">
      <AdminMenu />
    </el-aside>

    <el-container>
      <el-header class="!px-4 !py-0 bg-white dark:bg-gray-800 border-b border-gray-200 dark:border-gray-700">
        <AdminHeader />
      </el-header>

      <el-main class="!p-4 bg-gray-50 dark:bg-gray-900">
        <AdminTagList />
        <div class="mt-4">
          <slot />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useMenuStore } from '~/stores/menu'

const menuStore = useMenuStore()
</script>
