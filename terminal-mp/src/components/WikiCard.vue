<template>
  <view class="wiki-card" @click="goToDetail">
    <view class="card-header">
      <image
        v-if="wiki.cover"
        :src="wiki.cover"
        class="cover-image"
        mode="aspectFill"
      />
      <view v-else class="cover-placeholder">
        <text class="placeholder-icon">📖</text>
      </view>
    </view>
    <view class="card-body">
      <text class="wiki-title">{{ wiki.title }}</text>
      <text class="wiki-desc">{{ wiki.summary }}</text>
      <view class="card-footer">
        <text class="article-count">{{ wiki.articleCount || 0 }} 篇文章</text>
        <text v-if="wiki.isTop" class="top-badge">置顶</text>
      </view>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  wiki: {
    type: Object,
    required: true
  }
})

function goToDetail() {
  const wikiId = Number(props.wiki.id)
  const articleId = Number(props.wiki.firstArticleId)

  if (articleId) {
    uni.navigateTo({
      url: `/pages/wiki/detail?id=${wikiId}&articleId=${articleId}&article_id=${articleId}`
    })
  } else {
    uni.navigateTo({
      url: `/pages/wiki/detail?id=${wikiId}`
    })
  }
}
</script>

<style  scoped>

.wiki-card {
  background: #fff;
  border: 1rpx solid #f0f0f0;
  border-radius: 12rpx;
  overflow: hidden;
}

.wiki-card:active {
  transform: translateY(-2rpx);
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.card-header {
  position: relative;
}

.cover-image {
  width: 100%;
  height: 280rpx;
}

.cover-placeholder {
  width: 100%;
  height: 280rpx;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 80rpx;
}

.card-body {
  padding: 24rpx;
}

.wiki-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1a1a1a;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.wiki-desc {
  font-size: 24rpx;
  color: #888;
  margin-top: 8rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f0f0f0;
}

.article-count {
  font-size: 22rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
}

.top-badge {
  font-size: 22rpx;
  color: #ef4444;
  background: #fef2f2;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
}
</style>
