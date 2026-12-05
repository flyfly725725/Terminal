<template>
    <AnimatedSidebarPanel class="creator-sidebar" panel-class="creator-sidebar-surface"
                          variant="floating" collapsible="icon" aria-label="创作者导航">
        <AnimatedSidebarHeader class="be-asb-mobile-only creator-mobile-sidebar-header">
            <div class="creator-mobile-sidebar-bar">
                <strong>创作者中心</strong>
                <AnimatedSidebarClose aria-label="关闭导航">
                    <X :size="18" aria-hidden="true" />
                </AnimatedSidebarClose>
            </div>
        </AnimatedSidebarHeader>

        <AnimatedSidebarContent class="creator-sidebar-content">
            <AnimatedSidebarGroup class="creator-sidebar-group">
                <AnimatedSidebarGroupContent>
                    <AnimatedSidebarMenu>
                        <AnimatedSidebarMenuItem v-for="item in primaryItems" :key="item.path">
                            <AnimatedSidebarMenuButton :is-active="route.path === item.path" :label="item.title"
                                                       @select="navigate(item.path)"
                                                       @mouseenter="preloadRoute(item.path)"
                                                       @focus="preloadRoute(item.path)">
                                <template #icon>
                                    <component :is="item.icon" :size="17" aria-hidden="true" />
                                </template>
                                {{ item.title }}
                            </AnimatedSidebarMenuButton>
                        </AnimatedSidebarMenuItem>
                    </AnimatedSidebarMenu>
                </AnimatedSidebarGroupContent>
            </AnimatedSidebarGroup>

            <AnimatedSidebarGroup v-if="menuGroups.length" class="creator-sidebar-group creator-sidebar-group-bordered">
                <AnimatedSidebarGroupContent>
                    <AnimatedSidebarMenu>
                        <AnimatedSidebarMenuItem v-for="group in menuGroups" :key="group.key">
                            <AnimatedSidebarMenuButton :aria-expanded="isGroupOpen(group.key)"
                                                       :is-active="isGroupActive(group) && !isGroupOpen(group.key)"
                                                       :label="group.title" :close-on-select="false"
                                                       @select="toggleGroup(group.key)">
                                <template #icon>
                                    <component :is="group.icon" :size="17" aria-hidden="true" />
                                </template>
                                {{ group.title }}
                            </AnimatedSidebarMenuButton>
                            <div class="creator-sub-collapse" :class="{ 'is-open': isGroupOpen(group.key) }"
                                 :inert="!isGroupOpen(group.key)" :aria-hidden="!isGroupOpen(group.key)">
                                <div class="creator-sub-inner">
                                    <ul class="be-asb-sub" data-slot="sidebar-menu-sub">
                                        <li v-for="item in group.items" :key="item.path" class="be-asb-sub-item">
                                            <AnimatedSidebarMenuSubButton :is-active="route.path === item.path"
                                                                          @select="navigate(item.path)"
                                                                          @mouseenter="preloadRoute(item.path)"
                                                                          @focus="preloadRoute(item.path)">
                                                <template #icon>
                                                    <component :is="item.icon" :size="15" aria-hidden="true" />
                                                </template>
                                                {{ item.title }}
                                            </AnimatedSidebarMenuSubButton>
                                        </li>
                                    </ul>
                                </div>
                            </div>
                        </AnimatedSidebarMenuItem>
                    </AnimatedSidebarMenu>
                </AnimatedSidebarGroupContent>
            </AnimatedSidebarGroup>
        </AnimatedSidebarContent>
    </AnimatedSidebarPanel>
</template>

<script setup>
import { computed, reactive, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
    AnimatedSidebarClose, AnimatedSidebarContent, AnimatedSidebarGroup, AnimatedSidebarGroupContent,
    AnimatedSidebarHeader, AnimatedSidebarMenu, AnimatedSidebarMenuButton, AnimatedSidebarMenuItem,
    AnimatedSidebarMenuSubButton, AnimatedSidebarPanel, useAnimatedSidebar
} from 'beui-vue'
import {
    BookOpen, CircleHelp, FileText, FolderOpen, Home, LayoutDashboard,
    MessageSquare, MessageSquarePlus, NotebookPen, UserRound, X
} from 'lucide-vue-next'
import { preloadRoute } from '@/router'
import { useFrontendUserStore } from '@/stores/frontend-user'

const route = useRoute()
const router = useRouter()
const frontendUserStore = useFrontendUserStore()
const sidebar = useAnimatedSidebar()
const expanded = reactive({ content: true, help: true })

const primaryItems = [
    { path: '/', title: '返回首页', icon: Home },
    { path: '/creator/index', title: '数据看板', icon: LayoutDashboard },
    { path: '/creator/profile', title: '个人信息', icon: UserRound }
]

const groups = [
    {
        key: 'content',
        title: '内容管理',
        icon: FolderOpen,
        creatorOnly: true,
        items: [
            { path: '/creator/article/list', title: '文章管理', icon: FileText },
            { path: '/creator/memory/list', title: '碎记管理', icon: NotebookPen },
            { path: '/creator/wiki/list', title: '知识库管理', icon: BookOpen }
        ]
    },
    {
        key: 'help',
        title: '帮助中心',
        icon: CircleHelp,
        items: [
            { path: '/creator/interaction/list', title: '互动中心', icon: MessageSquare },
            { path: '/creator/feedback/list', title: '反馈中心', icon: MessageSquarePlus }
        ]
    }
]

const menuGroups = computed(() => groups.filter(group => !group.creatorOnly || frontendUserStore.isCreator))
const isIconRail = computed(() => !sidebar.isMobile.value && !sidebar.open.value)

/**
 * 判断当前路由是否位于指定导航分组内。
 */
function isGroupActive(group) {
    return group.items.some(item => item.path === route.path)
}

/**
 * 仅在侧栏处于展开态或移动端抽屉中时显示二级菜单。
 */
function isGroupOpen(key) {
    return Boolean(expanded[key]) && !isIconRail.value
}

/**
 * 切换分组展开状态；图标折叠态下点击分组图标会随侧栏一同展开。
 */
function toggleGroup(key) {
    if (isIconRail.value) {
        expanded[key] = true
        return
    }
    expanded[key] = !expanded[key]
}

/**
 * 通过路由跳转到选中的工作台页面，避免整页刷新。
 */
function navigate(path) {
    if (route.path !== path) router.push(path)
}

watch(() => route.path, path => {
    for (const group of groups) {
        if (group.items.some(item => item.path === path)) expanded[group.key] = true
    }
}, { immediate: true })
</script>

<style scoped>
.creator-sidebar :deep(.creator-sidebar-surface) {
    top: 84px;
    height: auto;
    max-height: calc(100dvh - 108px);
    margin: 0;
    border: 1px solid var(--beui-border);
    border-radius: 16px;
    background: var(--beui-card);
    box-shadow: none;
}

.creator-mobile-sidebar-header {
    border-bottom: 1px solid var(--beui-border);
}

.creator-mobile-sidebar-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 4px 0 12px;
}

.creator-mobile-sidebar-bar strong {
    font-size: 15px;
    font-weight: 650;
}

.creator-sidebar-content {
    gap: 6px;
    padding: 8px;
}

.creator-sidebar-group {
    padding: 0;
}

.creator-sidebar-group-bordered {
    padding-top: 8px;
    border-top: 1px solid var(--beui-border);
}

.creator-sidebar :deep(.be-asb-button) {
    min-height: 40px;
    border-radius: 10px;
}

.creator-sidebar :deep(.be-asb-pill-track) {
    height: 40px;
}

.creator-sidebar :deep(.be-asb-active-bg),
.creator-sidebar :deep(.be-asb-pill) {
    border-radius: 10px;
}

.creator-sidebar :deep(.be-asb-active-bg) {
    background: color-mix(in srgb, var(--beui-foreground) 8%, transparent);
}

.creator-sidebar :deep(.be-asb-button-active) {
    font-weight: 600;
}

.creator-sidebar :deep(.be-asb-item) {
    transform: none !important;
}

.creator-sub-collapse {
    display: grid;
    grid-template-rows: 0fr;
    opacity: 0;
    transition: grid-template-rows 220ms cubic-bezier(0.22, 1, 0.36, 1), opacity 160ms ease;
}

.creator-sub-collapse.is-open {
    grid-template-rows: 1fr;
    opacity: 1;
}

.creator-sub-inner {
    display: flex;
    flex-direction: column;
    overflow: hidden;
    min-height: 0;
}

.creator-sidebar :deep(.be-asb-sub) {
    gap: 2px;
    margin: 4px 0 2px 20px;
    padding: 0 0 0 10px;
}

@media (prefers-reduced-motion: reduce) {
    .creator-sub-collapse {
        transition: none;
    }
}

.creator-sidebar :deep(.be-asb-sub-button) {
    min-height: 36px;
    border-radius: 8px;
    font-size: 13.5px;
}

.creator-sidebar :deep(.be-asb-sub-button-active) {
    background: color-mix(in srgb, var(--beui-foreground) 8%, transparent);
    color: var(--beui-foreground);
    font-weight: 600;
}
</style>
