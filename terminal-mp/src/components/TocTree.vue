<template>
  <view class="toc-tree">
    <view
      v-for="(item, index) in tocList"
      :key="index"
      class="toc-item"
      :class="{ active: item.id === activeId }"
      :style="{ paddingLeft: (item.level - 1) * 32 + 'rpx' }"
      @click="scrollToHeading(item.id)"
    >
      <text class="toc-text">{{ item.text }}</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  tocList: {
    type: Array,
    default: () => []
  },
  activeId: {
    type: String,
    default: ''
  }
})

function scrollToHeading(id) {
  // #ifdef MP-WEIXIN
  uni.createSelectorQuery()
    .select(`#${id}`)
    .boundingClientRect((rect) => {
      if (rect) {
        uni.pageScrollTo({
          scrollTop: rect.top - 100,
          duration: 300
        })
      }
    })
    .exec()
  // #endif

  // #ifdef H5
  const element = document.getElementById(id)
  if (element) {
    element.scrollIntoView({
      behavior: 'smooth',
      block: 'start'
    })
  }
  // #endif
}
</script>

<style scoped>
.toc-tree {
  padding: 16rpx 0;
}

.toc-item {
  padding: 16rpx 24rpx;
  border-left: 4rpx solid transparent;
  transition: all 0.3s;
}

.toc-item.active {
  border-left-color: #409eff;
  background: #f0f7ff;
}

.toc-text {
  font-size: 28rpx;
  color: #666;
  line-height: 1.4;
}

.toc-item.active .toc-text {
  color: #409eff;
  font-weight: 500;
}
</style>
