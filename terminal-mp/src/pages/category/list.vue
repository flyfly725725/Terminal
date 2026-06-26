<template>
  <view class="page-category-list">
    <view class="category-list">
      <CategoryCard
        v-for="category in categories"
        :key="category.id"
        :category="category"
      />
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-if="!loading && categories.length === 0"
      text="暂无分类"
    />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategoryList } from '@/api/category'
import CategoryCard from '@/components/CategoryCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const categories = ref([])
const loading = ref(false)

async function loadCategories() {
  loading.value = true
  try {
    const res = await getCategoryList()
    if (res.success) {
      categories.value = res.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style  scoped>
.page-category-list {
  min-height: 100vh;
  background: #fafafa;
}

.category-list {
  background: #fff;
  padding: 0 32rpx;
  margin: 24rpx;
  border-radius: 12rpx;
}
</style>
