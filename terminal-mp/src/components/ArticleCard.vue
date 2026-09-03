<template>
  <view class="article-card" :class="{ featured }" @click="goToDetail">
    <template v-if="featured">
      <view class="featured-visual">
        <image v-if="article.cover" :src="article.cover" class="featured-cover" mode="aspectFill" />
        <view v-else class="terminal-visual">
          <view class="terminal-window">
            <view class="window-dots"><text></text><text></text><text></text></view>
            <view class="code-line short"></view>
            <view class="code-line"></view>
            <view class="code-line medium"></view>
            <view class="cursor"></view>
          </view>
          <text class="visual-index">01</text>
        </view>
      </view>
      <view class="featured-content">
        <text class="article-topic">本周精选 · {{ topicName }}</text>
        <text class="featured-title">{{ article.title }}</text>
        <text v-if="article.summary" class="featured-summary">{{ article.summary }}</text>
        <view class="article-meta featured-meta">
          <text>{{ displayDate }}</text>
          <text v-if="article.readNum !== undefined">{{ article.readNum || 0 }} 阅读</text>
        </view>
      </view>
    </template>

    <template v-else>
      <view class="article-content">
        <text class="article-topic" :class="topicTone">{{ topicName }}</text>
        <text class="article-title">{{ article.title }}</text>
        <text v-if="showSummary && article.summary" class="article-summary">{{ article.summary }}</text>
        <view class="article-meta">
          <text v-if="article.author">{{ article.author }}</text>
          <text>{{ displayDate }}</text>
          <text v-if="article.readNum !== undefined">{{ article.readNum || 0 }} 阅读</text>
          <text v-if="article.isTop" class="top-mark">置顶</text>
        </view>
      </view>
      <view class="article-media">
        <image v-if="article.cover" :src="article.cover" class="article-cover" mode="aspectFill" />
        <view v-else class="cover-placeholder" :class="coverTone">
          <text class="cover-symbol">{{ coverSymbol }}</text>
          <text class="cover-number">{{ displayIndex }}</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { formatDate } from '@/utils/format'

const props = defineProps({
  article: { type: Object, required: true },
  featured: { type: Boolean, default: false },
  index: { type: Number, default: 0 },
  showSummary: { type: Boolean, default: true }
})

const tags = computed(() => props.article.tags || props.article.tagList || [])
const topicName = computed(() => props.article.category?.name || tags.value[0]?.name || '技术随笔')
const displayDate = computed(() => formatDate(props.article.createTime || props.article.createDate || ''))
const topicTone = computed(() => `tone-${props.index % 3}`)
const coverTone = computed(() => `cover-tone-${props.index % 4}`)
const coverSymbol = computed(() => ['{ }', '</>', '# _', '[ ]'][props.index % 4])
const displayIndex = computed(() => String(props.index + 1).padStart(2, '0'))

function goToDetail() {
  uni.navigateTo({ url: `/pages/article/detail?id=${Number(props.article.id)}` })
}
</script>

<style scoped>
.article-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 168rpx;
  gap: 22rpx;
  padding: 26rpx 0;
  border-bottom: 1rpx solid #dfe4e0;
  background: transparent;
}

.article-card:active {
  opacity: 0.72;
}

.article-card.featured {
  display: block;
  padding: 0;
  border-bottom: none;
  background: #17201c;
  color: #ffffff;
}

.article-content {
  min-width: 0;
}

.article-topic {
  display: inline-flex;
  width: fit-content;
  padding: 5rpx 12rpx;
  border-radius: 6rpx;
  background: #e6f6ef;
  color: #087451;
  font-size: 20rpx;
  font-weight: 650;
  line-height: 1.4;
}

.article-topic.tone-1 {
  background: #f9e9e5;
  color: #9d4938;
}

.article-topic.tone-2 {
  background: #e8f0f7;
  color: #315f86;
}

.featured-title,
.featured-summary,
.article-summary {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
}

.article-title {
  display: block;
  overflow: hidden;
  margin-top: 14rpx;
  color: #17201c;
  font-size: 30rpx;
  font-weight: 680;
  line-height: 1.4;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-summary {
  margin-top: 9rpx;
  color: #4f5b55;
  font-size: 23rpx;
  line-height: 1.6;
  -webkit-line-clamp: 2;
}

.article-meta {
  display: flex;
  flex-wrap: nowrap;
  gap: 12rpx;
  margin-top: 14rpx;
  overflow: hidden;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
  white-space: nowrap;
}

.article-meta text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.top-mark {
  color: #b97a1b;
}

.article-media,
.article-cover,
.cover-placeholder {
  width: 168rpx;
  height: 168rpx;
}

.article-cover,
.cover-placeholder {
  border-radius: 10rpx;
}

.cover-placeholder {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 20rpx;
  background: #e6f6ef;
  color: #087451;
}

.cover-tone-1 {
  background: #f9e9e5;
  color: #9d4938;
}

.cover-tone-2 {
  background: #e8f0f7;
  color: #315f86;
}

.cover-tone-3 {
  background: #f8efd9;
  color: #8a5a13;
}

.cover-symbol {
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 28rpx;
  font-weight: 700;
}

.cover-number {
  align-self: flex-end;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 44rpx;
  font-weight: 700;
  opacity: 0.48;
}

.featured-visual {
  height: 330rpx;
  overflow: hidden;
}

.featured-cover,
.terminal-visual {
  width: 100%;
  height: 100%;
}

.terminal-visual {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #22342d;
  background-image: linear-gradient(rgba(255, 255, 255, 0.07) 1rpx, transparent 1rpx),
    linear-gradient(90deg, rgba(255, 255, 255, 0.07) 1rpx, transparent 1rpx);
  background-size: 48rpx 48rpx;
}

.terminal-window {
  position: relative;
  width: 430rpx;
  height: 220rpx;
  padding: 68rpx 36rpx 20rpx;
  border: 1rpx solid rgba(213, 240, 229, 0.38);
  border-radius: 12rpx;
  background: rgba(11, 20, 16, 0.76);
  box-shadow: 36rpx 34rpx 0 rgba(11, 155, 109, 0.28);
  transform: rotate(-2deg);
}

.window-dots {
  position: absolute;
  top: 22rpx;
  left: 28rpx;
  display: flex;
  gap: 10rpx;
}

.window-dots text {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #d7674f;
}

.window-dots text:nth-child(2) {
  background: #d0a143;
}

.window-dots text:nth-child(3) {
  background: #5fc59d;
}

.code-line {
  width: 86%;
  height: 10rpx;
  margin-bottom: 18rpx;
  border-radius: 4rpx;
  background: #5fc59d;
}

.code-line.short {
  width: 42%;
  background: #e2ba61;
}

.code-line.medium {
  width: 68%;
  background: #8db8d6;
}

.cursor {
  width: 14rpx;
  height: 18rpx;
  background: #d7f6ea;
}

.visual-index {
  position: absolute;
  right: 28rpx;
  bottom: 20rpx;
  color: rgba(255, 255, 255, 0.38);
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 54rpx;
  font-weight: 700;
}

.featured-content {
  padding: 40rpx;
}

.featured-content .article-topic {
  padding: 0;
  background: transparent;
  color: #7be0b9;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 21rpx;
}

.featured-title {
  margin-top: 18rpx;
  color: #ffffff;
  font-size: 40rpx;
  font-weight: 700;
  line-height: 1.45;
  -webkit-line-clamp: 2;
}

.featured-summary {
  margin-top: 16rpx;
  color: #b9c6c0;
  font-size: 25rpx;
  line-height: 1.7;
  -webkit-line-clamp: 2;
}

.featured-meta {
  color: #88978f;
}
</style>
