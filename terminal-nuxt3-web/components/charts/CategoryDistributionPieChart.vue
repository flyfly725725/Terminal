<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '300px' }"></div>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { getCategoryDistributionInfo } from '~/composables/useAdminDashboard'

const props = defineProps<{
  width?: string
  height?: string
}>()

const chartRef = ref<HTMLElement | null>(null)
const chart = ref<echarts.ECharts | null>(null)

const initChart = () => {
  if (chartRef.value) {
    chart.value = echarts.init(chartRef.value)
    const option = {
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [{
        type: 'pie',
        radius: '60%',
        data: []
      }]
    }
    chart.value.setOption(option)
  }
}

const loadData = () => {
  getCategoryDistributionInfo().then((res: any) => {
    if (res.success && chart.value && res.data) {
      const data = Array.isArray(res.data) ? res.data : []
      chart.value.setOption({
        series: [{
          data: data
        }]
      })
    }
  }).catch((err) => {
    console.error('分类分布统计数据加载失败:', err)
  })
}

onMounted(() => {
  initChart()
  loadData()
})

onUnmounted(() => {
  if (chart.value) {
    chart.value.dispose()
  }
})
</script>

<style scoped>
.chart-container {
  min-height: 300px;
}
</style>
