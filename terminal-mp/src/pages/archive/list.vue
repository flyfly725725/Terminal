<template>
    <view class="page-shell page-archive-list" :class="themeStore.themeClass">
        <AppHeader variant="page" title="归档" />
        <view class="archive-content">
            <view class="archive-heading">
                <text class="archive-title">归档</text>
                <text class="archive-total tabular-nums">共 {{ total }} 篇文章</text>
            </view>
            <ArchiveTimeline :archive-list="archiveList" />
            <EmptyState v-if="!loading && !archiveList.length" text="暂无归档" />
            <LoadMore v-else :loading="loading" :finished="finished"
                    finished-text="已经到最早的记录" @load="loadMore" />
        </view>
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { getArchivePageList } from '@/api/archive'
import { useThemeStore } from '@/stores/theme'
import ArchiveTimeline from '@/components/ArchiveTimeline.vue'
import LoadMore from '@/components/LoadMore.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const archiveList = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

/**
 * 将接口月份转为中文年月，供归档卡片统一展示。
 */
function formatMonth(month) {
    if (!month) return ''
    const parts = month.toString().split('-')
    return parts.length === 2 ? `${parts[0]} 年 ${Number(parts[1])} 月` : month.toString()
}

/**
 * 将归档接口字段映射为时间线卡片需要的文章结构。
 */
function processArchiveData(data) {
    if (!Array.isArray(data)) return []
    return data.map(group => ({
        date: formatMonth(group.month),
        articles: (group.articles || []).map(article => ({
            id: article.id,
            title: article.title,
            cover: article.cover,
            createTime: article.createDate
        }))
    }))
}

/**
 * 每页读取五十篇文章并合并跨页月份，刷新失败时保留现有归档。
 */
async function loadArchives(isRefresh = false) {
    if (loading.value || (!isRefresh && finished.value)) return
    const page = isRefresh ? 1 : current.value
    loading.value = true
    try {
        const res = await getArchivePageList({ current: page, size: 50 })
        if (res.success) {
            const processedData = processArchiveData(res.data || [])
            const merged = isRefresh ? [] : archiveList.value.map(group => ({
                ...group, articles: [...group.articles]
            }))
            processedData.forEach(group => {
                const existing = merged.find(item => item.date === group.date)
                if (existing) existing.articles.push(...group.articles)
                else merged.push(group)
            })
            archiveList.value = merged
            const count = processedData.reduce((sum, group) => sum + group.articles.length, 0)
            const loaded = merged.reduce((sum, group) => sum + group.articles.length, 0)
            total.value = Number(res.total ?? loaded)
            finished.value = res.pages != null ? page >= Number(res.pages)
                    : res.total != null ? loaded >= total.value : count < 50
            current.value = page + 1
        }
    } catch (error) {
        console.error('加载归档失败:', error)
    } finally {
        loading.value = false
    }
}

/**
 * 从触底或加载按钮继续读取下一页归档。
 */
function loadMore() {
    loadArchives()
}

onLoad(() => { loadArchives() })
onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
onPullDownRefresh(async () => {
    await loadArchives(true)
    uni.stopPullDownRefresh()
})
onReachBottom(loadMore)
</script>

<style lang="scss" scoped>
.archive-content {
    padding: 40rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
}
.archive-heading {
    display: flex;
    flex-wrap: wrap;
    align-items: baseline;
    justify-content: space-between;
    gap: 16rpx;
    margin-bottom: 32rpx;
}
.archive-title {
    color: var(--beui-foreground);
    font-size: 44rpx;
    font-weight: 600;
}
.archive-total {
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
</style>
