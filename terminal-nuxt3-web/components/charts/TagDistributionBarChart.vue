<template>
  <div ref="chartRef" class="chart-container" :style="{ width: width || '100%', height: height || '220px' }"></div>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { getTagDistributionInfo } from '~/composables/useAdminDashboard'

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
        data: []
      },
      yAxis: {
        type: 'value'
      },
      series: [{
        type: 'bar',
        data: []
      }]
    }
    chart.value.setOption(option)
  }
}

const loadData = () => {
  getTagDistributionInfo().then((res: any) => {
    if (res.success && chart.value && res.data) {
      const { name = [], count = [] } = res.data
      const tagData = name.map((tagName: string, i: number) => ({
        tagName,
        articleCount: count[i] || 0
      }))
      chart.value.setOption({
        xAxis: {
          data: tagData.map((item: any) => item.tagName)
        },
        series: [{
          data: tagData.map((item: any) => item.articleCount)
        }]
      })
    }
  }).catch((err) => {
    console.error('标签分布统计数据加载失败:', err)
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
