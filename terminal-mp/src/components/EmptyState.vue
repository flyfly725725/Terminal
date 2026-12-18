<template>
    <view class="empty-state" :class="themeStore.themeClass">
        <view class="empty-mark" aria-hidden="true"><text>{{ '>_' }}</text></view>
        <text class="empty-text">{{ text }}</text>
        <button v-if="showButton" class="empty-button" @click="$emit('action')">{{ buttonText }}</button>
    </view>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'

defineProps({
    text: { type: String, default: '暂无数据' },
    showButton: { type: Boolean, default: false },
    buttonText: { type: String, default: '刷新' }
})
defineEmits(['action'])
const themeStore = useThemeStore()
</script>

<style lang="scss" scoped>
.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 24rpx;
    padding: 112rpx 28rpx;
    color: var(--beui-muted-foreground);
}
.empty-mark {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 80rpx;
    height: 80rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 24rpx;
    background: var(--beui-card);
    font-family: "SF Mono", Consolas, monospace;
    font-size: 28rpx;
}
.empty-text {
    font-size: 26rpx;
    text-align: center;
}
.empty-button {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 180rpx;
    min-height: max(88rpx, 44px);
    margin: 8rpx 0 0;
    padding: 0 32rpx;
    border: 1rpx solid var(--beui-primary-border);
    border-radius: 9999rpx;
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
    font-size: 26rpx;
    line-height: 1.4;
}
.empty-button:active {
    opacity: 0.8;
}
</style>
