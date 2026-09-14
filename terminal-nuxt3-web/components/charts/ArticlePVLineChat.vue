<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '240px' }"></div>
</template>

<script setup lang="ts">
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useDarkMode } from '~/composables/useDarkMode'

use([GridComponent, TooltipComponent, LineChart, CanvasRenderer])

const props = defineProps<{
  value?: { pvDates?: string[]; pvCounts?: number[] }
  width?: string
  height?: string
}>()

const { isDark } = useDarkMode()
const chartRef = ref<HTMLElement | null>(null)
const chart = ref<any>(null)
let resizeObserver: ResizeObserver | null = null

const getOption = () => {
  const pvDates = props.value?.pvDates || []
  const pvCounts = props.value?.pvCounts || []
  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: isDark.value ? '#333' : '#fff',
      borderColor: isDark.value ? '#555' : '#e5e7eb',
      textStyle: { color: isDark.value ? '#eee' : '#333', fontSize: 12 },
      formatter: '{b}<br/>PV: {c}'
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: pvDates,
      axisLine: { lineStyle: { color: isDark.value ? '#4b5563' : '#d1d5db' } },
      axisLabel: { color: isDark.value ? '#9ca3af' : '#6b7280', fontSize: 11, rotate: 30 },
      axisTick: { show: false },
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: isDark.value ? '#9ca3af' : '#6b7280', fontSize: 11 },
      splitLine: { lineStyle: { color: isDark.value ? '#374151' : '#f3f4f6', type: 'dashed' } }
    },
    series: [{
      data: pvCounts,
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { width: 2, color: '#767BFA' },
      itemStyle: { color: '#767BFA', borderWidth: 2, borderColor: isDark.value ? '#1f2937' : '#fff' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(118, 123, 250, 0.3)' },
            { offset: 1, color: 'rgba(118, 123, 250, 0.02)' }
          ]
        }
      }
    }],
    animationDuration: 800,
    animationEasing: 'cubicOut'
  }
}

const initChart = () => {
  if (!chartRef.value) return
  if (!chart.value) chart.value = init(chartRef.value)
  chart.value.setOption(getOption(), true)
}

onMounted(() => {
  initChart()
  if (chartRef.value) {
    resizeObserver = new ResizeObserver(() => chart.value?.resize())
    resizeObserver.observe(chartRef.value)
  }
})

watch(() => [props.value?.pvDates, props.value?.pvCounts], initChart, { immediate: true })
watch(isDark, initChart)

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  chart.value?.dispose()
  chart.value = null
})
</script>

<style scoped>
.chart-container {
  min-height: 240px;
  overflow-x: auto;
}
</style>
