<template>
    <view class="page-shell page-search" :class="themeStore.themeClass">
        <AppHeader variant="page" title="搜索" />
        <view class="search-content">
            <SearchBar v-model="keyword" placeholder="搜索文章标题或内容..." :show-cancel="false"
                    :focus="true" @search="handleSearch" />
            <view v-if="!keyword.trim() && searchHistory.length" class="history-card">
                <view class="history-head">
                    <text class="history-title">最近搜索</text>
                    <button class="clear-history" @click="onClearHistory">清空历史</button>
                </view>
                <view class="history-tags">
                    <button v-for="item in searchHistory" :key="item" class="history-tag" @click="onHistoryTag(item)">
                        {{ item }}
                    </button>
                </view>
            </view>
            <view v-if="keyword.trim()" class="result-section">
                <text class="result-head tabular-nums">{{ searched ? '搜索结果 · ' + total + ' 篇' : '输入关键词后回车搜索' }}</text>
                <view class="article-list">
                    <ArticleCard v-for="(article, index) in articles" :key="article.id"
                            :article="article" :index="index" />
                </view>
                <EmptyState v-if="!loading && searched && !articles.length" text="未找到相关文章" />
                <LoadMore v-if="loading || (searched && articles.length)" :loading="loading" :finished="finished"
                        finished-text="没有更多搜索结果" @load="loadMore" />
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { onReachBottom, onShow, onUnload } from '@dcloudio/uni-app'
import { getArticleSearchPageList } from '@/api/search'
import { getSearchHistory, setSearchHistory, clearSearchHistory } from '@/utils/storage'
import { useThemeStore } from '@/stores/theme'
import ArticleCard from '@/components/ArticleCard.vue'
import SearchBar from '@/components/SearchBar.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const keyword = ref('')
const searched = ref(false)
const searchHistory = ref(getSearchHistory())
const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)
const submittedKeyword = ref('')
let requestSequence = 0

/**
 * 按已提交关键词读取分页，忽略清空或切换搜索前的旧响应。
 */
async function searchArticles(isRefresh = false) {
    const word = isRefresh ? keyword.value.trim() : submittedKeyword.value
    if (!word || (!isRefresh && (loading.value || finished.value))) return
    const sequence = ++requestSequence
    const page = isRefresh ? 1 : current.value
    if (isRefresh) {
        submittedKeyword.value = word
        articles.value = []
        total.value = 0
        current.value = 1
        finished.value = false
        searched.value = false
    }
    loading.value = true
    try {
        const res = await getArticleSearchPageList({ current: page, size: 10, word })
        if (sequence !== requestSequence) return
        if (res.success) {
            const newList = res.data || []
            total.value = Number(res.total || 0)
            articles.value = isRefresh ? newList : [...articles.value, ...newList]
            finished.value = res.pages != null ? page >= Number(res.pages)
                    : articles.value.length >= total.value || newList.length < 10
            current.value = page + 1
            searched.value = true
        }
    } catch (error) {
        if (sequence === requestSequence) console.error('搜索失败:', error)
    } finally {
        if (sequence === requestSequence) loading.value = false
    }
}

/**
 * 保存有效搜索历史并开始新的关键词查询，空关键词恢复历史面板。
 */
function handleSearch() {
    const word = keyword.value.trim()
    if (!word) {
        onClear()
        return
    }
    setSearchHistory(word)
    searchHistory.value = getSearchHistory()
    searchArticles(true)
}

/**
 * 清除结果与分页并使在途响应失效，避免清空后重新出现旧结果。
 */
function onClear() {
    ++requestSequence
    articles.value = []
    total.value = 0
    current.value = 1
    submittedKeyword.value = ''
    searched.value = false
    finished.value = false
    loading.value = false
}

/**
 * 将历史词回填输入框并沿用相同的搜索与历史记录流程。
 */
function onHistoryTag(item) {
    keyword.value = item
    handleSearch()
}

/**
 * 经用户确认后清除本地搜索历史，不影响文章数据。
 */
function onClearHistory() {
    uni.showModal({
        title: '清空搜索历史',
        content: '此操作不会影响文章数据。',
        success: (res) => {
            if (res.confirm) {
                clearSearchHistory()
                searchHistory.value = []
            }
        }
    })
}

/**
 * 仅在输入与已提交条件一致时追加下一页搜索结果。
 */
function loadMore() {
    if (keyword.value.trim() === submittedKeyword.value) searchArticles()
}

onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
onReachBottom(loadMore)
onUnload(() => { ++requestSequence })

watch(keyword, () => {
    onClear()
}, { flush: 'sync' })
</script>

<style lang="scss" scoped>
.search-content {
    padding: 24rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
}
.history-card {
    margin-top: 24rpx;
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.history-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    margin-bottom: 16rpx;
}
.history-title {
    color: var(--beui-foreground);
    font-size: 30rpx;
    font-weight: 600;
}
.clear-history, .history-tag {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 44px;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 12rpx 24rpx;
    border-radius: 9999rpx;
    font-size: 24rpx;
    line-height: 1.5;
}
.clear-history {
    flex: 0 0 auto;
    border: 0;
    background: transparent;
    color: var(--beui-muted-foreground);
}
.history-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
}
.history-tag {
    max-width: 100%;
    border: 1rpx solid var(--beui-border);
    background: var(--beui-card);
    color: var(--beui-foreground);
    overflow-wrap: anywhere;
}
.history-tag:active, .clear-history:active {
    background: var(--beui-primary-soft);
}
.result-section {
    margin-top: 32rpx;
}
.result-head {
    display: block;
    margin-bottom: 24rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.article-list {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}
</style>
