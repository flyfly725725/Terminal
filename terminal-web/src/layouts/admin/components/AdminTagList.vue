<template>
    <!-- 左边：标签导航栏 -->
    <div class="admin-tag-bar fixed top-[60px] right-0 z-40 flex h-[44px] min-w-0 items-center overflow-hidden
                bg-white px-2 shadow dark:border-gray-600 dark:bg-gray-900"
         :style="{left: menuStore.menuWidth}">
        <el-tabs v-model="activeTab" type="card" class="admin-tag-tabs min-w-0 flex-1" @tab-remove="removeTab"
                 @tab-change="tabChange">
            <el-tab-pane v-for="item in tabList" :key="item.path" :label="item.title" :name="item.path"
                         :closable="item.path != '/admin/index'">
            </el-tab-pane>
        </el-tabs>

        <!-- 右侧下拉菜单 -->
        <span class="ml-auto flex items-center justify-center h-[32px] w-[32px]">
            <el-dropdown @command="handleCloseTab">
                <span class="el-dropdown-link">
                    <el-icon>
                        <arrow-down class="dark:text-white" size="12px" />
                    </el-icon>
                </span>
                <template #dropdown>
                    <el-dropdown-menu>
                        <el-dropdown-item command="closeOthers">关闭其他</el-dropdown-item>
                        <el-dropdown-item command="closeAll">关闭全部</el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>
        </span>
    </div>
    <div class="h-[44px]"></div>
</template>

<script setup>
import { useTabList } from '@/composables/useTagList.js'

const { menuStore, activeTab, tabList, tabChange, removeTab, handleCloseTab } = useTabList()
</script>

<style scoped>
.admin-tag-tabs :deep(.el-tabs__item) {
    font-size: 12px;
    height: 32px;
    margin-right: 0.1rem !important;
    margin-left: 0.1rem !important;
    line-height: 32px;
    background: #fff;
    border: 0 !important;
    border-radius: 3px !important;
}

.admin-tag-tabs :deep(.el-tabs__item.is-active) {
    background-color: var(--el-color-primary) !important;
    color: #fff;
}

.admin-tag-tabs :deep(.el-tabs__item.is-active::before) {
    content: "";
    background-color: #fff;
    display: inline-block;
    width: 8px;
    height: 8px;
    border-radius: 50%;
    position: relative;
    margin-right: 4px;
}

.admin-tag-tabs {
    height: 32px;
}

.admin-tag-tabs :deep(.el-tabs__header), .admin-tag-tabs :deep(.el-tabs__nav) {
    margin-bottom: 0;
    border: 0;
}

/* 深色模式下的标签页样式 */
:global(.dark) .admin-tag-tabs :deep(.el-tabs__item) {
    background: #374151; /* bg-gray-700 */
    color: #d1d5db; /* text-gray-300 */
}

:global(.dark) .admin-tag-tabs :deep(.el-tabs__item.is-active) {
    background-color: var(--el-color-primary) !important;
    color: #fff;
}

:global(.dark) .admin-tag-tabs :deep(.el-tabs__item) {
    border: 1px solid #4b5563 !important; /* border-gray-600 */
}

:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-prev),
:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-next) {
    color: #fff;
}

:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-prev:hover),
:global(.dark) .admin-tag-tabs :deep(.el-tabs__nav-next:hover) {
    color: var(--el-color-primary);
}

.admin-tag-tabs :deep(.el-tabs__nav-prev), .admin-tag-tabs :deep(.el-tabs__nav-next) {
    line-height: 35px;
}

.admin-tag-tabs :deep(.is-disabled) {
    cursor: not-allowed;
    color: #d1d5db;
}

.admin-tag-bar {
    transition: left 180ms cubic-bezier(0.22, 1, 0.36, 1);
    will-change: left;
}

/* 深色模式下的禁用状态 */
:global(.dark) .admin-tag-tabs :deep(.is-disabled) {
    color: #6b7280; /* text-gray-500 */
}

@media (prefers-reduced-motion: reduce) {
    .admin-tag-bar {
        transition: none;
    }
}
</style>
