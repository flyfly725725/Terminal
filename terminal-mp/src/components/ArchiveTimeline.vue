<template>
  <view class="archive-timeline">
    <view v-for="(group, groupIndex) in archiveList" :key="`${group.date}-${groupIndex}`" class="timeline-group">
      <view class="group-header">
        <text class="group-index">{{ String(groupIndex + 1).padStart(2, '0') }}</text>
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
          <text class="article-date">{{ article.createTime }}</text>
          <text class="article-title">{{ article.title }}</text>
          <text class="article-arrow">→</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
defineProps({
  archiveList: { type: Array, default: () => [] }
})

function goToDetail(id) {
  uni.navigateTo({ url: `/pages/article/detail?id=${Number(id)}` })
}
</script>

<style scoped>
.timeline-group {
  margin-bottom: 54rpx;
}

.group-header {
  display: grid;
  grid-template-columns: 44rpx 1fr auto;
  align-items: center;
  gap: 18rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #17201c;
}

.group-index {
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
  font-weight: 700;
}

.group-date {
  color: #17201c;
  font-size: 32rpx;
  font-weight: 700;
}

.article-count {
  color: #7f8984;
  font-size: 20rpx;
}

.article-item {
  min-height: 98rpx;
  display: grid;
  grid-template-columns: 132rpx minmax(0, 1fr) auto;
  align-items: center;
  gap: 18rpx;
  border-bottom: 1rpx solid #dfe4e0;
}

.article-item:active {
  background: #eef2ee;
}

.article-date {
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 18rpx;
}

.article-title {
  overflow: hidden;
  color: #17201c;
  font-size: 25rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-arrow {
  color: #7f8984;
  font-size: 27rpx;
}
</style>
