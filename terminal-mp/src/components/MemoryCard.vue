<template>
  <view class="memory-card" @click="goToDetail">
    <view class="card-header">
      <view class="type-badge" v-if="typeName">
        <text class="type-text">{{ typeName }}</text>
      </view>
      <text class="date">{{ memory.recordTime }}</text>
    </view>
    <view class="card-body">
      <text class="title">{{ memory.title || memory.content }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  memory: {
    type: Object,
    required: true
  }
})

const typeMap = {
  1: '时光小记',
  2: '厨神记'
}

const typeName = computed(() => {
  return typeMap[props.memory.type] || ''
})

function goToDetail() {
  uni.navigateTo({
    url: `/pages/memory/detail?id=${props.memory.id}`
  })
}
</script>

<style scoped>
.memory-card {
  background: #fff;
  border: 1rpx solid #f0f0f0;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.memory-card:active {
  background: #f5f5f5;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.type-badge {
  background: #f0fdf4;
  padding: 4rpx 16rpx;
  border-radius: 9999rpx;
}

.type-text {
  font-size: 22rpx;
  color: #16a34a;
}

.date {
  font-size: 22rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
}

.card-body {
  padding: 0;
}

.title {
  font-size: 28rpx;
  font-weight: 500;
  color: #1a1a1a;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.6;
}
</style>
