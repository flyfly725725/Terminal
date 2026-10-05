<template>
    <div class="admin-tag-bar fixed top-[60px] right-0 z-40 flex h-[44px] min-w-0 items-center overflow-hidden px-3"
         :style="{left: menuStore.menuWidth}">
        <el-tabs :model-value="activeTab" :before-leave="tabChange" type="card"
                 class="admin-tag-tabs min-w-0 flex-1" @tab-remove="removeTab">
            <el-tab-pane v-for="item in tabList" :key="item.path" :label="item.title" :name="item.path"
                         :closable="item.path != '/admin/index'">
            </el-tab-pane>
        </el-tabs>

        <el-dropdown class="ml-2" @command="handleCloseTab">
            <button class="admin-tab-menu-trigger" type="button" title="标签操作" aria-label="标签操作">
                <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
                <el-dropdown-menu>
                    <el-dropdown-item command="closeOthers">关闭其他</el-dropdown-item>
                    <el-dropdown-item command="closeAll">关闭全部</el-dropdown-item>
                </el-dropdown-menu>
            </template>
        </el-dropdown>
    </div>
    <div class="h-[44px]"></div>
</template>

<script setup>
import { useTabList } from '@/composables/useTagList.js'

const { menuStore, activeTab, tabList, tabChange, removeTab, handleCloseTab } = useTabList()
</script>

<style scoped>
.admin-tag-tabs :deep(.el-tabs__item) {
    height: 32px;
    margin-right: 4px;
    padding: 0 12px;
    border: 0 !important;
    border-radius: 6px !important;
    background: transparent;
    color: var(--admin-muted);
    font-size: 12px;
    line-height: 32px;
    transition: background 140ms ease, color 140ms ease;
}

.admin-tag-tabs :deep(.el-tabs__item:hover) {
    background: var(--admin-background);
    color: var(--admin-text);
}

.admin-tag-tabs :deep(.el-tabs__item.is-active) {
    background: #edf3ff;
    color: #1d4ed8;
    font-weight: 600;
}

.admin-tag-tabs {
    height: 32px;
}

.admin-tag-tabs :deep(.el-tabs__header),
.admin-tag-tabs :deep(.el-tabs__nav) {
    margin-bottom: 0;
    border: 0;
}

:global(.dark) .admin-tag-tabs :deep(.el-tabs__item.is-active) {
    background: #273850;
    color: #b9d0ff;
}

:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-prev),
:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-next) {
    color: #fff;
}

:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-prev:hover),
:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-next:hover) {
    color: var(--el-color-primary);
}

.admin-tag-tabs :deep(.el-tabs__nav-prev),
.admin-tag-tabs :deep(.el-tabs__nav-next) {
    line-height: 32px;
}

.admin-tag-tabs :deep(.is-disabled) {
    cursor: not-allowed;
    color: #d1d5db;
}

.admin-tag-bar {
    border-bottom: 1px solid var(--admin-border);
    background: var(--admin-surface);
    transition: left 180ms cubic-bezier(0.22, 1, 0.36, 1);
    will-change: left;
}

.admin-tab-menu-trigger {
    display: grid;
    width: 32px;
    height: 32px;
    place-items: center;
    border: 0;
    border-radius: 6px;
    background: transparent;
    color: var(--admin-muted);
    cursor: pointer;
}

.admin-tab-menu-trigger:hover,
.admin-tab-menu-trigger:focus-visible {
    background: var(--admin-background);
    color: var(--admin-text);
}

@media (max-width: 767px) {
    .admin-tag-bar {
        left: 0 !important;
    }
}

:global(.dark) .admin-tag-tabs :deep(.is-disabled) {
    color: #79858d;
}

@media (prefers-reduced-motion: reduce) {
    .admin-tag-bar {
        transition: none;
    }
}
</style>
