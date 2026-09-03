<template>
  <view class="category-card" @click="goToArticles">
    <view class="category-icon" :class="toneClass">
      <text>{{ iconMark }}</text>
    </view>
    <text class="category-count">{{ category.count || 0 }} ARTICLES</text>
    <text class="category-name">{{ category.name }}</text>
    <text class="category-desc">查看该主题下的全部文章与笔记</text>
    <text class="category-arrow">↗</text>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  category: { type: Object, required: true },
  index: { type: Number, default: 0 }
})

const toneClass = computed(() => `tone-${props.index % 4}`)
const iconMark = computed(() => ['{ }', '</>', '//', '[ ]'][props.index % 4])

function goToArticles() {
  const categoryId = props.category.id ?? props.category.categoryId ?? props.category.category_id
  const categoryName = props.category.name ?? props.category.categoryName ?? ''

  if (categoryId === undefined || categoryId === null || categoryId === '') {
    uni.showToast({ title: '分类 ID 为空', icon: 'none' })
    return
  }

  uni.navigateTo({
    url: `/pages/category/articles?id=${categoryId}&name=${encodeURIComponent(categoryName)}`
  })
}
</script>

<style scoped>
.category-card {
  position: relative;
  min-height: 330rpx;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  padding: 30rpx;
  overflow: hidden;
  border: 1rpx solid #dfe4e0;
  border-radius: 14rpx;
  background: #ffffff;
}

.category-card:active {
  border-color: #0b9b6d;
  background: #f5f8f5;
}

.category-icon {
  width: 68rpx;
  height: 68rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12rpx;
  background: #e6f6ef;
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 24rpx;
  font-weight: 700;
}

.category-icon.tone-1 {
  background: #f9e9e5;
  color: #9d4938;
}

.category-icon.tone-2 {
  background: #e8f0f7;
  color: #315f86;
}

.category-icon.tone-3 {
  background: #f8efd9;
  color: #8a5a13;
}

.category-count {
  margin-top: 36rpx;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 18rpx;
  font-weight: 600;
}

.category-name {
  margin-top: 10rpx;
  color: #17201c;
  font-size: 32rpx;
  font-weight: 700;
  line-height: 1.4;
}

.category-desc {
  margin-top: 8rpx;
  color: #4f5b55;
  font-size: 21rpx;
  line-height: 1.55;
}

.category-arrow {
  position: absolute;
  top: 30rpx;
  right: 28rpx;
  color: #7f8984;
  font-size: 28rpx;
}
</style>
