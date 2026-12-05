<template>
    <div class="traffic-stack">
        <section>
            <h3 class="section-title">访问趋势</h3>
            <div class="chart-wrap">
                <LineChart v-if="hasTrends" :series="trendSeries" :categories="trendCategories"
                           variant="area" curve="monotone" label="访问趋势" :format-value="formatCount"
                           :format-tick="formatTick" :labels="lineLabels">
                    <LineChartLegend />
                    <LineChartPlot :height="280" show-grid :stroke-width="2" />
                    <LineChartTooltip />
                </LineChart>
                <div v-else class="chart-empty">暂无流量趋势数据</div>
            </div>
        </section>

        <div class="traffic-secondary-grid">
            <section class="traffic-secondary-card">
                <h3 class="section-title">热门页面</h3>
                <div class="traffic-table-scroll">
                    <table class="admin-table traffic-table">
                        <thead>
                            <tr>
                                <th class="is-center" style="width: 48px;">排名</th>
                                <th>页面</th>
                                <th>路径</th>
                                <th class="is-right" style="width: 54px;">PV</th>
                                <th class="is-right" style="width: 54px;">UV</th>
                                <th class="is-right" style="width: 60px;">错误</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="(row, index) in (value.topRoutes || [])" :key="row.pagePath + ':' + index">
                                <td class="is-center admin-cell-num">{{ index + 1 }}</td>
                                <td>
                                    <span class="admin-cell-truncate" :title="row.pageTitle || '-'">
                                        {{ row.pageTitle || '-' }}
                                    </span>
                                </td>
                                <td>
                                    <span class="admin-cell-truncate" :title="row.pagePath || '-'">
                                        {{ row.pagePath || '-' }}
                                    </span>
                                </td>
                                <td class="is-right admin-cell-num">{{ row.pvCount || 0 }}</td>
                                <td class="is-right admin-cell-num">{{ row.uvCount || 0 }}</td>
                                <td class="is-right admin-cell-num">
                                    <span :class="row.errorCount ? 'traffic-err-count' : 'traffic-zero-count'">
                                        {{ row.errorCount || 0 }}
                                    </span>
                                </td>
                            </tr>
                            <tr v-if="!(value.topRoutes || []).length">
                                <td colspan="6" class="admin-table-empty">暂无热门页面数据</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </section>

            <section class="traffic-secondary-card traffic-chart-card">
                <h3 class="section-title">访问时段分布</h3>
                <div class="chart-wrap">
                    <BarChart v-if="hasHourlyVisits" :series="hourlySeries" :categories="hourlyCategories"
                              orientation="vertical" label="访问时段分布" :format-value="formatCount"
                              :format-tick="formatTick" :labels="barLabels">
                        <BarChartPlot :height="280" show-grid />
                        <BarChartTooltip />
                    </BarChart>
                    <div v-else class="chart-empty">暂无访问时段数据</div>
                </div>
            </section>
        </div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import {
    BarChart, BarChartPlot, BarChartTooltip,
    LineChart, LineChartLegend, LineChartPlot, LineChartTooltip
} from 'beui-vue'

const props = defineProps({
    value: { type: Object, default: () => ({ trends: [], topRoutes: [], hourlyVisits: [] }) }
})

const trends = computed(() => props.value?.trends || [])
const hourlyVisits = computed(() => props.value?.hourlyVisits || [])
const hasTrends = computed(() => trends.value.length > 0)
const hasHourlyVisits = computed(() => hourlyVisits.value.some(item => Number(item.pvCount) > 0))

const trendCategories = computed(() => trends.value.map(item => String(item.date || '')))
const trendSeries = computed(() => [
    {
        id: 'pv',
        name: 'PV',
        color: 'var(--beui-primary)',
        values: trends.value.map(item => Number(item.pvCount ?? 0))
    },
    {
        id: 'uv',
        name: 'UV',
        color: 'var(--beui-success)',
        values: trends.value.map(item => Number(item.uvCount ?? 0))
    },
    {
        id: 'error',
        name: '错误',
        color: 'var(--beui-destructive)',
        values: trends.value.map(item => Number(item.errorCount ?? 0))
    }
])

const hourlyCategories = computed(() =>
    hourlyVisits.value.map(item => `${String(item.hour).padStart(2, '0')}:00`)
)
const hourlySeries = computed(() => [
    {
        id: 'visits',
        name: '访问量',
        color: 'var(--beui-accent)',
        values: hourlyVisits.value.map(item => Number(item.pvCount ?? 0))
    }
])

const lineLabels = {
    label: '访问趋势',
    loading: '加载中',
    loadingStatus: '加载中',
    inspect: '查看数据',
    noData: '暂无流量趋势数据',
    missing: '—',
    dataCaption: '每日访问趋势数据',
    category: '日期',
    series: '指标',
    seriesValue: '{name}：{value}'
}

const barLabels = {
    label: '访问时段分布',
    inspect: '查看时段访问量',
    noData: '暂无访问时段数据',
    missing: '—',
    dataCaption: '小时访问时段分布',
    category: '时段',
    total: '合计',
    series: '指标',
    seriesValue: '{name}：{value}',
    totalValue: '共 {value}'
}

/**
 * 格式化流量图表中悬浮提示的整数计数。
 */
function formatCount(value) {
    return `${Math.round(Number(value || 0)).toLocaleString('zh-CN')} 次`
}

/**
 * 格式化纵轴整数刻度文本。
 */
function formatTick(value) {
    return Math.round(Number(value || 0)).toLocaleString('zh-CN')
}
</script>

<style scoped>
.traffic-stack {
    display: flex;
    flex-direction: column;
    gap: 24px;
}

.section-title {
    margin: 0 0 12px;
    color: var(--admin-text);
    font-size: 14px;
    font-weight: 600;
}

.traffic-secondary-grid {
    display: grid;
    grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.05fr);
    gap: 20px;
    align-items: stretch;
}

.traffic-secondary-card {
    display: flex;
    flex-direction: column;
    min-width: 0;
    min-height: 360px;
    box-sizing: border-box;
    padding: 16px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-surface);
}

.traffic-chart-card {
    overflow: visible;
}

.traffic-table-scroll {
    flex: 1;
    max-height: 330px;
    overflow: auto;
    border: 1px solid var(--admin-border);
    border-radius: 8px;
}

.traffic-table {
    table-layout: fixed;
    font-size: 12px;
}

.traffic-table thead th,
.traffic-table tbody td {
    padding: 8px 8px;
}

.traffic-err-count {
    color: var(--admin-danger);
    font-weight: 600;
}

.traffic-zero-count {
    color: var(--admin-muted);
}

.chart-wrap {
    position: relative;
    width: 100%;
    min-width: 0;
}

.chart-empty {
    display: grid;
    min-height: 260px;
    place-items: center;
    color: var(--admin-muted);
    font-size: 13px;
}

@media (max-width: 1279px) {
    .traffic-secondary-grid {
        grid-template-columns: 1fr;
    }
}
</style>
