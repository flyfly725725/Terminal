<template>
    <div class="admin-tag-bar">
        <div ref="scrollRef" class="admin-tag-scroll" role="tablist" aria-label="已打开页面"
             @wheel="handleWheel">
            <div v-for="item in tabList" :key="item.path" class="admin-tag-item"
                 :class="{ 'is-active': activeTab === item.path }" :data-tab-path="item.path">
                <button type="button" role="tab" class="admin-tag-trigger"
                        :aria-selected="activeTab === item.path" @click="tabChange(item.path)">
                    {{ item.title }}
                </button>
                <button v-if="item.path !== '/admin/index'" type="button" class="admin-tag-close"
                        :aria-label="'关闭 ' + item.title" @click="removeTab(item.path)">
                    <X :size="13" aria-hidden="true" />
                </button>
            </div>
        </div>

        <DropdownMenu>
            <DropdownMenuTrigger>
                <button class="admin-tab-menu-trigger" type="button" title="标签操作" aria-label="标签操作">
                    <ChevronDown :size="15" aria-hidden="true" />
                </button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end" :side-offset="6">
                <DropdownMenuItem @select="handleCloseTab('closeOthers')">
                    关闭其他
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem tone="destructive" @select="handleCloseTab('closeAll')">
                    关闭全部
                </DropdownMenuItem>
            </DropdownMenuContent>
        </DropdownMenu>
    </div>
</template>

<script setup>
import { nextTick, ref, watch } from 'vue'
import {
    DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger
} from 'beui-vue'
import { ChevronDown, X } from 'lucide-vue-next'
import { useTabList } from '@/composables/useTagList.js'

const { activeTab, tabList, tabChange, removeTab, handleCloseTab } = useTabList()
const scrollRef = ref(null)

/**
 * 切换标签后将当前激活项滚动到可视区域，避免标签过多时被裁切在视口外。
 */
async function scrollActiveTabIntoView(path) {
    await nextTick()
    const container = scrollRef.value
    if (!container || !path) return
    const target = Array.from(container.children).find((el) => el.dataset?.tabPath === path)
    if (!target) return
    const reduced = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
    target.scrollIntoView({ behavior: reduced ? 'auto' : 'smooth', block: 'nearest', inline: 'nearest' })
}

/**
 * 在标签栏横向溢出时将鼠标滚轮纵向滚动转为横向滚动，方便快速浏览多标签。
 */
function handleWheel(event) {
    const container = scrollRef.value
    if (!container || container.scrollWidth <= container.clientWidth) return
    if (Math.abs(event.deltaY) > Math.abs(event.deltaX)) {
        event.preventDefault()
        container.scrollLeft += event.deltaY
    }
}

watch(activeTab, scrollActiveTabIntoView, { immediate: true })
</script>

<style scoped>
.admin-tag-bar {
    display: flex;
    flex: none;
    height: 44px;
    min-width: 0;
    align-items: center;
    gap: 8px;
    padding: 0 12px;
    border-bottom: 1px solid var(--beui-border);
    background: var(--beui-background);
}

.admin-tag-scroll {
    display: flex;
    flex: 1 1 0%;
    min-width: 0;
    align-items: center;
    gap: 4px;
    overflow-x: auto;
    overflow-y: hidden;
    scrollbar-width: none;
    -ms-overflow-style: none;
}

.admin-tag-scroll::-webkit-scrollbar {
    display: none;
}

.admin-tag-item {
    display: inline-flex;
    flex: none;
    height: 30px;
    align-items: center;
    border-radius: 7px;
    background: transparent;
    color: var(--admin-muted);
    transition: background-color 140ms ease, color 140ms ease;
}

.admin-tag-item.is-active {
    background: var(--admin-active-bg);
    color: var(--beui-foreground);
    font-weight: 600;
}

.admin-tag-trigger {
    display: inline-flex;
    height: 100%;
    align-items: center;
    padding: 0 10px;
    border: 0;
    border-radius: 7px;
    background: transparent;
    color: inherit;
    font: inherit;
    font-size: 12px;
    white-space: nowrap;
    cursor: pointer;
}

.admin-tag-item:has(.admin-tag-close) .admin-tag-trigger {
    padding-right: 4px;
}

.admin-tag-close {
    display: inline-grid;
    width: 20px;
    height: 20px;
    margin-right: 5px;
    place-items: center;
    border: 0;
    border-radius: 5px;
    background: transparent;
    color: inherit;
    opacity: 0.65;
    cursor: pointer;
    transition: background-color 120ms ease, opacity 120ms ease;
}

.admin-tag-trigger:focus-visible,
.admin-tag-close:focus-visible,
.admin-tab-menu-trigger:focus-visible {
    outline: 2px solid var(--admin-accent);
    outline-offset: -2px;
}

.admin-tab-menu-trigger {
    display: inline-grid;
    width: 30px;
    height: 30px;
    flex: none;
    place-items: center;
    border: 0;
    border-radius: 7px;
    background: transparent;
    color: var(--admin-muted);
    cursor: pointer;
    transition: background-color 140ms ease, color 140ms ease;
}

@media (hover: hover) and (pointer: fine) {
    .admin-tag-item:not(.is-active):hover {
        background: var(--admin-hover);
        color: var(--beui-foreground);
    }

    .admin-tag-close:hover {
        opacity: 1;
        background: color-mix(in srgb, currentColor 12%, transparent);
    }

    .admin-tab-menu-trigger:hover {
        background: var(--admin-hover);
        color: var(--beui-foreground);
    }
}

@media (prefers-reduced-motion: reduce) {
    .admin-tag-item,
    .admin-tag-close,
    .admin-tab-menu-trigger {
        transition: none;
    }
}
</style>
