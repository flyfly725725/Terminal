<template>
  <view class="archive-timeline">
    <view
      v-for="(group, index) in archiveList"
      :key="index"
      class="timeline-group"
    >
      <view class="group-header">
        <view class="timeline-dot"></view>
        <text class="group-date">{{ group.date }}</text>
        <text class="article-count">{{ group.articles.length }} 篇</text>
      </view>
      <view class="group-articles">
        <view
          v-for="article in group.articles"
          :key="article.id"
          class="article-item"
          @click="goToDetail(article.id)"
        >
          <view class="article-dot"></view>
          <view class="article-info">
            <text class="article-title">{{ article.title }}</text>
            <text class="article-date">{{ article.createTime }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
defineProps({
  archiveList: {
    type: Array,
    default: () => []
  }
})

function goToDetail(id) {
  uni.navigateTo({
    url: `/pages/article/detail?id=${Number(id)}`
  })
}
</script>

<style  scoped>

.archive-timeline {
  padding: 0 24rpx;
}

.timeline-group {
  margin-bottom: 40rpx;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
  position: relative;
}

.timeline-dot {
  width: 20rpx;
  height: 20rpx;
  background: #10b981;
  border-radius: 50%;
  position: relative;
  z-index: 1;
}

.group-date {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.article-count {
  font-size: 22rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
  background: #f5f5f5;
  padding: 4rpx 16rpx;
  border-radius: 9999rpx;
}

.group-articles {
  padding-left: 12rpx;
  border-left: 2rpx solid #f0f0f0;
  margin-left: 9rpx;
}

.article-item {
  display: flex;
  align-items: flex-start;
  gap: 24rpx;
  padding: 16rpx 0;
  padding-left: 24rpx;
  position: relative;
}

.article-item:active {
  background: #f5f5f5;
}

.article-dot {
  width: 12rpx;
  height: 12rpx;
  background: #bbb;
  border-radius: 50%;
  position: absolute;
  left: -6rpx;
  top: 28rpx;
}

.article-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.article-title {
  font-size: 28rpx;
  color: #1a1a1a;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-date {
  font-size: 22rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
  margin-left: 16rpx;
  flex-shrink: 0;
}
</style>
