<template>
    <TooltipProvider :delay="150" :skip-delay="240">
        <div class="uptime-dashboard">
            <section class="uptime-stat-grid">
                <article class="uptime-stat-card">
                    <div class="stat-label">当前范围可用率</div>
                    <strong class="stat-value">{{ formatRate(value.uptimeRate) }}</strong>
                    <span class="stat-note">按心跳检查结果计算</span>
                </article>
                <article class="uptime-stat-card">
                    <div class="stat-label">SSL 证书到期</div>
                    <strong :class="['stat-value', certificateWarning ? 'text-warning' : '']">
                        {{ certificateRemainingText }}
                    </strong>
                    <span class="stat-note">{{ certificateExpiryText }}</span>
                </article>
                <article class="uptime-stat-card">
                    <div class="stat-label">监控目标</div>
                    <strong class="stat-value">{{ targets.length }}</strong>
                    <span class="stat-note">当前配置目标数</span>
                </article>
                <article class="uptime-stat-card">
                    <div class="stat-label">故障记录</div>
                    <strong :class="['stat-value', failureRecords.length ? 'text-danger' : '']">
                        {{ failureRecords.length }}
                    </strong>
                    <span class="stat-note">最多展示最近 50 条</span>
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
                        <Tooltip v-for="item in dailyStatus" :key="item.date" side="top" :side-offset="6">
                            <TooltipTrigger as-child>
                                <span tabindex="0" :class="['timeline-cell', `is-${item.status}`]"
                                      :aria-label="dailyTooltip(item)"></span>
                            </TooltipTrigger>
                            <TooltipContent>{{ dailyTooltip(item) }}</TooltipContent>
                        </Tooltip>
                    </div>
                    <div class="timeline-footer">
                        <span>{{ formatTimelineDate(dailyStatus[0].date) }}</span>
                        <span>{{ formatTimelineDate(dailyStatus[dailyStatus.length - 1].date) }}</span>
                    </div>
                </div>
                <div v-else class="uptime-empty">暂无可用性状态数据</div>
            </section>

            <section class="uptime-section uptime-chart-section">
                <div class="section-heading">
                    <div>
                        <h3>响应时间趋势</h3>
                        <p>按小时统计平均响应时间</p>
                    </div>
                </div>
                <div class="response-chart-wrap">
                    <LineChart v-if="responseTrend.length" :series="responseSeries" :categories="responseCategories"
                               variant="area" curve="monotone" label="响应时间趋势"
                               :format-value="formatMs" :format-tick="formatMsTick" :labels="lineLabels">
                        <LineChartPlot :height="250" show-grid :stroke-width="2" />
                        <LineChartTooltip />
                    </LineChart>
                    <div v-else class="uptime-empty">暂无响应时间数据</div>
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
                    <div v-if="targets.length" class="target-grid">
                        <article v-for="target in targets" :key="target.targetCode || target.latestCheckTime"
                                 class="target-item">
                            <div class="target-heading">
                                <div class="target-name-wrap">
                                    <span :class="['target-status-dot', targetStatusClass(target)]"></span>
                                    <strong>{{ target.targetCode || '未知目标' }}</strong>
                                </div>
                                <span class="admin-badge" :class="availabilityBadge(target.latestStatusCode)">
                                    {{ availabilityText(target.latestStatusCode) }}
                                </span>
                            </div>
                            <div class="target-metrics">
                                <span>可用率 <b>{{ formatRate(target.uptimeRate) }}</b></span>
                                <span>状态码 <b>{{ target.latestStatusCode || '-' }}</b></span>
                                <span>响应 <b>{{ formatResponse(target.latestResponseTimeMs) }}</b></span>
                            </div>
                        </article>
                    </div>
                    <div v-else class="uptime-empty">暂无监控目标</div>
                </section>

                <section class="uptime-section">
                    <div class="section-heading">
                        <div>
                            <h3>故障记录</h3>
                            <p>最近一次检查失败的目标和原因</p>
                        </div>
                    </div>
                    <div class="admin-table-shell">
                        <table class="admin-table">
                            <thead>
                                <tr>
                                    <th style="width: 168px;">时间</th>
                                    <th style="width: 136px;">监控目标</th>
                                    <th class="is-center" style="width: 84px;">状态码</th>
                                    <th class="is-right" style="width: 108px;">响应时间</th>
                                    <th style="min-width: 180px;">错误信息</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-for="(row, idx) in failurePageData" :key="(row.checkTime || '') + ':' + idx">
                                    <td class="admin-cell-num">{{ formatDateTime(row.checkTime) }}</td>
                                    <td>
                                        <span class="admin-cell-truncate" :title="row.targetCode || ''">
                                            {{ row.targetCode || '-' }}
                                        </span>
                                    </td>
                                    <td class="is-center">
                                        <span class="admin-badge admin-badge--danger">
                                            {{ row.statusCode || '-' }}
                                        </span>
                                    </td>
                                    <td class="is-right admin-cell-num">{{ formatResponse(row.responseTimeMs) }}</td>
                                    <td>
                                        <span class="admin-cell-truncate" :title="row.errorMessage || '请求失败'">
                                            {{ row.errorMessage || '请求失败' }}
                                        </span>
                                    </td>
                                </tr>
                                <tr v-if="!failurePageData.length">
                                    <td colspan="5" class="admin-table-empty">暂无故障记录</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                    <CreatorPagination v-if="failureRecords.length > failurePageSize"
                                       :current="failurePage" :size="failurePageSize"
                                       :total="failureRecords.length" :size-options="[]" unit="条"
                                       @page-change="page => failurePage = page" />
                </section>
            </div>
        </div>
    </TooltipProvider>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import {
    LineChart, LineChartPlot, LineChartTooltip,
    Tooltip, TooltipContent, TooltipProvider, TooltipTrigger
} from 'beui-vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'

const props = defineProps({
    value: {
        type: Object,
        default: () => ({ uptimeRate: 0, targets: [], dailyStatus: [], responseTrend: [], failureRecords: [] })
    }
})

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

const responseCategories = computed(() => responseTrend.value.map(item => formatTrendTime(item.time)))
const responseSeries = computed(() => [
    {
        id: 'responseTime',
        name: '平均响应时间',
        color: 'var(--beui-accent)',
        values: responseTrend.value.map(item => item.averageResponseTime == null ? null : Number(item.averageResponseTime))
    }
])

const lineLabels = {
    label: '响应时间趋势',
    loading: '加载中',
    loadingStatus: '加载中',
    inspect: '查看响应时间',
    noData: '暂无响应时间数据',
    missing: '—',
    dataCaption: '平均响应时间趋势',
    category: '时间',
    series: '指标',
    seriesValue: '{name}：{value}'
}

const certificateDays = computed(() => getCertificateDays(props.value.sslExpireTime))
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

watch(() => props.value.failureRecords, () => {
    failurePage.value = 1
}, { deep: true })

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
 * 根据最近一次心跳状态选择徽标样式类。
 */
function availabilityBadge(status) {
    if (status == null) return ''
    return isAvailable(status) ? 'admin-badge--success' : 'admin-badge--danger'
}

/**
 * 根据目标状态选择圆点颜色样式类。
 */
function targetStatusClass(target) {
    if (target.latestStatusCode == null) return 'is-unknown'
    return isAvailable(target.latestStatusCode) ? 'is-up' : 'is-down'
}

/**
 * 格式化可用率并保留最多两位小数。
 */
function formatRate(value) {
    return `${Number(value || 0).toLocaleString('zh-CN', { maximumFractionDigits: 2 })}%`
}

/**
 * 格式化毫秒响应时间，缺失时显示占位符。
 */
function formatResponse(value) {
    return value == null ? '-' : `${value} ms`
}

/**
 * 格式化折线图悬浮提示的响应耗时文本。
 */
function formatMs(value) {
    return `${Math.round(Number(value || 0)).toLocaleString('zh-CN')} ms`
}

/**
 * 格式化折线图纵轴耗时刻度。
 */
function formatMsTick(value) {
    return `${Math.round(Number(value || 0))}ms`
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
 * 将趋势时间转换为紧凑的横轴标签。
 */
function formatTrendTime(value) {
    const text = formatDateTime(value)
    return text.length > 10 ? text.slice(5, 16) : text
}
</script>

<style scoped>
.uptime-dashboard {
    display: flex;
    flex-direction: column;
    gap: 18px;
}

.uptime-stat-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 14px;
}

.uptime-stat-card {
    display: flex;
    min-width: 0;
    flex-direction: column;
    gap: 6px;
    padding: 16px 18px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-soft);
}

.stat-label {
    color: var(--admin-secondary);
    font-size: 12px;
}

.stat-value {
    color: var(--admin-text);
    font-size: 24px;
    font-weight: 650;
    line-height: 1.2;
    font-variant-numeric: tabular-nums;
}

.stat-note {
    overflow: hidden;
    color: var(--admin-muted);
    font-size: 11px;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.text-warning {
    color: var(--admin-warning);
}

.text-danger {
    color: var(--admin-danger);
}

.uptime-section {
    padding: 18px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-surface);
}

.uptime-chart-section {
    overflow: visible;
}

.section-heading {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 14px;
}

.section-heading h3 {
    margin: 0;
    color: var(--admin-text);
    font-size: 14px;
    font-weight: 600;
}

.section-heading p {
    margin: 4px 0 0;
    color: var(--admin-muted);
    font-size: 12px;
}

.timeline-wrap {
    width: 100%;
    overflow: hidden;
}

.timeline-cells {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(12px, 1fr));
    gap: 5px;
    min-height: 34px;
}

.timeline-cell {
    display: block;
    min-width: 8px;
    height: 30px;
    border-radius: 4px;
    cursor: help;
}

.timeline-cell.is-up,
.legend-dot.is-up {
    background: var(--beui-success);
}

.timeline-cell.is-down,
.legend-dot.is-down {
    background: var(--beui-destructive);
}

.timeline-cell.is-noData,
.legend-dot.is-no-data {
    background: var(--beui-border-strong);
}

.timeline-footer {
    display: flex;
    justify-content: space-between;
    margin-top: 8px;
    color: var(--admin-muted);
    font-size: 11px;
}

.timeline-legend {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    color: var(--admin-secondary);
    font-size: 12px;
}

.timeline-legend span {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    white-space: nowrap;
}

.legend-dot {
    display: inline-block;
    width: 9px;
    height: 9px;
    border-radius: 2px;
}

.response-chart-wrap {
    width: 100%;
    min-width: 0;
}

.uptime-empty {
    display: grid;
    place-items: center;
    min-height: 180px;
    padding: 24px 16px;
    color: var(--admin-muted);
    font-size: 13px;
}

.uptime-detail-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
}

.uptime-detail-grid > .uptime-section {
    min-width: 0;
}

.target-grid {
    display: grid;
    grid-template-columns: 1fr;
    gap: 10px;
}

.target-item {
    min-width: 0;
    padding: 14px 16px;
    border: 1px solid var(--admin-border);
    border-radius: 8px;
    background: var(--admin-soft);
}

.target-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
}

.target-name-wrap {
    display: flex;
    min-width: 0;
    align-items: center;
    gap: 8px;
}

.target-name-wrap strong {
    overflow: hidden;
    color: var(--admin-text);
    font-size: 13px;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.target-status-dot {
    width: 8px;
    height: 8px;
    flex: 0 0 auto;
    border-radius: 50%;
}

.target-status-dot.is-up { background: var(--beui-success); }
.target-status-dot.is-down { background: var(--beui-destructive); }
.target-status-dot.is-unknown { background: var(--beui-muted-foreground); }

.target-metrics {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 10px;
    color: var(--admin-muted);
    font-size: 12px;
}

.target-metrics b {
    margin-left: 3px;
    color: var(--admin-text);
    font-weight: 600;
}

@media (max-width: 1100px) {
    .uptime-stat-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .uptime-detail-grid {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 700px) {
    .uptime-section {
        padding: 14px;
    }

    .section-heading {
        flex-direction: column;
    }

    .timeline-legend {
        gap: 8px;
    }
}

@media (max-width: 520px) {
    .uptime-stat-grid {
        grid-template-columns: 1fr;
    }
}
</style>
