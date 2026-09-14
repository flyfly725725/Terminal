<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '240px' }"></div>
</template>

<script setup lang="ts">
import { BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useDarkMode } from '~/composables/useDarkMode'

use([GridComponent, TooltipComponent, BarChart, CanvasRenderer])

const props = defineProps<{
  value?: { name?: string[]; count?: number[] }
  width?: string
  height?: string
}>()

const { isDark } = useDarkMode()
const chartRef = ref<HTMLElement | null>(null)
const chart = ref<any>(null)
let resizeObserver: ResizeObserver | null = null

const getOption = () => {
  const names = props.value?.name || []
  const counts = props.value?.count || []
  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: isDark.value ? '#333' : '#fff',
      borderColor: isDark.value ? '#555' : '#e5e7eb',
      textStyle: { color: isDark.value ? '#eee' : '#333', fontSize: 12 },
      formatter: '{b}<br/>文章数: {c}',
      axisPointer: {
        type: 'shadow',
        shadowStyle: { color: isDark.value ? 'rgba(118, 123, 250, 0.1)' : 'rgba(118, 123, 250, 0.08)' }
      }
    },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisLine: { lineStyle: { color: isDark.value ? '#4b5563' : '#d1d5db' } },
      axisLabel: { color: isDark.value ? '#9ca3af' : '#6b7280', fontSize: 10, rotate: 45, interval: 0 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: isDark.value ? '#9ca3af' : '#6b7280', fontSize: 11 },
      splitLine: { lineStyle: { color: isDark.value ? '#374151' : '#f3f4f6', type: 'dashed' } }
    },
    series: [{
      data: counts,
      type: 'bar',
      barWidth: '50%',
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: '#767BFA' },
            { offset: 1, color: '#ABAFD1' }
          ]
        }
      },
      emphasis: {
        itemStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#6366f1' },
              { offset: 1, color: '#818cf8' }
            ]
          }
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

watch(() => [props.value?.name, props.value?.count], initChart, { immediate: true })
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
