<template>
  <view class="friend-link-card" @click="goToLink">
    <image :src="link.logo || '/static/images/default-avatar.png'" class="avatar" mode="aspectFill" />
    <view class="info">
      <text class="link-name">{{ link.name }}</text>
      <text class="link-desc">{{ link.description || '一位值得关注的朋友' }}</text>
      <text class="link-url">{{ link.url }}</text>
    </view>
    <text class="arrow">↗</text>
  </view>
</template>

<script setup>
const props = defineProps({
  link: { type: Object, required: true }
})

function goToLink() {
  if (!props.link.url) return
  uni.setClipboardData({
    data: props.link.url,
    success: () => uni.showToast({ title: '链接已复制', icon: 'success' })
  })
}
</script>

<style scoped>
.friend-link-card {
  min-height: 142rpx;
  display: grid;
  grid-template-columns: 88rpx minmax(0, 1fr) auto;
  align-items: center;
  gap: 24rpx;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #dfe4e0;
}

.friend-link-card:active {
  background: #eef2ee;
}

.avatar {
  width: 88rpx;
  height: 88rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 12rpx;
  background: #ffffff;
}

.info {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 5rpx;
}

.link-name {
  color: #17201c;
  font-size: 27rpx;
  font-weight: 650;
}

.link-desc,
.link-url {
  overflow: hidden;
  color: #7f8984;
  font-size: 20rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.link-url {
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 17rpx;
}

.arrow {
  color: #7f8984;
  font-size: 28rpx;
}
</style>
