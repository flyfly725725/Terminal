<template>
  <view class="page-article-detail">
    <AppHeader variant="detail" title="文章阅读" />

    <view v-if="loading" class="loading-state">
      <view class="loading-spinner"></view>
      <text class="loading-label">正在打开文章</text>
    </view>

    <view v-else-if="article" class="article-content">
      <view class="article-header">
        <text v-if="article.categoryName" class="category-label" @click="goToCategoryArticles">
          {{ article.categoryName }}
        </text>
        <text class="article-title">{{ article.title }}</text>
        <text v-if="article.summary" class="article-summary">{{ article.summary }}</text>
        <view class="article-meta">
          <text>{{ formatDate(article.createTime) }}</text>
          <text v-if="article.readTime">{{ article.readTime }}</text>
          <text v-if="article.totalWords">{{ article.totalWords }} 字</text>
          <text>{{ article.readNum || 0 }} 阅读</text>
        </view>
      </view>

      <view class="article-body">
        <MarkdownRenderer :content="article.content" />
      </view>

      <view v-if="article.tags && article.tags.length" class="article-tags">
        <view v-for="tag in article.tags" :key="tag.id" class="tag-item" @click="goToTagArticles(tag)">
          <text># {{ tag.name }}</text>
        </view>
      </view>

      <view class="article-end">
        <text class="end-mark" decode>>_</text>
        <text>END OF NOTE</text>
      </view>

      <view v-if="article.preArticle || article.nextArticle" class="article-navigation">
        <view v-if="article.preArticle" class="nav-item" @click="goToArticle(article.preArticle.articleId)">
          <text class="nav-label">PREVIOUS</text>
          <text class="nav-title">← {{ article.preArticle.articleTitle }}</text>
        </view>
        <view v-if="article.nextArticle" class="nav-item next" @click="goToArticle(article.nextArticle.articleId)">
          <text class="nav-label">NEXT</text>
          <text class="nav-title">{{ article.nextArticle.articleTitle }} →</text>
        </view>
      </view>
      <view class="safe-area-bottom"></view>
    </view>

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
import AppHeader from '@/components/AppHeader.vue'

const article = ref(null)
const loading = ref(true)

async function loadArticle(id) {
  loading.value = true
  try {
    const res = await getArticleDetail(id)
    if (res.success && res.data) {
      article.value = res.data
    }
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

function goToArticle(id) {
  uni.redirectTo({ url: `/pages/article/detail?id=${Number(id)}` })
}

function goToCategoryArticles() {
  if (!article.value?.categoryId) return
  uni.navigateTo({
    url: `/pages/category/articles?id=${article.value.categoryId}&name=${encodeURIComponent(article.value.categoryName || '')}`
  })
}

function goToTagArticles(tag) {
  uni.navigateTo({
    url: `/pages/tag/articles?id=${tag.id}&name=${encodeURIComponent(tag.name || '')}`
  })
}

function goToHome() {
  uni.switchTab({ url: '/pages/index/index' })
}

onLoad((options) => {
  if (options.id) loadArticle(Number(options.id))
  else loading.value = false
})

onShareAppMessage(() => ({
  title: article.value?.title || '终端旁的碎语',
  path: `/pages/article/detail?id=${article.value?.id}`
}))

onShareTimeline(() => ({
  title: article.value?.title || '终端旁的碎语',
  query: `id=${article.value?.id}`
}))
</script>

<style scoped>
.page-article-detail {
  min-height: 100vh;
  background: #f7f8f6;
}

.article-header {
  padding: 58rpx 40rpx 46rpx;
}

.category-label {
  display: inline-flex;
  width: fit-content;
  padding: 6rpx 12rpx;
  border-radius: 6rpx;
  background: #e6f6ef;
  color: #087451;
  font-size: 20rpx;
  font-weight: 650;
}

.article-title {
  display: block;
  margin-top: 24rpx;
  color: #17201c;
  font-size: 52rpx;
  font-weight: 760;
  line-height: 1.42;
}

.article-summary {
  display: block;
  margin-top: 22rpx;
  color: #4f5b55;
  font-size: 27rpx;
  line-height: 1.75;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18rpx;
  margin-top: 28rpx;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
}

.article-body {
  padding: 54rpx 40rpx 0;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
  margin: 54rpx 40rpx 0;
  padding-top: 34rpx;
  border-top: 1rpx solid #dfe4e0;
}

.tag-item {
  padding: 10rpx 16rpx;
  border: 1rpx solid #b9dfd0;
  border-radius: 8rpx;
  background: #e6f6ef;
  color: #087451;
  font-size: 21rpx;
}

.article-end {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 76rpx 40rpx 58rpx;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 16rpx;
}

.end-mark {
  color: #087451;
  font-size: 32rpx;
  font-weight: 700;
}

.article-navigation {
  padding: 0 40rpx;
  border-top: 1rpx solid #dfe4e0;
}

.nav-item {
  padding: 34rpx 0;
  border-bottom: 1rpx solid #dfe4e0;
}

.nav-item.next {
  text-align: right;
}

.nav-label {
  display: block;
  margin-bottom: 10rpx;
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 17rpx;
  font-weight: 650;
}

.nav-title {
  display: -webkit-box;
  overflow: hidden;
  color: #17201c;
  font-size: 26rpx;
  line-height: 1.55;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.safe-area-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}
</style>
