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

      <view class="interaction-bar">
        <button class="interaction-button like" :class="{ active: article.isLiked }" type="button"
          :disabled="likeBusy" @click="toggleLike">
          <text class="interaction-icon">{{ article.isLiked ? '♥' : '♡' }}</text>
          <text>点赞</text>
          <text class="interaction-count">{{ article.likeNum || 0 }}</text>
        </button>
        <button class="interaction-button favorite" :class="{ active: article.isFavorited }" type="button"
          :disabled="favoriteBusy" @click="toggleFavorite">
          <text class="interaction-icon">{{ article.isFavorited ? '★' : '☆' }}</text>
          <text>收藏</text>
          <text class="interaction-count">{{ article.favoriteNum || 0 }}</text>
        </button>
        <button class="interaction-button comments" type="button" @click="openComments">
          <text class="interaction-icon">▤</text>
          <text>评论</text>
          <text class="interaction-count">{{ article.commentNum || 0 }}</text>
        </button>
      </view>

      <ArticleComments
        ref="commentsRef"
        :article-id="articleId"
        :comment-count="Number(article.commentNum || 0)"
        :is-logged-in="isLoggedIn"
        @count-change="updateCommentCount"
        @login-required="requestLogin"
      />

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
import { computed, ref } from 'vue'
import { onLoad, onShareAppMessage, onShareTimeline, onShow } from '@dcloudio/uni-app'
import { getArticleDetail } from '@/api/article'
import { updateArticleFavorite, updateArticleLike } from '@/api/interaction'
import { formatDate } from '@/utils/format'
import { useAuthStore } from '@/stores/auth'
import ArticleComments from '@/components/ArticleComments.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const article = ref(null)
const articleId = ref(0)
const loading = ref(true)
const likeBusy = ref(false)
const favoriteBusy = ref(false)
const commentsRef = ref(null)
const authStore = useAuthStore()
const isLoggedIn = computed(() => authStore.isLoggedIn)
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
    article.value.isLiked = res.data.active
    article.value.likeNum = res.data.count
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
    article.value.isFavorited = res.data.active
    article.value.favoriteNum = res.data.count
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
  articleId.value = Number(options.id) || 0
  authStore.syncSession()
  lastToken = uni.getStorageSync('token') || ''
  if (articleId.value) loadArticle(articleId.value)
  else loading.value = false
})

onShow(() => {
  authStore.syncSession()
  const token = uni.getStorageSync('token') || ''
  if (!article.value || token === lastToken) return
  lastToken = token
  loadArticle(articleId.value, true)
  commentsRef.value?.refresh()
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

.interaction-bar {
  display: flex;
  gap: 12rpx;
  margin: 0 40rpx 42rpx;
  padding: 24rpx 0;
  border-top: 1rpx solid #dfe4e0;
  border-bottom: 1rpx solid #dfe4e0;
}

.interaction-button {
  min-width: 0;
  height: 88rpx;
  min-height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 7rpx;
  flex: 1;
  margin: 0;
  padding: 0 6rpx;
  border-radius: 6rpx;
  background: #eef2ee;
  color: #4f5b55;
  font-size: 22rpx;
  line-height: 1;
}

.interaction-button[disabled] { opacity: 0.6; }
.interaction-button.like.active { background: #f9e9e5; color: #b84c36; }
.interaction-button.favorite.active { background: #f8efd9; color: #94600d; }
.interaction-button.comments { background: #e8f0f7; color: #35658f; }
.interaction-icon { font-size: 34rpx; line-height: 1; }
.interaction-count { font-size: 20rpx; }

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
