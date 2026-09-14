<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '240px' }"></div>
</template>

<script setup lang="ts">
import { HeatmapChart } from 'echarts/charts'
import { CalendarComponent, TooltipComponent, VisualMapComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useDarkMode } from '~/composables/useDarkMode'

use([CalendarComponent, TooltipComponent, VisualMapComponent, HeatmapChart, CanvasRenderer])

const props = defineProps<{
  value?: Record<string, number>
  width?: string
  height?: string
}>()

const { isDark } = useDarkMode()
const chartRef = ref<HTMLElement | null>(null)
const chart = ref<any>(null)
let resizeObserver: ResizeObserver | null = null

const formatDate = (date: Date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const currentDate = new Date()
const sixMonthsAgo = new Date(currentDate)
sixMonthsAgo.setMonth(sixMonthsAgo.getMonth() - 6)
const startDate = formatDate(sixMonthsAgo)
const endDate = formatDate(currentDate)

const buildCalendarData = () => Object.entries(props.value || {}).map(([date, count]) => [date, count])

const getOption = () => ({
  tooltip: {
    position: 'top',
    backgroundColor: isDark.value ? '#333' : '#fff',
    borderColor: isDark.value ? '#555' : '#e5e7eb',
    textStyle: { color: isDark.value ? '#eee' : '#333', fontSize: 12 },
    formatter: (params: any) => `${params.data[0]}<br/>发布: ${params.data[1]} 篇`
  },
  visualMap: {
    show: false,
    min: 0,
    max: 10,
    inRange: {
      color: isDark.value
        ? ['#1a1a2e', '#16213e', '#0f3460', '#533483', '#e94560']
        : ['#ebedf0', '#9be9a8', '#40c463', '#30a14e', '#216e39']
    }
  },
  calendar: {
    range: [startDate, endDate],
    left: 40,
    right: 20,
    top: 30,
    bottom: 10,
    cellSize: ['auto', 13],
    yearLabel: { show: false },
    monthLabel: { color: isDark.value ? '#9ca3af' : '#6b7280', fontSize: 11 },
    dayLabel: {
      color: isDark.value ? '#9ca3af' : '#6b7280',
      fontSize: 10,
      nameMap: ['日', '一', '二', '三', '四', '五', '六']
    },
    itemStyle: { borderWidth: 2, borderColor: isDark.value ? '#1f2937' : '#fff' }
  },
  series: {
    type: 'heatmap',
    coordinateSystem: 'calendar',
    data: buildCalendarData()
  },
  animationDuration: 800,
  animationEasing: 'cubicOut'
})

const resizeChart = () => {
  if (!chart.value || !chartRef.value) return
  chart.value.resize({ width: Math.max(chartRef.value.clientWidth, 600) })
}

const initChart = () => {
  if (!chartRef.value) return
  if (!chart.value) chart.value = init(chartRef.value, undefined, { width: Math.max(chartRef.value.clientWidth, 600) })
  chart.value.setOption(getOption(), true)
}

onMounted(() => {
  initChart()
  if (chartRef.value) {
    resizeObserver = new ResizeObserver(resizeChart)
    resizeObserver.observe(chartRef.value)
  }
})

watch(() => props.value, initChart, { deep: true })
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
