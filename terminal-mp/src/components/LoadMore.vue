<template>
  <view v-if="visible" class="load-more">
    <view v-if="loading" class="load-state">
      <view class="loading-icon"></view>
      <text>加载中</text>
    </view>
    <view v-else-if="finished" class="finished-state">
      <view class="end-line"></view>
      <text>{{ finishedText }}</text>
      <view class="end-line"></view>
    </view>
    <view v-else class="load-button" @click="$emit('load')">
      <text>加载更多</text>
      <text class="load-arrow">↓</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  loading: { type: Boolean, default: false },
  finished: { type: Boolean, default: false },
  finishedText: { type: String, default: '没有更多了' },
  visible: { type: Boolean, default: true }
})

defineEmits(['load'])
</script>

<style scoped>
.load-more {
  min-height: 112rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28rpx 0;
}

.load-state,
.finished-state,
.load-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  color: #7f8984;
  font-size: 22rpx;
}

.loading-icon {
  width: 26rpx;
  height: 26rpx;
  border: 3rpx solid #dfe4e0;
  border-top-color: #0b9b6d;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.end-line {
  width: 46rpx;
  height: 1rpx;
  background: #dfe4e0;
}

.load-button {
  min-width: 190rpx;
  padding: 13rpx 24rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 10rpx;
  background: #ffffff;
}

.load-arrow {
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
