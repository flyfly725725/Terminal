<template>
  <view class="category-card" @click="goToArticles">
    <view class="card-content">
      <view class="category-icon">📁</view>
      <view class="category-info">
        <text class="category-name">{{ category.name }}</text>
        <text class="category-count">{{ category.count || 0 }} 篇文章</text>
      </view>
    </view>
    <text class="arrow">›</text>
  </view>
</template>

<script setup>
const props = defineProps({
  category: {
    type: Object,
    required: true
  }
})

function goToArticles() {
  const categoryId = props.category.id ?? props.category.categoryId ?? props.category.category_id
  const categoryName = props.category.name ?? props.category.categoryName ?? ''

  if (categoryId === undefined || categoryId === null || categoryId === '') {
    console.error('分类 ID 为空:', props.category)
    uni.showToast({
      title: '分类 ID 为空',
      icon: 'none'
    })
    return
  }

  uni.navigateTo({
    url: `/pages/category/articles?id=${categoryId}&name=${encodeURIComponent(categoryName)}`
  })
}
</script>

<style  scoped>

.category-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.category-card:active {
  background: #f5f5f5;
}

.card-content {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.category-icon {
  font-size: 40rpx;
}

.category-info {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.category-name {
  font-size: 32rpx;
  font-weight: 500;
  color: #1a1a1a;
}

.category-count {
  font-size: 24rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #888;
}

.arrow {
  font-size: 36rpx;
  color: #bbb;
}
</style>
