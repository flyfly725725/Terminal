<template>
    <AnimatedSidebarProvider v-model:open="sidebarOpen" v-model:open-mobile="mobileOpen"
                             class="admin-layout" :labels="sidebarLabels">
        <AdminMenu @account-command="handleAccountCommand" />
        <AnimatedSidebarInset class="admin-inset">
            <header class="admin-topbar">
                <AdminHeader ref="adminHeaderRef" @refresh="refreshKey++" />
            </header>
            <AdminTagList />
            <main class="admin-main min-w-0">
                <div class="admin-page-content">
                    <router-view v-slot="{ Component, route: viewRoute }">
                        <Transition :name="viewRoute.meta.transition" mode="out-in">
                            <KeepAlive include="AdminIndex" :max="1">
                                <component v-if="Component" :is="Component"
                                           :key="`${viewRoute.path}:${refreshKey}`" />
                            </KeepAlive>
                        </Transition>
                        <div v-if="!Component" class="admin-page-loader" role="status" aria-label="加载中">
                            <Loader variant="comet" :size="24" />
                        </div>
                    </router-view>
                </div>
            </main>
        </AnimatedSidebarInset>
        <CreatorConfirm ref="confirmDialogRef" />
    </AnimatedSidebarProvider>
</template>

<script setup>
import { computed, onMounted, onUnmounted, provide, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { AnimatedSidebarInset, AnimatedSidebarProvider, Loader } from 'beui-vue'
import CreatorConfirm from '@/layouts/creator/components/CreatorConfirm.vue'
import AdminHeader from './components/AdminHeader.vue'
import AdminMenu from './components/AdminMenu.vue'
import AdminTagList from './components/AdminTagList.vue'
import { useMenuStore } from '@/stores/menu'
import './admin-beui.css'

const menuStore = useMenuStore()
const route = useRoute()
const mobileOpen = ref(false)
const refreshKey = ref(0)
const adminHeaderRef = ref(null)
const confirmDialogRef = ref(null)
const sidebarLabels = { label: '管理后台导航', toggle: '切换侧栏', close: '关闭导航' }

provide('confirmCreatorAction', (message, title) => confirmDialogRef.value?.open(message, title))

const sidebarOpen = computed({
    get: () => !menuStore.isCollapsed,
    set: (value) => {
        if (value === menuStore.isCollapsed) menuStore.toggleMenu()
    }
})

/**
 * 侧栏账号操作复用顶栏的密码弹窗与退出流程，并收起移动端菜单。
 */
function handleAccountCommand(command) {
    mobileOpen.value = false
    adminHeaderRef.value?.handleCommand(command)
}

watch(() => route.path, () => { mobileOpen.value = false })

onMounted(() => { document.body.classList.add('admin-workspace') })
onUnmounted(() => { document.body.classList.remove('admin-workspace') })
</script>

<style>
/* 管理后台配色全部复用 beui-theme.css，与读者前台及创作者中心保持一致的亮暗主题。 */
.admin-layout,
body.admin-workspace {
    --sidebar-width: 244px;
    --sidebar-width-icon: 68px;
    --sidebar-width-mobile: 268px;
    --admin-background: var(--beui-background);
    --admin-surface: var(--beui-article-background);
    --admin-soft: var(--beui-card);
    --admin-hover: color-mix(in srgb, var(--beui-foreground) 5%, transparent);
    --admin-active-bg: color-mix(in srgb, var(--beui-foreground) 8%, transparent);
    --admin-border: var(--beui-border-strong);
    --admin-border-subtle: var(--beui-border);
    --admin-text: var(--beui-foreground);
    --admin-body: color-mix(in srgb, var(--beui-foreground) 86%, var(--beui-background));
    --admin-secondary: var(--beui-muted-foreground);
    --admin-muted: var(--beui-muted-foreground);
    --admin-accent: var(--beui-accent-text);
    --admin-accent-soft: var(--beui-accent-soft);
    --admin-success: var(--beui-success);
    --admin-success-soft: color-mix(in srgb, var(--beui-success) 13%, var(--beui-background));
    --admin-warning: var(--beui-warning-text);
    --admin-warning-soft: color-mix(in srgb, var(--beui-warning-text) 13%, var(--beui-background));
    --admin-danger: var(--beui-destructive);
    --admin-danger-soft: color-mix(in srgb, var(--beui-destructive) 12%, var(--beui-background));
    --admin-header-height: 60px;
    color: var(--beui-foreground);
}

.admin-layout {
    height: 100dvh;
    min-height: 100dvh;
    overflow: hidden;
    font-size: 14px;
    background: var(--beui-background);
}

.admin-inset {
    min-height: 0;
    height: 100dvh;
    overflow: hidden;
    background: var(--beui-background);
}

.admin-topbar {
    position: sticky;
    top: 0;
    z-index: 40;
    flex: none;
    height: var(--admin-header-height);
    border-bottom: 1px solid var(--beui-border);
    background: var(--beui-background);
}

.admin-main {
    position: relative;
    flex: 1 1 0%;
    min-height: 0;
    overflow-y: auto;
    overscroll-behavior: contain;
    background: var(--beui-background);
}

.admin-page-content {
    width: 100%;
    padding: 16px 16px 20px;
}

.admin-page-loader {
    display: grid;
    place-items: center;
    min-height: 280px;
    color: var(--beui-muted-foreground);
}

.admin-layout :where(a, button):not(:focus-visible) {
    caret-color: transparent;
}

.admin-panel {
    background: var(--admin-surface);
    border: 1px solid var(--admin-border);
    border-radius: 12px;
    overflow: hidden;
    min-width: 0;
}

.admin-panel-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    padding: 20px 22px 0;
}

.admin-panel-heading h2 {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--beui-foreground);
}

.admin-panel-heading p {
    font-size: 12px;
    color: var(--beui-muted-foreground);
    margin: 6px 0 0;
}

.admin-period-chip {
    color: var(--beui-muted-foreground);
    background: var(--beui-card);
    border: 1px solid var(--beui-border-strong);
    border-radius: 6px;
    padding: 4px 9px;
    font-size: 11px;
    white-space: nowrap;
}

.admin-fade-enter-active,
.admin-fade-leave-active {
    transition: opacity 140ms ease-out;
}

.admin-fade-leave-active {
    transition-duration: 60ms;
}

.admin-fade-enter-from,
.admin-fade-leave-to {
    opacity: 0;
}

@media (max-width: 1199px) {
    .admin-page-content {
        padding-left: 16px;
        padding-right: 16px;
    }
}

@media (max-width: 767px) {
    .admin-layout {
        --admin-header-height: 58px;
    }

    .admin-page-content {
        padding: 14px 14px 20px;
    }

    .admin-panel-heading {
        padding: 18px 16px 0;
    }

    .admin-panel-heading p {
        font-size: 11px;
    }
}

@media (prefers-reduced-motion: reduce) {
    .admin-fade-enter-active,
    .admin-fade-leave-active {
        transition: none;
    }
}
</style>
