<template>
    <main class="admin-page-stack">
        <section class="admin-surface-card" aria-label="监控时间筛选">
            <div class="admin-toolbar">
                <CreatorSelect class="admin-toolbar-select" :model-value="period"
                               :options="periodOptions" label="查询时间范围"
                               @update:model-value="handlePeriodChange" />

                <CreatorDatePicker v-if="period === 'custom'" v-model="dateRange"
                                   class="admin-toolbar-date" label="选择日期范围"
                                   @update:model-value="handleSearch" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="button" :disabled="loading" @click="handleSearch">
                        <Search :size="14" aria-hidden="true" />
                        查询
                    </ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="resetFilters">
                        <RotateCcw :size="14" aria-hidden="true" />
                        重置
                    </ButtonBase>
                </div>
            </div>
        </section>

        <section class="admin-surface-card monitor-content-card" aria-label="监控内容">
            <div v-if="loading && section !== 'visits'" class="admin-table-loading" role="status"
                 aria-label="加载监控数据">
                <Loader variant="comet" :size="24" />
            </div>

            <div v-if="section === 'traffic'" class="monitor-overview-header">
                <div>
                    <h2 class="monitor-heading-title">监控概览</h2>
                    <p class="monitor-heading-desc">当前筛选范围内的访问与运行状态</p>
                </div>
                <ButtonBase variant="outline" size="icon" title="刷新监控数据" aria-label="刷新监控数据"
                            :disabled="loading" @click="loadAll">
                    <RotateCw :size="15" aria-hidden="true" />
                </ButtonBase>
            </div>

            <template v-if="section === 'traffic'">
                <MonitorOverview :value="overview" />
                <div class="monitor-divider"></div>
                <MonitorTraffic :value="traffic" />
            </template>

            <MonitorPerformance v-else-if="section === 'performance'" :value="performance" />

            <MonitorErrors v-else-if="section === 'errors'" :value="errors.data" :loading="tableLoading"
                           :total="errors.total" :current="errors.current" :size="errors.size"
                           @detail="openErrorDetail" @page-change="loadErrors"
                           @size-change="handleErrorSizeChange" />

            <div v-else-if="section === 'visits'" class="visit-log-layout">
                <dl class="visit-today-metric" :aria-busy="visitStatsLoading">
                    <dt>今日总访问量</dt>
                    <dd>
                        <strong>{{ visitTodayCount === null ? '-' : countFormatter.format(visitTodayCount) }}</strong>
                        <span>次</span>
                    </dd>
                </dl>
                <section>
                    <h3 class="section-title">访问时段</h3>
                    <div class="visit-hourly-chart" :aria-busy="visitStatsLoading">
                        <div v-if="visitStatsLoading" class="admin-table-loading" role="status"
                             aria-label="加载访问时段">
                            <Loader variant="comet" :size="22" />
                        </div>
                        <VisitHourlyChart :value="visitHourly" />
                    </div>
                </section>
                <div class="visit-table-grid">
                    <section class="visit-table-panel">
                        <h3 class="section-title">访问明细</h3>
                        <VisitLogTable :value="visits.data" :loading="visitTableLoading" :total="visits.total"
                                       :current="visits.current" :size="visits.size" @page-change="loadVisits"
                                       :ip-actions-disabled="unbanPending"
                                       @size-change="handleVisitSizeChange" @ip-action="handleVisitIpAction" />
                    </section>
                    <section class="visit-table-panel">
                        <h3 class="section-title">当日访问IP统计</h3>
                        <VisitIpStatsTable :value="visitIpStats.data" :loading="visitIpLoading"
                                           :total="visitIpStats.total" :current="visitIpStats.current"
                                           :size="visitIpStats.size" @page-change="loadVisitIpStats"
                                           :ip-actions-disabled="unbanPending"
                                           @size-change="handleVisitIpSizeChange" @ip-action="handleVisitIpAction" />
                    </section>
                </div>
            </div>

            <MonitorUptime v-else-if="section === 'uptime'" :value="uptime" />
        </section>

        <Drawer v-model:open="detailVisible" side="right" aria-label="错误详情" :labels="{ close: '关闭' }"
                v-slot="{ close }">
            <div class="error-drawer-body" data-drawer-no-drag>
                <div class="error-drawer-header">
                    <h2>错误详情</h2>
                    <ButtonBase variant="ghost" size="icon" aria-label="关闭错误详情" @click="close">
                        <X :size="18" aria-hidden="true" />
                    </ButtonBase>
                </div>

                <div v-if="errorDetail" class="error-drawer-scroll">
                    <h3 class="detail-section-title">基本信息</h3>
                    <dl class="detail-kv-list">
                        <div class="detail-kv-row">
                            <dt>错误类型</dt>
                            <dd>
                                <span class="admin-badge" :class="errorTypeBadge(errorDetail.errorType)">
                                    {{ errorTypeText(errorDetail.errorType) }}
                                </span>
                            </dd>
                        </div>
                        <div class="detail-kv-row">
                            <dt>错误信息</dt>
                            <dd>{{ errorDetail.message || '-' }}</dd>
                        </div>
                        <div class="detail-kv-row">
                            <dt>发生页面</dt>
                            <dd>{{ errorDetail.pagePath || '-' }}</dd>
                        </div>
                        <div class="detail-kv-row">
                            <dt>上报时间</dt>
                            <dd class="admin-cell-num">{{ errorDetail.reportTime || '-' }}</dd>
                        </div>
                        <div class="detail-kv-row">
                            <dt>发布版本</dt>
                            <dd>{{ errorDetail.releaseVersion || '-' }}</dd>
                        </div>
                    </dl>

                    <template v-if="hasRequestDetail(errorDetail)">
                        <h3 class="detail-section-title detail-section-gap">请求信息</h3>
                        <dl class="detail-kv-list">
                            <div class="detail-kv-row">
                                <dt>请求地址</dt>
                                <dd>{{ errorDetail.requestPath || errorDetail.resourceUrl || errorDetail.sourceUrl || '-' }}</dd>
                            </div>
                            <div class="detail-kv-row">
                                <dt>请求方法</dt>
                                <dd>{{ errorDetail.requestMethod || '-' }}</dd>
                            </div>
                            <div class="detail-kv-row">
                                <dt>状态码</dt>
                                <dd class="admin-cell-num">{{ errorDetail.httpStatus || '-' }}</dd>
                            </div>
                        </dl>
                    </template>

                    <h3 class="detail-section-title detail-section-gap">堆栈信息</h3>
                    <pre class="error-stack">{{ errorDetail.stackTrace || '暂无堆栈信息' }}</pre>
                </div>
            </div>
        </Drawer>
        <IpBanDialog v-if="section === 'visits'" v-model="banDialogOpen" :preset-ip="presetIp"
                     @success="refreshVisitIpStatus" />
    </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ButtonBase, Drawer, Loader } from 'beui-vue'
import { RotateCcw, RotateCw, Search, X } from 'lucide-vue-next'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import IpBanDialog from '@/components/monitor/IpBanDialog.vue'
import { useMonitorIpActions } from '@/composables/useMonitorIpActions'
import MonitorErrors from '@/components/monitor/MonitorErrors.vue'
import MonitorOverview from '@/components/monitor/MonitorOverview.vue'
import MonitorPerformance from '@/components/monitor/MonitorPerformance.vue'
import MonitorTraffic from '@/components/monitor/MonitorTraffic.vue'
import MonitorUptime from '@/components/monitor/MonitorUptime.vue'
import VisitIpStatsTable from '@/components/monitor/VisitIpStatsTable.vue'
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
    getMonitorVisitIpStats,
    getMonitorVisitPage,
    getMonitorVisitTodayCount
} from '@/api/admin/monitor'

defineOptions({ name: 'AdminMonitor' })

const route = useRoute()
const section = computed(() => route.meta.monitorSection)
const loading = ref(false)
const tableLoading = ref(false)
const detailVisible = ref(false)
const errorDetail = ref(null)
const period = ref(defaultPeriod())
const dateRange = ref(periodDateRange(period.value))
const filters = reactive({ appCode: 'TERMINAL_WEB' })
const overview = ref({})
const traffic = ref({ trends: [], topRoutes: [] })
const performance = ref({ slowRoutes: [] })
const uptime = ref(emptyUptimeDashboard())
const errors = reactive({ data: [], current: 1, size: 10, total: 0 })
const visits = reactive({ data: [], current: 1, size: 10, total: 0 })
const visitIpStats = reactive({ data: [], current: 1, size: 10, total: 0 })
const visitHourly = ref([])
const visitTodayCount = ref(null)
const visitTableLoading = ref(false)
const visitIpLoading = ref(false)
const visitStatsLoading = ref(false)
const { banDialogOpen, presetIp, unbanPending, openBanDialog, confirmUnban } = useMonitorIpActions(refreshVisitIpStatus)
const countFormatter = new Intl.NumberFormat('zh-CN')
let monitorRequestId = 0
let visitPageRequestId = 0
let visitIpRequestId = 0
let visitStatsRequestId = 0

const periodOptions = [
    { label: '今天', value: 'today' },
    { label: '最近 7 天', value: 'last7' },
    { label: '最近 30 天', value: 'last30' },
    { label: '最近 90 天', value: 'last90' },
    { label: '自定义', value: 'custom' }
]

onMounted(loadAll)
watch(section, () => {
    banDialogOpen.value = false
    period.value = defaultPeriod()
    dateRange.value = periodDateRange(period.value)
    errors.current = 1
    visits.current = 1
    visitIpStats.current = 1
    visitIpRequestId++
    visitIpLoading.value = false
    loadAll()
})

/**
 * 按当前监控子页面加载对应数据。
 */
async function loadAll() {
    const requestId = ++monitorRequestId
    loading.value = true
    try {
        if (section.value === 'traffic') {
            const results = await Promise.allSettled([
                getMonitorOverview(baseQuery()),
                getMonitorTraffic(baseQuery())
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
        if (requestId === monitorRequestId) loading.value = false
    }
}

/**
 * 按当前筛选条件加载错误日志分页。
 */
async function loadErrors(page = errors.current) {
    tableLoading.value = true
    try {
        const res = await getMonitorErrorPage({ ...baseQuery(), current: page, size: errors.size })
        if (res.success) {
            Object.assign(errors, { data: res.data || [], current: res.current, size: res.size, total: res.total })
        }
    } finally {
        tableLoading.value = false
    }
}

/**
 * 按当前筛选条件加载访问明细分页。
 * @param {number} [page] 页码
 * @param {boolean} [silent] 是否静默刷新
 */
async function loadVisits(page = visits.current, silent = false) {
    const requestId = ++visitPageRequestId
    if (!silent) visitTableLoading.value = true
    try {
        const res = await getMonitorVisitPage({ ...baseQuery(), current: page, size: visits.size })
        if (requestId === visitPageRequestId && res.success) {
            Object.assign(visits, { data: res.data || [], current: res.current, size: res.size, total: res.total })
        }
    } finally {
        if (requestId === visitPageRequestId) visitTableLoading.value = false
    }
}

/**
 * 独立加载当日 IP 排行分页，并以最新请求为准更新右侧列表。
 * @param {number} [page] 要加载的页码，默认沿用当前页
 * @param {boolean} [silent] 是否静默刷新
 */
async function loadVisitIpStats(page = visitIpStats.current, silent = false) {
    const requestId = ++visitIpRequestId
    if (!silent) visitIpLoading.value = true
    try {
        const res = await getMonitorVisitIpStats({ appCode: filters.appCode, current: page, size: visitIpStats.size })
        if (requestId === visitIpRequestId && res.success) {
            Object.assign(visitIpStats, {
                data: res.data || [],
                current: res.current,
                size: res.size,
                total: res.total
            })
        }
    } finally {
        if (requestId === visitIpRequestId) visitIpLoading.value = false
    }
}

/**
 * 按访问行对应的 IP 封禁或解封。
 */
function handleVisitIpAction({ ipAddress, isBanned }) {
    if (unbanPending.value) return
    if (isBanned === true) return confirmUnban({ ipAddress })
    openBanDialog(ipAddress)
}

/**
 * 并行更新两张表的封禁状态并保留当前分页。
 */
function refreshVisitIpStatus() {
    if (section.value === 'visits') {
        return Promise.allSettled([loadVisits(visits.current, true), loadVisitIpStats(visitIpStats.current, true)])
    }
}

/**
 * 在进入页面或筛选范围变化时，并行刷新访问明细、趋势、今日总量和 IP 排行。
 * @param {number} [page] 访问明细页码，默认沿用当前页
 */
async function loadVisitData(page = visits.current) {
    const requestId = ++visitStatsRequestId
    const query = baseQuery()
    visitStatsLoading.value = true
    const [hourly, today] = await Promise.allSettled([
        getMonitorVisitHourlyTrend(query),
        getMonitorVisitTodayCount({ appCode: filters.appCode }),
        loadVisits(page),
        loadVisitIpStats(visitIpStats.current)
    ])
    if (requestId !== visitStatsRequestId) return

    visitHourly.value = hourly.status === 'fulfilled' && hourly.value.success ? hourly.value.data || [] : []
    if (today.status === 'fulfilled' && today.value.success) visitTodayCount.value = today.value.data
    visitStatsLoading.value = false
}

/**
 * 获取错误详情并打开 BeUI 详情抽屉。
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
    visitIpStats.current = 1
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
    period.value = value || defaultPeriod()
    if (period.value === 'custom') return
    dateRange.value = periodDateRange(period.value)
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
 * 更新当日 IP 排行的每页条数，并单独重新加载右侧第一页。
 * @param {number} size 每页显示的 IP 条数
 */
function handleVisitIpSizeChange(size) {
    visitIpStats.size = size
    loadVisitIpStats(1)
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
    return { uptimeRate: 0, sslExpireTime: null, targets: [], dailyStatus: [], responseTrend: [], failureRecords: [] }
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
    const pad = number => String(number).padStart(2, '0')
    return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())}`
}

/**
 * 将错误类型编码转换为后台展示文本。
 */
function errorTypeText(type) {
    return ({
        VUE: 'Vue 异常', ROUTE: '路由异常', API: '接口异常', RESOURCE: '资源异常',
        JS: 'JS 异常', PROMISE: 'Promise 异常', CUSTOM: '自定义异常'
    })[type] || type || '未知'
}

/**
 * 根据错误类型返回对应的后台徽标样式类。
 */
function errorTypeBadge(type) {
    return ({
        API: 'admin-badge--danger', RESOURCE: 'admin-badge--warning', ROUTE: 'admin-badge--warning',
        VUE: 'admin-badge--danger', JS: 'admin-badge--danger', PROMISE: 'admin-badge--warning',
        CUSTOM: ''
    })[type] || ''
}

/**
 * 判断错误详情是否包含可展示的请求信息。
 */
function hasRequestDetail(detail) {
    return detail.requestPath || detail.resourceUrl || detail.sourceUrl || detail.requestMethod || detail.httpStatus
}
</script>

<style scoped>
.monitor-content-card {
    position: relative;
}

.monitor-overview-header {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
    margin-bottom: 18px;
}

.monitor-heading-title {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--admin-text);
}

.monitor-heading-desc {
    margin: 4px 0 0;
    font-size: 12px;
    color: var(--admin-muted);
}

.monitor-divider {
    height: 1px;
    margin: 20px 0;
    background: var(--admin-border);
}

.visit-log-layout {
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
}

.visit-today-metric {
    margin: 0;
    padding: 16px 18px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-soft);
}

.visit-today-metric dt,
.visit-today-metric span {
    font-size: 12px;
    color: var(--beui-muted-foreground);
}

.visit-today-metric dd {
    display: flex;
    align-items: baseline;
    gap: 6px;
    margin: 8px 0 0;
}

.visit-today-metric strong {
    font-size: 24px;
    font-weight: 650;
    line-height: 1;
    font-variant-numeric: tabular-nums;
    color: var(--beui-foreground);
}

.visit-hourly-chart {
    position: relative;
}

.visit-table-grid {
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    gap: 20px;
    align-items: stretch;
}

.visit-table-panel {
    display: flex;
    flex-direction: column;
    min-width: 0;
    box-sizing: border-box;
    padding: 16px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-surface);
}

.visit-table-panel :deep(.visit-table-content) {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
}

.visit-table-panel :deep(.admin-table-shell) {
    flex: 1;
    min-height: 0;
    overflow-x: auto;
}

.visit-table-panel :deep(.visit-table-pagination) {
    flex-shrink: 0;
    padding: 8px 0 0;
    border-top: 0;
}

.visit-table-panel :deep(.admin-table) {
    border-collapse: separate;
    border-spacing: 0;
}

.visit-table-panel :deep(.admin-table th),
.visit-table-panel :deep(.admin-table td:not(.admin-table-empty)) {
    box-sizing: border-box;
    height: 38px;
    padding: 6px 8px;
    line-height: 20px;
    vertical-align: middle;
}

.visit-table-panel :deep(.admin-table th) {
    position: sticky;
    top: 0;
    z-index: 2;
    background: var(--admin-soft);
}

.visit-table-panel :deep(.visit-action-col) {
    width: 64px;
}

.visit-table-panel :deep(.visit-action-cell) {
    position: sticky;
    right: 0;
    z-index: 1;
}

.visit-table-panel :deep(th.visit-action-cell) {
    z-index: 3;
}

.visit-table-panel :deep(td.visit-action-cell) {
    background: var(--admin-surface);
}

@media (hover: hover) and (pointer: fine) {
    .visit-table-panel :deep(tr:hover td.visit-action-cell) {
        background: var(--admin-hover);
    }
}

.visit-table-panel :deep(.visit-action-cell .admin-link-btn) {
    padding-block: 2px;
    vertical-align: middle;
}

@media (min-width: 1280px) {
    .visit-table-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

.section-title {
    margin: 0 0 12px;
    color: var(--admin-text);
    font-size: 14px;
    font-weight: 600;
}

.error-drawer-body {
    display: flex;
    flex-direction: column;
    width: min(640px, 92vw);
    height: 100%;
    padding: 20px 24px;
    background: var(--beui-background);
    color: var(--beui-foreground);
}

.error-drawer-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding-bottom: 14px;
    border-bottom: 1px solid var(--beui-border);
}

.error-drawer-header h2 {
    margin: 0;
    font-size: 18px;
    font-weight: 650;
}

.error-drawer-scroll {
    flex: 1;
    overflow-y: auto;
    padding-top: 16px;
}

.detail-section-title {
    margin: 0 0 10px;
    color: var(--beui-foreground);
    font-size: 14px;
    font-weight: 600;
}

.detail-section-gap {
    margin-top: 20px;
}

.detail-kv-list {
    margin: 0;
    border: 1px solid var(--beui-border);
    border-radius: 10px;
    overflow: hidden;
}

.detail-kv-row {
    display: grid;
    grid-template-columns: 96px minmax(0, 1fr);
    border-bottom: 1px solid var(--beui-border);
}

.detail-kv-row:last-child {
    border-bottom: 0;
}

.detail-kv-row dt {
    padding: 10px 12px;
    background: var(--beui-muted);
    color: var(--beui-muted-foreground);
    font-size: 12px;
    font-weight: 600;
}

.detail-kv-row dd {
    margin: 0;
    padding: 10px 12px;
    color: var(--beui-foreground);
    font-size: 13px;
    overflow-wrap: anywhere;
}

.error-stack {
    max-height: 360px;
    margin: 0;
    padding: 14px;
    overflow: auto;
    color: var(--beui-foreground);
    background: var(--beui-muted);
    border: 1px solid var(--beui-border);
    border-radius: 8px;
    font-size: 12px;
    line-height: 1.65;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}
</style>
