<template>
  <view class="page-memory-detail">
    <AppHeader variant="page" title="碎记详情" />

    <view v-if="loading" class="loading-state">
      <view class="loading-spinner"></view>
      <text class="loading-label">正在打开碎记</text>
    </view>

    <view v-else-if="memory" class="memory-content">
      <view class="memory-header">
        <text class="eyebrow">LIFE FRAGMENT</text>
        <view class="memory-meta">
          <text class="type-name">{{ typeName || '碎记' }}</text>
          <text class="memory-date">{{ memory.recordTime }}</text>
        </view>
        <text v-if="memory.title" class="memory-title">{{ memory.title }}</text>
      </view>
      <view class="memory-body">
        <MarkdownRenderer :content="memory.content || ''" />
      </view>
      <view class="memory-end">
        <text decode>>_</text>
        <text>FRAGMENT SAVED</text>
      </view>
    </view>

    <EmptyState v-else text="碎记不存在" :show-button="true" button-text="返回" @action="goBack" />
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMemoryDetail } from '@/api/memory'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const memory = ref(null)
const loading = ref(true)
const typeMap = { 1: '人间碎记', 2: '厨神记' }
const typeName = computed(() => typeMap[memory.value?.type] || '')

async function loadMemory(id) {
  loading.value = true
  try {
    const res = await getMemoryDetail(id)
    if (res.success) memory.value = res.data
  } catch (error) {
    console.error('加载碎记失败:', error)
  } finally {
    loading.value = false
  }
}

function goBack() {
  uni.navigateBack()
}

onLoad((options) => {
  const id = options.id
  if (id && id !== 'undefined' && id !== 'null') loadMemory(id)
  else loading.value = false
})
</script>

<style scoped>
.page-memory-detail {
  min-height: 100vh;
  background: #f7f8f6;
}

.memory-header {
  padding: 58rpx 40rpx 46rpx;
  border-bottom: 1rpx solid #dfe4e0;
}

.memory-meta {
  display: flex;
  align-items: center;
  gap: 18rpx;
  margin-top: 20rpx;
}

.type-name {
  padding: 6rpx 12rpx;
  border-radius: 6rpx;
  background: #e6f6ef;
  color: #087451;
  font-size: 20rpx;
  font-weight: 650;
}

.memory-date {
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 20rpx;
}

.memory-title {
  display: block;
  margin-top: 28rpx;
  color: #17201c;
  font-size: 48rpx;
  font-weight: 750;
  line-height: 1.45;
}

.memory-body {
  padding: 52rpx 40rpx 0;
}

.memory-end {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 72rpx 40rpx;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 16rpx;
}

.memory-end text:first-child {
  color: #087451;
  font-size: 30rpx;
  font-weight: 700;
}
</style>
