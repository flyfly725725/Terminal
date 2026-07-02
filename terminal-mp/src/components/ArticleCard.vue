<template>
  <view class="article-card" @click="goToDetail">
    <view class="card-body">
      <view class="card-main">
        <view class="card-content">
          <text class="article-title">{{ article.title }}</text>
          <text class="article-summary">{{ article.summary }}</text>
          <view class="article-meta">
            <text class="meta-date">{{ formatDate(article.createTime) }}</text>
            <view class="meta-tags" v-if="article.tagList && article.tagList.length">
              <text
                v-for="tag in article.tagList.slice(0, 2)"
                :key="tag.id"
                class="mini-tag"
              >
                {{ tag.name }}
              </text>
            </view>
          </view>
        </view>
        <image
          v-if="article.cover"
          :src="article.cover"
          class="article-cover"
          mode="aspectFill"
        />
      </view>
    </view>
  </view>
</template>

<script setup>
import { formatDate } from '@/utils/format'

const props = defineProps({
  article: {
    type: Object,
    required: true
  }
})

function goToDetail() {
  uni.navigateTo({
    url: `/pages/article/detail?id=${Number(props.article.id)}`
  })
}
</script>

<style  scoped>

.article-card {
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.article-card:active {
  background: #f5f5f5;
}

.card-body {
  padding: 32rpx 0;
}

.card-main {
  display: flex;
  gap: 24rpx;
}

.card-content {
  flex: 1;
  min-width: 0;
}

.article-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #1a1a1a;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.article-summary {
  font-size: 28rpx;
  color: #888;
  margin-top: 8rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-top: 12rpx;
}

.meta-date {
  font-size: 24rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #bbb;
}

.meta-tags {
  display: flex;
  gap: 8rpx;
}

.mini-tag {
  font-size: 22rpx;
  color: #16a34a;
  background: #f0fdf4;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
}

.article-cover {
  width: 200rpx;
  height: 140rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}
</style>
