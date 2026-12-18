<template>
    <view class="page-shell page-memory-detail" :class="themeStore.themeClass">
        <AppHeader variant="page" title="碎记详情" />
        <view class="memory-section">
            <view v-if="loading" class="loading-state">
                <view class="loading-spinner" />
                <text class="loading-label">正在打开碎记</text>
            </view>
            <view v-else-if="memory" class="memory-content">
                <view class="memory-header">
                    <text class="type-name">{{ typeName || '碎记' }}</text>
                    <text v-if="memory.title" class="memory-title">{{ memory.title }}</text>
                    <text class="memory-date tabular-nums">{{ memory.recordTime }}</text>
                </view>
                <view class="memory-body">
                    <MarkdownRenderer :content="memory.content || ''" />
                </view>
            </view>
            <EmptyState v-else text="碎记不存在" :show-button="true" button-text="返回" @action="goBack" />
        </view>
    </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getMemoryDetail } from '@/api/memory'
import { useThemeStore } from '@/stores/theme'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const memory = ref(null)
const loading = ref(true)
const typeMap = { 1: '人间碎记', 2: '厨神记' }
const typeName = computed(() => typeMap[memory.value?.type] || '')

/**
 * 读取指定碎记内容，并在完成后展示阅读卡片或空态。
 */
async function loadMemory(id) {
    loading.value = true
    try {
        const res = await getMemoryDetail(id)
        if (res.success) memory.value = res.data
    } catch (error) {
        console.error('加载碎记失败:', error)
    } finally {
        loading.value = false
    }
}

/**
 * 从无效碎记返回来源页面，无历史页面时打开碎记列表。
 */
function goBack() {
    if (getCurrentPages().length > 1) uni.navigateBack()
    else uni.redirectTo({ url: '/pages/memory/list' })
}

onLoad((options) => {
    const id = options.id
    if (id && id !== 'undefined' && id !== 'null') loadMemory(id)
    else loading.value = false
})
onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
</script>

<style lang="scss" scoped>
.memory-section {
    padding: 32rpx 24rpx calc(48rpx + env(safe-area-inset-bottom));
}
.memory-content {
    padding: 32rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.memory-header {
    padding-bottom: 28rpx;
    border-bottom: 1rpx solid var(--beui-border);
}
.type-name {
    display: inline-block;
    padding: 6rpx 16rpx;
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
}
.memory-title {
    display: block;
    margin-top: 20rpx;
    color: var(--beui-foreground);
    font-size: 40rpx;
    font-weight: 600;
    line-height: 1.45;
    overflow-wrap: anywhere;
}
.memory-date {
    display: block;
    margin-top: 16rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.memory-body {
    min-width: 0;
    padding-top: 32rpx;
}
</style>
