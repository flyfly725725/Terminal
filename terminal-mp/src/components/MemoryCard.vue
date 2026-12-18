<template>
    <view class="memory-card" :class="themeStore.themeClass">
        <view class="card-meta">
            <text class="type-name">{{ typeName || '碎记' }}</text>
            <text class="date">{{ memory.recordTime }}</text>
        </view>
        <text class="title">{{ memory.title || memory.content }}</text>
        <text v-if="memory.summary || (memory.title && memory.content)" class="summary">
            {{ memory.summary || memory.content }}
        </text>
    </view>
</template>

<script setup>
import { computed } from 'vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    memory: { type: Object, required: true }
})
const themeStore = useThemeStore()
const typeMap = { 1: '人间碎记', 2: '厨神记' }
const typeName = computed(() => typeMap[props.memory.type] || '')
</script>

<style lang="scss" scoped>
.memory-card {
    min-height: 44px;
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 28rpx;
    background: var(--beui-background);
}
.memory-card:active {
    border-color: var(--beui-border-strong);
}
.card-meta {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
}
.type-name {
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
}
.date {
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
.title, .summary {
    display: -webkit-box;
    margin-top: 16rpx;
    overflow: hidden;
    line-height: 1.6;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow-wrap: anywhere;
}
.title {
    color: var(--beui-foreground);
    font-size: 30rpx;
    font-weight: 600;
}
.summary {
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
}
</style>
