<template>
  <view class="page-shell page-index">
    <AppHeader />

    <view class="home-intro">
      <view class="intro-copy">
        <text class="eyebrow">{{ todayLabel }} · 今日阅读</text>
        <view class="home-title">
          <text>在代码之外，</text>
          <text>记录值得停留的想法。</text>
        </view>
      </view>
      <text class="issue-number">NO.{{ statistics.articleTotalCount || '00' }}</text>
    </view>

    <view v-if="featuredArticle" class="featured-section">
      <ArticleCard :article="featuredArticle" :featured="true" />
    </view>
    <view v-else class="featured-status">
      <view class="status-visual">
        <view class="status-terminal">
          <view class="status-dots"><text></text><text></text><text></text></view>
          <view class="status-line short"></view>
          <view class="status-line"></view>
          <view class="status-line medium"></view>
          <view class="status-cursor"></view>
        </view>
        <text class="status-index">01</text>
      </view>
      <view class="status-copy">
        <text class="status-kicker">{{ loading ? 'LOADING · 本周精选' : '本周精选' }}</text>
        <text class="status-title">{{ loading ? '正在读取最新文章' : '暂时没有可展示的文章' }}</text>
        <text class="status-summary">
          {{ loading ? '内容加载完成后会在这里呈现。' : '新的记录正在准备中，稍后再来看看。' }}
        </text>
      </view>
    </view>

    <view class="notice-strip">
      <text class="notice-label">NOTICE</text>
      <text class="notice-text">{{ blogSettings.notice || '内容正在持续更新，欢迎常来看看。' }}</text>
      <text class="notice-arrow">↗</text>
    </view>

    <view class="latest-section">
      <view class="section-head">
        <view>
          <text class="section-kicker">LATEST</text>
          <text class="section-title">最近更新</text>
        </view>
        <view class="section-action" @click="goToArticleList">
          <text>全部文章</text>
          <text class="section-arrow">→</text>
        </view>
      </view>

      <view class="article-feed">
        <ArticleCard
          v-for="(article, index) in recentArticles"
          :key="article.id"
          :article="article"
          :index="index + 1"
        />
      </view>

      <EmptyState v-if="!loading && articles.length === 0" text="还没有发布文章" />
      <LoadMore
        v-else
        :loading="loading"
        :finished="finished"
        finished-text="本次阅读到这里"
        @load="loadMore"
      />
    </view>

    <view class="quote-band">
      <text class="quote-mark">“</text>
      <text class="quote-text">{{ blogSettings.description || '写清楚问题，也保留一点不确定。' }}</text>
      <text class="quote-author">— {{ blogSettings.name || '终端旁的碎语' }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { getArticlePageList } from '@/api/article'
import { getStatisticsInfo } from '@/api/statistics'
import ArticleCard from '@/components/ArticleCard.vue'
import AppHeader from '@/components/AppHeader.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadMore from '@/components/LoadMore.vue'
import { trackTab } from '@/utils/tab'

const blogSettingsStore = useBlogSettingsStore()
const blogSettings = computed(() => blogSettingsStore.settings)
const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)
const statistics = ref({
  articleTotalCount: 0,
  categoryTotalCount: 0,
  tagTotalCount: 0,
  pvTotalCount: 0
})

const featuredArticle = computed(() => articles.value[0] || null)
const recentArticles = computed(() => articles.value.slice(1))
const todayLabel = computed(() => {
  const date = new Date()
  const months = ['JAN', 'FEB', 'MAR', 'APR', 'MAY', 'JUN', 'JUL', 'AUG', 'SEP', 'OCT', 'NOV', 'DEC']
  return `${months[date.getMonth()]} ${String(date.getDate()).padStart(2, '0')}`
})

onShow(() => trackTab('/pages/index/index'))

async function loadArticles(isRefresh = false) {
  if (loading.value) return
  if (isRefresh) {
    current.value = 1
    finished.value = false
  }
  if (finished.value) return

  loading.value = true
  try {
    const res = await getArticlePageList({ current: current.value, size: 10 })
    if (res.success) {
      const newList = res.data || []
      total.value = res.total || 0
      articles.value = isRefresh ? newList : [...articles.value, ...newList]
      finished.value = articles.value.length >= total.value || newList.length < 10
      current.value++
    }
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

async function loadStatistics() {
  try {
    const res = await getStatisticsInfo()
    if (res.success && res.data) statistics.value = { ...statistics.value, ...res.data }
  } catch (error) {
    console.error('加载统计信息失败:', error)
  }
}

function loadMore() {
  loadArticles(false)
}

function goToArticleList() {
  uni.navigateTo({ url: '/pages/article/list' })
}

onPullDownRefresh(async () => {
  await Promise.all([loadArticles(true), loadStatistics(), blogSettingsStore.getBlogSettings()])
  uni.stopPullDownRefresh()
})

onReachBottom(loadMore)

onMounted(() => {
  loadArticles()
  loadStatistics()
})
</script>

<style scoped>
.home-intro {
  min-height: 368rpx;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24rpx;
  padding: 64rpx 40rpx 48rpx;
}

.intro-copy {
  flex: 1;
}

.home-title {
  display: block;
  max-width: 580rpx;
  margin-top: 20rpx;
  color: #17201c;
  font-size: 54rpx;
  font-weight: 750;
  line-height: 1.35;
}

.home-title text {
  display: block;
}

.issue-number {
  margin-bottom: 8rpx;
  color: #9ba49f;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
  writing-mode: vertical-rl;
}

.notice-strip {
  min-height: 116rpx;
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 20rpx;
  padding: 18rpx 40rpx;
  border-bottom: 1rpx solid #ead9b2;
  background: #fff9ec;
}

.notice-label {
  padding: 7rpx 10rpx;
  border-radius: 5rpx;
  background: #b97a1b;
  color: #ffffff;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 16rpx;
  font-weight: 700;
}

.notice-text {
  color: #6c552a;
  font-size: 22rpx;
  line-height: 1.5;
}

.notice-arrow {
  color: #b97a1b;
  font-size: 28rpx;
}

.latest-section {
  padding: 68rpx 40rpx 0;
}

.article-feed {
  border-top: 2rpx solid #17201c;
}

.quote-band {
  display: flex;
  flex-direction: column;
  margin-top: 34rpx;
  padding: 56rpx 40rpx 64rpx;
  background: #eef2ee;
}

.quote-mark {
  color: #0b9b6d;
  font-family: Georgia, serif;
  font-size: 62rpx;
  line-height: 1;
}

.quote-text {
  margin-top: 14rpx;
  color: #17201c;
  font-family: Georgia, "Songti SC", serif;
  font-size: 34rpx;
  line-height: 1.75;
}

.quote-author {
  margin-top: 24rpx;
  color: #7f8984;
  font-size: 21rpx;
}

.featured-status {
  background: #17201c;
  color: #ffffff;
}

.status-visual {
  position: relative;
  height: 348rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background-color: #22342d;
  background-image: linear-gradient(rgba(255, 255, 255, 0.07) 1rpx, transparent 1rpx),
    linear-gradient(90deg, rgba(255, 255, 255, 0.07) 1rpx, transparent 1rpx);
  background-size: 48rpx 48rpx;
}

.status-terminal {
  position: relative;
  width: 430rpx;
  height: 232rpx;
  padding: 68rpx 36rpx 20rpx;
  border: 1rpx solid rgba(213, 240, 229, 0.38);
  border-radius: 12rpx;
  background: rgba(11, 20, 16, 0.76);
  box-shadow: 36rpx 34rpx 0 rgba(11, 155, 109, 0.28);
  transform: rotate(-2deg);
}

.status-dots {
  position: absolute;
  top: 22rpx;
  left: 28rpx;
  display: flex;
  gap: 10rpx;
}

.status-dots text {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #d7674f;
}

.status-dots text:nth-child(2) {
  background: #d0a143;
}

.status-dots text:nth-child(3) {
  background: #5fc59d;
}

.status-line {
  width: 86%;
  height: 10rpx;
  margin-bottom: 18rpx;
  border-radius: 4rpx;
  background: #5fc59d;
  opacity: 0.8;
}

.status-line.short {
  width: 42%;
  background: #e2ba61;
}

.status-line.medium {
  width: 68%;
  background: #8db8d6;
}

.status-cursor {
  width: 14rpx;
  height: 18rpx;
  background: #d7f6ea;
}

.status-index {
  position: absolute;
  right: 28rpx;
  bottom: 20rpx;
  color: rgba(255, 255, 255, 0.38);
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 54rpx;
  font-weight: 700;
}

.status-copy {
  display: flex;
  flex-direction: column;
  padding: 40rpx;
}

.status-kicker {
  color: #7be0b9;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 21rpx;
  font-weight: 600;
}

.status-title {
  margin-top: 18rpx;
  font-size: 40rpx;
  font-weight: 700;
  line-height: 1.45;
}

.status-summary {
  margin-top: 16rpx;
  color: #b9c6c0;
  font-size: 25rpx;
  line-height: 1.7;
}
</style>
