<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '300px' }"></div>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { getArticlePVStatisticsInfo } from '~/composables/useAdminDashboard'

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
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: [],
        boundaryGap: false
      },
      yAxis: {
        type: 'value'
      },
      series: [{
        data: [],
        type: 'line',
        smooth: true,
        areaStyle: {
          opacity: 0.3
        }
      }]
    }
    chart.value.setOption(option)
  }
}

const loadData = () => {
  getArticlePVStatisticsInfo().then((res: any) => {
    if (res.success && chart.value && res.data) {
      const { pvDates = [], pvCounts = [] } = res.data
      const pvData = pvDates.map((date: string, i: number) => ({
        date,
        pv: pvCounts[i] || 0
      }))
      chart.value.setOption({
        xAxis: {
          data: pvData.map((item: any) => item.date)
        },
        series: [{
          data: pvData.map((item: any) => item.pv)
        }]
      })
    }
  }).catch((err) => {
    console.error('文章PV统计数据加载失败:', err)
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
