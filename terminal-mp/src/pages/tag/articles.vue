<template>
  <view class="page-shell page-tag-articles">
    <AppHeader variant="page" :title="tagName" />

    <view class="page-intro compact">
      <text class="eyebrow">TAGGED NOTES</text>
      <text class="tag-title"># {{ tagName }}</text>
      <text class="page-subtitle">{{ total || articles.length }} 篇文章包含这个关键词。</text>
    </view>
    <view class="article-section">
      <view class="article-list">
        <ArticleCard
          v-for="(article, index) in articles"
          :key="article.id"
          :article="article"
          :index="index"
        />
      </view>
      <EmptyState v-if="!loading && articles.length === 0" text="该标签下暂无文章" />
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
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getTagArticlePageList } from '@/api/tag'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const tagId = ref('')
const tagName = ref('标签文章')
const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

async function loadArticles(isRefresh = false) {
  if (loading.value || !tagId.value) return
  if (isRefresh) {
    current.value = 1
    finished.value = false
  }
  if (finished.value) return

  loading.value = true
  try {
    const res = await getTagArticlePageList({ current: current.value, size: 10, id: tagId.value })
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

onLoad((options) => {
  tagId.value = options.id || ''
  tagName.value = options.name ? decodeURIComponent(options.name) : '标签文章'
  if (!tagId.value) {
    uni.showToast({ title: '标签 ID 为空', icon: 'none' })
    return
  }
  loadArticles()
})

onPullDownRefresh(async () => {
  await loadArticles(true)
  uni.stopPullDownRefresh()
})

onReachBottom(loadMore)
</script>

<style scoped>
.tag-title {
  display: block;
  margin-top: 16rpx;
  color: #17201c;
  font-size: 50rpx;
  font-weight: 750;
  line-height: 1.35;
}

.article-section {
  padding: 18rpx 40rpx 0;
}

.article-list {
  border-top: 2rpx solid #17201c;
}
</style>
