<template>
    <page-meta :page-style="themeStore.pageStyle" />
    <view class="page-shell page-category-list" :class="themeStore.themeClass">
        <AppHeader variant="tab" title="分类" />
        <view class="tab-page-content" :class="contentEntryClass">
            <view class="page-intro">
                <text class="page-title">分类</text>
                <text class="page-subtitle">共 {{ categories.length }} 个分类，按主题探索文章。</text>
            </view>
            <view class="category-grid">
                <CategoryCard v-for="(category, index) in categories" :key="category.id"
                        :category="category" :index="index" />
            </view>
            <view v-if="loading" class="loading-state"><view class="loading-spinner" /></view>
            <EmptyState v-else-if="categories.length === 0" text="暂无分类" />
        </view>
        <CustomTabBar current="/pages/category/list" />
    </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getCategoryList } from '@/api/category'
import CategoryCard from '@/components/CategoryCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'
import CustomTabBar from '@/components/CustomTabBar.vue'
import { useThemeStore } from '@/stores/theme'
import { useTabPageTransition } from '@/composables/useTabPageTransition'
import { trackTab } from '@/utils/tab'

const themeStore = useThemeStore()
const { contentEntryClass } = useTabPageTransition('/pages/category/list')
const categories = ref([])
const loading = ref(false)

onShow(() => {
    trackTab('/pages/category/list')
    themeStore.applySystemTheme(themeStore.mode)
})

/**
 * 加载分类及篇数，刷新失败时保留已有主题列表。
 */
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

<style lang="scss" scoped>
.page-intro {
    padding: 36rpx 28rpx 24rpx;
    border: 0;
    background: var(--page-bg);
}
.page-title {
    display: block;
    margin: 0;
    color: var(--beui-foreground);
    font-size: 48rpx;
    font-weight: 600;
    line-height: 1.3;
    overflow-wrap: anywhere;
}
.page-subtitle {
    display: block;
    margin-top: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    font-variant-numeric: tabular-nums;
}
.category-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20rpx;
    padding: 0 28rpx 24rpx;
}
</style>
