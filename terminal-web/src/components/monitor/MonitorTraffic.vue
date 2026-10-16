<template>
    <div class="space-y-6">
        <section>
            <h3 class="section-title">访问趋势</h3>
            <div class="chart-wrap">
                <div ref="chartRef" class="h-[340px] w-full"></div>
                <el-empty v-if="!hasTrends" description="暂无流量趋势数据" :image-size="72" class="chart-empty"/>
            </div>
        </section>

        <div class="traffic-secondary-grid">
            <section class="traffic-secondary-card">
                <h3 class="section-title">热门页面</h3>
                <el-table :data="value.topRoutes || []" height="340" size="small" stripe
                          table-layout="fixed" empty-text="暂无热门页面数据" class="traffic-table">
                    <el-table-column type="index" label="排名" width="52" align="center"/>
                    <el-table-column prop="pageTitle" label="页面" min-width="88" show-overflow-tooltip>
                        <template #default="scope">{{ scope.row.pageTitle || '-' }}</template>
                    </el-table-column>
                    <el-table-column prop="pagePath" label="路径" min-width="110" show-overflow-tooltip/>
                    <el-table-column prop="pvCount" label="PV" width="54" align="right"/>
                    <el-table-column prop="uvCount" label="UV" width="54" align="right"/>
                    <el-table-column prop="errorCount" label="错误数" width="60" align="right">
                        <template #default="scope">
                            <span :class="scope.row.errorCount ? 'text-red-500' : 'text-gray-500'">
                                {{ scope.row.errorCount || 0 }}
                            </span>
                        </template>
                    </el-table-column>
                </el-table>
            </section>

            <section class="traffic-secondary-card">
                <h3 class="section-title">访问时段分布</h3>
                <div class="chart-wrap traffic-hourly-chart-wrap">
                    <div ref="hourlyChartRef" class="h-[340px] w-full"></div>
                    <el-empty v-if="!hasHourlyVisits" description="暂无访问时段数据" :image-size="72"
                              class="chart-empty"/>
                </div>
            </section>
        </div>
    </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useDark, useThrottleFn } from '@vueuse/core'
import * as echarts from 'echarts'

const props = defineProps({
    value: {type: Object, default: () => ({trends: [], topRoutes: [], hourlyVisits: []})}
})
const isDark = useDark()
const chartRef = ref(null)
const hourlyChartRef = ref(null)
const hasTrends = computed(() => (props.value.trends || []).length > 0)
const hasHourlyVisits = computed(() => (props.value.hourlyVisits || []).some(item => item.pvCount > 0))
let chart = null
let resizeObserver = null
let hourlyChart = null
let hourlyResizeObserver = null

watch(() => props.value, updateCharts, {deep: true})
watch(isDark, updateCharts)

onMounted(() => {
    chart = echarts.init(chartRef.value)
    resizeObserver = new ResizeObserver(useThrottleFn(() => chart?.resize(), 180, true))
    resizeObserver.observe(chartRef.value)
    hourlyChart = echarts.init(hourlyChartRef.value)
    hourlyResizeObserver = new ResizeObserver(useThrottleFn(() => hourlyChart?.resize(), 180, true))
    hourlyResizeObserver.observe(hourlyChartRef.value)
    updateCharts()
})

onUnmounted(() => {
    resizeObserver?.disconnect()
    chart?.dispose()
    chart = null
    hourlyResizeObserver?.disconnect()
    hourlyChart?.dispose()
    hourlyChart = null
})

/**
 * 根据流量数据和当前主题重绘两个图表。
 */
function updateCharts() {
    updateTrendChart()
    updateHourlyChart()
}

/**
 * 根据每日访问趋势重绘折线图，并为横轴标识保留独立空间。
 */
function updateTrendChart() {
    if (!chart) return
    const trends = props.value.trends || []
    chart.setOption({
        tooltip: {
            trigger: 'axis',
            backgroundColor: isDark.value ? '#1f2937' : '#ffffff',
            borderColor: isDark.value ? '#4b5563' : '#e5e7eb',
            textStyle: {color: isDark.value ? '#f3f4f6' : '#374151'}
        },
        legend: {
            top: 0,
            data: ['PV', 'UV', '错误'],
            textStyle: {color: isDark.value ? '#d1d5db' : '#4b5563'}
        },
        grid: {
            left: 20, right: 20, top: 56, bottom: 42,
            outerBoundsMode: 'same', outerBoundsContain: 'axisLabel'
        },
        xAxis: {
            type: 'category',
            boundaryGap: false,
            data: trends.map(item => item.date),
            axisLine: {lineStyle: {color: isDark.value ? '#4b5563' : '#d1d5db'}},
            axisTick: {alignWithLabel: true},
            axisLabel: {
                color: isDark.value ? '#9ca3af' : '#6b7280',
                margin: 14,
                hideOverlap: true
            }
        },
        yAxis: {
            type: 'value',
            minInterval: 1,
            axisLabel: {color: isDark.value ? '#9ca3af' : '#6b7280'},
            splitLine: {lineStyle: {color: isDark.value ? '#374151' : '#f3f4f6', type: 'dashed'}}
        },
        series: [
            {name: 'PV', type: 'line', smooth: true, symbolSize: 6, itemStyle: {color: '#2563eb'},
                lineStyle: {color: '#2563eb', width: 2},
                areaStyle: {color: '#2563eb', opacity: 0.12}, data: trends.map(item => item.pvCount)},
            {name: 'UV', type: 'line', smooth: true, symbolSize: 6, itemStyle: {color: '#059669'},
                lineStyle: {color: '#059669', width: 2},
                areaStyle: {color: '#059669', opacity: 0.12}, data: trends.map(item => item.uvCount)},
            {name: '错误', type: 'line', smooth: true, symbolSize: 6, itemStyle: {color: '#dc2626'},
                lineStyle: {color: '#dc2626', width: 2},
                areaStyle: {color: '#dc2626', opacity: 0.12}, data: trends.map(item => item.errorCount)}
        ]
    }, true)
}

/**
 * 根据小时访问量重绘访问时段柱状图，并每隔两个小时显示一个横轴标签。
 */
function updateHourlyChart() {
    if (!hourlyChart) return
    const hourlyVisits = props.value.hourlyVisits || []
    hourlyChart.setOption({
        tooltip: {
            trigger: 'axis',
            backgroundColor: isDark.value ? '#1f2937' : '#ffffff',
            borderColor: isDark.value ? '#4b5563' : '#e5e7eb',
            textStyle: {color: isDark.value ? '#f3f4f6' : '#374151'}
        },
        grid: {
            left: 20, right: 20, top: 24, bottom: 42,
            outerBoundsMode: 'same', outerBoundsContain: 'axisLabel'
        },
        xAxis: {
            type: 'category',
            data: hourlyVisits.map(item => `${String(item.hour).padStart(2, '0')}:00`),
            axisLine: {lineStyle: {color: isDark.value ? '#4b5563' : '#d1d5db'}},
            axisTick: {alignWithLabel: true},
            axisLabel: {
                interval: 1,
                color: isDark.value ? '#9ca3af' : '#6b7280',
                margin: 14
            }
        },
        yAxis: {
            type: 'value',
            minInterval: 1,
            axisLabel: {color: isDark.value ? '#9ca3af' : '#6b7280'},
            splitLine: {lineStyle: {color: isDark.value ? '#374151' : '#f3f4f6', type: 'dashed'}}
        },
        series: [{
            name: '访问量',
            type: 'bar',
            barMaxWidth: 20,
            itemStyle: {color: '#7c3aed', borderRadius: [4, 4, 0, 0]},
            data: hourlyVisits.map(item => item.pvCount || 0)
        }]
    }, true)
}
</script>

<style scoped>
.section-title { margin-bottom: 12px; color: #374151; font-size: 14px; font-weight: 600; }
.traffic-secondary-grid { display: grid; grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.05fr); gap: 24px;
    align-items: stretch; }
.traffic-secondary-card { min-width: 0; height: 420px; box-sizing: border-box; padding: 16px;
    overflow: hidden; border: 1px solid #e5e7eb; border-radius: 8px; background: #ffffff; }
.traffic-table { width: 100%; }
.traffic-table :deep(.el-scrollbar__wrap) { overflow-x: hidden; }
.traffic-table :deep(.el-table__cell) { padding-left: 6px; padding-right: 6px; }
.chart-wrap { position: relative; min-height: 340px; }
.traffic-hourly-chart-wrap { height: 340px; }
.chart-empty { position: absolute; inset: 0; background: rgb(255 255 255 / 88%); }
:global(.dark .section-title) { color: #e5e7eb; }
:global(.dark .traffic-secondary-card) { border-color: #374151; background: #1f2937; }
:global(.dark .chart-empty) { background: rgb(31 41 55 / 88%); }
@media (max-width: 1279px) {
    .traffic-secondary-grid { grid-template-columns: 1fr; }
}
</style>
