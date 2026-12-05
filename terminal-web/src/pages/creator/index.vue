<template>
    <div class="creator-dashboard">
        <section class="dashboard-stats" aria-label="创作数据概览">
            <TiltCard v-for="item in statCards" :key="item.key" :max="2" :glare="false"
                      class-name="dashboard-stat-tilt">
                <Card size="compact" :interactive="item.clickable" class="dashboard-stat-card">
                    <CardContent class="dashboard-stat-body">
                        <span class="stat-label">{{ item.label }}</span>
                        <div class="stat-number">
                            <NumberTicker :value="item.value" locale="zh-CN" :duration="0.55"
                                          class-name="stat-value" />
                            <span class="stat-unit">{{ item.unit }}</span>
                        </div>
                        <button v-if="item.clickable" type="button" :class="['stat-card-trigger', CARD_TARGET_CLASS]"
                                :aria-label="`${item.label} ${item.value} ${item.unit}，进入${item.label}管理`"
                                @click="router.push(item.to)" />
                    </CardContent>
                </Card>
            </TiltCard>
        </section>

        <section v-if="frontendUserStore.isCreator" class="dashboard-actions" aria-label="快捷操作">
            <SharedLayoutBg :inset="0" pill-class="dashboard-action-pill" class="dashboard-action-grid">
                <button type="button" class="dashboard-action-item is-primary" @click="openArticleEditor">
                    写文章
                </button>
                <button type="button" class="dashboard-action-item" @click="openMemoryEditor">
                    写碎记
                </button>
                <router-link :to="{ path: '/creator/wiki/list', query: { action: 'create' } }"
                             class="dashboard-action-item">
                    新建知识库
                </router-link>
                <router-link to="/" class="dashboard-action-item">
                    返回首页
                </router-link>
            </SharedLayoutBg>
        </section>

        <Card size="compact" class="dashboard-section-card">
            <CardHeader class="dashboard-section-header">
                <CardTitle as="h2" class="dashboard-card-title">近一年文章发布</CardTitle>
            </CardHeader>
            <CardContent class="dashboard-section-body">
                <div class="dashboard-calendar-scroll">
                    <HeatCalendar v-if="calendarReady" :weeks="calendarWeeks" :end-date="calendarEndDate"
                                  :values="calendarValues" :max-count="maxDailyCount" unit="篇"
                                  :labels="calendarLabels" />
                    <div v-else class="dashboard-chart-placeholder dashboard-calendar-placeholder" role="status" aria-label="加载发布日历">
                        <Loader variant="comet" />
                    </div>
                </div>
            </CardContent>
        </Card>

        <Card size="compact" class="dashboard-section-card">
            <CardHeader class="dashboard-section-header">
                <CardTitle as="h2" class="dashboard-card-title">近一周文章访问量</CardTitle>
            </CardHeader>
            <CardContent class="dashboard-section-body">
                <ArticlePVLineChat v-if="pvReady" class="dashboard-pv-chart" :value="stats.pvStatistics" :height="160" beui />
                <div v-else class="dashboard-chart-placeholder dashboard-pv-placeholder" role="status" aria-label="加载访问量图表">
                    <Loader variant="comet" />
                </div>
            </CardContent>
        </Card>
    </div>

    <ArticleEditorDialog v-if="frontendUserStore.isCreator && articleEditorMounted" ref="articleEditorRef"
            scope="creator" @saved="refreshStatistics" />
    <MemoryEditorDialog v-if="frontendUserStore.isCreator && memoryEditorMounted" ref="memoryEditorRef"
            scope="creator" @saved="refreshStatistics" />
</template>

<script setup>
import {
    CARD_TARGET_CLASS, Card, CardContent, CardHeader, CardTitle,
    HeatCalendar, Loader, NumberTicker, SharedLayoutBg, TiltCard
} from 'beui-vue'
import { computed, defineAsyncComponent, onActivated, onBeforeUnmount, onDeactivated, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { addDays, differenceInCalendarWeeks, format, startOfWeek, subDays, subMonths, subWeeks } from 'date-fns'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { getCreatorStatistics } from '@/api/creator/dashboard'

defineOptions({ name: 'CreatorDashboard' })

const ArticlePVLineChat = defineAsyncComponent(() => import('@/components/ArticlePVLineChat.vue'))
const ArticleEditorDialog = defineAsyncComponent(() => import('@/components/ArticleEditorDialog.vue'))
const MemoryEditorDialog = defineAsyncComponent(() => import('@/components/MemoryEditorDialog.vue'))

const frontendUserStore = useFrontendUserStore()
const router = useRouter()
const articleEditorRef = ref(null)
const memoryEditorRef = ref(null)
const articleEditorMounted = ref(false)
const memoryEditorMounted = ref(false)
const pendingArticleOpen = ref(false)
const pendingMemoryOpen = ref(false)
const pvReady = ref(false)
const calendarReady = ref(false)

let deactivated = false
let statisticsRequestId = 0
let lastCalendarSignature = ''
let lastPvSignature = ''
let pvFrameId = 0
let calendarFrameId = 0

/**
 * 为没有创作权限的用户生成最近七天的零值 PV 曲线。
 */
function createEmptyPVStatistics() {
    const today = new Date()
    return {
        pvDates: Array.from({ length: 7 }, (_, index) => format(subDays(today, 6 - index), 'MM-dd')),
        pvCounts: Array(7).fill(0)
    }
}

const stats = ref({
    articleCount: 0,
    wikiCount: 0,
    memoryCount: 0,
    viewCount: 0,
    publishCalendar: {},
    pvStatistics: createEmptyPVStatistics()
})

const statCards = computed(() => {
    const isCreator = frontendUserStore.isCreator
    return [
        {
            key: 'article',
            label: '文章',
            value: Number(stats.value.articleCount || 0),
            unit: '篇',
            to: '/creator/article/list',
            clickable: isCreator
        },
        {
            key: 'wiki',
            label: '知识库',
            value: Number(stats.value.wikiCount || 0),
            unit: '个',
            to: '/creator/wiki/list',
            clickable: isCreator
        },
        {
            key: 'memory',
            label: '碎记',
            value: Number(stats.value.memoryCount || 0),
            unit: '条',
            to: '/creator/memory/list',
            clickable: isCreator
        },
        {
            key: 'view',
            label: '浏览量',
            value: Number(stats.value.viewCount || 0),
            unit: '次',
            to: '',
            clickable: false
        }
    ]
})

const today = new Date()
const calendarEndDate = new Date(Date.UTC(today.getFullYear(), today.getMonth(), today.getDate()))
const calendarWeekOptions = { weekStartsOn: 1 }
const calendarStart = subMonths(today, 12)
const calendarWeeks = differenceInCalendarWeeks(today, calendarStart, calendarWeekOptions) + 1
const calendarFirstMonday = subWeeks(startOfWeek(today, calendarWeekOptions), calendarWeeks - 1)
// 预计算近一年每一天的日期键，避免数据刷新时重复格式化 371 个日期。
const calendarDateKeys = Array.from({ length: calendarWeeks }, (_, week) => Array.from({ length: 7 }, (_, day) =>
    format(addDays(calendarFirstMonday, week * 7 + day), 'yyyy-MM-dd')
))
const calendarCounts = computed(() => {
    const counts = stats.value.publishCalendar || {}
    return calendarDateKeys.map(week => week.map(date => Number(counts[date] || 0)))
})
const maxDailyCount = computed(() => Math.max(1, ...calendarCounts.value.flat()))
const calendarValues = computed(() => calendarCounts.value.map(week => week.map(count => count / maxDailyCount.value)))
const calendarLabels = {
    less: '少', more: '多', cell: '{date}，发布 {count} 篇', cellUndated: '发布 {count} 篇',
    days: '{days} 天', level: '显示活跃度 {level}'
}

/**
 * 在首帧绘制完成后错峰挂载图表组件，避免首屏同时初始化大量热力图节点造成卡顿。
 */
function scheduleChartsReady() {
    if (pvReady.value && calendarReady.value) return
    if (pvFrameId) cancelAnimationFrame(pvFrameId)
    if (calendarFrameId) cancelAnimationFrame(calendarFrameId)
    pvFrameId = requestAnimationFrame(() => {
        pvFrameId = 0
        pvReady.value = true
        calendarFrameId = requestAnimationFrame(() => {
            calendarFrameId = 0
            calendarReady.value = true
        })
    })
}

/**
 * 按需加载并打开新建文章弹窗，减少进入数据看板时的初始挂载开销。
 */
function openArticleEditor() {
    if (articleEditorRef.value) {
        articleEditorRef.value.openCreate()
        return
    }
    pendingArticleOpen.value = true
    articleEditorMounted.value = true
}

/**
 * 按需加载并打开新建碎记弹窗，减少进入数据看板时的初始挂载开销。
 */
function openMemoryEditor() {
    if (memoryEditorRef.value) {
        memoryEditorRef.value.openCreate()
        return
    }
    pendingMemoryOpen.value = true
    memoryEditorMounted.value = true
}

watch(articleEditorRef, instance => {
    if (instance && pendingArticleOpen.value) {
        pendingArticleOpen.value = false
        instance.openCreate()
    }
})

watch(memoryEditorRef, instance => {
    if (instance && pendingMemoryOpen.value) {
        pendingMemoryOpen.value = false
        instance.openCreate()
    }
})

/**
 * 读取当前创作者的内容统计，仅在图表数据发生变化时更新对应引用以减少无效重绘。
 */
async function refreshStatistics() {
    if (!frontendUserStore.isCreator) {
        scheduleChartsReady()
        return
    }
    const requestId = ++statisticsRequestId
    try {
        const res = await getCreatorStatistics()
        if (requestId !== statisticsRequestId || !res.success || !res.data) return
        const next = res.data
        const nextCalendarSignature = JSON.stringify(next.publishCalendar || {})
        const nextPvSignature = JSON.stringify(next.pvStatistics || {})
        stats.value.articleCount = next.articleCount ?? 0
        stats.value.wikiCount = next.wikiCount ?? 0
        stats.value.memoryCount = next.memoryCount ?? 0
        stats.value.viewCount = next.viewCount ?? 0
        if (nextCalendarSignature !== lastCalendarSignature) {
            lastCalendarSignature = nextCalendarSignature
            stats.value.publishCalendar = next.publishCalendar || {}
        }
        if (nextPvSignature !== lastPvSignature) {
            lastPvSignature = nextPvSignature
            stats.value.pvStatistics = next.pvStatistics || createEmptyPVStatistics()
        }
    } catch {
        // 请求失败时保留已展示的数据并继续完成图表挂载。
    } finally {
        if (requestId === statisticsRequestId) scheduleChartsReady()
    }
}

onMounted(() => {
    refreshStatistics()
})

onDeactivated(() => {
    deactivated = true
})

onActivated(() => {
    if (deactivated) {
        deactivated = false
        refreshStatistics()
    }
})

onBeforeUnmount(() => {
    if (pvFrameId) cancelAnimationFrame(pvFrameId)
    if (calendarFrameId) cancelAnimationFrame(calendarFrameId)
})
</script>

<style scoped>
.creator-dashboard {
    display: flex;
    flex-direction: column;
    gap: 12px;
    container-type: inline-size;
}

.dashboard-stats {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 10px;
}

.dashboard-stats :deep(.dashboard-stat-tilt) {
    min-width: 0;
    height: 100%;
    overflow: visible;
    will-change: auto;
}

@media (hover: none), (pointer: coarse), (prefers-reduced-motion: reduce) {
    .dashboard-stats :deep(.dashboard-stat-tilt) {
        transform: none !important;
    }
}

.dashboard-stat-card {
    --be-card-inset: 14px;
    padding-block: 11px;
    border-radius: 12px;
    border-color: var(--beui-border-strong);
    background: var(--beui-card);
}

@media (hover: hover) and (pointer: fine) {
    .dashboard-stat-card[data-interactive]:hover {
        border-color: color-mix(in srgb, var(--beui-accent) 44%, var(--beui-border-strong));
        background: color-mix(in srgb, var(--beui-foreground) 2.5%, var(--beui-card));
    }
}

.dashboard-stat-body {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.stat-label {
    color: var(--beui-muted-foreground);
    font-size: 12px;
    font-weight: 500;
    line-height: 1.3;
}

.stat-number {
    display: flex;
    align-items: baseline;
    flex-wrap: wrap;
    column-gap: 4px;
    min-width: 0;
}

.stat-number :deep(.stat-value) {
    color: var(--beui-foreground);
    font-size: 24px;
    font-weight: 650;
    letter-spacing: -0.02em;
    line-height: 1.15;
    font-variant-numeric: tabular-nums;
}

.stat-unit {
    color: var(--beui-muted-foreground);
    font-size: 12px;
}

.stat-card-trigger {
    position: absolute;
    inset: 0;
    border: 0;
    background: transparent;
    cursor: pointer;
}

.dashboard-actions {
    min-width: 0;
}

.dashboard-action-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 10px;
}

.dashboard-action-grid :deep(.dashboard-action-pill) {
    border-radius: 10px;
    background: color-mix(in srgb, var(--beui-foreground) 7%, var(--beui-card));
}

.dashboard-action-item {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 40px;
    padding: 0 12px;
    border: 1px solid var(--beui-border-strong);
    border-radius: 10px;
    background: var(--beui-card);
    color: var(--beui-foreground);
    font-size: 13px;
    font-weight: 500;
    line-height: 1;
    white-space: nowrap;
    text-decoration: none;
    cursor: pointer;
    transition: color 150ms ease, border-color 150ms ease, background-color 150ms ease, opacity 150ms ease;
}

.dashboard-action-item:hover {
    border-color: color-mix(in srgb, var(--beui-accent) 44%, var(--beui-border-strong));
    background: transparent;
}

.dashboard-action-item.is-primary {
    border-color: var(--beui-primary);
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
}

.dashboard-action-item.is-primary:hover {
    border-color: var(--beui-primary);
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
    opacity: 0.9;
}

.dashboard-action-item:focus-visible {
    outline: 2px solid var(--beui-foreground);
    outline-offset: -2px;
}

.dashboard-section-card {
    --be-card-inset: 16px;
    gap: 8px;
    padding-block: 12px;
    border-radius: 12px;
    border-color: var(--beui-border);
    background: var(--beui-background);
}

.dashboard-section-header {
    gap: 0;
}

.dashboard-card-title {
    font-size: 13px;
    font-weight: 600;
}

.dashboard-section-body {
    padding-top: 0;
}

.dashboard-calendar-scroll {
    max-width: 100%;
    overflow-x: auto;
}

.dashboard-pv-chart {
    min-height: 168px;
}

.dashboard-chart-placeholder {
    display: grid;
    place-items: center;
    color: var(--beui-muted-foreground);
}

.dashboard-calendar-placeholder {
    min-height: 140px;
}

.dashboard-pv-placeholder {
    min-height: 184px;
}

@container (max-width: 680px) {
    .dashboard-stats,
    .dashboard-action-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (prefers-reduced-motion: reduce) {
    .dashboard-action-item {
        transition: none;
    }
}
</style>
