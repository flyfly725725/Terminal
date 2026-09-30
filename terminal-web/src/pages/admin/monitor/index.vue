<template>
    <main class="space-y-4">
        <el-card shadow="never" class="monitor-filter-card !border-gray-200 dark:!border-gray-700">
            <div class="filter-grid">
                <el-date-picker v-model="dateRange" type="datetimerange" range-separator="至"
                                start-placeholder="开始时间" end-placeholder="结束时间"
                                value-format="YYYY-MM-DD HH:mm:ss" :shortcuts="dateShortcuts"
                                class="date-filter"/>
                <div class="filter-actions">
                    <el-button type="primary" :icon="Search" :loading="loading" @click="handleSearch">查询</el-button>
                    <el-button :icon="RefreshLeft" @click="resetFilters">重置</el-button>
                </div>
            </div>
        </el-card>

        <el-card v-loading="loading" shadow="never" class="monitor-content-card !border-gray-200 dark:!border-gray-700">
            <div class="mb-5 flex flex-wrap items-center justify-between gap-2">
                <div>
                    <h2 class="text-base font-semibold text-gray-900 dark:text-gray-100">监控概览</h2>
                    <p class="mt-1 text-xs text-gray-500 dark:text-gray-400">当前筛选范围内的访问与运行状态</p>
                </div>
                <el-button :icon="Refresh" circle title="刷新监控数据" :loading="loading" @click="loadAll"/>
            </div>

            <MonitorOverview :value="overview"/>

            <el-divider class="!my-5"/>

            <el-tabs v-model="activeTab" class="monitor-tabs" @tab-change="handleTabChange">
                <el-tab-pane name="traffic">
                    <template #label>
                        <span class="monitor-tab-label"><el-icon><TrendCharts/></el-icon>流量分析</span>
                    </template>
                    <MonitorTraffic :value="traffic"/>
                </el-tab-pane>
                <el-tab-pane name="performance">
                    <template #label>
                        <span class="monitor-tab-label"><el-icon><Stopwatch/></el-icon>性能指标</span>
                    </template>
                    <MonitorPerformance :value="performance"/>
                </el-tab-pane>
                <el-tab-pane name="errors">
                    <template #label>
                        <span class="monitor-tab-label"><el-icon><Warning/></el-icon>错误日志</span>
                    </template>
                    <MonitorErrors :value="errors.data" :loading="tableLoading" :total="errors.total"
                                   :current="errors.current" :size="errors.size" @detail="openErrorDetail"
                                   @page-change="loadErrors" @size-change="handleErrorSizeChange"/>
                </el-tab-pane>
                <el-tab-pane name="visits">
                    <template #label>
                        <span class="monitor-tab-label"><el-icon><Tickets/></el-icon>访问明细</span>
                    </template>
                    <div class="visit-log-layout">
                        <section class="visit-location-panel">
                            <h3 class="section-title">访问归属地</h3>
                            <VisitLocationChart :value="visitLocations"/>
                        </section>
                        <section class="visit-table-panel">
                            <VisitLogTable :value="visits.data" :loading="tableLoading" :total="visits.total"
                                           :current="visits.current" :size="visits.size" @page-change="loadVisits"
                                           @size-change="handleVisitSizeChange"/>
                        </section>
                    </div>
                </el-tab-pane>
                <el-tab-pane name="uptime">
                    <template #label>
                        <span class="monitor-tab-label"><el-icon><DataLine/></el-icon>可用性</span>
                    </template>
                    <MonitorUptime :value="uptime"/>
                </el-tab-pane>
            </el-tabs>
        </el-card>

        <el-drawer v-model="detailVisible" title="错误详情" size="min(680px, 92vw)" destroy-on-close>
            <template v-if="errorDetail">
                <h3 class="detail-section-title">基本信息</h3>
                <el-descriptions :column="1" border>
                    <el-descriptions-item label="错误类型">
                        <el-tag :type="errorTypeTag(errorDetail.errorType)" size="small">
                            {{ errorTypeText(errorDetail.errorType) }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="错误信息">{{ errorDetail.message || '-' }}</el-descriptions-item>
                    <el-descriptions-item label="发生页面">{{ errorDetail.pagePath || '-' }}</el-descriptions-item>
                    <el-descriptions-item label="上报时间">
                        {{ errorDetail.reportTime || '-' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="发布版本">{{ errorDetail.releaseVersion || '-' }}</el-descriptions-item>
                </el-descriptions>

                <template v-if="hasRequestDetail(errorDetail)">
                    <h3 class="detail-section-title mt-6">请求信息</h3>
                    <el-descriptions :column="1" border>
                        <el-descriptions-item label="请求地址">
                            {{ errorDetail.requestPath || errorDetail.resourceUrl || errorDetail.sourceUrl || '-' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="请求方法">
                            {{ errorDetail.requestMethod || '-' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="状态码">
                            {{ errorDetail.httpStatus || '-' }}
                        </el-descriptions-item>
                    </el-descriptions>
                </template>

                <h3 class="detail-section-title mt-6">堆栈信息</h3>
                <pre class="error-stack">{{ errorDetail.stackTrace || '暂无堆栈信息' }}</pre>
            </template>
        </el-drawer>
    </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import {
    DataLine,
    Refresh,
    RefreshLeft,
    Search,
    Stopwatch,
    Tickets,
    TrendCharts,
    Warning
} from '@element-plus/icons-vue'
import MonitorErrors from '@/components/monitor/MonitorErrors.vue'
import MonitorOverview from '@/components/monitor/MonitorOverview.vue'
import MonitorPerformance from '@/components/monitor/MonitorPerformance.vue'
import MonitorTraffic from '@/components/monitor/MonitorTraffic.vue'
import MonitorUptime from '@/components/monitor/MonitorUptime.vue'
import VisitLogTable from '@/components/monitor/VisitLogTable.vue'
import VisitLocationChart from '@/components/monitor/VisitLocationChart.vue'
import {
    getMonitorErrorDetail,
    getMonitorErrorPage,
    getMonitorOverview,
    getMonitorPerformance,
    getMonitorTraffic,
    getMonitorUptimeDashboard,
    getMonitorVisitLocationStats,
    getMonitorVisitPage
} from '@/api/admin/monitor'

defineOptions({name: 'AdminMonitor'})

const activeTab = ref('traffic')
const loading = ref(false)
const tableLoading = ref(false)
const detailVisible = ref(false)
const errorDetail = ref(null)
const dateRange = ref(defaultDateRange())
const filters = reactive({appCode: 'TERMINAL_WEB'})
const overview = ref({})
const traffic = ref({trends: [], topRoutes: []})
const performance = ref({slowRoutes: []})
const uptime = ref(emptyUptimeDashboard())
const errors = reactive({data: [], current: 1, size: 10, total: 0})
const visits = reactive({data: [], current: 1, size: 10, total: 0})
const visitLocations = ref([])
const dateShortcuts = [
    {text: '今天', value: createTodayRange},
    {text: '最近 24 小时', value: () => createDateRange(1)},
    {text: '最近 7 天', value: () => createDateRange(7)},
    {text: '最近 30 天', value: () => createDateRange(30)}
]

onMounted(loadAll)

/**
 * 并行加载概览、流量、性能和可用性数据，并刷新当前列表页签。
 */
async function loadAll() {
    loading.value = true
    const query = baseQuery()
    try {
        const results = await Promise.allSettled([
            getMonitorOverview(query),
            getMonitorTraffic(query),
            getMonitorPerformance(query),
            getMonitorUptimeDashboard(query)
        ])
        if (results[0].status === 'fulfilled' && results[0].value.success) overview.value = results[0].value.data
        if (results[1].status === 'fulfilled' && results[1].value.success) traffic.value = results[1].value.data
        if (results[2].status === 'fulfilled' && results[2].value.success) performance.value = results[2].value.data
        if (results[3].status === 'fulfilled' && results[3].value.success) {
            uptime.value = results[3].value.data || emptyUptimeDashboard()
        }
        if (activeTab.value === 'errors') await loadErrors(errors.current)
        if (activeTab.value === 'visits') await loadVisitData(visits.current)
    } finally {
        loading.value = false
    }
}

/**
 * 按当前筛选条件加载错误日志分页。
 */
async function loadErrors(page = errors.current) {
    tableLoading.value = true
    try {
        const res = await getMonitorErrorPage({...baseQuery(), current: page, size: errors.size})
        if (res.success) {
            Object.assign(errors, {data: res.data || [], current: res.current, size: res.size, total: res.total})
        }
    } finally {
        tableLoading.value = false
    }
}

/**
 * 按当前筛选条件加载访问明细分页。
 */
async function loadVisits(page = visits.current) {
    tableLoading.value = true
    try {
        const res = await getMonitorVisitPage({...baseQuery(), current: page, size: visits.size})
        if (res.success) {
            Object.assign(visits, {data: res.data || [], current: res.current, size: res.size, total: res.total})
        }
    } finally {
        tableLoading.value = false
    }
}

/**
 * 加载访问分页和归属地统计，保证访问明细页两侧数据使用同一筛选条件。
 */
async function loadVisitData(page = visits.current) {
    await Promise.all([loadVisits(page), loadVisitLocationStats()])
}

/**
 * 按当前筛选条件加载全部访问记录的归属地统计。
 */
async function loadVisitLocationStats() {
    visitLocations.value = []
    const res = await getMonitorVisitLocationStats(baseQuery())
    if (res.success) visitLocations.value = res.data || []
}

/**
 * 获取错误详情并打开详情抽屉。
 */
async function openErrorDetail(id) {
    const res = await getMonitorErrorDetail(id)
    if (res.success) {
        errorDetail.value = res.data
        detailVisible.value = true
    }
}

/**
 * 从第一页重新执行全部监控查询。
 */
function handleSearch() {
    errors.current = 1
    visits.current = 1
    loadAll()
}

/**
 * 将时间范围恢复为今天零点至当前时刻并重新查询。
 */
function resetFilters() {
    dateRange.value = defaultDateRange()
    handleSearch()
}

/**
 * 切换到分页页签时加载对应列表数据。
 */
function handleTabChange(name) {
    if (name === 'errors') loadErrors(errors.current)
    if (name === 'visits') loadVisitData(visits.current)
}

/**
 * 更新错误日志每页条数并返回第一页。
 */
function handleErrorSizeChange(size) {
    errors.size = size
    loadErrors(1)
}

/**
 * 更新访问明细每页条数并返回第一页。
 */
function handleVisitSizeChange(size) {
    visits.size = size
    loadVisits(1)
}

/**
 * 构造所有监控接口共享的查询条件。
 */
function baseQuery() {
    return {
        appCode: filters.appCode,
        startTime: dateRange.value?.[0],
        endTime: dateRange.value?.[1]
    }
}

/**
 * 构造可用性页面接口失败或尚未返回时使用的空数据结构。
 */
function emptyUptimeDashboard() {
    return {uptimeRate: 0, sslExpireTime: null, targets: [], dailyStatus: [], responseTrend: [], failureRecords: []}
}

/**
 * 生成页面首次进入时使用的最近七天时间范围。
 */
function defaultDateRange() {
    return createDateRange(7).map(formatDate)
}

/**
 * 生成今天零点至调用时刻的日期对象范围。
 */
function createTodayRange() {
    const end = new Date()
    const start = new Date(end)
    start.setHours(0, 0, 0, 0)
    return [start, end]
}

/**
 * 生成最近指定天数至调用时刻的日期对象范围。
 */
function createDateRange(days) {
    const end = new Date()
    const start = new Date(end.getTime() - days * 24 * 60 * 60 * 1000)
    return [start, end]
}

/**
 * 将日期格式化为后端 LocalDateTime 可解析的文本。
 */
function formatDate(value) {
    /**
     * 将日期数字补齐为两位文本。
     */
    const pad = number => String(number).padStart(2, '0')
    return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())}`
        + ` ${pad(value.getHours())}:${pad(value.getMinutes())}:${pad(value.getSeconds())}`
}

/**
 * 将错误类型编码转换为后台展示文本。
 */
function errorTypeText(type) {
    return ({VUE: 'Vue 异常', ROUTE: '路由异常', API: '接口异常', RESOURCE: '资源异常', JS: 'JS 异常',
        PROMISE: 'Promise 异常', CUSTOM: '自定义异常'})[type] || type || '未知'
}

/**
 * 根据错误类型选择 Element Plus 标签状态。
 */
function errorTypeTag(type) {
    return ({API: 'danger', RESOURCE: 'warning', ROUTE: 'warning', VUE: 'danger', JS: 'danger',
        PROMISE: 'warning', CUSTOM: 'info'})[type] || 'info'
}

/**
 * 判断错误详情是否包含可展示的请求信息。
 */
function hasRequestDetail(detail) {
    return detail.requestPath || detail.resourceUrl || detail.sourceUrl || detail.requestMethod || detail.httpStatus
}
</script>

<style scoped>
.monitor-filter-card :deep(.el-card__body) { padding: 16px 18px; }
.filter-grid { display: grid; grid-template-columns: minmax(360px, 520px) auto; gap: 12px; align-items: center; }
.date-filter { width: 100% !important; }
.filter-actions { display: flex; white-space: nowrap; }
.monitor-content-card :deep(.el-card__body) { padding: 20px; }
.visit-log-layout { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 24px; align-items: start; }
.visit-location-panel, .visit-table-panel { min-width: 0; padding: 16px; border: 1px solid #e5e7eb; border-radius: 8px;
    background: #ffffff; }
.section-title { margin-bottom: 12px; color: #374151; font-size: 14px; font-weight: 600; }
:global(.dark) .visit-location-panel, :global(.dark) .visit-table-panel { border-color: #374151; background: #1f2937; }
:global(.dark) .section-title { color: #e5e7eb; }
.monitor-tabs { min-width: 0; }
.monitor-tabs :deep(.el-tabs__header) { margin-bottom: 20px; }
.monitor-tabs :deep(.el-tabs__nav-wrap::after) { height: 1px; background-color: #e5e7eb; }
.monitor-tabs :deep(.el-tabs__item) { height: 42px; padding: 0 18px; color: #6b7280; font-size: 14px; }
.monitor-tabs :deep(.el-tabs__item:hover), .monitor-tabs :deep(.el-tabs__item.is-active) { color: #409eff; }
.monitor-tab-label { display: inline-flex; align-items: center; gap: 6px; white-space: nowrap; }
:global(.dark) .monitor-tabs :deep(.el-tabs__nav-wrap::after) { background-color: #374151; }
:global(.dark) .monitor-tabs :deep(.el-tabs__item) { color: #9ca3af; }
:global(.dark) .monitor-tabs :deep(.el-tabs__item:hover),
:global(.dark) .monitor-tabs :deep(.el-tabs__item.is-active) { color: #60a5fa; }
.detail-section-title { margin-bottom: 10px; color: #374151; font-size: 14px; font-weight: 600; }
.error-stack { max-height: 360px; margin: 0; padding: 14px; overflow: auto; color: #374151; background: #f3f4f6;
    border: 1px solid #e5e7eb; border-radius: 6px; font-size: 12px; line-height: 1.65; white-space: pre-wrap;
    overflow-wrap: anywhere; }
:global(.dark) .detail-section-title { color: #e5e7eb; }
:global(.dark) .error-stack { color: #d1d5db; background: #111827; border-color: #374151; }

@media (max-width: 900px) {
    .filter-grid { grid-template-columns: minmax(0, 1fr) auto; }
}

@media (max-width: 1279px) {
    .visit-log-layout { grid-template-columns: 1fr; }
}

@media (max-width: 640px) {
    .monitor-filter-card :deep(.el-card__body), .monitor-content-card :deep(.el-card__body) { padding: 14px; }
    .filter-grid { grid-template-columns: 1fr; gap: 10px; }
    .filter-actions { grid-column: auto; }
    .filter-actions :deep(.el-button) { flex: 1; }
    .date-filter { max-width: 100%; }
    .monitor-tabs :deep(.el-tabs__nav-wrap) { overflow-x: auto; }
}
</style>
