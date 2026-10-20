<template>
    <el-container class="admin-layout h-screen">
        <el-aside :width="menuStore.menuWidth" :class="{ 'is-mobile-open': mobileOpen }"
                  class="admin-sidebar relative z-50 shrink-0">
            <AdminMenu :is-mobile="isMobile" @navigate="mobileOpen = false"
                       @account-command="handleAccountCommand" />
        </el-aside>
        <button v-if="isMobile && mobileOpen" class="admin-sidebar-backdrop" type="button"
                aria-label="关闭导航菜单" @click="mobileOpen = false"></button>
        <el-container class="min-w-0">
            <el-header class="admin-topbar">
                <AdminHeader ref="adminHeaderRef" :is-mobile="isMobile" :mobile-open="mobileOpen" @toggle-menu="toggleMenu"
                             @refresh="refreshKey++" />
            </el-header>
            <el-main class="admin-main min-w-0">
                <AdminTagList />
                <div class="admin-page-content">
                    <router-view v-slot="{ Component, route: viewRoute }">
                        <Transition :name="viewRoute.meta.transition" mode="out-in">
                            <KeepAlive include="AdminIndex" :max="1">
                                <component v-if="Component" :is="Component"
                                           :key="`${viewRoute.path}:${refreshKey}`" />
                            </KeepAlive>
                        </Transition>
                        <el-skeleton v-if="!Component" :rows="8" animated aria-busy="true" />
                    </router-view>
                </div>
            </el-main>
        </el-container>
    </el-container>
</template>

<script setup>
import { onMounted, onUnmounted, ref, watch } from 'vue'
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
const adminHeaderRef = ref(null)

/**
 * 侧栏账号操作复用顶栏的密码弹窗与退出流程，并收起移动端菜单。
 */
function handleAccountCommand(command) {
    mobileOpen.value = false
    adminHeaderRef.value?.handleCommand(command)
}

watch(() => route.path, () => { mobileOpen.value = false })
watch(isMobile, () => { mobileOpen.value = false })

onMounted(() => { document.body.classList.add('admin-workspace') })
onUnmounted(() => { document.body.classList.remove('admin-workspace') })

/**
 * 移动端打开抽屉，桌面端复用菜单 Store 切换侧栏，保持已有持久化状态。
 */
function toggleMenu() {
    if (isMobile.value) mobileOpen.value = !mobileOpen.value
    else menuStore.toggleMenu()
}
</script>

<style>
/* 主题变量同时作用于后台布局和传送到 body 的管理弹窗，不影响前台页面。 */
.admin-layout,
body.admin-workspace {
    --admin-surface: #ffffff;
    --admin-background: #f5f7fa;
    --admin-soft: #f9fafc;
    --admin-border: #e8edf4;
    --admin-text: #182230;
    --admin-body: #334155;
    --admin-secondary: #475569;
    --admin-muted: #596a80;
    --admin-accent: #3156d3;
    --admin-accent-soft: #eef2ff;
    --admin-header-height: 70px;
    --el-color-primary: #3156d3;
    --el-color-primary-light-3: #6f87e0;
    --el-color-primary-light-5: #98abe9;
    --el-color-primary-light-7: #c1cdf2;
    --el-color-primary-light-8: #d5def7;
    --el-color-primary-light-9: #eef2ff;
    --el-color-primary-dark-2: #2846ad;
    --el-color-success: #20764f;
    --el-color-success-light-9: #f0f8f5;
    --el-color-warning: #8a5a13;
    --el-color-warning-light-9: #fcf7ed;
    --el-color-danger: #b83b48;
    --el-color-danger-light-9: #fff2f3;
    --el-text-color-primary: var(--admin-text);
    --el-text-color-regular: var(--admin-body);
    --el-text-color-secondary: var(--admin-secondary);
    --el-text-color-placeholder: var(--admin-muted);
    --el-bg-color: var(--admin-surface);
    --el-bg-color-overlay: var(--admin-surface);
    --el-fill-color-blank: var(--admin-surface);
    --el-fill-color-light: var(--admin-soft);
    --el-fill-color-lighter: var(--admin-soft);
    --el-border-color: var(--admin-border);
    --el-border-color-light: var(--admin-border);
    --el-border-color-lighter: var(--admin-border);
    color: var(--admin-text);
}

.dark .admin-layout,
.dark body.admin-workspace {
    --admin-surface: #192332;
    --admin-background: #101722;
    --admin-soft: #202d40;
    --admin-border: #2d394c;
    --admin-text: #edf2f9;
    --admin-body: #d5deec;
    --admin-secondary: #b9c5d7;
    --admin-muted: #a4b2c7;
    --admin-accent: #99b5ff;
    --admin-accent-soft: #253552;
    --el-color-primary: #99b5ff;
    --el-color-primary-light-3: #7996e0;
    --el-color-primary-light-5: #506ca5;
    --el-color-primary-light-7: #354c73;
    --el-color-primary-light-8: #2d416b;
    --el-color-primary-light-9: #253552;
    --el-color-primary-dark-2: #b9ccff;
    --el-color-success: #a1e3c1;
    --el-color-success-light-9: #213e33;
    --el-color-warning: #f1ce92;
    --el-color-warning-light-9: #433722;
    --el-color-danger: #ffa9b3;
    --el-color-danger-light-9: #492a36;
}

.admin-layout { font-size: 14px; background: var(--admin-background); }
.admin-sidebar {
    border-right: 1px solid var(--admin-border);
    background: var(--admin-surface);
    overflow: hidden;
    contain: layout paint;
    transition: width 180ms cubic-bezier(0.22, 1, 0.36, 1);
}
.admin-topbar.el-header {
    height: var(--admin-header-height);
    padding: 0;
    border-bottom: 1px solid var(--admin-border);
    background: var(--admin-surface);
}
.admin-main { position: relative; padding: 0 !important; background: var(--admin-background); }
.admin-page-content { width: 100%; padding: 16px 16px 0; }
.admin-panel { background: var(--admin-surface); border: 1px solid var(--admin-border); border-radius: 10px;
    overflow: hidden; min-width: 0; }
.admin-panel-heading { display: flex; align-items: center; justify-content: space-between; gap: 16px;
    padding: 23px 24px 0; }
.admin-panel-heading h2 { margin: 0; font-size: 15px; font-weight: 600; color: var(--admin-text); }
.admin-panel-heading p { font-size: 12px; color: var(--admin-secondary); margin: 7px 0 0; }
.admin-period-chip { color: var(--admin-secondary); background: var(--admin-soft);
    border: 1px solid var(--admin-border); border-radius: 5px; padding: 5px 9px;
    font-size: 11px; white-space: nowrap; }
.admin-layout .el-card { border-color: var(--admin-border) !important; border-radius: 10px;
    background: var(--admin-surface); color: var(--admin-body); box-shadow: none; }
.admin-layout .el-card__body { padding: 22px 24px; }
.admin-layout .el-input__wrapper,
.admin-layout .el-select__wrapper,
body.admin-workspace .el-dialog .el-input__wrapper,
body.admin-workspace .el-dialog .el-select__wrapper { min-height: 36px; border-radius: 6px; }
.admin-layout .el-date-editor { max-width: 100%; }
/* 查询工具栏保持紧凑，编辑表单与弹窗继续按自身内容布局。 */
.admin-layout .admin-page-content .admin-filter-bar {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px;
    min-width: 0;
}
.admin-layout .admin-filter-bar > .el-input,
.admin-layout .admin-filter-bar > .el-select,
.admin-layout .admin-filter-bar > .el-date-editor {
    flex: 0 0 auto;
    width: 220px !important;
    max-width: 100%;
    min-width: 0;
}
.admin-layout .admin-filter-bar > .el-select { width: 160px !important; }
.admin-layout .admin-filter-bar > .el-date-editor { width: 280px !important; height: 36px; }
.admin-layout .admin-filter-bar .el-range-input { min-width: 0; }
.admin-layout .admin-filter-bar > :is(.filter-actions, .feedback-admin-filter-actions) {
    display: flex;
    flex: 0 0 auto;
    width: auto;
    align-items: center;
    gap: 10px;
}
.admin-layout .admin-filter-bar .el-button { flex: 0 0 auto; margin-left: 0; }
.admin-layout .el-button:not(.is-link),
body.admin-workspace .el-dialog .el-button:not(.is-link) { min-height: 36px; border-radius: 6px; }
.dark .admin-layout .el-button--primary:not(.is-link):not(.is-plain),
.dark body.admin-workspace .el-dialog .el-button--primary:not(.is-link):not(.is-plain) {
    --el-button-bg-color: #4267e1;
    --el-button-border-color: #4267e1;
    --el-button-text-color: #ffffff;
    --el-button-hover-bg-color: #5278ee;
    --el-button-hover-border-color: #5278ee;
    --el-button-hover-text-color: #ffffff;
}
.admin-layout .el-table {
    --el-table-bg-color: var(--admin-surface);
    --el-table-tr-bg-color: var(--admin-surface);
    --el-table-header-bg-color: var(--admin-soft);
    --el-table-row-hover-bg-color: var(--admin-soft);
    --el-table-border-color: var(--admin-border);
    --el-table-text-color: var(--admin-body);
    --el-table-header-text-color: var(--admin-secondary);
    color: var(--admin-body);
    font-size: 13px;
}
.admin-layout .el-table th.el-table__cell { background: var(--admin-soft); color: var(--admin-secondary);
    font-size: 12px; font-weight: 500; }
.admin-layout .el-table td.el-table__cell { padding: 16px 0; }
.admin-layout .el-table th.el-table__cell { padding: 12px 0; }
.admin-layout .el-table .cell { padding-left: 16px; padding-right: 16px; }
.admin-layout .el-table .el-button.is-link { font-size: 12px; }
.admin-layout .el-pagination { flex-wrap: wrap; row-gap: 10px; color: var(--admin-secondary); }
.admin-layout .el-tag { border-color: transparent; border-radius: 5px; }
.admin-layout .el-tag--success { color: var(--el-color-success); background: var(--el-color-success-light-9); }
.admin-layout .el-tag--warning { color: var(--el-color-warning); background: var(--el-color-warning-light-9); }
.admin-layout :is(.text-gray-400, .text-gray-500, .dark\:text-gray-400) { color: var(--admin-muted); }
.admin-layout :is(.text-gray-600, .text-gray-700, .dark\:text-gray-300) { color: var(--admin-secondary); }
.admin-layout :is(.text-gray-900, .dark\:text-gray-100, .dark\:text-white) { color: var(--admin-text); }
.admin-layout :is(.bg-white, .dark\:bg-gray-800) { background-color: var(--admin-surface); }
.admin-layout .overview-item { border-color: var(--admin-border); background: var(--admin-soft); }
.admin-layout .overview-item :is(.text-xl, .text-lg) { color: var(--admin-text); }
body.admin-workspace .el-dialog,
body.admin-workspace .el-drawer,
body.admin-workspace .el-message-box { color: var(--admin-body); background: var(--admin-surface);
    border: 1px solid var(--admin-border); border-radius: 12px; }
body.admin-workspace .el-dialog:not(.is-fullscreen) { max-width: calc(100vw - 32px); padding: 25px; }
body.admin-workspace .el-dialog__title { color: var(--admin-text); font-weight: 600; }
body.admin-workspace .el-dialog .el-form-item__label { color: var(--admin-body); }
body.admin-workspace .el-popper { border-color: var(--admin-border); }
.admin-sidebar-backdrop { display: none; }
.admin-fade-enter-active, .admin-fade-leave-active { transition: opacity 140ms ease-out; }
.admin-fade-leave-active { transition-duration: 60ms; }
.admin-fade-enter-from, .admin-fade-leave-to { opacity: 0; }

@media (max-width: 1199px) {
    .admin-page-content { padding-left: 16px; padding-right: 16px; }
}
@media (max-width: 767px) {
    .admin-layout { --admin-header-height: 62px; }
    .admin-sidebar { position: fixed; inset: 0 auto 0 0;
        width: min(250px, calc(100vw - 48px)) !important; height: 100dvh;
        transform: translateX(-100%); transition: transform 180ms cubic-bezier(0.22, 1, 0.36, 1); }
    .admin-sidebar.is-mobile-open { transform: translateX(0); }
    .admin-sidebar-backdrop { position: fixed; inset: 0; z-index: 45; display: block;
        background: rgb(24 34 48 / 40%); backdrop-filter: blur(2px); }
    .admin-page-content { padding: 16px 16px 0; }
    .admin-layout .el-card__body { padding: 18px; }
    .admin-panel-heading { padding: 20px 18px 0; }
    .admin-panel-heading p { font-size: 11px; }
}
@media (max-width: 639px) {
    .admin-layout .el-pagination .el-pagination__sizes { display: none; }
    .admin-layout .admin-filter-bar { gap: 10px; }
    .admin-layout .admin-filter-bar > .el-input,
    .admin-layout .admin-filter-bar > .el-select,
    .admin-layout .admin-filter-bar > .el-date-editor {
        flex: 0 0 100%;
        width: 100% !important;
    }
}
@media (prefers-reduced-motion: reduce) {
    .admin-sidebar, .admin-fade-enter-active, .admin-fade-leave-active { transition: none; }
}
</style>
