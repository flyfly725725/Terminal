<template>
    <view class="archive-timeline" :class="themeStore.themeClass">
        <view v-for="(group, groupIndex) in archiveList" :key="`${group.date}-${groupIndex}`" class="timeline-group">
            <view class="group-header">
                <text class="group-date">{{ group.date }}</text>
                <text class="article-count">{{ group.articles.length }} 篇</text>
            </view>
            <view class="group-articles">
                <view v-for="article in group.articles" :key="article.id" class="article-item"
                        role="button" :aria-label="article.title" @click="goToDetail(article.id)">
                    <text class="article-date">{{ formatDay(article.createTime) }}</text>
                    <text class="article-title">{{ article.title }}</text>
                    <image v-if="article.cover" class="article-cover" :src="article.cover" mode="aspectFill" />
                    <text class="article-arrow" aria-hidden="true">›</text>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'

defineProps({
    archiveList: { type: Array, default: () => [] }
})
const themeStore = useThemeStore()

/**
 * 将完整归档日期缩为两位日，月信息由分组卡片统一展示。
 */
function formatDay(value) {
    const date = String(value || '')
    const day = date.match(/^\d{4}[-/]\d{1,2}[-/](\d{1,2})/)?.[1]
    if (day) return day.padStart(2, '0')
    return /^\d{1,2}$/.test(date) ? date.padStart(2, '0') : '—'
}

/**
 * 从归档文章行打开详情，保留当前月份位置。
 */
function goToDetail(id) {
    uni.navigateTo({ url: `/pages/article/detail?id=${Number(id)}` })
}
</script>

<style lang="scss" scoped>
.archive-timeline {
    display: flex;
    flex-direction: column;
    gap: 24rpx;
}
.timeline-group {
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.group-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 20rpx;
    margin-bottom: 16rpx;
}
.group-date {
    color: var(--beui-foreground);
    font-size: 30rpx;
    font-weight: 600;
}
.article-count {
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
.article-item {
    display: flex;
    align-items: center;
    gap: 16rpx;
    min-height: max(88rpx, 44px);
    padding: 12rpx;
    border-radius: 16rpx;
}
.article-item:active {
    background: var(--beui-card);
}
.article-date {
    width: 2ch;
    flex: 0 0 2ch;
    color: var(--beui-muted-foreground);
    font-family: "SF Mono", Consolas, monospace;
    font-size: 24rpx;
    font-variant-numeric: tabular-nums;
}
.article-title {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    color: var(--beui-foreground);
    font-size: 26rpx;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.article-cover {
    width: 64rpx;
    height: 48rpx;
    flex: 0 0 64rpx;
    border-radius: 12rpx;
    background: var(--beui-card);
}
.article-arrow {
    flex: 0 0 auto;
    color: var(--beui-muted-foreground);
    font-size: 32rpx;
}
</style>
