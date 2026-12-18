<template>
    <view class="page-shell page-wiki-list" :class="themeStore.themeClass">
        <AppHeader variant="page" title="知识库" />
        <view class="wiki-content">
            <view class="wiki-heading">
                <text class="wiki-title">知识库</text>
                <text class="wiki-subtitle">持续整理与维护的专题内容。</text>
            </view>
            <view class="wiki-list">
                <WikiCard v-for="(wiki, index) in wikis" :key="wiki.id" :wiki="wiki" :index="index" />
            </view>
            <view v-if="loading" class="loading-state">
                <view class="loading-spinner" />
                <text class="loading-label">正在加载知识库</text>
            </view>
            <EmptyState v-else-if="!wikis.length" text="暂无知识库" />
        </view>
    </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getWikiList } from '@/api/wiki'
import { useThemeStore } from '@/stores/theme'
import WikiCard from '@/components/WikiCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const wikis = ref([])
const loading = ref(false)

/**
 * 读取专题卡片列表，刷新失败时保留已加载的知识库。
 */
async function loadWikis() {
    if (loading.value) return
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

onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
onPullDownRefresh(async () => {
    await loadWikis()
    uni.stopPullDownRefresh()
})
onMounted(loadWikis)
</script>

<style lang="scss" scoped>
.wiki-content {
    padding: 40rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
}
.wiki-heading {
    margin-bottom: 32rpx;
}
.wiki-title {
    display: block;
    color: var(--beui-foreground);
    font-size: 44rpx;
    font-weight: 600;
}
.wiki-subtitle {
    display: block;
    margin-top: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
}
.wiki-list {
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    gap: 20rpx;
}
@media (min-width: 600px) {
    .wiki-list {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}
</style>
