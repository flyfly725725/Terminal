<template>
  <view class="load-more" v-if="visible">
    <view v-if="loading" class="loading">
      <view class="loading-icon"></view>
      <text class="loading-text">加载中...</text>
    </view>
    <view v-else-if="finished" class="finished">
      <text class="finished-text">{{ finishedText }}</text>
    </view>
    <view v-else class="load-more-btn" @click="$emit('load')">
      <text class="load-more-text">加载更多</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  loading: {
    type: Boolean,
    default: false
  },
  finished: {
    type: Boolean,
    default: false
  },
  finishedText: {
    type: String,
    default: '没有更多了'
  },
  visible: {
    type: Boolean,
    default: true
  }
})

defineEmits(['load'])
</script>

<style  scoped>

.load-more {
  padding: 32rpx 0;
  display: flex;
  justify-content: center;
  align-items: center;
}

.loading {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.loading-icon {
  width: 32rpx;
  height: 32rpx;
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

.loading-text,
.finished-text {
  font-size: 24rpx;
  color: #888;
}

.load-more-btn {
  padding: 12rpx 32rpx;
  border: 1rpx solid #f0f0f0;
  border-radius: 8rpx;
}

.load-more-btn:active {
  border-color: #10b981;
}

.load-more-btn:active .load-more-text {
  color: #10b981;
}

.load-more-text {
  font-size: 24rpx;
  color: #888;
}
</style>
