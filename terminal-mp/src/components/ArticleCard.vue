<template>
    <view class="article-card" :class="[themeStore.themeClass, { 'has-cover': article.cover && !coverFailed }]"
            role="button" :aria-label="article.title" @click="goToDetail">
        <view v-if="article.isTop" class="pinned-dot" aria-label="置顶文章" />
        <view class="article-content">
            <text class="article-title">{{ article.title }}</text>
            <text v-if="showSummary && article.summary" class="article-summary">{{ article.summary }}</text>
            <view class="article-meta">
                <view v-if="article.author" class="meta-item author">
                    <image v-if="article.authorAvatar && !avatarFailed" class="author-avatar"
                            :src="article.authorAvatar" mode="aspectFill" @error="avatarFailed = true" />
                    <text v-else class="author-avatar avatar-placeholder">{{ article.author.slice(0, 1) }}</text>
                    <text>{{ article.author }}</text>
                </view>
                <view v-for="(item, itemIndex) in metaItems" :key="item.key" class="meta-item">
                    <view v-if="article.author || itemIndex > 0" class="meta-dot" /><text>{{ item.text }}</text>
                </view>
            </view>
        </view>
        <image v-if="article.cover && !coverFailed" class="article-cover" :src="article.cover"
                mode="aspectFit" @error="coverFailed = true" />
    </view>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { formatDate } from '@/utils/format'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    article: { type: Object, required: true },
    featured: { type: Boolean, default: false },
    index: { type: Number, default: 0 },
    showSummary: { type: Boolean, default: true }
})
const themeStore = useThemeStore()
const avatarFailed = ref(false)
const coverFailed = ref(false)
const displayDate = computed(() => formatDate(props.article.createTime || props.article.createDate || ''))
const metaItems = computed(() => {
    const article = props.article
    const items = []
    const hasWordCount = article.wordCount !== undefined && article.wordCount !== null && article.wordCount !== ''
    if (article.category?.name) items.push({ key: 'category', text: article.category.name })
    if (hasWordCount) items.push({ key: 'words', text: `${article.wordCount} 字` })
    if (article.readNum !== undefined) items.push({ key: 'reads', text: `${article.readNum ?? 0} 阅读` })
    if ((!article.author || !hasWordCount) && displayDate.value) {
        items.push({ key: 'date', text: displayDate.value })
    }
    return items
})

watch(() => [props.article.cover, props.article.authorAvatar], () => {
    coverFailed.value = false
    avatarFailed.value = false
})

/**
 * 打开当前文章详情，保留列表位置供阅读后返回。
 */
function goToDetail() {
    uni.navigateTo({ url: `/pages/article/detail?id=${Number(props.article.id)}` })
}
</script>

<style lang="scss" scoped>
.article-card {
    position: relative;
    min-height: 44px;
    padding: 28rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 24rpx;
    background: var(--beui-article-background);
    box-shadow: var(--beui-article-shadow);
    transition: transform 0.18s ease, border-color 0.18s ease;
}
.article-card.has-cover {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 192rpx;
    gap: 24rpx;
    align-items: start;
}
.article-card:active {
    transform: scale(0.985);
    border-color: var(--beui-accent);
}
.article-content {
    min-width: 0;
}
.article-title, .article-summary {
    display: -webkit-box;
    overflow: hidden;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow-wrap: anywhere;
}
.article-title {
    color: var(--beui-foreground);
    font-size: 32rpx;
    font-weight: 600;
    line-height: 1.4;
}
.article-summary {
    margin-top: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
    line-height: 1.55;
}
.article-meta {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 10rpx 12rpx;
    margin-top: 18rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
.meta-item {
    display: inline-flex;
    align-items: center;
    gap: 12rpx;
    max-width: 100%;
}
.meta-item text {
    overflow-wrap: anywhere;
}
.meta-dot {
    width: 6rpx;
    height: 6rpx;
    flex: 0 0 6rpx;
    border-radius: 50%;
    background: var(--beui-border-strong);
}
.author-avatar {
    width: 36rpx;
    height: 36rpx;
    flex: 0 0 36rpx;
    border-radius: 50%;
}
.avatar-placeholder {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    background: var(--beui-card);
    font-size: 20rpx;
}
.article-cover {
    width: 192rpx;
    height: 144rpx;
    border-radius: 16rpx;
    background: var(--beui-article-cover);
}
.pinned-dot {
    position: absolute;
    top: 16rpx;
    right: 16rpx;
    z-index: 1;
    width: 14rpx;
    height: 14rpx;
    border-radius: 50%;
    background: var(--beui-destructive);
    box-shadow: 0 0 0 6rpx var(--beui-destructive-ring);
}
@media (prefers-reduced-motion: reduce) {
    .article-card {
        transition: none;
    }
}
</style>
