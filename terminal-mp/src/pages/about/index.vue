<template>
  <view class="page-shell page-about">
    <AppHeader />

    <view class="profile-section">
      <image v-if="blogSettings.avatar" :src="blogSettings.avatar" class="avatar" mode="aspectFill" />
      <view v-else class="terminal-avatar"><text decode>></text><text>_</text></view>
      <text class="eyebrow">ABOUT THIS BLOG</text>
      <text class="profile-name">{{ blogSettings.name || '终端旁的碎语' }}</text>
      <text class="profile-desc">{{ profileDescription }}</text>
      <button class="share-button" open-type="share">
        <text class="share-symbol">↗</text>
        <text>分享博客</text>
      </button>
    </view>

    <view class="statistics-line">
      <view class="stat-item">
        <text class="stat-value">{{ statistics.articleTotalCount || 0 }}</text>
        <text class="stat-label">文章</text>
      </view>
      <view class="stat-item">
        <text class="stat-value">{{ statistics.categoryTotalCount || 0 }}</text>
        <text class="stat-label">分类</text>
      </view>
      <view class="stat-item">
        <text class="stat-value">{{ statistics.tagTotalCount || 0 }}</text>
        <text class="stat-label">标签</text>
      </view>
      <view class="stat-item">
        <text class="stat-value">{{ formatCount(statistics.pvTotalCount) }}</text>
        <text class="stat-label">访问</text>
      </view>
    </view>

    <view class="menu-section">
      <view v-for="item in menuItems" :key="item.code" class="menu-item" @click="navigate(item.url)">
        <view class="menu-index" :class="item.tone">{{ item.code }}</view>
        <view class="menu-copy">
          <text class="menu-title">{{ item.title }}</text>
          <text class="menu-desc">{{ item.description }}</text>
        </view>
        <text class="menu-arrow">→</text>
      </view>
    </view>

    <view class="about-footer">
      <view class="footer-mark"><text decode>></text><text>_</text></view>
      <text class="footer-text">{{ blogSettings.footer || '持续写作，持续思考' }}</text>
      <text class="footer-version">TERMINAL NOTES · 2026</text>
    </view>
  </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { onPullDownRefresh, onShareAppMessage, onShow } from '@dcloudio/uni-app'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { getStatisticsInfo } from '@/api/statistics'
import AppHeader from '@/components/AppHeader.vue'
import { trackTab } from '@/utils/tab'

const blogSettingsStore = useBlogSettingsStore()
const blogSettings = computed(() => blogSettingsStore.settings)
const profileDescription = computed(() => {
  return blogSettings.value.description || blogSettings.value.introduction || '写清楚问题，也保留一点不确定。'
})
const statistics = ref({
  articleTotalCount: 0,
  categoryTotalCount: 0,
  tagTotalCount: 0,
  pvTotalCount: 0
})
const menuItems = [
  { code: 'AR', title: '文章归档', description: '按月份回看全部记录', url: '/pages/archive/list', tone: '' },
  { code: 'KB', title: '知识库', description: '持续维护的技术专题', url: '/pages/wiki/list', tone: 'blue' },
  { code: 'MM', title: '碎碎念', description: '不够长，但值得记下的片段', url: '/pages/memory/list', tone: 'coral' },
  { code: 'LK', title: '友情链接', description: '互联网上值得常去的地方', url: '/pages/friendlink/list', tone: 'amber' }
]

onShow(() => trackTab('/pages/about/index'))

async function loadStatistics() {
  try {
    const res = await getStatisticsInfo()
    if (res.success && res.data) statistics.value = { ...statistics.value, ...res.data }
  } catch (error) {
    console.error('加载统计信息失败:', error)
  }
}

function formatCount(value) {
  const count = Number(value || 0)
  return count >= 10000 ? `${(count / 10000).toFixed(1)}w` : count
}

function navigate(url) {
  uni.navigateTo({ url })
}

onPullDownRefresh(async () => {
  await Promise.all([loadStatistics(), blogSettingsStore.getBlogSettings()])
  uni.stopPullDownRefresh()
})

onShareAppMessage(() => ({
  title: blogSettings.value.name || '终端旁的碎语',
  path: '/pages/index/index'
}))

onMounted(loadStatistics)
</script>

<style scoped>
.profile-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 68rpx 40rpx 54rpx;
  text-align: center;
}

.avatar,
.terminal-avatar {
  width: 148rpx;
  height: 148rpx;
  margin-bottom: 30rpx;
  border: 8rpx solid #ffffff;
  border-radius: 50%;
  box-shadow: 0 0 0 1rpx #dfe4e0;
}

.terminal-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 3rpx;
  background: #17201c;
  color: #74e0b7;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 44rpx;
  font-weight: 700;
}

.profile-name {
  margin-top: 18rpx;
  color: #17201c;
  font-size: 44rpx;
  font-weight: 750;
  line-height: 1.4;
}

.profile-desc {
  max-width: 570rpx;
  margin-top: 14rpx;
  color: #4f5b55;
  font-size: 24rpx;
  line-height: 1.75;
}

.share-button {
  min-width: 206rpx;
  height: 74rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  margin-top: 30rpx;
  padding: 0 28rpx;
  border-radius: 10rpx;
  background: #17201c;
  color: #ffffff;
  font-size: 23rpx;
  line-height: 74rpx;
}

.share-symbol {
  color: #74e0b7;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 27rpx;
}

.statistics-line {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  padding: 34rpx 40rpx;
  border-top: 1rpx solid #dfe4e0;
  border-bottom: 1rpx solid #dfe4e0;
  background: #ffffff;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7rpx;
  border-right: 1rpx solid #dfe4e0;
}

.stat-item:last-child {
  border-right: none;
}

.stat-value {
  color: #17201c;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 30rpx;
  font-weight: 700;
}

.stat-label {
  color: #7f8984;
  font-size: 20rpx;
}

.menu-section {
  padding: 48rpx 40rpx 0;
}

.menu-item {
  min-height: 128rpx;
  display: grid;
  grid-template-columns: 70rpx minmax(0, 1fr) auto;
  align-items: center;
  gap: 24rpx;
  border-bottom: 1rpx solid #dfe4e0;
}

.menu-item:first-child {
  border-top: 2rpx solid #17201c;
}

.menu-item:active {
  background: #eef2ee;
}

.menu-index {
  width: 66rpx;
  height: 66rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12rpx;
  background: #e6f6ef;
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
  font-weight: 700;
}

.menu-index.blue {
  background: #e8f0f7;
  color: #315f86;
}

.menu-index.coral {
  background: #f9e9e5;
  color: #9d4938;
}

.menu-index.amber {
  background: #f8efd9;
  color: #8a5a13;
}

.menu-copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 7rpx;
}

.menu-title {
  color: #17201c;
  font-size: 27rpx;
  font-weight: 650;
}

.menu-desc {
  overflow: hidden;
  color: #7f8984;
  font-size: 20rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.menu-arrow {
  color: #7f8984;
  font-size: 28rpx;
}

.about-footer {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 40rpx 64rpx;
}

.footer-mark {
  width: 58rpx;
  height: 58rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10rpx;
  background: #17201c;
  color: #74e0b7;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 20rpx;
  font-weight: 700;
}

.footer-text {
  margin-top: 20rpx;
  color: #4f5b55;
  font-size: 21rpx;
}

.footer-version {
  margin-top: 7rpx;
  color: #9ba49f;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 16rpx;
}
</style>
