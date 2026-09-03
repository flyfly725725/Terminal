<template>
  <view class="page-shell page-memory-list">
    <AppHeader variant="page" title="碎碎念" />

    <view class="page-intro compact">
      <text class="eyebrow">LIFE FRAGMENTS</text>
      <text class="page-title">碎碎念</text>
      <text class="page-subtitle">不够长，但值得记下的日常片段。</text>
    </view>

    <scroll-view class="type-tabs" scroll-x :show-scrollbar="false">
      <view class="tabs-inner">
        <view class="tab-item" :class="{ active: currentType === null }" @click="switchType(null)">
          <text>全部</text>
        </view>
        <view
          v-for="type in typeList"
          :key="type.value"
          class="tab-item"
          :class="{ active: currentType === type.value }"
          @click="switchType(type.value)"
        >
          <text>{{ type.label }}</text>
        </view>
      </view>
    </scroll-view>

    <view class="memory-container">
      <view v-for="group in memoryGroups" :key="group.recordTime" class="memory-group">
        <view class="month-header">
          <text class="month-mark">{{ formatMonthMark(group.recordTime) }}</text>
          <text class="month-text">{{ group.recordTime }}</text>
          <text class="month-count">{{ group.list?.length || 0 }} NOTES</text>
        </view>
        <view class="month-memories">
          <view v-for="memory in group.list" :key="getMemoryId(memory)" @click="goToDetail(memory)">
            <MemoryCard :memory="memory" />
          </view>
        </view>
      </view>

      <EmptyState v-if="!loading && memoryGroups.length === 0" text="暂无碎记" />
      <LoadMore
        v-else
        :loading="loading"
        :finished="finished"
        finished-text="没有更多碎记了"
        @load="loadMore"
      />
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getMemoryPageList, getMemoryTypeList } from '@/api/memory'
import MemoryCard from '@/components/MemoryCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const typeList = ref([])
const currentType = ref(null)
const memoryGroups = ref([])
const current = ref(1)
const loading = ref(false)
const finished = ref(false)

function getMemoryId(memory) {
  return memory?.id ?? memory?.memoryId ?? memory?.recordId ?? ''
}

function formatMonthMark(value) {
  const parts = String(value || '').match(/\d+/g) || []
  return parts.length ? String(parts[parts.length - 1]).padStart(2, '0') : '·'
}

async function loadTypes() {
  try {
    const res = await getMemoryTypeList()
    if (res.success && res.data) {
      typeList.value = res.data.map(item => {
        const key = Object.keys(item)[0]
        return { value: parseInt(key), label: item[key] }
      })
    }
  } catch (error) {
    console.error('加载类型列表失败:', error)
  }
}

function switchType(type) {
  if (currentType.value === type) return
  currentType.value = type
  loadMemories(true)
}

async function loadMemories(isRefresh = false) {
  if (loading.value) return
  if (isRefresh) {
    current.value = 1
    finished.value = false
    memoryGroups.value = []
  }
  if (finished.value) return

  loading.value = true
  try {
    const params = { current: current.value, size: 10 }
    if (currentType.value !== null) params.type = currentType.value
    const res = await getMemoryPageList(params)
    if (res.success) {
      const newList = res.data || []
      if (isRefresh) {
        memoryGroups.value = newList
      } else {
        const merged = [...memoryGroups.value]
        newList.forEach(newGroup => {
          const existing = merged.find(group => group.recordTime === newGroup.recordTime)
          if (existing) existing.list = [...existing.list, ...newGroup.list]
          else merged.push(newGroup)
        })
        memoryGroups.value = merged
      }
      finished.value = newList.length < 10
      current.value++
    }
  } catch (error) {
    console.error('加载碎记失败:', error)
  } finally {
    loading.value = false
  }
}

function goToDetail(memory) {
  const id = getMemoryId(memory)
  if (id === '' || id === null || id === undefined) return
  uni.navigateTo({ url: `/pages/memory/detail?id=${encodeURIComponent(String(id))}` })
}

function loadMore() {
  loadMemories(false)
}

onLoad(() => {
  loadTypes()
  loadMemories()
})
onPullDownRefresh(async () => {
  await loadMemories(true)
  uni.stopPullDownRefresh()
})
onReachBottom(loadMore)
</script>

<style scoped>
.type-tabs {
  position: sticky;
  z-index: 10;
  top: 0;
  width: 100%;
  border-bottom: 1rpx solid #dfe4e0;
  background: rgba(247, 248, 246, 0.96);
  white-space: nowrap;
}

.tabs-inner {
  display: inline-flex;
  gap: 12rpx;
  padding: 22rpx 40rpx;
}

.tab-item {
  flex-shrink: 0;
  padding: 12rpx 22rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 10rpx;
  background: #ffffff;
  color: #4f5b55;
  font-size: 23rpx;
}

.tab-item.active {
  border-color: #17201c;
  background: #17201c;
  color: #ffffff;
}

.memory-container {
  padding: 44rpx 40rpx 0;
}

.memory-group {
  margin-bottom: 54rpx;
}

.month-header {
  display: grid;
  grid-template-columns: 46rpx 1fr auto;
  align-items: center;
  gap: 16rpx;
  padding-bottom: 18rpx;
  border-bottom: 2rpx solid #17201c;
}

.month-mark {
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
  font-weight: 700;
}

.month-text {
  color: #17201c;
  font-size: 30rpx;
  font-weight: 700;
}

.month-count {
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 16rpx;
}
</style>
