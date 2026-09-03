<template>
  <view class="empty-state">
    <view class="empty-mark"><text decode>></text><text>_</text></view>
    <text class="empty-label">NO CONTENT</text>
    <text class="empty-text">{{ text }}</text>
    <view v-if="showButton" class="empty-button" @click="$emit('action')">
      <text>{{ buttonText }}</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  text: { type: String, default: '暂无数据' },
  showButton: { type: Boolean, default: false },
  buttonText: { type: String, default: '刷新' }
})

defineEmits(['action'])
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 140rpx 40rpx;
}

.empty-mark {
  width: 82rpx;
  height: 82rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rpx;
  border-radius: 14rpx;
  background: #17201c;
  color: #74e0b7;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 28rpx;
  font-weight: 700;
}

.empty-label {
  margin-top: 24rpx;
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 18rpx;
  font-weight: 700;
}

.empty-text {
  margin-top: 10rpx;
  color: #7f8984;
  font-size: 26rpx;
  text-align: center;
}

.empty-button {
  min-width: 180rpx;
  margin-top: 34rpx;
  padding: 15rpx 26rpx;
  border-radius: 10rpx;
  background: #17201c;
  color: #ffffff;
  font-size: 24rpx;
  text-align: center;
}
</style>
