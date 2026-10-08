<template>
    <div class="uptime-dashboard">
        <section class="uptime-stat-grid">
            <article class="uptime-stat-card">
                <div class="stat-icon stat-icon-success"><el-icon><CircleCheckFilled/></el-icon></div>
                <div class="stat-content">
                    <div class="stat-label">当前范围可用率</div>
                    <strong class="stat-value">{{ formatRate(value.uptimeRate) }}</strong>
                    <span class="stat-note">按心跳检查结果计算</span>
                </div>
            </article>
            <article class="uptime-stat-card">
                <div :class="['stat-icon', certificateWarning ? 'stat-icon-warning' : 'stat-icon-primary']">
                    <el-icon><Lock/></el-icon>
                </div>
                <div class="stat-content">
                    <div class="stat-label">SSL 证书到期</div>
                    <strong :class="['stat-value', certificateWarning ? 'text-warning' : '']">
                        {{ certificateRemainingText }}
                    </strong>
                    <span class="stat-note">{{ certificateExpiryText }}</span>
                </div>
            </article>
            <article class="uptime-stat-card">
                <div class="stat-icon stat-icon-primary"><el-icon><Monitor/></el-icon></div>
                <div class="stat-content">
                    <div class="stat-label">监控目标</div>
                    <strong class="stat-value">{{ targets.length }}</strong>
                    <span class="stat-note">当前配置目标数</span>
                </div>
            </article>
            <article class="uptime-stat-card">
                <div :class="['stat-icon', failureRecords.length ? 'stat-icon-danger' : 'stat-icon-success']">
                    <el-icon><WarningFilled/></el-icon>
                </div>
                <div class="stat-content">
                    <div class="stat-label">故障记录</div>
                    <strong :class="['stat-value', failureRecords.length ? 'text-danger' : '']">
                        {{ failureRecords.length }}
                    </strong>
                    <span class="stat-note">最多展示最近 50 条</span>
                </div>
            </article>
        </section>

        <section class="uptime-section">
            <div class="section-heading">
                <div>
                    <h3>可用性状态</h3>
                    <p>按检查日期展示当前筛选范围内的运行状态</p>
                </div>
                <div class="timeline-legend">
                    <span><i class="legend-dot is-up"></i>正常</span>
                    <span><i class="legend-dot is-down"></i>故障</span>
                    <span><i class="legend-dot is-no-data"></i>无数据</span>
                </div>
            </div>
            <div v-if="dailyStatus.length" class="timeline-wrap">
                <div class="timeline-cells">
                    <el-tooltip v-for="item in dailyStatus" :key="item.date" :content="dailyTooltip(item)"
                                placement="top">
                        <span :class="['timeline-cell', `is-${item.status}`]"></span>
                    </el-tooltip>
                </div>
                <div class="timeline-footer">
                    <span>{{ formatTimelineDate(dailyStatus[0].date) }}</span>
                    <span>{{ formatTimelineDate(dailyStatus[dailyStatus.length - 1].date) }}</span>
                </div>
            </div>
            <el-empty v-else description="暂无可用性状态数据" :image-size="72"/>
        </section>

        <section class="uptime-section">
            <div class="section-heading">
                <div>
                    <h3>响应时间趋势</h3>
                    <p>按小时统计平均响应时间</p>
                </div>
            </div>
            <div class="response-chart-wrap">
                <div ref="responseChartRef" class="response-chart"></div>
                <el-empty v-if="!responseTrend.length" description="暂无响应时间数据" :image-size="72"
                          class="chart-empty"/>
            </div>
        </section>

        <div class="uptime-detail-grid">
            <section class="uptime-section">
                <div class="section-heading">
                    <div>
                        <h3>监控目标</h3>
                        <p>展示每个目标最近一次检查状态和当前范围可用率</p>
                    </div>
                </div>
                <div class="target-grid">
                    <article v-for="target in targets" :key="target.targetCode || target.latestCheckTime"
                             class="target-item">
                        <div class="target-heading">
                            <div class="target-name-wrap">
                                <span :class="['target-status-dot', targetStatusClass(target)]"></span>
                                <strong>{{ target.targetCode || '未知目标' }}</strong>
                            </div>
                            <el-tag :type="availabilityTag(target.latestStatusCode)" size="small" effect="plain">
                                {{ availabilityText(target.latestStatusCode) }}
                            </el-tag>
                        </div>
                        <div class="target-metrics">
                            <span>可用率 <b>{{ formatRate(target.uptimeRate) }}</b></span>
                            <span>状态码 <b>{{ target.latestStatusCode || '-' }}</b></span>
                            <span>响应 <b>{{ formatResponse(target.latestResponseTimeMs) }}</b></span>
                        </div>
                    </article>
                </div>
                <el-empty v-if="!targets.length" description="暂无监控目标" :image-size="72"/>
            </section>

            <section class="uptime-section">
                <div class="section-heading">
                    <div>
                        <h3>故障记录</h3>
                        <p>最近一次检查失败的目标和原因</p>
                    </div>
                </div>
                <el-table :data="failurePageData" stripe empty-text="暂无故障记录">
                    <el-table-column prop="checkTime" label="时间" width="180">
                        <template #default="scope">{{ formatDateTime(scope.row.checkTime) }}</template>
                    </el-table-column>
                    <el-table-column prop="targetCode" label="监控目标" width="150" show-overflow-tooltip/>
                    <el-table-column label="状态码" width="100" align="center">
                        <template #default="scope">
                            <el-tag type="danger" size="small" effect="plain">{{ scope.row.statusCode || '-' }}</el-tag>
                        </template>
                    </el-table-column>
                    <el-table-column label="响应时间" width="130" align="right">
                        <template #default="scope">{{ formatResponse(scope.row.responseTimeMs) }}</template>
                    </el-table-column>
                    <el-table-column prop="errorMessage" label="错误信息" min-width="220" show-overflow-tooltip>
                        <template #default="scope">{{ scope.row.errorMessage || '请求失败' }}</template>
                    </el-table-column>
                </el-table>
                <div v-if="failureRecords.length > failurePageSize" class="failure-pagination">
                    <el-pagination :current-page="failurePage" :page-size="failurePageSize"
                                   :total="failureRecords.length" layout="total, prev, pager, next"
                                   @current-change="failurePage = $event"/>
                </div>
            </section>
        </div>
    </div>
</template>

<script setup>
import {computed, onMounted, onUnmounted, ref, watch} from 'vue'
import {useDark, useThrottleFn} from '@vueuse/core'
import * as echarts from 'echarts'
import {CircleCheckFilled, Lock, Monitor, WarningFilled} from '@element-plus/icons-vue'

const props = defineProps({
    value: {
        type: Object,
        default: () => ({uptimeRate: 0, targets: [], dailyStatus: [], responseTrend: [], failureRecords: []})
    }
})

const isDark = useDark()
const responseChartRef = ref(null)
const failurePage = ref(1)
const failurePageSize = 10
const targets = computed(() => props.value.targets || [])
const dailyStatus = computed(() => props.value.dailyStatus || [])
const responseTrend = computed(() => props.value.responseTrend || [])
const failureRecords = computed(() => props.value.failureRecords || [])
const failurePageData = computed(() => {
    const start = (failurePage.value - 1) * failurePageSize
    return failureRecords.value.slice(start, start + failurePageSize)
})
const certificateDays = computed(() => {
    return getCertificateDays(props.value.sslExpireTime)
})
const certificateWarning = computed(() => certificateDays.value !== null && certificateDays.value < 30)
const certificateRemainingText = computed(() => {
    if (certificateDays.value === null) return '--'
    if (certificateDays.value < 0) return `已过期 ${Math.abs(certificateDays.value)} 天`
    if (certificateDays.value === 0) return '今天到期'
    return `${certificateDays.value} 天`
})
const certificateExpiryText = computed(() => {
    return props.value.sslExpireTime ? `到期时间 ${formatDateTime(props.value.sslExpireTime)}` : '暂无证书数据'
})
let responseChart = null
let resizeObserver = null

watch(() => props.value.responseTrend, updateResponseChart, {deep: true})
watch(() => props.value.failureRecords, () => {
    failurePage.value = 1
}, {deep: true})
watch(isDark, updateResponseChart)

onMounted(() => {
    if (responseChartRef.value) {
        responseChart = echarts.init(responseChartRef.value)
        resizeObserver = new ResizeObserver(useThrottleFn(() => responseChart?.resize(), 180, true))
        resizeObserver.observe(responseChartRef.value)
        updateResponseChart()
    }
})

onUnmounted(() => {
    resizeObserver?.disconnect()
    responseChart?.dispose()
    responseChart = null
})

/**
 * 判断 HTTP 状态码是否代表目标可用。
 */
function isAvailable(status) {
    return status >= 200 && status < 400
}

/**
 * 将最近一次心跳状态转换为页面展示文本。
 */
function availabilityText(status) {
    if (status == null) return '未知'
    return isAvailable(status) ? '正常' : '异常'
}

/**
 * 根据最近一次心跳状态选择标签颜色。
 */
function availabilityTag(status) {
    if (status == null) return 'info'
    return isAvailable(status) ? 'success' : 'danger'
}

/**
 * 根据目标状态选择时间线圆点颜色。
 */
function targetStatusClass(target) {
    if (target.latestStatusCode == null) return 'is-unknown'
    return isAvailable(target.latestStatusCode) ? 'is-up' : 'is-down'
}

/**
 * 格式化可用率并保留最多两位小数。
 */
function formatRate(value) {
    return `${Number(value || 0).toLocaleString('zh-CN', {maximumFractionDigits: 2})}%`
}

/**
 * 格式化毫秒响应时间，缺失时显示占位符。
 */
function formatResponse(value) {
    return value == null ? '-' : `${value} ms`
}

/**
 * 格式化后端 LocalDateTime 文本，避免页面显示 ISO 的 T 分隔符。
 */
function formatDateTime(value) {
    return value ? String(value).replace('T', ' ').slice(0, 19) : '-'
}

/**
 * 将日期时间统一为浏览器可解析的本地时间文本。
 */
function normalizeDateTime(value) {
    return String(value).replace(' ', 'T')
}

/**
 * 将证书到期时间转换为剩余天数，已过期不足一天也显示为已过期一天。
 */
function getCertificateDays(value) {
    if (!value) return null
    const expireTime = new Date(normalizeDateTime(value))
    if (Number.isNaN(expireTime.getTime())) return null
    const difference = expireTime.getTime() - Date.now()
    const day = 24 * 60 * 60 * 1000
    return difference >= 0 ? Math.ceil(difference / day) : Math.floor(difference / day)
}

/**
 * 格式化状态时间线两端的日期标签。
 */
function formatTimelineDate(value) {
    return value ? String(value).slice(5) : '-'
}

/**
 * 生成状态方块的悬浮提示内容。
 */
function dailyTooltip(item) {
    const text = item.status === 'up' ? '正常' : item.status === 'down' ? '故障' : '无数据'
    return `${item.date} · ${text}${item.description ? ` · ${item.description}` : ''}`
}

/**
 * 根据响应时间趋势和当前主题刷新折线图。
 */
function updateResponseChart() {
    if (!responseChart) return
    const trend = responseTrend.value
    responseChart.setOption({
        tooltip: {
            trigger: 'axis',
            backgroundColor: isDark.value ? '#1f2937' : '#ffffff',
            borderColor: isDark.value ? '#4b5563' : '#e5e7eb',
            textStyle: {color: isDark.value ? '#f3f4f6' : '#374151'}
        },
        grid: {
            left: 12, right: 24, top: 18, bottom: 34,
            outerBoundsMode: 'same', outerBoundsContain: 'axisLabel'
        },
        xAxis: {
            type: 'category',
            data: trend.map(item => formatTrendTime(item.time)),
            axisLine: {lineStyle: {color: isDark.value ? '#4b5563' : '#d1d5db'}},
            axisLabel: {color: isDark.value ? '#9ca3af' : '#6b7280', hideOverlap: true}
        },
        yAxis: {
            type: 'value',
            minInterval: 1,
            name: 'ms',
            nameTextStyle: {color: isDark.value ? '#9ca3af' : '#6b7280'},
            axisLabel: {color: isDark.value ? '#9ca3af' : '#6b7280'},
            splitLine: {lineStyle: {color: isDark.value ? '#374151' : '#f3f4f6', type: 'dashed'}}
        },
        series: [{
            name: '平均响应时间',
            type: 'line',
            smooth: true,
            symbolSize: 6,
            itemStyle: {color: '#2563eb'},
            lineStyle: {color: '#2563eb', width: 2},
            areaStyle: {color: isDark.value ? 'rgba(37, 99, 235, 0.14)' : 'rgba(37, 99, 235, 0.08)'},
            data: trend.map(item => item.averageResponseTime)
        }]
    }, true)
}

/**
 * 将趋势时间转换为紧凑的横轴标签。
 */
function formatTrendTime(value) {
    const text = formatDateTime(value)
    return text.length > 10 ? text.slice(5, 16) : text
}
</script>

<style scoped>
.uptime-dashboard { display: flex; flex-direction: column; gap: 20px; }
.uptime-stat-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.uptime-stat-card { display: flex; min-width: 0; align-items: center; gap: 14px; padding: 18px 20px;
    border: 1px solid #e5e7eb; border-radius: 8px; background: #ffffff; }
.stat-icon { display: inline-flex; width: 42px; height: 42px; flex: 0 0 auto; align-items: center;
    justify-content: center;
    border-radius: 10px; font-size: 21px; }
.stat-icon-success { color: #059669; background: #ecfdf5; }
.stat-icon-primary { color: #2563eb; background: #eff6ff; }
.stat-icon-warning { color: #d97706; background: #fffbeb; }
.stat-icon-danger { color: #dc2626; background: #fef2f2; }
.stat-content { display: flex; min-width: 0; flex-direction: column; }
.stat-label { color: #6b7280; font-size: 12px; }
.stat-value { margin-top: 4px; color: #111827; font-size: 24px; line-height: 1.2; }
.stat-note { margin-top: 5px; overflow: hidden; color: #9ca3af; font-size: 11px; text-overflow: ellipsis;
    white-space: nowrap; }
.text-warning { color: #d97706; }
.text-danger { color: #dc2626; }
.uptime-section { padding: 20px; border: 1px solid #e5e7eb; border-radius: 8px; background: #ffffff; }
.section-heading { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px;
    margin-bottom: 16px; }
.section-heading h3 { margin: 0; color: #374151; font-size: 15px; font-weight: 600; }
.section-heading p { margin: 5px 0 0; color: #9ca3af; font-size: 12px; }
.timeline-wrap { width: 100%; overflow: hidden; }
.timeline-cells { display: grid; grid-template-columns: repeat(auto-fit, minmax(12px, 1fr)); gap: 5px;
    min-height: 34px; }
.timeline-cell { display: block; min-width: 8px; height: 30px; border-radius: 3px; cursor: help; }
.timeline-cell.is-up, .legend-dot.is-up { background: #69d9a1; }
.timeline-cell.is-down, .legend-dot.is-down { background: #ff7875; }
.timeline-cell.is-noData, .legend-dot.is-no-data { background: #d1d5db; }
.timeline-footer { display: flex; justify-content: space-between; margin-top: 8px; color: #9ca3af; font-size: 11px; }
.timeline-legend { display: flex; flex-wrap: wrap; gap: 12px; color: #6b7280; font-size: 12px; }
.timeline-legend span { display: inline-flex; align-items: center; gap: 5px; white-space: nowrap; }
.legend-dot { display: inline-block; width: 9px; height: 9px; border-radius: 2px; }
.response-chart { width: 100%; height: 300px; }
.response-chart-wrap { position: relative; }
.chart-empty { position: absolute; inset: 0; background: rgb(255 255 255 / 88%); }
.uptime-detail-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 20px; }
.uptime-detail-grid > .uptime-section { min-width: 0; }
.target-grid { display: grid; grid-template-columns: 1fr; gap: 12px; }
.target-item { min-width: 0; padding: 14px 16px; border: 1px solid #e5e7eb; border-radius: 6px; background: #f9fafb; }
.target-heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.target-name-wrap { display: flex; min-width: 0; align-items: center; gap: 8px; }
.target-name-wrap strong { overflow: hidden; color: #374151; font-size: 14px; text-overflow: ellipsis;
    white-space: nowrap; }
.target-status-dot { width: 8px; height: 8px; flex: 0 0 auto; border-radius: 50%; }
.target-status-dot.is-up { background: #10b981; }
.target-status-dot.is-down { background: #ef4444; }
.target-status-dot.is-unknown { background: #9ca3af; }
.target-metrics { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 12px; color: #6b7280; font-size: 12px; }
.target-metrics b { margin-left: 3px; color: #374151; font-weight: 600; }
.failure-pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
:global(.dark) .uptime-stat-card, :global(.dark) .uptime-section { border-color: #374151; background: #1f2937; }
:global(.dark) .stat-icon-success { color: #6ee7b7; background: rgba(6, 78, 59, 0.45); }
:global(.dark) .stat-icon-primary { color: #93c5fd; background: rgba(30, 64, 175, 0.45); }
:global(.dark) .stat-icon-warning { color: #fcd34d; background: rgba(120, 53, 15, 0.45); }
:global(.dark) .stat-icon-danger { color: #fca5a5; background: rgba(127, 29, 29, 0.45); }
:global(.dark) .stat-label, :global(.dark) .section-heading p, :global(.dark) .stat-note,
:global(.dark) .timeline-legend, :global(.dark) .timeline-footer, :global(.dark) .target-metrics { color: #9ca3af; }
:global(.dark) .stat-value, :global(.dark) .section-heading h3, :global(.dark) .target-name-wrap strong,
:global(.dark) .target-metrics b { color: #f3f4f6; }
:global(.dark) .target-item { border-color: #374151; background: #111827; }
:global(.dark) .chart-empty { background: rgb(31 41 55 / 88%); }
:global(.dark) .text-warning { color: #fbbf24; }
:global(.dark) .text-danger { color: #fca5a5; }

@media (max-width: 1100px) {
    .uptime-stat-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .uptime-detail-grid { grid-template-columns: 1fr; }
}

@media (max-width: 700px) {
    .uptime-section { padding: 14px; }
    .section-heading { flex-direction: column; }
    .timeline-legend { gap: 8px; }
}

@media (max-width: 520px) {
    .uptime-stat-grid { grid-template-columns: 1fr; }
    .uptime-stat-card { padding: 15px 16px; }
}
</style>
