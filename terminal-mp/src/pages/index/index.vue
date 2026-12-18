<template>
    <page-meta :page-style="themeStore.pageStyle" />
    <view class="page-shell page-index" :class="themeStore.themeClass">
        <AppHeader variant="brand" />
        <view class="tab-page-content" :class="contentEntryClass">
            <scroll-view class="quick-scroll" scroll-x :show-scrollbar="false" aria-label="扩展栏目">
                <view class="quick-links">
                    <button v-for="item in quickLinks" :key="item.url" class="quick-link" @click="openColumn(item.url)">
                        {{ item.label }}
                    </button>
                </view>
            </scroll-view>
            <view class="article-section">
                <view class="article-feed">
                    <ArticleCard v-for="(article, index) in articles" :key="article.id"
                            :article="article" :index="index" />
                </view>
                <view v-if="loading && !articles.length" class="feed-loading">
                    <view class="feed-spinner" /><text>正在加载文章</text>
                </view>
                <EmptyState v-else-if="loadError && !articles.length" :text="loadError" show-button
                        button-text="重试" @action="retryLoad" />
                <EmptyState v-else-if="!loading && !articles.length" text="还没有发布文章" />
                <view v-else-if="loadError" class="feed-error">
                    <text>{{ loadError }}</text><button class="retry-button" @click="retryLoad">重试</button>
                </view>
                <LoadMore v-else :loading="loading" :finished="finished" @load="loadMore" />
            </view>
        </view>
        <CustomTabBar current="/pages/index/index" />
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { useThemeStore } from '@/stores/theme'
import { useTabPageTransition } from '@/composables/useTabPageTransition'
import { getArticlePageList } from '@/api/article'
import ArticleCard from '@/components/ArticleCard.vue'
import AppHeader from '@/components/AppHeader.vue'
import CustomTabBar from '@/components/CustomTabBar.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadMore from '@/components/LoadMore.vue'
import { trackTab } from '@/utils/tab'

const themeStore = useThemeStore()
const { contentEntryClass } = useTabPageTransition('/pages/index/index')
const articles = ref([])
const current = ref(1)
const loading = ref(false)
const finished = ref(false)
const loadError = ref('')
let failedRefresh = false
const quickLinks = [
    { label: '归档', url: '/pages/archive/list' },
    { label: '知识库', url: '/pages/wiki/list' },
    { label: '碎记', url: '/pages/memory/list' },
    { label: '友链', url: '/pages/friendlink/list' }
]

onShow(() => {
    trackTab('/pages/index/index')
    themeStore.applySystemTheme(themeStore.mode)
    if (articles.value.length === 0) loadArticles(true)
})

/**
 * 读取首页文章分页，成功后再替换刷新结果，失败时保留已读列表和可重试页码。
 */
async function loadArticles(isRefresh = false) {
    if (loading.value || (!isRefresh && finished.value)) return
    const page = isRefresh ? 1 : current.value
    failedRefresh = isRefresh
    loading.value = true
    loadError.value = ''
    try {
        const res = await getArticlePageList({ current: page, size: 10 })
        if (!res.success) throw new Error('文章加载失败，请重试')
        const newList = res.data || []
        articles.value = isRefresh ? newList : [...articles.value, ...newList]
        finished.value = res.pages !== undefined ? page >= Number(res.pages)
                : articles.value.length >= Number(res.total || 0) || newList.length < 10
        if (newList.length === 0) finished.value = true
        current.value = page + 1
    } catch (error) {
        loadError.value = '文章加载失败，请重试'
        console.error('加载文章失败:', error)
    } finally {
        loading.value = false
    }
}

/**
 * 在已有文章后追加下一页，加载失败后等待用户主动重试。
 */
function loadMore() {
    if (!loadError.value) return loadArticles(false)
}

/**
 * 重新请求失败的首屏或分页，不清空已有文章。
 */
function retryLoad() {
    return loadArticles(failedRefresh || articles.value.length === 0)
}

/**
 * 打开与 PC 前台一致的扩展栏目，并保留首页阅读位置。
 */
function openColumn(url) {
    uni.navigateTo({ url })
}

onPullDownRefresh(async () => {
    try {
        await loadArticles(true)
    } finally {
        uni.stopPullDownRefresh()
    }
})
onReachBottom(loadMore)
</script>

<style lang="scss" scoped>
.quick-scroll {
    width: 100%;
    white-space: nowrap;
}
.quick-links {
    display: flex;
    gap: 12rpx;
    width: max-content;
    padding: 24rpx 28rpx;
}
.quick-link, .retry-button {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: 0 0 auto;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    line-height: 1.4;
}
.quick-link:active, .retry-button:active {
    border-color: var(--beui-border-strong);
    color: var(--beui-foreground);
}
.article-section {
    padding: 0 28rpx 24rpx;
}
.article-feed {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}
.feed-loading {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16rpx;
    padding: 120rpx 0;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.feed-spinner {
    width: 36rpx;
    height: 36rpx;
    border: 3rpx solid var(--beui-border-strong);
    border-top-color: var(--beui-primary);
    border-radius: 50%;
    animation: feed-spin 0.8s linear infinite;
}
.feed-error {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: center;
    gap: 16rpx;
    padding: 28rpx 0;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
@keyframes feed-spin {
    to {
        transform: rotate(360deg);
    }
}
</style>
