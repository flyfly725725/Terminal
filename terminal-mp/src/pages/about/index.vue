<template>
  <view class="page-about">
    <!-- 博主信息 -->
    <view class="profile-section">
      <view class="profile-card">
        <image
          :src="blogSettings.avatar || '/static/images/default-avatar.png'"
          class="avatar"
          mode="aspectFill"
        />
        <text class="blog-name">{{ blogSettings.name }}</text>
        <text class="blog-desc">{{ blogSettings.description }}</text>
      </view>
    </view>

    <!-- 统计信息 -->
    <view class="statistics-section">
      <view class="statistics-card">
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
          <text class="stat-value">{{ statistics.pvTotalCount || 0 }}</text>
          <text class="stat-label">访问</text>
        </view>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="menu-card">
        <view class="menu-item" @click="goToArchive">
          <text class="menu-icon">📅</text>
          <text class="menu-text">文章归档</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToWiki">
          <text class="menu-icon">📚</text>
          <text class="menu-text">知识库</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToMemory">
          <text class="menu-icon">💭</text>
          <text class="menu-text">碎碎念</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToFriendLink">
          <text class="menu-icon">🔗</text>
          <text class="menu-text">友情链接</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 页脚 -->
    <view class="footer-section">
      <text class="footer-text">{{ blogSettings.footer || '终端旁的碎语' }}</text>
      <text class="footer-version">v1.0.0</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { getStatisticsInfo } from '@/api/statistics'

const blogSettingsStore = useBlogSettingsStore()
const blogSettings = computed(() => blogSettingsStore.settings)

const statistics = ref({
  articleTotalCount: 0,
  categoryTotalCount: 0,
  tagTotalCount: 0,
  pvTotalCount: 0
})

async function loadStatistics() {
  try {
    const res = await getStatisticsInfo()
    if (res.success && res.data) {
      statistics.value = {
        ...statistics.value,
        ...res.data
      }
    }
  } catch (error) {
    console.error('加载统计信息失败:', error)
  }
}

function goToArchive() {
  uni.navigateTo({ url: '/pages/archive/list' })
}

function goToWiki() {
  uni.navigateTo({ url: '/pages/wiki/list' })
}

function goToMemory() {
  uni.navigateTo({ url: '/pages/memory/list' })
}

function goToFriendLink() {
  uni.navigateTo({ url: '/pages/friendlink/list' })
}

onMounted(() => {
  loadStatistics()
})
</script>

<style  scoped>


.page-about {
  min-height: 100vh;
  background: #fafafa;
}

.profile-section {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  padding: 80rpx 32rpx 60rpx;
}

.profile-card {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  border: 6rpx solid rgba(255, 255, 255, 0.3);
  margin-bottom: 24rpx;
}

.blog-name {
  font-size: 36rpx;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8rpx;
}

.blog-desc {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  text-align: center;
}

.statistics-section {
  padding: 0 32rpx;
  margin-top: -40rpx;
}

.statistics-card {
  display: flex;
  justify-content: space-around;
  background: #fff;
  border-radius: 12rpx;
  padding: 32rpx 0;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.stat-value {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
}

.stat-label {
  font-size: 22rpx;
  color: #888;
}

.menu-section {
  padding: 32rpx 32rpx;
}

.menu-card {
  background: #fff;
  border-radius: 12rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 32rpx 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:active {
  background: #f5f5f5;
}

.menu-icon {
  font-size: 40rpx;
  margin-right: 24rpx;
}

.menu-text {
  flex: 1;
  font-size: 30rpx;
  color: #1a1a1a;
}

.menu-arrow {
  font-size: 36rpx;
  color: #bbb;
}

.footer-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 32rpx;
  gap: 12rpx;
}

.footer-text {
  font-size: 24rpx;
  color: #888;
}

.footer-version {
  font-size: 22rpx;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  color: #bbb;
}
</style>
