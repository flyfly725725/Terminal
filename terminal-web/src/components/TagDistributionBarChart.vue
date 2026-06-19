<template>
  <div ref="chartRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import { BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { watch, onMounted, ref, onBeforeUnmount } from 'vue'

use([GridComponent, TooltipComponent, BarChart, CanvasRenderer])

const props = defineProps({
  value: {
    type: Object,
    default: () => ({})
  }
})

const chartRef = ref(null)
let myChart = null

function initBarChart() {
  if (!chartRef.value) return

  if (!myChart) {
    myChart = init(chartRef.value)
  }

  const names = props.value?.name || []
  const counts = props.value?.count || []

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: {
        rotate: 45,
        fontSize: 10
      }
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: counts,
        type: 'bar'
      }
    ]
  }

  myChart.setOption(option)
}

onMounted(() => {
  initBarChart()
})

watch(
  () => [props.value?.name, props.value?.count],
  () => {
    initBarChart()
  },
  { immediate: true }
)

onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
