<template>
  <view class="page-index">
    <!-- 博客信息头部 -->
    <view class="blog-header">
      <view class="blog-info">
        <image
          :src="blogSettings.avatar || '/static/images/default-avatar.png'"
          class="blog-avatar"
          mode="aspectFill"
        />
        <view class="blog-text">
          <text class="blog-name">{{ blogSettings.name }}</text>
          <text class="blog-desc">{{ blogSettings.description }}</text>
        </view>
      </view>
      <!-- 统计信息 -->
      <view class="statistics">
        <view class="stat-item">
          <text class="stat-value">{{ statistics.articleTotalCount || 0 }}</text>
          <text class="stat-label">文章</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ statistics.categoryTotalCount || 0 }}</text>
          <text class="stat-label">分类</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ statistics.tagTotalCount || 0 }}</text>
          <text class="stat-label">标签</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ statistics.pvTotalCount || 0 }}</text>
          <text class="stat-label">访问</text>
        </view>
      </view>
    </view>

    <!-- 搜索栏 -->
    <view class="search-section" @click="goToSearch">
      <view class="search-bar">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜索文章...</text>
      </view>
    </view>

    <!-- 公告 -->
    <view v-if="blogSettings.notice" class="notice-section">
      <view class="notice-card">
        <text class="notice-icon">📢</text>
        <text class="notice-text">{{ blogSettings.notice }}</text>
      </view>
    </view>

    <!-- 最新文章 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">最新文章</text>
        <view class="section-more" @click="goToArticleList">
          <text class="more-text">查看更多</text>
          <text class="more-arrow">›</text>
        </view>
      </view>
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
        @load="loadMore"
      />
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { getArticlePageList } from '@/api/article'
import { getStatisticsInfo } from '@/api/statistics'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'

const blogSettingsStore = useBlogSettingsStore()
const blogSettings = computed(() => blogSettingsStore.settings)

// 文章列表
const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

// 统计信息
const statistics = ref({
  articleTotalCount: 0,
  categoryTotalCount: 0,
  tagTotalCount: 0,
  pvTotalCount: 0
})

// 加载文章列表
async function loadArticles(isRefresh = false) {
  if (loading.value) return

  if (isRefresh) {
    current.value = 1
    finished.value = false
  }

  if (finished.value) return

  loading.value = true

  try {
    const res = await getArticlePageList({
      current: current.value,
      size: 10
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
    }
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载统计信息
async function loadStatistics() {
  try {
    const res = await getStatisticsInfo()
    if (res.success && res.data) {
      statistics.value = {
        ...statistics.value,
        ...res.data
      }
    }
  } catch (error) {
    console.error('加载统计信息失败:', error)
  }
}

// 加载更多
function loadMore() {
  loadArticles(false)
}

// 跳转到搜索页面
function goToSearch() {
  uni.navigateTo({
    url: '/pages/search/index'
  })
}

// 跳转到文章列表
function goToArticleList() {
  uni.navigateTo({
    url: '/pages/article/list'
  })
}

// 下拉刷新
onPullDownRefresh(async () => {
  await Promise.all([
    loadArticles(true),
    loadStatistics(),
    blogSettingsStore.getBlogSettings()
  ])
  uni.stopPullDownRefresh()
})

// 上拉加载更多
onReachBottom(() => {
  loadMore()
})

onMounted(() => {
  loadArticles()
  loadStatistics()
})
</script>

<style  scoped>


.page-index {
  min-height: 100vh;
  background: #fafafa;
}

.blog-header {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  padding: 60rpx 32rpx;
}

.blog-info {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 32rpx;
}

.blog-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.3);
}

.blog-text {
  flex: 1;
}

.blog-name {
  font-size: 36rpx;
  font-weight: 600;
  color: #fff;
  display: block;
}

.blog-desc {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 8rpx;
  display: block;
}

.statistics {
  display: flex;
  justify-content: space-around;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12rpx;
  padding: 24rpx 0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.stat-value {
  font-size: 36rpx;
  font-weight: 700;
  color: #fff;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
}

.stat-label {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.8);
}

.search-section {
  padding: 24rpx 32rpx;
  margin-top: -20rpx;
}

.search-bar {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 9999rpx;
  padding: 16rpx 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}

.search-placeholder {
  font-size: 28rpx;
  color: #888;
}

.notice-section {
  padding: 0 32rpx;
  margin-bottom: 24rpx;
}

.notice-card {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: #fff7e6;
  border: 1rpx solid #ffe7ba;
  border-radius: 12rpx;
  padding: 16rpx 24rpx;
}

.notice-icon {
  font-size: 32rpx;
}

.notice-text {
  font-size: 24rpx;
  color: #fa8c16;
  flex: 1;
}

.section {
  padding: 0 32rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.section-more {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.more-text {
  font-size: 24rpx;
  color: #888;
}

.more-arrow {
  font-size: 32rpx;
  color: #bbb;
}

.article-list {
  background: #fff;
  border-radius: 12rpx;
  padding: 0 24rpx;
  margin-bottom: 24rpx;
}
</style>
