<template>
    <view class="page-shell page-category-articles" :class="themeStore.themeClass">
        <AppHeader variant="page" :title="listName" />
        <view class="page-intro">
            <text class="page-title">{{ listName }}</text>
            <text class="page-subtitle">共 {{ total }} 篇文章。</text>
        </view>
        <view class="article-section">
            <view class="article-list">
                <ArticleCard v-for="(article, index) in articles" :key="article.id" :article="article"
                        :index="index" :show-summary="false" />
            </view>
            <EmptyState v-if="loadError && !articles.length" :text="loadError" show-button
                    button-text="重试" @action="retryLoad" />
            <EmptyState v-else-if="!loading && !articles.length" text="该分类下暂无文章" />
            <view v-else-if="loadError" class="error-state">
                <text>{{ loadError }}</text><button class="retry-button" @click="retryLoad">重试</button>
            </view>
            <LoadMore v-else :loading="loading" :finished="finished" @load="loadMore" />
        </view>
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { getCategoryArticlePageList } from '@/api/category'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()
const listId = ref('')
const listName = ref('分类文章')
const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)
const loadError = ref('')
let failedRefresh = false

onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})

/**
 * 分页读取分类文章，刷新成功后替换列表，失败时保留原内容及待重试页码。
 */
async function loadArticles(isRefresh = false) {
    if (loading.value || !listId.value || (!isRefresh && finished.value)) return
    const page = isRefresh ? 1 : current.value
    failedRefresh = isRefresh
    loading.value = true
    loadError.value = ''
    try {
        const res = await getCategoryArticlePageList({ current: page, size: 10, id: listId.value })
        if (!res.success) throw new Error('文章加载失败')
        const newList = res.data || []
        articles.value = isRefresh ? newList : [...articles.value, ...newList]
        total.value = Number(res.total ?? articles.value.length)
        finished.value = res.pages !== undefined ? page >= Number(res.pages)
                : (res.total !== undefined && articles.value.length >= total.value) || newList.length < 10
        if (!newList.length) finished.value = true
        current.value = page + 1
    } catch (error) {
        loadError.value = '文章加载失败，请重试'
        console.error('加载文章失败:', error)
    } finally {
        loading.value = false
    }
}

/**
 * 滚动到底部时追加下一页，失败后等待用户主动重试。
 */
function loadMore() {
    if (!loadError.value) return loadArticles(false)
}

/**
 * 重试失败的刷新或分页请求，不跳过尚未成功读取的页码。
 */
function retryLoad() {
    return loadArticles(failedRefresh || !articles.value.length)
}

onLoad((options) => {
    listId.value = options.id || options.categoryId || options.category_id || ''
    listName.value = options.name ? decodeURIComponent(options.name) : '分类文章'
    if (!listId.value) {
        uni.showToast({ title: '分类 ID 为空', icon: 'none' })
        return
    }
    loadArticles()
})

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
.page-intro {
    padding: 36rpx 28rpx 28rpx;
    border: 0;
    background: var(--page-bg);
}
.page-title {
    display: block;
    margin: 0;
    color: var(--beui-foreground);
    font-size: 48rpx;
    font-weight: 600;
    line-height: 1.3;
    overflow-wrap: anywhere;
}
.page-subtitle {
    margin-top: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    font-variant-numeric: tabular-nums;
}
.article-section { padding: 0 28rpx calc(40rpx + env(safe-area-inset-bottom)); }
.article-list { display: flex; flex-direction: column; gap: 16rpx; }
.error-state {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: center;
    gap: 16rpx;
    padding-top: 28rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.retry-button {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0 28rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-foreground);
    font-size: 24rpx;
    line-height: 1.4;
}
</style>
