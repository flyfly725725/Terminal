<template>
  <view class="page-friendlink-list">
    <!-- 友链列表 -->
    <view class="friendlink-container">
      <view class="friendlink-list">
        <FriendLinkCard
          v-for="link in links"
          :key="link.id"
          :link="link"
        />
      </view>
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-if="!loading && links.length === 0"
      text="暂无友情链接"
    />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { getFriendLinkList } from '@/api/friendlink'
import FriendLinkCard from '@/components/FriendLinkCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const links = ref([])
const loading = ref(false)

async function loadLinks() {
  loading.value = true
  try {
    const res = await getFriendLinkList()
    if (res.success && res.data) {
      links.value = res.data.friendLinkList || []
    }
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

onMounted(() => {
  loadLinks()
})
</script>

<style  scoped>


.page-friendlink-list {
  min-height: 100vh;
  background: #fafafa;
}

.friendlink-container {
  background: #fff;
  padding: 0 32rpx;
  margin: 24rpx;
  border-radius: 12rpx;
}
</style>
