<template>
  <el-container class="h-screen bg-gray-100 dark:bg-gray-900">
    <el-aside :width="menuStore.menuWidth" class="transition-all duration-300 overflow-hidden border-r border-slate-200 dark:border-gray-700">
      <AdminMenu />
    </el-aside>

    <el-container>
      <el-header class="!p-0 h-auto">
        <AdminHeader />
      </el-header>

      <el-main class="!p-0 overflow-auto bg-gray-100 dark:bg-gray-900">
        <AdminTagList />
        <div class="bg-gray-100 dark:bg-gray-900">
          <slot />
        </div>
      </el-main>

      <el-footer class="!p-0 h-auto">
        <AdminFooter />
      </el-footer>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useMenuStore } from '~/stores/menu'

const menuStore = useMenuStore()
</script>
