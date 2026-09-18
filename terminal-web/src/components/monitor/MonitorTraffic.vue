<template>
    <div class="space-y-6">
        <section>
            <h3 class="section-title">访问趋势</h3>
            <div class="chart-wrap">
                <div ref="chartRef" class="h-[340px] w-full"></div>
                <el-empty v-if="!hasTrends" description="暂无流量趋势数据" :image-size="72" class="chart-empty"/>
            </div>
        </section>

        <section>
            <h3 class="section-title">热门页面</h3>
            <el-table :data="value.topRoutes || []" stripe empty-text="暂无热门页面数据">
                <el-table-column type="index" label="排名" width="70" align="center"/>
                <el-table-column prop="pageTitle" label="页面" min-width="180" show-overflow-tooltip>
                    <template #default="scope">{{ scope.row.pageTitle || '-' }}</template>
                </el-table-column>
                <el-table-column prop="pagePath" label="路径" min-width="220" show-overflow-tooltip/>
                <el-table-column prop="pvCount" label="PV" width="100" align="right"/>
                <el-table-column prop="uvCount" label="UV" width="100" align="right"/>
                <el-table-column prop="errorCount" label="错误数" width="100" align="right">
                    <template #default="scope">
                        <span :class="scope.row.errorCount ? 'text-red-500' : 'text-gray-500'">
                            {{ scope.row.errorCount || 0 }}
                        </span>
                    </template>
                </el-table-column>
            </el-table>
        </section>
    </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useDark } from '@vueuse/core'
import * as echarts from 'echarts'

const props = defineProps({value: {type: Object, default: () => ({trends: [], topRoutes: []})}})
const isDark = useDark()
const chartRef = ref(null)
const hasTrends = computed(() => (props.value.trends || []).length > 0)
let chart = null
let resizeObserver = null

watch(() => props.value, updateChart, {deep: true})
watch(isDark, updateChart)

onMounted(() => {
    chart = echarts.init(chartRef.value)
    resizeObserver = new ResizeObserver(() => chart?.resize())
    resizeObserver.observe(chartRef.value)
    updateChart()
})

onUnmounted(() => {
    resizeObserver?.disconnect()
    chart?.dispose()
})

/**
 * 根据流量趋势和当前主题重绘图表，并为横轴标识保留独立空间。
 */
function updateChart() {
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
        grid: {left: 20, right: 20, top: 56, bottom: 42, containLabel: true},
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
                data: trends.map(item => item.pvCount)},
            {name: 'UV', type: 'line', smooth: true, symbolSize: 6, itemStyle: {color: '#059669'},
                data: trends.map(item => item.uvCount)},
            {name: '错误', type: 'line', smooth: true, symbolSize: 6, itemStyle: {color: '#dc2626'},
                data: trends.map(item => item.errorCount)}
        ]
    }, true)
}
</script>

<style scoped>
.section-title { margin-bottom: 12px; color: #374151; font-size: 14px; font-weight: 600; }
.chart-wrap { position: relative; min-height: 340px; }
.chart-empty { position: absolute; inset: 0; background: rgb(255 255 255 / 88%); }
:global(.dark) .section-title { color: #e5e7eb; }
:global(.dark) .chart-empty { background: rgb(31 41 55 / 88%); }
</style>
