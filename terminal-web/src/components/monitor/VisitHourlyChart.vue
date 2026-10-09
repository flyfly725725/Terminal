<template>
    <div class="chart-wrap">
        <div ref="chartRef" class="hourly-chart"></div>
        <el-empty v-if="!hasVisits" description="暂无访问时段数据" :image-size="72" class="chart-empty"/>
    </div>
</template>

<script setup>
import {computed, onMounted, onUnmounted, ref, watch} from 'vue'
import {useDark, useThrottleFn} from '@vueuse/core'
import * as echarts from 'echarts'

const props = defineProps({value: {type: Array, default: () => []}})
const isDark = useDark()
const chartRef = ref(null)
const hasVisits = computed(() => props.value.some(item => Number(item.visitCount) > 0))
let chart = null
let resizeObserver = null

watch(() => props.value, updateChart, {deep: true})
watch(isDark, updateChart)

onMounted(() => {
    chart = echarts.init(chartRef.value)
    resizeObserver = new ResizeObserver(useThrottleFn(() => chart?.resize(), 180, true))
    resizeObserver.observe(chartRef.value)
    updateChart()
})

onUnmounted(() => {
    resizeObserver?.disconnect()
    chart?.dispose()
    chart = null
})

/**
 * 将逐小时访问量绘制为通栏折线图，跨天时保留日期信息。
 */
function updateChart() {
    if (!chart) return
    const values = props.value || []
    chart.setOption({
        tooltip: {
            trigger: 'axis',
            backgroundColor: isDark.value ? '#1f2937' : '#ffffff',
            borderColor: isDark.value ? '#4b5563' : '#e5e7eb',
            textStyle: {color: isDark.value ? '#f3f4f6' : '#374151'}
        },
        grid: {left: 24, right: 24, top: 24, bottom: 44,
            outerBoundsMode: 'same', outerBoundsContain: 'axisLabel'},
        xAxis: {
            type: 'category', boundaryGap: false,
            data: values.map(item => String(item.time || '').replace('T', ' ').slice(5, 16)),
            axisLine: {lineStyle: {color: isDark.value ? '#4b5563' : '#d1d5db'}},
            axisLabel: {color: isDark.value ? '#9ca3af' : '#6b7280', hideOverlap: true, margin: 14}
        },
        yAxis: {
            type: 'value', minInterval: 1,
            axisLabel: {color: isDark.value ? '#9ca3af' : '#6b7280'},
            splitLine: {lineStyle: {color: isDark.value ? '#374151' : '#f3f4f6', type: 'dashed'}}
        },
        dataZoom: values.length > 48 ? [{type: 'inside', start: 0, end: 100}] : [],
        series: [{name: '访问量', type: 'line', smooth: true, symbolSize: 6,
            itemStyle: {color: '#2563eb'}, lineStyle: {color: '#2563eb', width: 2},
            areaStyle: {color: '#2563eb', opacity: 0.1},
            data: values.map(item => Number(item.visitCount) || 0)}]
    }, true)
}
</script>

<style scoped>
.chart-wrap { position: relative; width: 100%; height: 340px; }
.hourly-chart { width: 100%; height: 100%; }
.chart-empty { position: absolute; inset: 0; background: rgb(255 255 255 / 88%); }
:global(.dark) .chart-empty { background: rgb(31 41 55 / 88%); }
</style>
