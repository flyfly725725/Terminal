<template>
    <header class="creator-header">
        <div class="creator-header-inner">
            <router-link class="creator-brand" to="/" aria-label="返回首页">
                <SiteBrand :name="blogSettingsStore.blogSettings.name || '终端旁的碎语'" />
            </router-link>
            <div class="creator-header-leading">
                <AnimatedSidebarTrigger class="creator-sidebar-toggle creator-desktop-toggle"
                                        :aria-label="sidebar.open.value ? '收起侧栏' : '展开侧栏'"
                                        :title="sidebar.open.value ? '收起侧栏 (Ctrl+B)' : '展开侧栏 (Ctrl+B)'">
                    <PanelLeftClose v-if="sidebar.open.value" :size="18" aria-hidden="true" />
                    <PanelLeftOpen v-else :size="18" aria-hidden="true" />
                </AnimatedSidebarTrigger>
                <strong class="creator-header-title">创作者中心</strong>
            </div>
            <div class="creator-header-actions">
                <ThemeToggle class="creator-theme-toggle" variant="circle" start="top-right"
                             :labels="themeToggleLabels" :title="isDark ? themeToggleLabels.switchToLight : themeToggleLabels.switchToDark" />
                <AnimatedSidebarTrigger class="creator-sidebar-toggle creator-mobile-toggle" aria-label="创作者导航">
                    <Menu :size="18" aria-hidden="true" />
                </AnimatedSidebarTrigger>
            </div>
        </div>
    </header>
</template>

<script setup>
import { Menu, PanelLeftClose, PanelLeftOpen } from 'lucide-vue-next'
import { AnimatedSidebarTrigger, ThemeToggle, useAnimatedSidebar } from 'beui-vue'
import { useDark, useMutationObserver } from '@vueuse/core'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import SiteBrand from '@/components/SiteBrand.vue'

const blogSettingsStore = useBlogSettingsStore()
const sidebar = useAnimatedSidebar()
const isDark = useDark()
const themeToggleLabels = { switchToLight: '切换到浅色模式', switchToDark: '切换到深色模式' }

useMutationObserver(document.documentElement, () => {
    const dark = document.documentElement.classList.contains('dark')
    if (dark !== isDark.value) isDark.value = dark
}, { attributes: true, attributeFilter: ['class'] })
</script>

<style scoped>
.creator-header {
    position: sticky;
    top: 0;
    z-index: 40;
    border-bottom: 1px solid var(--beui-border);
    background: color-mix(in srgb, var(--beui-background) 92%, transparent);
    backdrop-filter: blur(12px);
}
.creator-header-inner {
    display: flex;
    align-items: center;
    gap: clamp(12px, 2vw, 24px);
    width: var(--creator-width);
    height: 60px;
    margin-inline: auto;
}
.creator-brand { display: flex; flex: 0 0 var(--sidebar-width); min-width: 0; color: inherit; }
.creator-header-leading { display: flex; align-items: center; gap: 10px; min-width: 0; }
.creator-header-title { font-size: 14px; font-weight: 600; white-space: nowrap; }
.creator-header-actions { display: flex; align-items: center; gap: 8px; margin-left: auto; }
.creator-theme-toggle.be-theme-toggle { width: 36px; height: 36px; }
.creator-sidebar-toggle {
    width: 36px;
    height: 36px;
    border: 1px solid var(--beui-border-strong);
    border-radius: 999px;
    background: var(--beui-background);
    color: var(--beui-muted-foreground);
    transition: color 150ms ease, background-color 150ms ease, border-color 150ms ease;
}
.creator-sidebar-toggle:hover {
    background: var(--beui-muted);
    color: var(--beui-foreground);
}
.creator-mobile-toggle { display: none; }
@media (max-width: 767px) {
    .creator-brand { flex: 1 1 auto; }
    .creator-header-leading { display: none; }
    .creator-mobile-toggle { display: inline-flex; }
}
</style>
