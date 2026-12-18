<template>
    <page-meta :page-style="themeStore.pageStyle" />
    <view class="page-shell page-tag-list" :class="themeStore.themeClass">
        <AppHeader variant="tab" title="标签" />
        <view class="tab-page-content" :class="contentEntryClass">
            <view class="page-intro">
                <text class="page-title">标签</text>
                <text class="page-subtitle">{{ tags.length }} 个关键词，连接文章里的想法。</text>
                <SearchBar v-model="keyword" placeholder="筛选标签..." />
            </view>
            <view v-if="!keyword && quickTags.length" class="compact-card">
                <text class="card-title">常读标签</text>
                <view class="tag-flow">
                    <TagCard v-for="tag in quickTags" :key="tag.id" :tag="tag" />
                </view>
            </view>
            <view class="compact-card">
                <view class="section-head">
                    <text class="card-title">全部标签</text>
                    <text class="result-count">{{ filteredTags.length }} 个</text>
                </view>
                <view v-for="group in groupedTags" :key="group.letter" class="tag-letter-group">
                    <text class="tag-letter">{{ group.letter }}</text>
                    <view class="tag-flow">
                        <TagCard v-for="tag in group.tags" :key="tag.id" :tag="tag" />
                    </view>
                </view>
                <view v-if="loading" class="loading-state"><view class="loading-spinner" /></view>
                <EmptyState v-else-if="filteredTags.length === 0" :text="keyword ? '没有匹配的标签' : '暂无标签'" />
            </view>
        </view>
        <CustomTabBar current="/pages/tag/list" />
    </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getTagList } from '@/api/tag'
import SearchBar from '@/components/SearchBar.vue'
import TagCard from '@/components/TagCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'
import CustomTabBar from '@/components/CustomTabBar.vue'
import { useThemeStore } from '@/stores/theme'
import { useTabPageTransition } from '@/composables/useTabPageTransition'
import { trackTab } from '@/utils/tab'

const themeStore = useThemeStore()
const { contentEntryClass } = useTabPageTransition('/pages/tag/list')
const tags = ref([])
const keyword = ref('')
const loading = ref(false)
onShow(() => {
    trackTab('/pages/tag/list')
    themeStore.applySystemTheme(themeStore.mode)
})
const quickTags = computed(() => tags.value.slice(0, 6))
const filteredTags = computed(() => {
    const word = keyword.value.trim().toLowerCase()
    if (!word) return tags.value
    return tags.value.filter(tag => (tag.name || '').toLowerCase().includes(word))
})
const groupedTags = computed(() => {
    const groupMap = new Map()
    filteredTags.value.forEach((tag) => {
        const name = String(tag.name || '').trim()
        const firstChar = name.charAt(0).toUpperCase()
        const letter = /^[A-Z]$/.test(firstChar) ? firstChar : '中'
        if (!groupMap.has(letter)) groupMap.set(letter, [])
        groupMap.get(letter).push(tag)
    })

    return Array.from(groupMap.entries())
        .sort(([left], [right]) => {
            if (left === '中') return 1
            if (right === '中') return -1
            return left.localeCompare(right)
        })
        .map(([letter, groupTags]) => ({ letter, tags: groupTags }))
})

/**
 * 读取标签索引，保留关键词筛选与字母分组所需的原始数据。
 */
async function loadTags() {
    loading.value = true
    try {
        const res = await getTagList()
        if (res.success) tags.value = res.data || []
    } catch (error) {
        console.error('加载标签失败:', error)
    } finally {
        loading.value = false
    }
}

onPullDownRefresh(async () => {
    await loadTags()
    uni.stopPullDownRefresh()
})

onMounted(loadTags)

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
.compact-card {
    margin: 0 28rpx 20rpx;
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.card-title { color: var(--beui-foreground); font-size: 28rpx; font-weight: 600; }
.section-head { align-items: center; margin-bottom: 12rpx; }
.result-count, .tag-letter { color: var(--beui-muted-foreground); font-size: 24rpx; }
.result-count { font-variant-numeric: tabular-nums; }
.tag-letter-group { padding: 24rpx 0; border-top: 1rpx solid var(--beui-border); }
.tag-letter { display: block; margin-bottom: 16rpx; font-weight: 600; }
.tag-flow { display: flex; flex-wrap: wrap; gap: 12rpx; }
.card-title + .tag-flow { margin-top: 24rpx; }
</style>
