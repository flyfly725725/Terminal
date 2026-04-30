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
      title: { text: '文章阅读量趋势' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'] },
      yAxis: { type: 'value' },
      series: [{ data: [820, 932, 901, 934, 1290, 1330, 1320], type: 'line' }]
    }
    chart.setOption(option)
  }
})
</script>
