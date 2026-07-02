<template>
  <view class="empty-state">
    <text class="empty-icon">📭</text>
    <text class="empty-text">{{ text }}</text>
    <view v-if="showButton" class="empty-btn" @click="$emit('action')">
      <text class="btn-text">{{ buttonText }}</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  text: {
    type: String,
    default: '暂无数据'
  },
  showButton: {
    type: Boolean,
    default: false
  },
  buttonText: {
    type: String,
    default: '刷新'
  }
})

defineEmits(['action'])
</script>

<style  scoped>

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 40rpx;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #888;
  text-align: center;
}

.empty-btn {
  margin-top: 32rpx;
  padding: 16rpx 48rpx;
  background: #10b981;
  border-radius: 9999rpx;
}

.empty-btn:active {
  opacity: 0.8;
}

.btn-text {
  font-size: 28rpx;
  color: #fff;
}
</style>
