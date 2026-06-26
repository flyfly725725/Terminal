<template>
  <view class="page-article-detail">
    <!-- 加载中 -->
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>

    <!-- 文章内容 -->
    <view v-else-if="article" class="article-content">
      <!-- 文章头部 -->
      <view class="article-header">
        <text class="article-title">{{ article.title }}</text>
        <view class="article-meta">
          <text class="meta-date">{{ formatDate(article.createTime) }}</text>
          <text class="meta-dot">·</text>
          <text class="meta-views">{{ article.readNum || 0 }} 阅读</text>
        </view>
        <view class="article-tags" v-if="article.tags && article.tags.length">
          <view
            v-for="tag in article.tags"
            :key="tag.id"
            class="tag-item"
            @click="goToTagArticles(tag)"
          >
            <text class="tag-text"># {{ tag.name }}</text>
          </view>
        </view>
      </view>

      <!-- 文章正文 -->
      <view class="article-body">
        <MarkdownRenderer :content="article.content" />
      </view>

      <!-- 上下篇导航 -->
      <view class="article-navigation">
        <view
          v-if="article.preArticle"
          class="nav-item"
          @click="goToArticle(article.preArticle.articleId)"
        >
          <text class="nav-label">← 上一篇</text>
          <text class="nav-title">{{ article.preArticle.articleTitle }}</text>
        </view>
        <view
          v-if="article.nextArticle"
          class="nav-item next"
          @click="goToArticle(article.nextArticle.articleId)"
        >
          <text class="nav-label">下一篇 →</text>
          <text class="nav-title">{{ article.nextArticle.articleTitle }}</text>
        </view>
      </view>

      <!-- 底部安全区域占位 -->
      <view class="safe-area-bottom"></view>
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-else
      text="文章不存在"
      :show-button="true"
      button-text="返回首页"
      @action="goToHome"
    />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { getArticleDetail } from '@/api/article'
import { formatDate } from '@/utils/format'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'

const article = ref(null)
const loading = ref(true)

async function loadArticle(id) {
  loading.value = true
  try {
    const res = await getArticleDetail(id)
    if (res.success) {
      article.value = res.data
      uni.setNavigationBarTitle({
        title: res.data.title || '文章详情'
      })
    }
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

function goToArticle(id) {
  uni.redirectTo({
    url: `/pages/article/detail?id=${Number(id)}`
  })
}

function goToTagArticles(tag) {
  uni.navigateTo({
    url: `/pages/tag/articles?id=${tag.id}&name=${tag.name}`
  })
}

function goToHome() {
  uni.switchTab({
    url: '/pages/index/index'
  })
}

onLoad((options) => {
  if (options.id) {
    loadArticle(Number(options.id))
  }
})

onShareAppMessage(() => {
  return {
    title: article.value?.title || '终端旁的碎语',
    path: `/pages/article/detail?id=${article.value?.id}`
  }
})

onShareTimeline(() => {
  return {
    title: article.value?.title || '终端旁的碎语',
    query: `id=${article.value?.id}`
  }
})
</script>

<style scoped>
.page-article-detail {
  min-height: 100vh;
  background: #fff;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.loading-spinner {
  width: 48rpx;
  height: 48rpx;
  border: 4rpx solid #f0f0f0;
  border-top-color: #10b981;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-text {
  font-size: 28rpx;
  color: #888;
  margin-top: 24rpx;
}

.article-header {
  padding: 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.article-title {
  font-size: 44rpx;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.4;
  display: block;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-top: 16rpx;
}

.meta-date {
  font-size: 24rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
}

.meta-dot {
  color: #bbb;
}

.meta-views {
  font-size: 24rpx;
  color: #888;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 16rpx;
}

.tag-item {
  background: #f0fdf4;
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
}

.tag-text {
  font-size: 22rpx;
  color: #16a34a;
}

.article-body {
  padding: 32rpx;
}

.article-navigation {
  padding: 32rpx;
  border-top: 1rpx solid #f0f0f0;
}

.nav-item {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.nav-item:last-child {
  border-bottom: none;
}

.nav-item.next {
  text-align: right;
}

.nav-label {
  font-size: 22rpx;
  color: #888;
  display: block;
  margin-bottom: 8rpx;
}

.nav-title {
  font-size: 28rpx;
  color: #1a1a1a;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.safe-area-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}
</style>
