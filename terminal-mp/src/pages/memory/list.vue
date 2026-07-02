<template>
  <view class="page-memory-list">
    <!-- 类型切换 -->
    <view class="type-tabs">
      <view
        class="tab-item"
        :class="{ active: currentType === null }"
        @click="switchType(null)"
      >
        <text class="tab-text">全部</text>
      </view>
      <view
        v-for="type in typeList"
        :key="type.value"
        class="tab-item"
        :class="{ active: currentType === type.value }"
        @click="switchType(type.value)"
      >
        <text class="tab-text">{{ type.label }}</text>
      </view>
    </view>

    <!-- 碎记列表 -->
    <view class="memory-container">
      <view class="memory-list" v-for="group in memoryGroups" :key="group.recordTime">
        <!-- 月份标题 -->
        <view class="month-header">
          <view class="month-dot"></view>
          <text class="month-text">{{ group.recordTime }}</text>
        </view>
        <!-- 该月的碎记 -->
        <view class="month-memories">
          <view
            v-for="memory in group.list"
            :key="getMemoryId(memory)"
            @click="goToDetail(memory)"
          >
            <MemoryCard :memory="memory" />
          </view>
        </view>
      </view>
    </view>

    <!-- 加载更多 -->
    <LoadMore
      :loading="loading"
      :finished="finished"
      finished-text="没有更多碎记了"
      @load="loadMore"
    />

    <!-- 空状态 -->
    <EmptyState
      v-if="!loading && memoryGroups.length === 0"
      text="暂无碎记"
    />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getMemoryPageList, getMemoryTypeList } from '@/api/memory'
import MemoryCard from '@/components/MemoryCard.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'

const typeList = ref([])
const currentType = ref(null)

const memoryGroups = ref([])
const current = ref(1)
const loading = ref(false)
const finished = ref(false)

function getMemoryId(memory) {
  return memory?.id ?? memory?.memoryId ?? memory?.recordId ?? ''
}

async function loadTypes() {
  try {
    const res = await getMemoryTypeList()
    if (res.success && res.data) {
      typeList.value = res.data.map(item => {
        const key = Object.keys(item)[0]
        return {
          value: parseInt(key),
          label: item[key]
        }
      })
    }
  } catch (error) {
    console.error('加载类型列表失败:', error)
  }
}

function switchType(type) {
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
    const params = {
      current: current.value,
      size: 10
    }
    if (currentType.value !== null) {
      params.type = currentType.value
    }

    const res = await getMemoryPageList(params)

    if (res.success) {
      const newList = res.data || []

      if (isRefresh) {
        memoryGroups.value = newList
      } else {
        const merged = [...memoryGroups.value]
        newList.forEach(newGroup => {
          const existingGroup = merged.find(g => g.recordTime === newGroup.recordTime)
          if (existingGroup) {
            existingGroup.list = [...existingGroup.list, ...newGroup.list]
          } else {
            merged.push(newGroup)
          }
        })
        memoryGroups.value = merged
      }

      if (newList.length < 10) {
        finished.value = true
      }

      current.value++
    }
  } catch (error) {
    // ignore memory load failure
  } finally {
    loading.value = false
  }
}

function goToDetail(memory) {
  const id = getMemoryId(memory)
  if (id === '' || id === null || id === undefined) {
    return
  }

  const url = `/pages/memory/detail?id=${encodeURIComponent(String(id))}`
  uni.navigateTo({
    url
  })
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

onReachBottom(() => {
  loadMore()
})
</script>

<style  scoped>


.page-memory-list {
  min-height: 100vh;
  background: #fafafa;
}

.type-tabs {
  display: flex;
  background: #fff;
  padding: 16rpx 24rpx;
  gap: 12rpx;
  overflow-x: auto;
  white-space: nowrap;
  position: sticky;
  top: 0;
  z-index: 10;
  border-bottom: 1rpx solid #f0f0f0;
}

.tab-item {
  padding: 8rpx 24rpx;
  border-radius: 9999rpx;
  background: #f5f5f5;
  flex-shrink: 0;
}

.tab-item.active {
  background: #10b981;
}

.tab-item.active .tab-text {
  color: #fff;
}

.tab-text {
  font-size: 24rpx;
  color: #555;
}

.memory-container {
  padding: 24rpx;
}

.memory-list {
  margin-bottom: 32rpx;
}

.month-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
  padding-left: 8rpx;
}

.month-dot {
  width: 16rpx;
  height: 16rpx;
  background: #10b981;
  border-radius: 50%;
}

.month-text {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.month-memories {
  padding-left: 12rpx;
  border-left: 2rpx solid #f0f0f0;
  margin-left: 7rpx;
}
</style>
