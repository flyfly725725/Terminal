<template>
    <view class="category-card" :class="themeStore.themeClass" role="button" @click="goToArticles">
        <view class="category-heading">
            <view class="category-icon" aria-hidden="true"><text>{{ iconMark }}</text></view>
            <text class="category-name">{{ category.name }}</text>
        </view>
        <text class="category-desc">{{ category.description || '查看该主题下的全部文章与笔记' }}</text>
        <text class="category-count">{{ category.count || 0 }} 篇</text>
    </view>
</template>

<script setup>
import { computed } from 'vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    category: { type: Object, required: true },
    index: { type: Number, default: 0 }
})
const themeStore = useThemeStore()
const iconMark = computed(() => ['{ }', '</>', '//', '[ ]'][props.index % 4])

/**
 * 根据分类标识打开文章列表，并保留兼容的分类字段映射。
 */
function goToArticles() {
    const categoryId = props.category.id ?? props.category.categoryId ?? props.category.category_id
    const categoryName = props.category.name ?? props.category.categoryName ?? ''
    if (categoryId === undefined || categoryId === null || categoryId === '') {
        uni.showToast({ title: '分类 ID 为空', icon: 'none' })
        return
    }
    uni.navigateTo({
        url: `/pages/category/articles?id=${categoryId}&name=${encodeURIComponent(categoryName)}`
    })
}
</script>

<style lang="scss" scoped>
.category-card {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    height: 100%;
    min-height: max(264rpx, 44px);
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.category-card:active {
    border-color: var(--beui-border-strong);
}
.category-heading {
    display: flex;
    align-items: center;
    gap: 16rpx;
    width: 100%;
    min-width: 0;
}
.category-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    flex: 0 0 56rpx;
    height: 56rpx;
    border-radius: 16rpx;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
    font-family: "SF Mono", Consolas, monospace;
    font-size: 22rpx;
}
.category-name {
    min-width: 0;
    color: var(--beui-foreground);
    font-size: 30rpx;
    font-weight: 600;
    line-height: 1.4;
    overflow-wrap: anywhere;
}
.category-desc {
    display: -webkit-box;
    margin: 20rpx 0 24rpx;
    overflow: hidden;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    line-height: 1.55;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
}
.category-count {
    margin-top: auto;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
</style>
