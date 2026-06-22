<template>
  <!-- PV 折线图容器 -->
  <div ref="chartRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { watch, onMounted, ref, onBeforeUnmount } from 'vue'

use([GridComponent, TooltipComponent, LineChart, CanvasRenderer])

// 对外暴露的属性值
const props = defineProps({
  value: {
    type: Object,
    default: () => ({})
  }
})

const chartRef = ref(null)
let myChart = null

function initLineChat() {
  if (!chartRef.value) return

  if (!myChart) {
    myChart = init(chartRef.value)
  }

  const pvDates = props.value?.pvDates || []
  const pvCounts = props.value?.pvCounts || []

  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: pvDates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: pvCounts,
        type: 'line'
      }
    ]
  }

  myChart.setOption(option)
}

onMounted(() => {
  initLineChat()
})

watch(
  () => [props.value?.pvDates, props.value?.pvCounts],
  () => {
    initLineChat()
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
