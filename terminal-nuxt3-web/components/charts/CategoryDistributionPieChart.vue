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
      title: { text: '分类分布', left: 'center' },
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: '50%',
        data: [
          { value: 1048, name: '技术' },
          { value: 735, name: '生活' },
          { value: 580, name: '其他' }
        ]
      }]
    }
    chart.setOption(option)
  }
})
</script>
