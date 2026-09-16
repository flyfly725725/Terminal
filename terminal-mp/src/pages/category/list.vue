<template>
  <view class="page-shell page-category-list">
    <AppHeader />

    <view class="page-intro">
      <text class="eyebrow">EXPLORE BY TOPIC</text>
      <text class="page-title">分类</text>
      <text class="page-subtitle">沿着主题阅读，而不是被时间线推着走。</text>
      <text v-if="categories.length" class="intro-count">{{ categories.length }} 个主题</text>
    </view>

    <view class="category-grid">
      <CategoryCard
        v-for="(category, index) in categories"
        :key="category.id"
        :category="category"
        :index="index"
      />
    </view>

    <EmptyState v-if="!loading && categories.length === 0" text="暂无分类" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getCategoryList } from '@/api/category'
import CategoryCard from '@/components/CategoryCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'
import { trackTab } from '@/utils/tab'

const categories = ref([])
const loading = ref(false)

onShow(() => trackTab('/pages/category/list'))

async function loadCategories() {
  loading.value = true
  try {
    const res = await getCategoryList()
    if (res.success) categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  } finally {
    loading.value = false
  }
}

onPullDownRefresh(async () => {
  await loadCategories()
  uni.stopPullDownRefresh()
})

onMounted(loadCategories)
</script>

<style scoped>
.page-intro {
  position: relative;
}

.intro-count {
  position: absolute;
  right: 40rpx;
  bottom: 52rpx;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 20rpx;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20rpx;
  padding: 40rpx;
}
</style>
