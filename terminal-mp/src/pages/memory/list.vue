<template>
    <view class="page-shell page-memory-list" :class="themeStore.themeClass">
        <AppHeader variant="page" title="碎记" />
        <view class="memory-heading">
            <text class="memory-title">碎记</text>
            <text class="memory-subtitle">不够长，但值得记下的日常片段。</text>
        </view>
        <scroll-view class="type-tabs" :style="{ top: themeStore.headerHeight + 'px' }"
                scroll-x :show-scrollbar="false">
            <view class="tabs-inner" role="tablist" aria-label="碎记类型">
                <view class="tab-item" :class="{ active: currentType === null }"
                        role="tab" :aria-selected="currentType === null" @click="switchType(null)">
                    <text>全部</text>
                </view>
                <view v-for="type in typeList" :key="type.value" class="tab-item"
                        :class="{ active: currentType === type.value }" role="tab"
                        :aria-selected="currentType === type.value" @click="switchType(type.value)">
                    <text>{{ type.label }}</text>
                </view>
            </view>
        </scroll-view>
        <view class="memory-container">
            <view v-for="group in memoryGroups" :key="group.recordTime" class="memory-group">
                <view class="month-header tabular-nums">
                    <text class="month-text">{{ formatMonth(group.recordTime) }}</text>
                    <text class="month-count">{{ group.list?.length || 0 }} 篇</text>
                </view>
                <view class="month-memories">
                    <view v-for="memory in group.list" :key="getMemoryId(memory)"
                            class="memory-entry" role="button" @click="goToDetail(memory)">
                        <MemoryCard :memory="memory" />
                    </view>
                </view>
            </view>
            <EmptyState v-if="!loading && !memoryGroups.length" text="暂无碎记" />
            <LoadMore v-else :loading="loading" :finished="finished"
                    finished-text="没有更多碎记了" @load="loadMore" />
        </view>
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShow, onUnload } from '@dcloudio/uni-app'
import { getMemoryPageList, getMemoryTypeList } from '@/api/memory'
import { useThemeStore } from '@/stores/theme'
import MemoryCard from '@/components/MemoryCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const typeList = ref([])
const currentType = ref(null)
const memoryGroups = ref([])
const current = ref(1)
const loading = ref(false)
const finished = ref(false)
let requestSequence = 0

/**
 * 兼容既有碎记标识字段，为列表键值和详情跳转提供相同标识。
 */
function getMemoryId(memory) {
    return memory?.id ?? memory?.memoryId ?? memory?.recordId ?? ''
}

/**
 * 将接口月份格式化为中文年月，无法解析时保留原始文本。
 */
function formatMonth(value) {
    const parts = String(value || '').match(/\d+/g) || []
    return parts.length >= 2 ? `${parts[0]} 年 ${Number(parts[1])} 月` : value
}

/**
 * 读取可筛选的碎记类型，类型请求失败时仍允许浏览全部记录。
 */
async function loadTypes() {
    try {
        const res = await getMemoryTypeList()
        if (res.success && res.data) {
            typeList.value = res.data.flatMap(item => Object.entries(item).map(([key, label]) => ({
                value: Number(key), label
            })))
        }
    } catch (error) {
        console.error('加载类型列表失败:', error)
    }
}

/**
 * 重置筛选结果并发起新类型查询，使旧类型的在途响应失效。
 */
function switchType(type) {
    if (currentType.value === type) return
    ++requestSequence
    loading.value = false
    currentType.value = type
    current.value = 1
    finished.value = false
    memoryGroups.value = []
    loadMemories(true)
}

/**
 * 按月合并分页结果，通过接口页数判断结束，避免按月份数量提前截断。
 */
async function loadMemories(isRefresh = false) {
    if (loading.value || (!isRefresh && finished.value)) return
    const sequence = ++requestSequence
    const page = isRefresh ? 1 : current.value
    const params = { current: page, size: 10 }
    if (currentType.value !== null) params.type = currentType.value
    loading.value = true
    try {
        const res = await getMemoryPageList(params)
        if (sequence !== requestSequence) return
        if (res.success) {
            const newList = res.data || []
            const merged = isRefresh ? [] : memoryGroups.value.map(group => ({ ...group, list: [...group.list] }))
            newList.forEach(newGroup => {
                const existing = merged.find(group => group.recordTime === newGroup.recordTime)
                if (existing) existing.list.push(...(newGroup.list || []))
                else merged.push({ ...newGroup, list: [...(newGroup.list || [])] })
            })
            memoryGroups.value = merged
            const count = newList.reduce((sum, group) => sum + (group.list?.length || 0), 0)
            const loaded = merged.reduce((sum, group) => sum + group.list.length, 0)
            finished.value = res.pages != null ? page >= Number(res.pages)
                    : res.total != null ? loaded >= Number(res.total) : count < 10
            current.value = page + 1
        }
    } catch (error) {
        if (sequence === requestSequence) console.error('加载碎记失败:', error)
    } finally {
        if (sequence === requestSequence) loading.value = false
    }
}

/**
 * 使用有效记录标识打开碎记阅读卡片，保留当前筛选与滚动位置。
 */
function goToDetail(memory) {
    const id = getMemoryId(memory)
    if (id === '' || id === null || id === undefined) return
    uni.navigateTo({ url: `/pages/memory/detail?id=${encodeURIComponent(String(id))}` })
}

/**
 * 在触底或点击加载更多时继续当前类型的下一页。
 */
function loadMore() {
    loadMemories()
}

onLoad(() => {
    loadTypes()
    loadMemories()
})
onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
onPullDownRefresh(async () => {
    await loadMemories(true)
    uni.stopPullDownRefresh()
})
onReachBottom(loadMore)
onUnload(() => { ++requestSequence })
</script>

<style lang="scss" scoped>
.memory-heading {
    padding: 40rpx 32rpx 28rpx;
}
.memory-title {
    display: block;
    color: var(--beui-foreground);
    font-size: 44rpx;
    font-weight: 600;
}
.memory-subtitle {
    display: block;
    margin-top: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
}
.type-tabs {
    position: sticky;
    z-index: 40;
    width: 100%;
    border-bottom: 1rpx solid var(--beui-border);
    background: var(--beui-header-bg);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    white-space: nowrap;
}
.tabs-inner {
    display: inline-flex;
    gap: 24rpx;
    padding: 0 32rpx;
}
.tab-item {
    position: relative;
    display: flex;
    flex-shrink: 0;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    padding: 16rpx 8rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
}
.tab-item.active {
    color: var(--beui-foreground);
    font-weight: 600;
}
.tab-item.active::after {
    content: '';
    position: absolute;
    right: 0;
    bottom: 0;
    left: 0;
    height: 4rpx;
    border-radius: 4rpx;
    background: var(--beui-primary);
}
.memory-container {
    padding: 32rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
}
.memory-group + .memory-group {
    margin-top: 40rpx;
}
.month-header {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    gap: 16rpx;
    margin-bottom: 20rpx;
}
.month-text {
    color: var(--beui-foreground);
    font-size: 28rpx;
    font-weight: 600;
}
.month-count {
    flex: 0 0 auto;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
}
.month-memories {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}
.memory-entry {
    min-height: max(88rpx, 44px);
}
</style>
