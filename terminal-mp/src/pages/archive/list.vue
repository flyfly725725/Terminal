<template>
  <view class="page-shell page-archive-list">
    <AppHeader variant="page" title="文章归档" />

    <view class="page-intro compact">
      <text class="eyebrow">ARCHIVE BY MONTH</text>
      <text class="page-title">文章归档</text>
      <text class="page-subtitle">按时间回看写作留下的轨迹。</text>
    </view>
    <view class="archive-section">
      <ArchiveTimeline :archive-list="archiveList" />
      <EmptyState v-if="!loading && archiveList.length === 0" text="暂无归档" />
      <LoadMore
        v-else
        :loading="loading"
        :finished="finished"
        finished-text="已经到最早的记录"
        @load="loadMore"
      />
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getArchivePageList } from '@/api/archive'
import ArchiveTimeline from '@/components/ArchiveTimeline.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const archiveList = ref([])
const current = ref(1)
const loading = ref(false)
const finished = ref(false)

function formatMonth(month) {
  if (!month) return ''
  const parts = month.toString().split('-')
  return parts.length === 2 ? `${parts[0]}年${parts[1]}月` : month.toString()
}

function processArchiveData(data) {
  if (!Array.isArray(data)) return []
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
    const res = await getArchivePageList({ current: current.value, size: 50 })
    if (res.success) {
      const newData = res.data || []
      const processedData = processArchiveData(newData)
      archiveList.value = isRefresh ? processedData : [...archiveList.value, ...processedData]
      finished.value = newData.length < 50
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
onReachBottom(loadMore)
</script>

<style scoped>
.archive-section {
  padding: 48rpx 40rpx 0;
}
</style>
