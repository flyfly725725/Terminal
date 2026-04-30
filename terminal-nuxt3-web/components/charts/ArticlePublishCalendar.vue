<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '220px' }"></div>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { getPublishArticleStatisticsInfo } from '~/composables/useAdminDashboard'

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
        formatter: (params: any) => {
          return params[0].value[0] + ': ' + params[0].value[1] + ' 篇'
        }
      },
      calendar: {
        top: 30,
        left: 40,
        cellSize: ['auto', 15],
        range: new Date().getFullYear().toString(),
        itemStyle: {
          borderWidth: 2,
          borderColor: '#e0e0e0'
        },
        yearLabel: { show: false }
      },
      series: [{
        type: 'scatter',
        coordinateSystem: 'calendar',
        symbolSize: (val: any) => {
          return Math.min(val[1] / 2, 15)
        },
        data: []
      }]
    }
    chart.value.setOption(option)
  }
}

const loadData = () => {
  getPublishArticleStatisticsInfo().then((res: any) => {
    if (res.success && chart.value && res.data) {
      const data = res.data
      const chartData: any[] = []
      for (const date in data) {
        chartData.push([date, data[date]])
      }
      chart.value.setOption({
        series: [{
          data: chartData
        }]
      })
    }
  }).catch((err) => {
    console.error('文章发布统计数据加载失败:', err)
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
  min-height: 220px;
}
</style>
