<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '240px' }"></div>
</template>

<script setup lang="ts">
import { PieChart } from 'echarts/charts'
import { LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useDarkMode } from '~/composables/useDarkMode'

use([LegendComponent, TooltipComponent, PieChart, CanvasRenderer])

const props = defineProps<{
  value?: any[]
  width?: string
  height?: string
}>()

const { isDark } = useDarkMode()
const chartRef = ref<HTMLElement | null>(null)
const chart = ref<any>(null)
let resizeObserver: ResizeObserver | null = null
const colors = ['#FF7744', '#767BFA', '#40c463', '#FCC625', '#FF5FB7', '#27C18F', '#ABAFD1', '#FFB89A']

const getOption = () => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: isDark.value ? '#333' : '#fff',
    borderColor: isDark.value ? '#555' : '#e5e7eb',
    textStyle: { color: isDark.value ? '#eee' : '#333', fontSize: 12 },
    formatter: '{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    right: '5%',
    top: 'center',
    textStyle: { color: isDark.value ? '#d1d5db' : '#4b5563', fontSize: 11 },
    itemWidth: 10,
    itemHeight: 10,
    itemGap: 8
  },
  color: colors,
  series: [{
    type: 'pie',
    radius: ['40%', '65%'],
    center: ['35%', '50%'],
    data: props.value || [],
    label: { show: false },
    emphasis: {
      itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.2)' },
      scaleSize: 8
    },
    itemStyle: {
      borderRadius: 4,
      borderColor: isDark.value ? '#1f2937' : '#fff',
      borderWidth: 2
    }
  }],
  animationDuration: 800,
  animationEasing: 'cubicOut'
})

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

watch(() => props.value, initChart, { deep: true, immediate: true })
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
