<template>
  <view class="page-memory-detail">
    <!-- 加载中 -->
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>

    <!-- 碎记内容 -->
    <view v-else-if="memory" class="memory-content">
      <view class="memory-header">
        <view class="type-badge" v-if="typeName">
          <text class="type-text">{{ typeName }}</text>
        </view>
        <text class="memory-date">{{ memory.recordTime }}</text>
      </view>
      <view class="memory-body">
        <text v-if="memory.title" class="memory-title">{{ memory.title }}</text>
        <MarkdownRenderer :content="memory.content || ''" />
      </view>
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-else
      text="碎记不存在"
      :show-button="true"
      button-text="返回"
      @action="goBack"
    />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMemoryDetail } from '@/api/memory'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'

const memory = ref(null)
const loading = ref(true)

const typeMap = {
  1: '时光小记',
  2: '厨神记'
}

const typeName = computed(() => {
  return typeMap[memory.value?.type] || ''
})

async function loadMemory(id) {
  loading.value = true
  try {
    const res = await getMemoryDetail(id)
    if (res.success) {
      memory.value = res.data
    }
  } catch (error) {
    // ignore memory load failure
  } finally {
    loading.value = false
  }
}

function goBack() {
  uni.navigateBack()
}

onLoad((options) => {
  const id = options.id
  if (id && id !== 'undefined' && id !== 'null') {
    loadMemory(id)
  } else {
    loading.value = false
  }
})
</script>

<style  scoped>


.page-memory-detail {
  min-height: 100vh;
  background: #fff;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.loading-spinner {
  width: 48rpx;
  height: 48rpx;
  border: 4rpx solid #f0f0f0;
  border-top-color: #10b981;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-text {
  font-size: 28rpx;
  color: #888;
  margin-top: 24rpx;
}

.memory-content {
  padding: 32rpx 32rpx;
}

.memory-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 32rpx;
  padding-bottom: 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.type-badge {
  background: #f0fdf4;
  padding: 8rpx 16rpx;
  border-radius: 9999rpx;
}

.type-text {
  font-size: 22rpx;
  color: #16a34a;
}

.memory-date {
  font-size: 24rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
}

.memory-body {
  padding: 0;
}

.memory-title {
  font-size: 44rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  margin-bottom: 24rpx;
  line-height: 1.4;
}
</style>
