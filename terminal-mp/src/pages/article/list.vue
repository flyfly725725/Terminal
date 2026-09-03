<template>
  <view class="page-shell page-article-list">
    <AppHeader variant="page" title="全部文章" />

    <view class="page-intro compact">
      <text class="eyebrow">ALL NOTES</text>
      <text class="page-title">全部文章</text>
      <text class="page-subtitle">按发布时间浏览全部技术笔记与生活记录。</text>
    </view>

    <view class="article-section">
      <view class="list-summary">
        <text>ARTICLE INDEX</text>
        <text>{{ total || articles.length }} 篇</text>
      </view>
      <view class="article-list">
        <ArticleCard
          v-for="(article, index) in articles"
          :key="article.id"
          :article="article"
          :index="index"
        />
      </view>
      <EmptyState v-if="!loading && articles.length === 0" text="暂无文章" />
      <LoadMore
        v-else
        :loading="loading"
        :finished="finished"
        finished-text="没有更多文章了"
        @load="loadMore"
      />
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getArticlePageList } from '@/api/article'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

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

function loadMore() {
  loadArticles(false)
}

onPullDownRefresh(async () => {
  await loadArticles(true)
  uni.stopPullDownRefresh()
})

onReachBottom(loadMore)
loadArticles()
</script>

<style scoped>
.article-section {
  padding: 40rpx;
}

.list-summary {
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
