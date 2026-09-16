<template>
  <view class="app-header" :style="headerStyle">
    <view class="header-main" :style="mainStyle">
      <template v-if="variant === 'brand'">
        <view class="brand" @click="goHome">
          <view class="brand-mark">
            <text decode>></text>
            <text class="cursor">_</text>
          </view>
          <view class="brand-copy">
            <text class="brand-name">终端旁的碎语</text>
            <text class="brand-subtitle">TERMINAL NOTES</text>
          </view>
        </view>
        <view class="icon-button search-button" aria-label="搜索文章" @click="goSearch">
          <image class="header-icon" src="/static/icons/search-magnifier.png" mode="aspectFit" />
        </view>
      </template>

      <template v-else-if="variant === 'tab'">
        <text class="header-title">{{ title }}</text>
      </template>

      <template v-else>
        <view class="icon-button back-button" aria-label="返回" @click="goBack">
          <text class="back-symbol">‹</text>
        </view>
        <text class="header-title">{{ title }}</text>
        <button v-if="variant === 'detail'" class="icon-button share-button" open-type="share">
          <text class="share-symbol">↗</text>
        </button>
      </template>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'

const props = defineProps({
  variant: { type: String, default: 'brand' },
  title: { type: String, default: '' },
  backUrl: { type: String, default: '' }
})

const statusBarHeight = ref(0)
const navigationHeight = ref(58)
const rightInset = ref(16)

const headerStyle = computed(() => ({
  height: `${statusBarHeight.value + navigationHeight.value}px`,
  paddingTop: `${statusBarHeight.value}px`
}))

const mainStyle = computed(() => ({
  height: `${navigationHeight.value}px`,
  paddingRight: `${rightInset.value}px`
}))

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}

function goSearch() {
  uni.navigateTo({ url: '/pages/search/index' })
}

function goBack() {
  if (props.backUrl) {
    uni.switchTab({ url: props.backUrl })
    return
  }

  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
    return
  }
  goHome()
}

onMounted(() => {
  const systemInfo = typeof uni.getWindowInfo === 'function' ? uni.getWindowInfo() : uni.getSystemInfoSync()
  statusBarHeight.value = Number(systemInfo.statusBarHeight || 0)

  // #ifdef MP-WEIXIN
  const menuButton = uni.getMenuButtonBoundingClientRect()
  if (menuButton?.height) {
    const topGap = Math.max(menuButton.top - statusBarHeight.value, 0)
    navigationHeight.value = menuButton.height + topGap * 2
    rightInset.value = Math.max(systemInfo.windowWidth - menuButton.left + 8, 16)
  }
  // #endif
})
</script>

<style scoped>
.app-header {
  position: sticky;
  z-index: 50;
  top: 0;
  width: 100%;
  border-bottom: 1rpx solid rgba(223, 228, 224, 0.82);
  background: rgba(247, 248, 246, 0.96);
}

.header-main {
  position: relative;
  width: 100%;
  display: flex;
  align-items: center;
  padding-left: 40rpx;
}

.brand {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.brand-mark {
  width: 68rpx;
  height: 68rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rpx;
  flex: 0 0 auto;
  border-radius: 12rpx;
  background: #17201c;
  color: #74e0b7;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 29rpx;
  font-weight: 700;
  line-height: 1;
}

.cursor {
  animation: cursor-blink 1.2s steps(1) infinite;
}

.brand-copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3rpx;
}

.brand-name {
  overflow: hidden;
  color: #17201c;
  font-size: 28rpx;
  font-weight: 700;
  line-height: 1.2;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.brand-subtitle {
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 14rpx;
  font-weight: 600;
  line-height: 1.2;
}

.icon-button {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  padding: 0;
  border: 1rpx solid #dfe4e0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.78);
  line-height: 1;
}

.icon-button:active {
  background: #eef2ee;
  transform: scale(0.96);
}

.search-button,
.share-button {
  margin-left: auto;
}

.header-icon {
  width: 34rpx;
  height: 34rpx;
}

.back-button {
  margin-right: 20rpx;
}

.back-symbol {
  margin-top: -4rpx;
  color: #17201c;
  font-family: Arial, sans-serif;
  font-size: 56rpx;
  font-weight: 300;
}

.header-title {
  min-width: 0;
  overflow: hidden;
  color: #17201c;
  font-size: 28rpx;
  font-weight: 650;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.share-symbol {
  color: #17201c;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 30rpx;
}

@keyframes cursor-blink {
  0%, 48% { opacity: 1; }
  49%, 100% { opacity: 0.16; }
}
</style>
