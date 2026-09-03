<template>
  <view class="page-shell page-category-articles">
    <AppHeader variant="page" :title="categoryName" />

    <view class="page-intro compact">
      <text class="eyebrow">TOPIC ARCHIVE</text>
      <text class="page-title">{{ categoryName }}</text>
      <text class="page-subtitle">{{ total || articles.length }} 篇文章收录在此主题下。</text>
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
      <EmptyState v-if="!loading && articles.length === 0" text="该分类下暂无文章" />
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
import { getCategoryArticlePageList } from '@/api/category'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const categoryId = ref('')
const categoryName = ref('分类文章')
const articles = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

async function loadArticles(isRefresh = false) {
  if (loading.value || !categoryId.value) return
  if (isRefresh) {
    current.value = 1
    finished.value = false
  }
  if (finished.value) return

  loading.value = true
  try {
    const res = await getCategoryArticlePageList({
      current: current.value,
      size: 10,
      id: categoryId.value
    })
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
  categoryId.value = options.id || options.categoryId || options.category_id || ''
  categoryName.value = options.name ? decodeURIComponent(options.name) : '分类文章'
  if (!categoryId.value) {
    uni.showToast({ title: '分类 ID 为空', icon: 'none' })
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
.article-section {
  padding: 18rpx 40rpx 0;
}

.article-list {
  border-top: 2rpx solid #17201c;
}
</style>
