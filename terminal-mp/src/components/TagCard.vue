<template>
  <view class="tag-card" @click="goToArticles">
    <text class="tag-name"># {{ tag.name }}</text>
  </view>
</template>

<script setup>
const props = defineProps({
  tag: {
    type: Object,
    required: true
  }
})

function goToArticles() {
  uni.navigateTo({
    url: `/pages/tag/articles?id=${props.tag.id}&name=${props.tag.name}`
  })
}
</script>

<style  scoped>

.tag-card {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  background: #f5f5f5;
  border-radius: 9999rpx;
}

.tag-card:active {
  background: #10b981;
}

.tag-card:active .tag-name {
  color: #fff;
}

.tag-card:active .tag-count {
  color: rgba(255, 255, 255, 0.8);
}

.tag-name {
  font-size: 28rpx;
  color: #555;
  transition: color 0.2s ease;
}

.tag-count {
  font-size: 22rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
  transition: color 0.2s ease;
}
</style>
