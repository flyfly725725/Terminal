<template>
    <main class="space-y-4">
        <el-card shadow="never" class="monitor-filter-card !border-gray-200 dark:!border-gray-700">
            <div class="filter-grid admin-filter-bar">
                <el-select v-model="period" class="period-filter" aria-label="查询时间范围"
                           @change="handlePeriodChange">
                    <el-option label="今天" value="today"/>
                    <el-option label="最近 7 天" value="last7"/>
                    <el-option label="最近 30 天" value="last30"/>
                    <el-option label="最近 90 天" value="last90"/>
                    <el-option label="自定义" value="custom"/>
                </el-select>
                <el-date-picker v-if="period === 'custom'" v-model="dateRange" type="daterange"
                                range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"
                                value-format="YYYY-MM-DD" :clearable="false" class="date-filter"
                                @change="handleSearch"/>
                <div class="filter-actions">
                    <el-button type="primary" :icon="Search" :loading="loading" @click="handleSearch">查询</el-button>
                    <el-button :icon="RefreshLeft" @click="resetFilters">重置</el-button>
                </div>
            </div>
        </el-card>

        <el-card v-loading="loading" shadow="never" class="monitor-content-card !border-gray-200 dark:!border-gray-700">
            <div v-if="section === 'traffic'" class="mb-5 flex flex-wrap items-center justify-between gap-2">
                <div>
                    <h2 class="text-base font-semibold text-gray-900 dark:text-gray-100">监控概览</h2>
                    <p class="mt-1 text-xs text-gray-500 dark:text-gray-400">当前筛选范围内的访问与运行状态</p>
                </div>
                <el-button :icon="Refresh" circle title="刷新监控数据" :loading="loading" @click="loadAll"/>
            </div>

            <template v-if="section === 'traffic'">
                <MonitorOverview :value="overview"/>
                <el-divider class="!my-5"/>
                <MonitorTraffic :value="traffic"/>
            </template>
            <MonitorPerformance v-else-if="section === 'performance'" :value="performance"/>
            <MonitorErrors v-else-if="section === 'errors'" :value="errors.data" :loading="tableLoading"
                           :total="errors.total" :current="errors.current" :size="errors.size"
                           @detail="openErrorDetail" @page-change="loadErrors" @size-change="handleErrorSizeChange"/>
            <div v-else-if="section === 'visits'" class="visit-log-layout">
                <section>
                    <h3 class="section-title">访问时段</h3>
                    <VisitHourlyChart :value="visitHourly"/>
                </section>
                <section class="visit-table-panel">
                    <VisitLogTable :value="visits.data" :loading="tableLoading" :total="visits.total"
                                   :current="visits.current" :size="visits.size" @page-change="loadVisits"
                                   @size-change="handleVisitSizeChange"/>
                </section>
            </div>
            <MonitorUptime v-else-if="section === 'uptime'" :value="uptime"/>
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
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Refresh, RefreshLeft, Search } from '@element-plus/icons-vue'
import MonitorErrors from '@/components/monitor/MonitorErrors.vue'
import MonitorOverview from '@/components/monitor/MonitorOverview.vue'
import MonitorPerformance from '@/components/monitor/MonitorPerformance.vue'
import MonitorTraffic from '@/components/monitor/MonitorTraffic.vue'
import MonitorUptime from '@/components/monitor/MonitorUptime.vue'
import VisitLogTable from '@/components/monitor/VisitLogTable.vue'
import VisitHourlyChart from '@/components/monitor/VisitHourlyChart.vue'
import {
    getMonitorErrorDetail,
    getMonitorErrorPage,
    getMonitorOverview,
    getMonitorPerformance,
    getMonitorTraffic,
    getMonitorUptimeDashboard,
    getMonitorVisitHourlyTrend,
    getMonitorVisitPage
} from '@/api/admin/monitor'

defineOptions({name: 'AdminMonitor'})

const route = useRoute()
const section = computed(() => route.meta.monitorSection)
const loading = ref(false)
const tableLoading = ref(false)
const detailVisible = ref(false)
const errorDetail = ref(null)
const period = ref(defaultPeriod())
const dateRange = ref(periodDateRange(period.value))
const filters = reactive({appCode: 'TERMINAL_WEB'})
const overview = ref({})
const traffic = ref({trends: [], topRoutes: []})
const performance = ref({slowRoutes: []})
const uptime = ref(emptyUptimeDashboard())
const errors = reactive({data: [], current: 1, size: 10, total: 0})
const visits = reactive({data: [], current: 1, size: 10, total: 0})
const visitHourly = ref([])
onMounted(loadAll)
watch(section, () => {
    period.value = defaultPeriod()
    dateRange.value = periodDateRange(period.value)
    errors.current = 1
    visits.current = 1
    loadAll()
})

/**
 * 按当前监控子页面加载对应数据。
 */
async function loadAll() {
    loading.value = true
    try {
        if (section.value === 'traffic') {
            const results = await Promise.allSettled([
                getMonitorOverview(baseQuery()), getMonitorTraffic(baseQuery())
            ])
            if (results[0].status === 'fulfilled' && results[0].value.success) overview.value = results[0].value.data
            if (results[1].status === 'fulfilled' && results[1].value.success) traffic.value = results[1].value.data
        } else if (section.value === 'performance') {
            const res = await getMonitorPerformance(baseQuery())
            if (res.success) performance.value = res.data
        } else if (section.value === 'uptime') {
            const res = await getMonitorUptimeDashboard(baseQuery())
            if (res.success) uptime.value = res.data || emptyUptimeDashboard()
        } else if (section.value === 'errors') {
            await loadErrors(errors.current)
        } else if (section.value === 'visits') {
            await loadVisitData(visits.current)
        }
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
 * 并行加载访问分页和逐小时趋势。
 */
async function loadVisitData(page = visits.current) {
    await Promise.all([loadVisits(page), loadVisitHourlyTrend()])
}

/**
 * 按当前筛选时间加载逐小时访问量。
 */
async function loadVisitHourlyTrend() {
    visitHourly.value = []
    const res = await getMonitorVisitHourlyTrend(baseQuery())
    if (res.success) visitHourly.value = res.data || []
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
    if (period.value !== 'custom') dateRange.value = periodDateRange(period.value)
    if (!dateRange.value?.[0] || !dateRange.value?.[1]) return
    errors.current = 1
    visits.current = 1
    loadAll()
}

/**
 * 将时间范围恢复为当前菜单的默认时段并重新查询。
 */
function resetFilters() {
    period.value = defaultPeriod()
    dateRange.value = periodDateRange(period.value)
    handleSearch()
}

/**
 * 选择快捷时段后立即更新日期并重新查询；自定义时段等待用户选择日期。
 */
function handlePeriodChange(value) {
    if (value === 'custom') return
    dateRange.value = periodDateRange(value)
    handleSearch()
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
        startTime: `${dateRange.value[0]} 00:00:00`,
        endTime: `${nextDate(dateRange.value[1])} 00:00:00`
    }
}

/**
 * 构造可用性页面接口失败或尚未返回时使用的空数据结构。
 */
function emptyUptimeDashboard() {
    return {uptimeRate: 0, sslExpireTime: null, targets: [], dailyStatus: [], responseTrend: [], failureRecords: []}
}

/**
 * 访问明细默认今天，其他监控菜单默认近七个自然日。
 */
function defaultPeriod() {
    return section.value === 'visits' ? 'today' : 'last7'
}

/**
 * 将快捷时段转换为包含首尾日期的自然日范围。
 */
function periodDateRange(value) {
    const end = new Date()
    const start = new Date(end)
    const days = value === 'last90' ? 90 : value === 'last30' ? 30 : value === 'last7' ? 7 : 1
    start.setDate(start.getDate() - days + 1)
    return [formatDate(start), formatDate(end)]
}

/**
 * 将自定义结束日期推进一天，用于后端不含结束边界的时间查询。
 */
function nextDate(value) {
    const [year, month, day] = value.split('-').map(Number)
    return formatDate(new Date(year, month - 1, day + 1))
}

/**
 * 将本地日期格式化为按天筛选使用的日期文本。
 */
function formatDate(value) {
    /**
     * 将日期数字补齐为两位文本。
     */
    const pad = number => String(number).padStart(2, '0')
    return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())}`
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
.filter-grid { display: grid; grid-template-columns: 160px minmax(0, 360px) auto; gap: 12px; align-items: center; }
.period-filter { width: 160px; }
.date-filter { width: 100% !important; }
.filter-actions { display: flex; white-space: nowrap; }
.monitor-content-card :deep(.el-card__body) { padding: 20px; }
.visit-log-layout { display: grid; grid-template-columns: minmax(0, 1fr); gap: 24px; }
.visit-table-panel { min-width: 0; }
.section-title { margin-bottom: 12px; color: #374151; font-size: 14px; font-weight: 600; }
:global(.dark .section-title) { color: #e5e7eb; }
.detail-section-title { margin-bottom: 10px; color: #374151; font-size: 14px; font-weight: 600; }
.error-stack { max-height: 360px; margin: 0; padding: 14px; overflow: auto; color: #374151; background: #f3f4f6;
    border: 1px solid #e5e7eb; border-radius: 6px; font-size: 12px; line-height: 1.65; white-space: pre-wrap;
    overflow-wrap: anywhere; }
:global(.dark .detail-section-title) { color: #e5e7eb; }
:global(.dark .error-stack) { color: #d1d5db; background: #111827; border-color: #374151; }

@media (max-width: 900px) {
    .filter-grid { grid-template-columns: 160px minmax(0, 1fr); }
    .filter-actions { grid-column: 1 / -1; }
}

@media (max-width: 640px) {
    .monitor-filter-card :deep(.el-card__body), .monitor-content-card :deep(.el-card__body) { padding: 14px; }
    .filter-grid { grid-template-columns: 1fr; gap: 10px; }
    .period-filter { width: 100%; }
    .filter-actions { grid-column: 1; }
    .filter-actions :deep(.el-button) { flex: 1; }
    .date-filter { max-width: 100%; }
}
</style>
