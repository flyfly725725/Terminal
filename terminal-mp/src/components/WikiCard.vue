<template>
    <view class="wiki-card" :class="themeStore.themeClass" role="button" @click="goToDetail">
        <view class="cover-area">
            <image v-if="wiki.cover && !coverFailed" :src="wiki.cover" class="cover-image"
                    mode="aspectFill" @error="coverFailed = true" />
            <view v-else class="cover-placeholder" aria-hidden="true"><view class="book-icon" /></view>
            <view v-if="wiki.isTop" class="pinned-dot" aria-label="置顶知识库" />
        </view>
        <view class="card-body">
            <text class="wiki-title">{{ wiki.title }}</text>
            <text class="wiki-desc">{{ wiki.summary || '持续整理与维护的专题内容。' }}</text>
            <view class="card-footer">
                <text>{{ wiki.articleCount || 0 }} 篇文章</text>
                <text v-if="wiki.updateTime">更新于 {{ displayDate }}</text>
            </view>
        </view>
    </view>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useThemeStore } from '@/stores/theme'
import { formatDate } from '@/utils/format'

const props = defineProps({
    wiki: { type: Object, required: true },
    index: { type: Number, default: 0 }
})
const themeStore = useThemeStore()
const coverFailed = ref(false)
const displayDate = computed(() => formatDate(props.wiki.updateTime))
watch(() => props.wiki.cover, () => { coverFailed.value = false })

/**
 * 打开知识库，并沿用首篇文章的双参数兼容入口。
 */
function goToDetail() {
    const wikiId = Number(props.wiki.id)
    const articleId = Number(props.wiki.firstArticleId)
    const query = articleId ? `&articleId=${articleId}&article_id=${articleId}` : ''
    uni.navigateTo({ url: `/pages/wiki/detail?id=${wikiId}${query}` })
}
</script>

<style lang="scss" scoped>
.wiki-card {
    min-height: 44px;
    overflow: hidden;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.wiki-card:active {
    border-color: var(--beui-border-strong);
}
.cover-area {
    position: relative;
    width: 100%;
    height: 0;
    padding-bottom: 50%;
    background: var(--beui-card);
}
.cover-image, .cover-placeholder {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
}
.cover-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--beui-muted-foreground);
}
.book-icon {
    position: relative;
    width: 76rpx;
    height: 56rpx;
    border: 3rpx solid currentColor;
    border-radius: 8rpx 8rpx 12rpx 12rpx;
}
.book-icon::before {
    content: '';
    position: absolute;
    top: 0;
    bottom: 0;
    left: 50%;
    width: 3rpx;
    background: currentColor;
}
.pinned-dot {
    position: absolute;
    top: 24rpx;
    right: 24rpx;
    width: 14rpx;
    height: 14rpx;
    border-radius: 50%;
    background: var(--beui-destructive);
    box-shadow: 0 0 0 6rpx var(--beui-destructive-ring);
}
.card-body {
    padding: 28rpx;
}
.wiki-title {
    display: block;
    overflow: hidden;
    color: var(--beui-foreground);
    font-size: 32rpx;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.wiki-desc {
    display: -webkit-box;
    margin-top: 12rpx;
    overflow: hidden;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
    line-height: 1.55;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
}
.card-footer {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 12rpx;
    margin-top: 24rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
</style>
