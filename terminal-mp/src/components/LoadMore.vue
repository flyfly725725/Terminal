<template>
    <view v-if="visible" class="load-more" :class="themeStore.themeClass">
        <view v-if="loading" class="load-state"><view class="loading-icon" /><text>加载中</text></view>
        <text v-else-if="finished" class="finished-state">{{ finishedText }}</text>
        <button v-else class="load-button" @click="$emit('load')">加载更多</button>
    </view>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'

defineProps({
    loading: { type: Boolean, default: false },
    finished: { type: Boolean, default: false },
    finishedText: { type: String, default: '已经到底了~' },
    visible: { type: Boolean, default: true }
})
defineEmits(['load'])
const themeStore = useThemeStore()
</script>

<style lang="scss" scoped>
.load-more {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 112rpx;
    padding: 28rpx 0;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.load-state {
    display: flex;
    align-items: center;
    gap: 14rpx;
}
.loading-icon {
    width: 28rpx;
    height: 28rpx;
    border: 3rpx solid var(--beui-border-strong);
    border-top-color: var(--beui-primary);
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
}
.load-button {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 200rpx;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0 32rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 9999rpx;
    background: var(--beui-background);
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    line-height: 1.4;
}
.load-button:active {
    background: var(--beui-card);
    color: var(--beui-foreground);
}
@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}
</style>
