<template>
    <view class="tag-card" :class="[themeStore.themeClass, { emphasized }]" role="button" @click="goToArticles">
        <text class="tag-name">{{ tag.name }}</text>
        <text v-if="tagCount !== null" class="tag-count">{{ tagCount }}</text>
    </view>
</template>

<script setup>
import { computed } from 'vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    tag: { type: Object, required: true },
    emphasized: { type: Boolean, default: false }
})
const themeStore = useThemeStore()
const tagCount = computed(() => props.tag.count ?? props.tag.articleCount ?? null)

/**
 * 打开所选标签的文章列表，携带名称用于页面标题展示。
 */
function goToArticles() {
    uni.navigateTo({
        url: `/pages/tag/articles?id=${props.tag.id}&name=${encodeURIComponent(props.tag.name || '')}`
    })
}
</script>

<style lang="scss" scoped>
.tag-card {
    display: inline-flex;
    align-items: center;
    gap: 20rpx;
    max-width: 100%;
    min-height: max(88rpx, 44px);
    padding: 16rpx 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
}
.tag-card:active {
    border-color: var(--beui-border-strong);
    background: var(--beui-background);
}
.tag-card.emphasized {
    border-color: var(--beui-primary);
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
}
.tag-name {
    min-width: 0;
    overflow-wrap: anywhere;
    font-size: 26rpx;
}
.tag-count {
    margin-left: auto;
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
</style>
