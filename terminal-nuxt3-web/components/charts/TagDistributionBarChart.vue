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
      title: { text: '标签分布', left: 'center' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['Vue', 'React', 'Node', 'Python', 'Java'] },
      yAxis: { type: 'value' },
      series: [{ data: [120, 200, 150, 80, 70], type: 'bar' }]
    }
    chart.setOption(option)
  }
})
</script>
