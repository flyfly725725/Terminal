<template>
  <div ref="chartRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import { PieChart } from 'echarts/charts'
import { LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { watch, onMounted, ref, onBeforeUnmount } from 'vue'

use([LegendComponent, TooltipComponent, PieChart, CanvasRenderer])

const props = defineProps({
  value: {
    type: Array,
    default: () => []
  }
})

const chartRef = ref(null)
let myChart = null

function initPieChart() {
  if (!chartRef.value) return

  if (!myChart) {
    myChart = init(chartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        type: 'pie',
        radius: '50%',
        data: props.value,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  myChart.setOption(option)
}

onMounted(() => {
  initPieChart()
})

watch(
  () => props.value,
  () => {
    initPieChart()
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
