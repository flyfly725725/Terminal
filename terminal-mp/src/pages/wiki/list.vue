<template>
  <view class="page-wiki-list">
    <view class="wiki-list">
      <WikiCard
        v-for="wiki in wikis"
        :key="wiki.id"
        :wiki="wiki"
      />
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-if="!loading && wikis.length === 0"
      text="暂无知识库"
    />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { getWikiList } from '@/api/wiki'
import WikiCard from '@/components/WikiCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const wikis = ref([])
const loading = ref(false)

async function loadWikis() {
  loading.value = true
  try {
    const res = await getWikiList()
    if (res.success) {
      wikis.value = res.data || []
    }
  } catch (error) {
    console.error('加载知识库失败:', error)
  } finally {
    loading.value = false
  }
}

onPullDownRefresh(async () => {
  await loadWikis()
  uni.stopPullDownRefresh()
})

onMounted(() => {
  loadWikis()
})
</script>

<style  scoped>


.page-wiki-list {
  min-height: 100vh;
  background: #fafafa;
  padding: 24rpx;
}

.wiki-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
</style>
