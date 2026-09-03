<template>
  <view class="wiki-card" @click="goToDetail">
    <image v-if="wiki.cover" :src="wiki.cover" class="cover-image" mode="aspectFill" />
    <view v-else class="cover-placeholder">
      <text class="cover-code">KB</text>
      <view class="shelf-lines"><text></text><text></text><text></text></view>
      <text class="cover-index">{{ displayIndex }}</text>
    </view>
    <view class="card-body">
      <view class="card-kicker">
        <text>KNOWLEDGE BASE</text>
        <text v-if="wiki.isTop" class="top-badge">置顶</text>
      </view>
      <text class="wiki-title">{{ wiki.title }}</text>
      <text class="wiki-desc">{{ wiki.summary || '持续整理与维护的专题内容。' }}</text>
      <view class="card-footer">
        <text>{{ wiki.articleCount || 0 }} 篇文章</text>
        <text class="card-arrow">开始阅读 →</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  wiki: { type: Object, required: true },
  index: { type: Number, default: 0 }
})

const displayIndex = computed(() => String(props.index + 1).padStart(2, '0'))

function goToDetail() {
  const wikiId = Number(props.wiki.id)
  const articleId = Number(props.wiki.firstArticleId)
  const query = articleId ? `&articleId=${articleId}&article_id=${articleId}` : ''
  uni.navigateTo({ url: `/pages/wiki/detail?id=${wikiId}${query}` })
}
</script>

<style scoped>
.wiki-card {
  overflow: hidden;
  border: 1rpx solid #dfe4e0;
  border-radius: 14rpx;
  background: #ffffff;
}

.wiki-card:active {
  border-color: #0b9b6d;
}

.cover-image,
.cover-placeholder {
  width: 100%;
  height: 300rpx;
}

.cover-placeholder {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background-color: #22342d;
  background-image: linear-gradient(rgba(255, 255, 255, 0.07) 1rpx, transparent 1rpx),
    linear-gradient(90deg, rgba(255, 255, 255, 0.07) 1rpx, transparent 1rpx);
  background-size: 48rpx 48rpx;
}

.cover-code {
  position: absolute;
  top: 26rpx;
  left: 28rpx;
  color: #7be0b9;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 22rpx;
  font-weight: 700;
}

.shelf-lines {
  width: 330rpx;
  display: flex;
  flex-direction: column;
  gap: 22rpx;
}

.shelf-lines text {
  height: 16rpx;
  border-radius: 3rpx;
  background: #5fc59d;
}

.shelf-lines text:nth-child(2) {
  width: 76%;
  background: #8db8d6;
}

.shelf-lines text:nth-child(3) {
  width: 52%;
  background: #e2ba61;
}

.cover-index {
  position: absolute;
  right: 26rpx;
  bottom: 18rpx;
  color: rgba(255, 255, 255, 0.38);
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 48rpx;
  font-weight: 700;
}

.card-body {
  padding: 30rpx;
}

.card-kicker,
.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-kicker {
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 17rpx;
  font-weight: 700;
}

.top-badge {
  color: #9d4938;
}

.wiki-title {
  display: block;
  margin-top: 14rpx;
  overflow: hidden;
  color: #17201c;
  font-size: 34rpx;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.wiki-desc {
  display: -webkit-box;
  margin-top: 10rpx;
  overflow: hidden;
  color: #4f5b55;
  font-size: 23rpx;
  line-height: 1.65;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.card-footer {
  margin-top: 26rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #dfe4e0;
  color: #7f8984;
  font-size: 20rpx;
}

.card-arrow {
  color: #087451;
}
</style>
