<template>
  <view class="page-search">
    <!-- 搜索栏 -->
    <view class="search-header">
      <view class="search-input-wrapper">
        <text class="search-icon">🔍</text>
        <input
          class="search-input"
          type="text"
          v-model="keyword"
          placeholder="搜索文章..."
          confirm-type="search"
          focus
          @confirm="onSearch"
        />
        <view
          v-if="keyword"
          class="clear-btn"
          @click="onClear"
        >
          <text class="clear-icon">✕</text>
        </view>
      </view>
      <view class="cancel-btn" @click="onCancel">
        <text class="cancel-text">取消</text>
      </view>
    </view>

    <!-- 搜索历史 -->
    <view v-if="!keyword && searchHistory.length > 0" class="history-section">
      <view class="section-header">
        <text class="section-title">搜索历史</text>
        <view class="clear-history" @click="onClearHistory">
          <text class="clear-text">清空</text>
        </view>
      </view>
      <view class="history-tags">
        <view
          v-for="(item, index) in searchHistory"
          :key="index"
          class="history-tag"
          @click="onHistoryTag(item)"
        >
          <text class="tag-text">{{ item }}</text>
        </view>
      </view>
    </view>

    <!-- 搜索结果 -->
    <view v-if="keyword" class="result-section">
      <view class="article-list">
        <ArticleCard
          v-for="article in articles"
          :key="article.id"
          :article="article"
        />
      </view>

      <LoadMore
        :loading="loading"
        :finished="finished"
        finished-text="没有更多文章了"
        @load="loadMore"
      />

      <EmptyState
        v-if="!loading && articles.length === 0 && searched"
        text="未找到相关文章"
      />
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getArticleSearchPageList } from '@/api/search'
import {
  getSearchHistory,
  setSearchHistory,
  clearSearchHistory
} from '@/utils/storage'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'

const keyword = ref('')
const searched = ref(false)
const searchHistory = ref(getSearchHistory())

const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

async function searchArticles(isRefresh = false) {
  if (!keyword.value.trim()) return
  if (loading.value) return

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

      if (isRefresh) {
        articles.value = newList
      } else {
        articles.value = [...articles.value, ...newList]
      }

      if (articles.value.length >= total.value || newList.length < 10) {
        finished.value = true
      }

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
  if (!keyword.value.trim()) return
  setSearchHistory(keyword.value.trim())
  searchHistory.value = getSearchHistory()
  searchArticles(true)
}

function onClear() {
  keyword.value = ''
  articles.value = []
  searched.value = false
}

function onCancel() {
  uni.navigateBack()
}

function onHistoryTag(item) {
  keyword.value = item
  onSearch()
}

function onClearHistory() {
  uni.showModal({
    title: '提示',
    content: '确定要清空搜索历史吗？',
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

onReachBottom(() => {
  loadMore()
})

watch(keyword, (newVal) => {
  if (!newVal.trim()) {
    articles.value = []
    searched.value = false
  }
})
</script>

<style  scoped>


.page-search {
  min-height: 100vh;
  background: #fafafa;
}

.search-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 24rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.search-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 9999rpx;
  padding: 0 24rpx;
  height: 72rpx;
}

.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #1a1a1a;
  height: 72rpx;
  line-height: 72rpx;
}

.clear-btn {
  padding: 8rpx;
}

.clear-icon {
  font-size: 28rpx;
  color: #888;
}

.cancel-btn {
  padding: 8rpx 12rpx;
}

.cancel-text {
  font-size: 28rpx;
  color: #10b981;
}

.history-section {
  padding: 32rpx;
  background: #fff;
  margin-top: 24rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.clear-text {
  font-size: 24rpx;
  color: #888;
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.history-tag {
  background: #f5f5f5;
  padding: 8rpx 24rpx;
  border-radius: 9999rpx;
}

.tag-text {
  font-size: 24rpx;
  color: #555;
}

.result-section {
  padding: 24rpx;
}
</style>
