<template>
    <div class="creator-dashboard">
        <Card class="dashboard-stats">
            <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
                    @click="router.push('/creator/article/list')">
                <span class="stat-icon"><FileText :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">文章</span>
                    <span class="stat-number">
                        <strong class="stat-value"><AnimatedNumber :value="Number(stats.articleCount || 0)" /></strong><span class="stat-unit">篇</span>
                    </span>
                </span>
            </button>
            <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
                    @click="router.push('/creator/wiki/list')">
                <span class="stat-icon"><BookOpen :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">知识库</span>
                    <span class="stat-number">
                        <strong class="stat-value"><AnimatedNumber :value="Number(stats.wikiCount || 0)" /></strong><span class="stat-unit">个</span>
                    </span>
                </span>
            </button>
            <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
                    @click="router.push('/creator/memory/list')">
                <span class="stat-icon"><NotebookPen :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">碎记</span>
                    <span class="stat-number">
                        <strong class="stat-value"><AnimatedNumber :value="Number(stats.memoryCount || 0)" /></strong><span class="stat-unit">条</span>
                    </span>
                </span>
            </button>
            <div class="dashboard-stat">
                <span class="stat-icon"><Eye :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">浏览量</span>
                    <span class="stat-number">
                        <strong class="stat-value"><AnimatedNumber :value="Number(stats.viewCount || 0)" /></strong><span class="stat-unit">次</span>
                    </span>
                </span>
            </div>
        </Card>

        <section v-if="frontendUserStore.isCreator" class="dashboard-actions">
            <h2 class="dashboard-section-title mb-4">快捷操作</h2>
            <div class="dashboard-action-list">
                <router-link to="/" class="action-button">
                    <Home :size="28" aria-hidden="true" /><span>首页</span>
                </router-link>
                <ButtonBase variant="outline" class="action-button" @click="openArticleEditor">
                    <Plus :size="28" aria-hidden="true" /><span>写文章</span>
                </ButtonBase>
                <ButtonBase variant="outline" class="action-button" @click="openMemoryEditor">
                    <NotebookPen :size="28" aria-hidden="true" /><span>写碎记</span>
                </ButtonBase>
                <router-link to="/creator/wiki/list" class="action-button">
                    <BookOpen :size="28" aria-hidden="true" /><span>新建知识库</span>
                </router-link>
            </div>
        </section>

        <section class="dashboard-calendar">
            <h2 class="dashboard-section-title mb-3">近一年文章发布</h2>
            <div class="dashboard-calendar-scroll">
                <HeatCalendar v-if="calendarReady" :weeks="calendarWeeks" :end-date="calendarEndDate"
                              :values="calendarValues" :max-count="maxDailyCount" unit="篇"
                              :labels="calendarLabels" />
                <div v-else class="dashboard-chart-placeholder dashboard-calendar-placeholder" role="status" aria-label="加载发布日历">
                    <Loader variant="comet" />
                </div>
            </div>
        </section>

        <section class="dashboard-pv">
            <h2 class="dashboard-section-title mb-3">近一周文章访问量</h2>
            <ArticlePVLineChat v-if="pvReady" :value="stats.pvStatistics" beui />
            <div v-else class="dashboard-chart-placeholder dashboard-pv-placeholder" role="status" aria-label="加载访问量图表">
                <Loader variant="comet" />
            </div>
        </section>
    </div>

    <ArticleEditorDialog v-if="frontendUserStore.isCreator && articleEditorMounted" ref="articleEditorRef"
            scope="creator" @saved="refreshStatistics" />
    <MemoryEditorDialog v-if="frontendUserStore.isCreator && memoryEditorMounted" ref="memoryEditorRef"
            scope="creator" @saved="refreshStatistics" />
</template>

<script setup>
import { AnimatedNumber, ButtonBase, Card, HeatCalendar, Loader } from 'beui-vue'
import { computed, defineAsyncComponent, onActivated, onBeforeUnmount, onDeactivated, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { BookOpen, Eye, FileText, Home, NotebookPen, Plus } from 'lucide-vue-next'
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
    --dashboard-border: var(--beui-border-strong);
    --dashboard-surface: var(--beui-background);
    --dashboard-hover: color-mix(in srgb, var(--beui-foreground) 6%, var(--beui-card));
    --dashboard-text: var(--beui-foreground);
    --dashboard-muted: var(--beui-muted-foreground);
    display: flex;
    flex-direction: column;
    gap: 22px;
    container-type: inline-size;
}
.dashboard-stats {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    overflow: hidden;
    border: 1px solid var(--dashboard-border);
    border-radius: 8px;
    background: var(--dashboard-surface);
}
.dashboard-stat {
    display: flex;
    min-width: 0;
    min-height: 84px;
    align-items: center;
    gap: 12px;
    padding: 14px 18px;
    border: 0;
    border-right: 1px solid var(--dashboard-border);
    background: transparent;
    color: var(--dashboard-text);
    text-decoration: none;
    transition: background-color 150ms ease;
}
.dashboard-stat:nth-child(2n) { border-right: 0; }
.dashboard-stat:nth-child(n + 3) { border-top: 1px solid var(--dashboard-border); }
button.dashboard-stat:not(:disabled) { cursor: pointer; }
button.dashboard-stat:not(:disabled):hover { background: var(--dashboard-hover); }
.stat-icon {
    display: flex;
    width: 32px;
    height: 32px;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    border: 1px solid var(--dashboard-border);
    border-radius: 7px;
    background: var(--beui-background);
    color: var(--dashboard-muted);
}
.stat-content { display: flex; min-width: 0; flex-direction: column; gap: 3px; }
.stat-label { color: var(--dashboard-muted); font-size: 12px; line-height: 1.5; }
.stat-number { display: flex; min-width: 0; align-items: baseline; flex-wrap: wrap; column-gap: 5px; }
.stat-value {
    min-width: 0;
    color: var(--dashboard-text);
    font-size: 22px;
    font-weight: 600;
    font-variant-numeric: tabular-nums;
    line-height: 1.25;
    overflow-wrap: anywhere;
}
.stat-unit { color: var(--dashboard-muted); font-size: 11px; }
.dashboard-section-title { color: var(--dashboard-text); font-size: 14px; font-weight: 600; line-height: 1.5; }
.dashboard-calendar { padding-bottom: 20px; border-bottom: 1px solid var(--dashboard-border); }
.dashboard-pv { padding-bottom: 24px; }
.dashboard-calendar-scroll { max-width: 100%; overflow-x: auto; }
.dashboard-chart-placeholder {
    display: grid;
    place-items: center;
    color: var(--dashboard-muted);
}
.dashboard-calendar-placeholder { min-height: 142px; }
.dashboard-pv-placeholder { min-height: 240px; }
.dashboard-actions {
    padding-bottom: 28px;
    border-bottom: 1px solid var(--dashboard-border);
}
.dashboard-action-list { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; }
.action-button {
    display: flex;
    min-height: 112px;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 16px;
    border: 1px solid var(--beui-border-strong);
    border-radius: 6px;
    background: transparent;
    color: var(--beui-muted-foreground);
    font-size: 14px;
    text-decoration: none;
    transition: border-color 150ms ease, background-color 150ms ease;
}
.action-button:hover { border-color: var(--beui-success); background: var(--beui-accent-soft); }
button.dashboard-stat:focus-visible, .action-button:focus-visible {
    outline: 2px solid var(--beui-accent-text);
    outline-offset: -3px;
}
@media (min-width: 768px) {
    .dashboard-action-list { grid-template-columns: repeat(4, minmax(0, 1fr)); }
}
@container (min-width: 640px) {
    .dashboard-stats { grid-template-columns: repeat(4, minmax(0, 1fr)); }
    .dashboard-stat:nth-child(n) { border-top: 0; border-right: 1px solid var(--dashboard-border); }
    .dashboard-stat:last-child { border-right: 0; }
}
@container (max-width: 520px) {
    .dashboard-stat { min-height: 78px; gap: 10px; padding: 12px; }
    .stat-icon { width: 28px; height: 28px; }
}
.dashboard-stats { padding: 0; background: var(--beui-card); }
.dashboard-calendar, .dashboard-pv { border-radius: 12px; border: 1px solid var(--beui-border); padding: 18px; }
.action-button { min-height: 88px; }
</style>
