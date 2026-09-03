<template>
  <view class="memory-card">
    <view class="card-meta">
      <text class="type-name">{{ typeName || '碎记' }}</text>
      <text class="date">{{ memory.recordTime }}</text>
    </view>
    <text class="title">{{ memory.title || memory.content }}</text>
    <text class="read-more">阅读片段 →</text>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  memory: { type: Object, required: true }
})

const typeMap = { 1: '人间碎记', 2: '厨神记' }
const typeName = computed(() => typeMap[props.memory.type] || '')
</script>

<style scoped>
.memory-card {
  padding: 28rpx 0;
  border-bottom: 1rpx solid #dfe4e0;
}

.memory-card:active {
  background: #eef2ee;
}

.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
}

.type-name {
  padding: 5rpx 12rpx;
  border-radius: 6rpx;
  background: #e6f6ef;
  color: #087451;
  font-size: 19rpx;
  font-weight: 650;
}

.date {
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 18rpx;
}

.title {
  display: -webkit-box;
  margin-top: 16rpx;
  overflow: hidden;
  color: #17201c;
  font-size: 28rpx;
  font-weight: 600;
  line-height: 1.65;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.read-more {
  display: block;
  margin-top: 14rpx;
  color: #7f8984;
  font-size: 20rpx;
}
</style>
