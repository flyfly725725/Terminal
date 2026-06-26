<template>
  <view class="page-archive-list">
    <!-- 归档时间线 -->
    <view class="archive-container">
      <ArchiveTimeline :archive-list="archiveList" />
    </view>

    <!-- 加载更多 -->
    <LoadMore
      :loading="loading"
      :finished="finished"
      finished-text="没有更多归档了"
      @load="loadMore"
    />

    <!-- 空状态 -->
    <EmptyState
      v-if="!loading && archiveList.length === 0"
      text="暂无归档"
    />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getArchivePageList } from '@/api/archive'
import ArchiveTimeline from '@/components/ArchiveTimeline.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'

const archiveList = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

function formatMonth(month) {
  if (!month) return ''
  const parts = month.toString().split('-')
  if (parts.length === 2) {
    return `${parts[0]}年${parts[1]}月`
  }
  return month.toString()
}

function processArchiveData(data) {
  if (!data || !Array.isArray(data)) return []

  return data.map(group => ({
    date: formatMonth(group.month),
    articles: (group.articles || []).map(article => ({
      id: article.id,
      title: article.title,
      cover: article.cover,
      createTime: article.createDate
    }))
  }))
}

async function loadArchives(isRefresh = false) {
  if (loading.value) return

  if (isRefresh) {
    current.value = 1
    finished.value = false
    archiveList.value = []
  }

  if (finished.value) return

  loading.value = true

  try {
    const res = await getArchivePageList({
      current: current.value,
      size: 50
    })

    if (res.success) {
      const newData = res.data || []
      total.value = res.total || 0

      const processedData = processArchiveData(newData)

      if (isRefresh) {
        archiveList.value = processedData
      } else {
        archiveList.value = [...archiveList.value, ...processedData]
      }

      if (newData.length < 50) {
        finished.value = true
      }

      current.value++
    }
  } catch (error) {
    console.error('加载归档失败:', error)
  } finally {
    loading.value = false
  }
}

function loadMore() {
  loadArchives(false)
}

onLoad(() => {
  loadArchives()
})

onPullDownRefresh(async () => {
  await loadArchives(true)
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  loadMore()
})
</script>

<style  scoped>


.page-archive-list {
  min-height: 100vh;
  background: #fafafa;
}

.archive-container {
  background: #fff;
  margin: 24rpx;
  padding: 24rpx;
  border-radius: 12rpx;
}
</style>
