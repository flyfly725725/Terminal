<template>
  <view class="tag-card" :class="{ emphasized }" @click="goToArticles">
    <text class="tag-name">{{ tag.name }}</text>
    <text v-if="tagCount !== null" class="tag-count">{{ tagCount }}</text>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  tag: { type: Object, required: true },
  emphasized: { type: Boolean, default: false }
})

const tagCount = computed(() => props.tag.count ?? props.tag.articleCount ?? null)

function goToArticles() {
  uni.navigateTo({
    url: `/pages/tag/articles?id=${props.tag.id}&name=${encodeURIComponent(props.tag.name || '')}`
  })
}
</script>

<style scoped>
.tag-card {
  min-height: 68rpx;
  display: inline-flex;
  align-items: center;
  gap: 14rpx;
  padding: 12rpx 20rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 10rpx;
  background: #ffffff;
}

.tag-card:active {
  border-color: #9bd5bd;
  background: #e6f6ef;
}

.tag-card.emphasized {
  border-color: #b3ddca;
  background: #e6f6ef;
}

.tag-card.emphasized .tag-name {
  color: #087451;
  font-weight: 650;
}

.tag-name {
  color: #4f5b55;
  font-size: 24rpx;
}

.tag-count {
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 18rpx;
}
</style>
