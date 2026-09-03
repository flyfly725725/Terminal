<template>
  <view class="page-shell page-wiki-list">
    <AppHeader variant="page" title="知识库" />

    <view class="page-intro compact">
      <text class="eyebrow">KNOWLEDGE BASE</text>
      <text class="page-title">知识库</text>
      <text class="page-subtitle">把零散文章组织成可以持续阅读的专题。</text>
    </view>
    <view class="wiki-list">
      <WikiCard v-for="(wiki, index) in wikis" :key="wiki.id" :wiki="wiki" :index="index" />
    </view>
    <EmptyState v-if="!loading && wikis.length === 0" text="暂无知识库" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { getWikiList } from '@/api/wiki'
import WikiCard from '@/components/WikiCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const wikis = ref([])
const loading = ref(false)

async function loadWikis() {
  loading.value = true
  try {
    const res = await getWikiList()
    if (res.success) wikis.value = res.data || []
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
onMounted(loadWikis)
</script>

<style scoped>
.wiki-list {
  display: flex;
  flex-direction: column;
  gap: 28rpx;
  padding: 40rpx;
}
</style>
