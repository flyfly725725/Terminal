<template>
    <div class="location-chart-wrap">
        <div ref="chartRef" class="location-chart"></div>
        <el-empty v-if="!hasData" description="暂无归属地数据" :image-size="72" class="chart-empty"/>
    </div>
</template>

<script setup>
import {computed, onMounted, onUnmounted, ref, watch} from 'vue'
import {useDark, useThrottleFn} from '@vueuse/core'
import * as echarts from 'echarts'

const props = defineProps({value: {type: Array, default: () => []}})
const isDark = useDark()
const chartRef = ref(null)
const locationStats = computed(() => buildLocationStats(props.value))
const hasData = computed(() => locationStats.value.length > 0)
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
 * 按访问量整理归属地统计，并限制图表展示的类别数量。
 */
function buildLocationStats(values) {
    return (values || []).filter(item => Number(item.visitCount || 0) > 0)
        .map(item => ({location: item.location || '未知', visitCount: Number(item.visitCount || 0)}))
        .sort((left, right) => right.visitCount - left.visitCount)
        .slice(0, 8)
}

/**
 * 根据归属地统计和当前主题刷新横向柱状图。
 */
function updateChart() {
    if (!chart) return
    const stats = locationStats.value
    chart.setOption({
        tooltip: {
            trigger: 'axis',
            axisPointer: {type: 'shadow'},
            backgroundColor: isDark.value ? '#1f2937' : '#ffffff',
            borderColor: isDark.value ? '#4b5563' : '#e5e7eb',
            textStyle: {color: isDark.value ? '#f3f4f6' : '#374151'}
        },
        grid: {
            left: 12, right: 24, top: 12, bottom: 12,
            outerBoundsMode: 'same', outerBoundsContain: 'axisLabel'
        },
        xAxis: {
            type: 'value',
            minInterval: 1,
            axisLabel: {color: isDark.value ? '#9ca3af' : '#6b7280'},
            splitLine: {lineStyle: {color: isDark.value ? '#374151' : '#f3f4f6', type: 'dashed'}}
        },
        yAxis: {
            type: 'category',
            inverse: true,
            data: stats.map(item => item.location),
            axisLine: {lineStyle: {color: isDark.value ? '#4b5563' : '#d1d5db'}},
            axisLabel: {color: isDark.value ? '#d1d5db' : '#4b5563', width: 120, overflow: 'truncate'}
        },
        series: [{
            name: '访问量',
            type: 'bar',
            barMaxWidth: 24,
            itemStyle: {color: '#2563eb', borderRadius: [0, 4, 4, 0]},
            data: stats.map(item => item.visitCount)
        }]
    }, true)
}
</script>

<style scoped>
.location-chart-wrap { position: relative; height: 400px; }
.location-chart { width: 100%; height: 100%; }
.chart-empty { position: absolute; inset: 0; background: rgb(255 255 255 / 88%); }
:global(.dark) .chart-empty { background: rgb(31 41 55 / 88%); }
</style>
