<template>
  <view class="page-shell page-search">
    <AppHeader variant="page" title="搜索" />

    <view class="search-intro">
      <text class="eyebrow">SEARCH NOTES</text>
      <text class="search-title">搜索文章</text>
      <view class="search-box">
        <image src="/static/icons/search-magnifier.png" class="search-icon" mode="aspectFit" />
        <input
          v-model="keyword"
          class="search-input"
          type="text"
          placeholder="输入标题、标签或关键词"
          confirm-type="search"
          focus
          @confirm="onSearch"
        />
        <text v-if="keyword" class="clear-button" @click="onClear">×</text>
      </view>
    </view>

    <view v-if="!keyword && searchHistory.length" class="history-section">
      <view class="section-head">
        <view>
          <text class="section-kicker">RECENT</text>
          <text class="section-title">最近搜索</text>
        </view>
        <text class="clear-history" @click="onClearHistory">清空</text>
      </view>
      <view class="history-tags">
        <view v-for="item in searchHistory" :key="item" class="history-tag" @click="onHistoryTag(item)">
          <text>{{ item }}</text>
        </view>
      </view>
    </view>

    <view v-if="keyword" class="result-section">
      <view class="result-head">
        <text>SEARCH RESULTS</text>
        <text>{{ searched ? `${total} 篇` : '按回车搜索' }}</text>
      </view>
      <view class="article-list">
        <ArticleCard
          v-for="(article, index) in articles"
          :key="article.id"
          :article="article"
          :index="index"
        />
      </view>
      <EmptyState v-if="!loading && searched && articles.length === 0" text="未找到相关文章" />
      <LoadMore
        v-if="searched && articles.length"
        :loading="loading"
        :finished="finished"
        finished-text="没有更多搜索结果"
        @load="loadMore"
      />
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getArticleSearchPageList } from '@/api/search'
import { getSearchHistory, setSearchHistory, clearSearchHistory } from '@/utils/storage'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const keyword = ref('')
const searched = ref(false)
const searchHistory = ref(getSearchHistory())
const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

async function searchArticles(isRefresh = false) {
  if (!keyword.value.trim() || loading.value) return
  if (isRefresh) {
    current.value = 1
    finished.value = false
    searched.value = false
  }
  if (finished.value) return

  loading.value = true
  try {
    const res = await getArticleSearchPageList({
      current: current.value,
      size: 10,
      word: keyword.value.trim()
    })
    if (res.success) {
      const newList = res.data || []
      total.value = res.total || 0
      articles.value = isRefresh ? newList : [...articles.value, ...newList]
      finished.value = articles.value.length >= total.value || newList.length < 10
      current.value++
      searched.value = true
    }
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

function onSearch() {
  const word = keyword.value.trim()
  if (!word) return
  setSearchHistory(word)
  searchHistory.value = getSearchHistory()
  searchArticles(true)
}

function onClear() {
  keyword.value = ''
  articles.value = []
  total.value = 0
  searched.value = false
}

function onHistoryTag(item) {
  keyword.value = item
  onSearch()
}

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

function loadMore() {
  searchArticles(false)
}

onReachBottom(loadMore)

watch(keyword, (value) => {
  if (!value.trim()) onClear()
})
</script>

<style scoped>
.search-intro {
  padding: 54rpx 40rpx 44rpx;
  border-bottom: 1rpx solid #dfe4e0;
}

.search-title {
  display: block;
  margin-top: 14rpx;
  color: #17201c;
  font-size: 48rpx;
  font-weight: 750;
}

.search-box {
  height: 94rpx;
  display: grid;
  grid-template-columns: 34rpx 1fr 40rpx;
  align-items: center;
  gap: 16rpx;
  margin-top: 32rpx;
  padding: 0 24rpx;
  border: 2rpx solid #17201c;
  border-radius: 12rpx;
  background: #ffffff;
}

.search-icon {
  width: 34rpx;
  height: 34rpx;
}

.search-input {
  width: 100%;
  height: 90rpx;
  color: #17201c;
  font-size: 26rpx;
}

.clear-button {
  color: #7f8984;
  font-size: 34rpx;
  text-align: center;
}

.history-section,
.result-section {
  padding: 52rpx 40rpx 0;
}

.clear-history {
  padding: 8rpx 0;
  color: #7f8984;
  font-size: 22rpx;
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
}

.history-tag {
  padding: 13rpx 20rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 10rpx;
  background: #ffffff;
  color: #4f5b55;
  font-size: 23rpx;
}

.result-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #17201c;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
}
</style>
