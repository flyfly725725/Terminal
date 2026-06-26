<template>
  <view class="page-tag-list">
    <view class="tag-cloud">
      <TagCard
        v-for="tag in tags"
        :key="tag.id"
        :tag="tag"
      />
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-if="!loading && tags.length === 0"
      text="暂无标签"
    />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getTagList } from '@/api/tag'
import TagCard from '@/components/TagCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const tags = ref([])
const loading = ref(false)

async function loadTags() {
  loading.value = true
  try {
    const res = await getTagList()
    if (res.success) {
      tags.value = res.data || []
    }
  } catch (error) {
    console.error('加载标签失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadTags()
})
</script>

<style  scoped>


.page-tag-list {
  min-height: 100vh;
  background: #fafafa;
  padding: 24rpx;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  background: #fff;
  padding: 24rpx;
  border-radius: 12rpx;
}
</style>
