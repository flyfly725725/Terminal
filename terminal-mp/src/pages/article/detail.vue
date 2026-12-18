<template>
    <view class="page-shell page-article-detail" :class="themeStore.themeClass">
        <AppHeader variant="detail" :title="article?.title || '文章详情'" />
        <view v-if="loading" class="loading-state">
            <view class="loading-spinner" /><text class="loading-label">正在打开文章</text>
        </view>
        <view v-else-if="article" class="article-content">
            <view class="article-header">
                <button v-if="article.categoryName" class="category-label" @click="goToCategoryArticles">
                    {{ article.categoryName }}
                </button>
                <text class="article-title">{{ article.title }}</text>
                <view class="article-meta">
                    <text v-if="sourceLabel" class="source-badge">{{ sourceLabel }}</text>
                    <text>{{ formatDate(article.createTime) }}</text>
                    <text v-if="article.readTime">{{ article.readTime }}阅读</text>
                    <text v-if="article.totalWords">{{ article.totalWords }} 字</text>
                    <text>{{ article.readNum || 0 }} 阅读</text>
                </view>
                <image v-if="article.cover" class="article-cover" :src="article.cover" mode="widthFix" />
            </view>
            <view v-if="article.aiSummary || article.summary" class="summary-card">
                <button class="summary-toggle" :aria-expanded="summaryExpanded"
                        @click="summaryExpanded = !summaryExpanded">
                    <text class="summary-title">{{ article.aiSummary ? 'AI 总结' : '文章摘要' }}</text>
                    <text>{{ summaryExpanded ? '收起 −' : '展开 +' }}</text>
                </button>
                <text v-if="summaryExpanded" class="summary-content">{{ article.aiSummary || article.summary }}</text>
            </view>
            <view class="article-body">
                <MarkdownRenderer :content="article.content" />
            </view>
            <view v-if="article.tags && article.tags.length" class="article-tags">
                <button v-for="tag in article.tags" :key="tag.id" class="tag-item" @click="goToTagArticles(tag)">
                    # {{ tag.name }}
                </button>
            </view>
            <view v-if="article.preArticle || article.nextArticle" class="article-navigation">
                <button v-if="article.preArticle" class="nav-item" @click="goToArticle(article.preArticle.articleId)">
                    <text class="nav-label">← 上一篇</text>
                    <text class="nav-title">{{ article.preArticle.articleTitle }}</text>
                </button>
                <button v-if="article.nextArticle" class="nav-item next"
                        @click="goToArticle(article.nextArticle.articleId)">
                    <text class="nav-label">下一篇 →</text>
                    <text class="nav-title">{{ article.nextArticle.articleTitle }}</text>
                </button>
            </view>
            <view id="comment-section" class="comment-anchor">
                <ArticleComments ref="commentsRef" :article-id="articleId"
                        :comment-count="Number(article.commentNum || 0)" :is-logged-in="isLoggedIn"
                        @count-change="updateCommentCount" @login-required="requestLogin" />
            </view>
            <view class="interaction-spacer" />
            <view class="interaction-bar">
                <button class="interaction-button like" :class="{ active: article.isLiked }"
                        :disabled="likeBusy" :aria-pressed="Boolean(article.isLiked)" @click="toggleLike">
                    <text class="interaction-icon">{{ article.isLiked ? '♥' : '♡' }}</text>
                    <view class="interaction-copy"><text>点赞</text><text>{{ article.likeNum || 0 }}</text></view>
                </button>
                <button class="interaction-button favorite" :class="{ active: article.isFavorited }"
                        :disabled="favoriteBusy" :aria-pressed="Boolean(article.isFavorited)" @click="toggleFavorite">
                    <text class="interaction-icon">{{ article.isFavorited ? '★' : '☆' }}</text>
                    <view class="interaction-copy"><text>收藏</text><text>{{ article.favoriteNum || 0 }}</text></view>
                </button>
                <button class="interaction-button" @click="openComments">
                    <view class="comment-icon" aria-hidden="true" />
                    <view class="interaction-copy"><text>评论</text><text>{{ article.commentNum || 0 }}</text></view>
                </button>
                <button class="interaction-button" open-type="share">
                    <text class="interaction-icon">↗</text><text>分享</text>
                </button>
            </view>
        </view>
        <EmptyState v-else text="文章不存在或暂时无法读取" show-button button-text="返回首页" @action="goToHome" />
    </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShareAppMessage, onShareTimeline, onShow } from '@dcloudio/uni-app'
import { getArticleDetail } from '@/api/article'
import { updateArticleFavorite, updateArticleLike } from '@/api/interaction'
import { formatDate } from '@/utils/format'
import { useThemeStore } from '@/stores/theme'
import { useAuthStore } from '@/stores/auth'
import ArticleComments from '@/components/ArticleComments.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const summaryExpanded = ref(true)
const article = ref(null)
const articleId = ref(0)
const loading = ref(true)
const likeBusy = ref(false)
const favoriteBusy = ref(false)
const commentsRef = ref(null)
const authStore = useAuthStore()
const isLoggedIn = computed(() => authStore.isLoggedIn)
const sourceLabel = computed(() => {
    const sourceType = Number(article.value?.sourceType)
    return sourceType === 1 ? '原创' : sourceType === 2 ? '转载' : ''
})
let lastToken = ''

/**
 * 读取文章及当前用户的互动状态，登录返回时静默刷新。
 */
async function loadArticle(id, silent = false) {
    if (!silent) loading.value = true
    try {
        const res = await getArticleDetail(id)
        if (res.success && res.data) {
            article.value = res.data
        }
    } catch (error) {
        console.error('加载文章失败:', error)
    } finally {
        if (!silent) loading.value = false
    }
}

/**
 * 游客点击互动操作时提示登录，并保留当前文章页面。
 */
function requestLogin(action) {
    uni.showModal({
        title: '登录提示',
        content: `${action}需登录，是否前往登录？`,
        confirmText: '去登录',
        success: ({ confirm }) => {
            if (confirm) uni.navigateTo({ url: '/pages/auth/index?from=article' })
        }
    })
}

/**
 * 点赞请求完成后使用服务端确认的状态和数量更新页面。
 */
async function toggleLike() {
    if (!isLoggedIn.value) return requestLogin('点赞')
    if (likeBusy.value) return
    likeBusy.value = true
    try {
        const res = await updateArticleLike(articleId.value, !article.value.isLiked)
        if (res.success && res.data) {
            article.value.isLiked = res.data.active
            article.value.likeNum = res.data.count
        }
    } catch (error) {
        if (!uni.getStorageSync('token')) authStore.clearSession()
        console.error('更新点赞失败:', error)
    } finally {
        likeBusy.value = false
    }
}

/**
 * 收藏请求完成后使用服务端确认的状态和数量更新页面。
 */
async function toggleFavorite() {
    if (!isLoggedIn.value) return requestLogin('收藏')
    if (favoriteBusy.value) return
    favoriteBusy.value = true
    try {
        const res = await updateArticleFavorite(articleId.value, !article.value.isFavorited)
        if (res.success && res.data) {
            article.value.isFavorited = res.data.active
            article.value.favoriteNum = res.data.count
        }
    } catch (error) {
        if (!uni.getStorageSync('token')) authStore.clearSession()
        console.error('更新收藏失败:', error)
    } finally {
        favoriteBusy.value = false
    }
}

/**
 * 评论入口引导已登录用户直接查看讨论区。
 */
function openComments() {
    if (!isLoggedIn.value) return requestLogin('评论')
    uni.pageScrollTo({ selector: '#comment-section', duration: 300 })
}

/**
 * 评论发表或删除后同步文章显示的讨论总数。
 */
function updateCommentCount(delta) {
    article.value.commentNum = Math.max(0, Number(article.value.commentNum || 0) + delta)
}

/**
 * 切换到相邻文章并替换当前阅读页，避免上下篇持续堆积页面栈。
 */
function goToArticle(id) {
    uni.redirectTo({ url: `/pages/article/detail?id=${Number(id)}` })
}

/**
 * 打开当前分类的文章索引，继续按主题阅读。
 */
function goToCategoryArticles() {
    if (!article.value?.categoryId) return
    const { categoryId, categoryName } = article.value
    uni.navigateTo({
        url: `/pages/category/articles?id=${categoryId}&name=${encodeURIComponent(categoryName || '')}`
    })
}

/**
 * 打开文末标签的文章索引，继续探索相关内容。
 */
function goToTagArticles(tag) {
    uni.navigateTo({
        url: `/pages/tag/articles?id=${tag.id}&name=${encodeURIComponent(tag.name || '')}`
    })
}

/**
 * 在文章不存在时返回首页文章流。
 */
function goToHome() {
    uni.switchTab({ url: '/pages/index/index' })
}

onLoad((options) => {
    articleId.value = Number(options.id) || 0
    authStore.syncSession()
    lastToken = uni.getStorageSync('token') || ''
    if (articleId.value) loadArticle(articleId.value)
    else loading.value = false
})

onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
    authStore.syncSession()
    const token = uni.getStorageSync('token') || ''
    if (!article.value || token === lastToken) return
    lastToken = token
    loadArticle(articleId.value, true)
    commentsRef.value?.refresh()
})

onShareAppMessage(() => ({
    title: article.value?.title || '终端旁的碎语',
    path: `/pages/article/detail?id=${articleId.value}`
}))

onShareTimeline(() => ({
    title: article.value?.title || '终端旁的碎语',
    query: `id=${articleId.value}`
}))
</script>

<style lang="scss" scoped>
.page-article-detail { background: var(--beui-background); }
.article-content { padding: 0 28rpx; }
.article-header { padding: 28rpx 0 32rpx; }
.category-label {
    display: inline-flex;
    align-items: center;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--beui-accent-text);
    font-size: 24rpx;
    font-weight: 700;
    line-height: 1.4;
    text-align: left;
}
.article-title {
    display: block;
    margin-top: 12rpx;
    color: var(--beui-foreground);
    font-size: 48rpx;
    font-weight: 700;
    line-height: 1.28;
    overflow-wrap: anywhere;
}
.article-meta {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 16rpx;
    margin-top: 24rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
.source-badge { padding: 2rpx 10rpx; border: 1rpx solid var(--beui-border-strong); border-radius: 8rpx; }
.article-cover {
    display: block;
    width: 100%;
    margin-top: 28rpx;
    border-radius: 16rpx;
    background: var(--beui-card);
}
.summary-card {
    margin-bottom: 24rpx;
    padding: 24rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 16rpx;
    background: var(--beui-card);
}
.summary-toggle {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    width: 100%;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    background: transparent;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    line-height: 1.4;
}
.summary-title { color: var(--beui-foreground); font-size: 28rpx; font-weight: 600; }
.summary-content {
    display: block;
    margin-top: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 28rpx;
    line-height: 1.8;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}
.article-body { padding: 24rpx 16rpx; border: 1rpx solid var(--beui-border-strong); border-radius: 16rpx; }
.article-tags { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 28rpx; }
.tag-item {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: max(88rpx, 44px);
    max-width: 100%;
    margin: 0;
    padding: 12rpx 24rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    line-height: 1.4;
    overflow-wrap: anywhere;
}
.article-navigation {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16rpx;
    margin: 28rpx 0;
}
.nav-item {
    min-height: max(128rpx, 44px);
    margin: 0;
    padding: 24rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 24rpx;
    background: var(--beui-card);
    color: var(--beui-foreground);
    line-height: 1.5;
    text-align: left;
}
.nav-item.next { grid-column: 2; text-align: right; }
.nav-label { display: block; margin-bottom: 8rpx; color: var(--beui-muted-foreground); font-size: 22rpx; }
.nav-title { display: block; font-size: 26rpx; font-weight: 600; overflow-wrap: anywhere; }
.comment-anchor { padding-top: 28rpx; }
.interaction-spacer { height: calc(max(112rpx, 56px) + env(safe-area-inset-bottom)); }
.interaction-bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 70;
    display: flex;
    align-items: center;
    gap: 8rpx;
    min-height: calc(max(112rpx, 56px) + env(safe-area-inset-bottom));
    padding: 10rpx 20rpx calc(10rpx + env(safe-area-inset-bottom));
    border-top: 1rpx solid var(--beui-border-strong);
    background: var(--beui-header-bg);
    backdrop-filter: blur(16px);
    box-shadow: var(--beui-overlay-shadow);
}
.interaction-button {
    display: flex;
    flex: 1;
    align-items: center;
    justify-content: center;
    gap: 8rpx;
    min-width: 0;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 4rpx;
    border: 1rpx solid transparent;
    border-radius: 9999rpx;
    background: transparent;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    line-height: 1.2;
}
.interaction-icon { font-size: 36rpx; }
.interaction-copy {
    display: flex;
    flex-direction: column;
    gap: 4rpx;
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
.comment-icon { width: 28rpx; height: 24rpx; border: 2rpx solid currentColor; border-radius: 8rpx 8rpx 8rpx 0; }
.interaction-button[disabled] { opacity: 0.5; }
.interaction-button.like.active { color: var(--beui-like-rose); background: var(--beui-like-soft); }
.interaction-button.favorite.active {
    color: var(--beui-primary);
    border-color: var(--beui-primary-border);
    background: var(--beui-primary-soft);
}
</style>
