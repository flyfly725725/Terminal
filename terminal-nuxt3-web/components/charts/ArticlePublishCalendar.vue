<template>
  <div :width="width" :height="height" ref="chartRef"></div>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'

const props = defineProps<{
  width?: string
  height?: string
}>()

const chartRef = ref<HTMLElement | null>(null)

onMounted(() => {
  if (chartRef.value) {
    const chart = echarts.init(chartRef.value)
    const option = {
      title: { text: '文章发布日历' },
      tooltip: { trigger: 'item' },
      calendar: { range: '2026' },
      series: [{ type: 'scatter', coordinateSystem: 'calendar', data: [] }]
    }
    chart.setOption(option)
  }
})
</script>
