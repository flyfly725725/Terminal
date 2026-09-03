<template>
  <view class="page-shell page-friendlink-list">
    <AppHeader variant="page" title="友情链接" />

    <view class="page-intro compact">
      <text class="eyebrow">FRIENDS ON THE WEB</text>
      <text class="page-title">友情链接</text>
      <text class="page-subtitle">互联网上值得常去的地方。点击条目即可复制链接。</text>
    </view>
    <view class="friendlink-section">
      <view class="list-head">
        <text>LINK DIRECTORY</text>
        <text>{{ links.length }} SITES</text>
      </view>
      <view class="friendlink-list">
        <FriendLinkCard v-for="link in links" :key="link.id" :link="link" />
      </view>
    </view>
    <EmptyState v-if="!loading && links.length === 0" text="暂无友情链接" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { getFriendLinkList } from '@/api/friendlink'
import FriendLinkCard from '@/components/FriendLinkCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const links = ref([])
const loading = ref(false)

async function loadLinks() {
  loading.value = true
  try {
    const res = await getFriendLinkList()
    if (res.success && res.data) links.value = res.data.friendLinkList || []
  } catch (error) {
    console.error('加载友链失败:', error)
  } finally {
    loading.value = false
  }
}

onPullDownRefresh(async () => {
  await loadLinks()
  uni.stopPullDownRefresh()
})
onMounted(loadLinks)
</script>

<style scoped>
.friendlink-section {
  padding: 42rpx 40rpx 0;
}

.list-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 18rpx;
  border-bottom: 2rpx solid #17201c;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 17rpx;
}
</style>
