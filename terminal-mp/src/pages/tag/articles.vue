<template>
  <view class="page-tag-articles">
    <!-- 文章列表 -->
    <view class="article-list-container">
      <view class="article-list">
        <ArticleCard
          v-for="article in articles"
          :key="article.id"
          :article="article"
        />
      </view>
    </view>

    <!-- 加载更多 -->
    <LoadMore
      :loading="loading"
      :finished="finished"
      finished-text="没有更多文章了"
      @load="loadMore"
    />

    <!-- 空状态 -->
    <EmptyState
      v-if="!loading && articles.length === 0"
      text="该标签下暂无文章"
    />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getTagArticlePageList } from '@/api/tag'
import ArticleCard from '@/components/ArticleCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'

const tagId = ref('')
const tagName = ref('')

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
    const res = await getTagArticlePageList({
      current: current.value,
      size: 10,
      id: tagId.value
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

function loadMore() {
  loadArticles(false)
}

onLoad((options) => {
  tagId.value = options.id || ''
  tagName.value = options.name || '标签文章'

  uni.setNavigationBarTitle({
    title: tagName.value
  })

  loadArticles()
})

onPullDownRefresh(async () => {
  await loadArticles(true)
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  loadMore()
})
</script>

<style  scoped>


.page-tag-articles {
  min-height: 100vh;
  background: #fafafa;
}

.article-list-container {
  background: #fff;
  padding: 0 32rpx;
  margin: 24rpx;
  border-radius: 12rpx;
}
</style>
