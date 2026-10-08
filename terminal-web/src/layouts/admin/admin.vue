<template>
    <el-container class="admin-layout h-screen">
        <el-aside :width="menuStore.menuWidth"
                  :class="{ 'is-mobile-open': mobileOpen }"
                  class="admin-sidebar relative z-50 shrink-0 border-r border-gray-200 dark:border-gray-700">
            <AdminMenu :is-mobile="isMobile" @navigate="mobileOpen = false"></AdminMenu>
        </el-aside>

        <button v-if="isMobile && mobileOpen" class="admin-sidebar-backdrop" type="button"
                aria-label="关闭导航菜单" @click="mobileOpen = false"></button>

        <el-container class="min-w-0">
            <el-header class="!px-0 !py-0 border-b border-gray-200 dark:border-gray-700">
                <AdminHeader :is-mobile="isMobile" :mobile-open="mobileOpen" @toggle-menu="toggleMenu"
                             @refresh="refreshKey++"></AdminHeader>
            </el-header>

            <el-main class="admin-main min-w-0">
                <AdminTagList></AdminTagList>
                <div class="admin-page-content">
                    <header class="admin-page-heading">
                        <h1>{{ route.meta.title || '管理后台' }}</h1>
                    </header>
                    <router-view v-slot="{ Component, route }">
                        <Transition :name="route.meta.transition" mode="out-in">
                            <KeepAlive include="AdminIndex" :max="1">
                                <component v-if="Component" :is="Component"
                                           :key="`${route.path}:${refreshKey}`"></component>
                            </KeepAlive>
                        </Transition>
                        <div v-if="!Component" class="animate-pulse space-y-4" aria-busy="true">
                            <div class="h-9 w-1/3 rounded bg-gray-200 dark:bg-gray-700"></div>
                            <div class="h-12 rounded bg-gray-200 dark:bg-gray-700"></div>
                            <div class="h-64 rounded bg-gray-200 dark:bg-gray-700"></div>
                        </div>
                    </router-view>
                </div>
            </el-main>
        </el-container>
    </el-container>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useMediaQuery } from '@vueuse/core'
import { useRoute } from 'vue-router'
import AdminHeader from './components/AdminHeader.vue'
import AdminMenu from './components/AdminMenu.vue'
import AdminTagList from './components/AdminTagList.vue'
import { useMenuStore } from '@/stores/menu'

const menuStore = useMenuStore()
const route = useRoute()
const isMobile = useMediaQuery('(max-width: 767px)')
const mobileOpen = ref(false)
const refreshKey = ref(0)

watch(() => route.path, () => {
    mobileOpen.value = false
})

watch(isMobile, () => {
    mobileOpen.value = false
})

/**
 * 根据屏幕宽度切换抽屉或桌面侧栏，保持桌面展开状态独立持久化。
 */
function toggleMenu() {
    if (isMobile.value) {
        mobileOpen.value = !mobileOpen.value
        return
    }
    menuStore.toggleMenu()
}
</script>

<style>
.admin-layout {
    --admin-surface: #ffffff;
    --admin-background: #f5f7f8;
    --admin-border: #e3e8ea;
    --admin-text: #1f2933;
    --admin-muted: #66727c;
    color: var(--admin-text);
}

.dark .admin-layout {
    --admin-surface: #20262b;
    --admin-background: #171d21;
    --admin-border: #384148;
    --admin-text: #edf1f2;
    --admin-muted: #a5b0b8;
}

.admin-sidebar {
    overflow: hidden;
    contain: layout paint;
    transition: width 180ms cubic-bezier(0.22, 1, 0.36, 1);
    will-change: width;
}

.admin-main {
    position: relative;
    min-width: 0;
    padding: 0 24px 28px !important;
    background: var(--admin-background);
}

.admin-page-content {
    width: 100%;
    max-width: 1500px;
    margin: 0 auto;
}

.admin-page-heading {
    padding: 22px 0 18px;
}

.admin-page-heading h1 {
    margin: 0;
    color: var(--admin-text);
    font-size: 20px;
    font-weight: 650;
    line-height: 28px;
}

.admin-layout .el-card {
    border-color: var(--admin-border) !important;
    border-radius: 8px;
    background: var(--admin-surface);
    box-shadow: none;
}

.admin-layout .el-card__body {
    padding: 18px 20px;
}

.admin-page-content > .space-y-4 > .el-card:first-child {
    border: 0 !important;
    background: transparent;
}

.admin-page-content > .space-y-4 > .el-card:first-child .el-card__body {
    padding: 0;
}

.admin-layout .el-input__wrapper,
.admin-layout .el-select__wrapper {
    border-radius: 6px;
}

.admin-layout .el-date-editor {
    max-width: 100%;
}

.admin-layout .el-button:not(.is-link) {
    border-radius: 6px;
}

.admin-layout .el-table {
    --el-table-bg-color: var(--admin-surface);
    --el-table-tr-bg-color: var(--admin-surface);
    --el-table-header-bg-color: var(--admin-background);
    color: var(--admin-text);
    font-size: 13px;
}

.admin-layout .el-table th.el-table__cell {
    background: var(--admin-background);
    color: var(--admin-muted);
    font-weight: 600;
}

.admin-layout .el-table td.el-table__cell,
.admin-layout .el-table th.el-table__cell {
    padding: 9px 0;
}

.admin-layout .el-pagination {
    flex-wrap: wrap;
    row-gap: 8px;
}

.admin-sidebar-backdrop {
    display: none;
}

.admin-fade-enter-active,
.admin-fade-leave-active {
    transition: opacity 140ms ease-out, transform 140ms ease-out;
}

.admin-fade-leave-active {
    transition-duration: 60ms;
}

.admin-fade-enter-from {
    opacity: 0;
    transform: translateY(4px);
}

.admin-fade-leave-to {
    opacity: 0;
}

@media (max-width: 767px) {
    .admin-sidebar {
        position: fixed;
        inset: 0 auto 0 0;
        width: min(250px, calc(100vw - 48px)) !important;
        transform: translateX(-100%);
        transition: transform 220ms cubic-bezier(0.22, 1, 0.36, 1);
    }

    .admin-sidebar.is-mobile-open {
        transform: translateX(0);
    }

    .admin-sidebar-backdrop {
        position: fixed;
        inset: 0;
        z-index: 45;
        display: block;
        background: rgb(0 0 0 / 45%);
    }

    .admin-main {
        padding: 0 12px 20px !important;
    }

    .admin-page-heading {
        padding: 18px 0 14px;
    }

    .admin-layout .el-card__body {
        padding: 14px;
    }
}

@media (max-width: 639px) {
    .admin-layout .el-pagination .el-pagination__sizes {
        display: none;
    }
}

@media (prefers-reduced-motion: reduce) {
    .admin-sidebar,
    .admin-fade-enter-active,
    .admin-fade-leave-active {
        transition: none;
    }
}
</style>
