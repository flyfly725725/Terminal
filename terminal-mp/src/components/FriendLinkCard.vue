<template>
  <view class="friend-link-card" @click="goToLink">
    <view class="card-content">
      <image
        :src="link.logo || '/static/images/default-avatar.png'"
        class="avatar"
        mode="aspectFill"
      />
      <view class="info">
        <text class="link-name">{{ link.name }}</text>
        <text class="link-url">{{ link.url }}</text>
        <text class="link-desc">{{ link.description }}</text>
      </view>
    </view>
    <text class="arrow">›</text>
  </view>
</template>

<script setup>
const props = defineProps({
  link: {
    type: Object,
    required: true
  }
})

function goToLink() {
  if (props.link.url) {
    uni.setClipboardData({
      data: props.link.url,
      success: () => {
        uni.showToast({
          title: '链接已复制',
          icon: 'success'
        })
      }
    })
  }
}
</script>

<style  scoped>

.friend-link-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.friend-link-card:active {
  background: #f5f5f5;
}

.card-content {
  display: flex;
  align-items: center;
  gap: 16rpx;
  flex: 1;
  min-width: 0;
}

.avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: #f5f5f5;
  border: 2rpx solid #f0f0f0;
  flex-shrink: 0;
}

.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  min-width: 0;
}

.link-name {
  font-size: 30rpx;
  color: #1a1a1a;
  font-weight: 500;
}

.link-url {
  font-size: 22rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.link-desc {
  font-size: 24rpx;
  color: #888;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.arrow {
  font-size: 36rpx;
  color: #bbb;
  flex-shrink: 0;
}
</style>
