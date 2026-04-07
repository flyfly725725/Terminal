<template>
  <!-- PV 折线图容器 -->
  <div ref="chartRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import * as echarts from 'echarts'
import { watch, onMounted, ref, onBeforeUnmount } from 'vue'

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
    myChart = echarts.init(chartRef.value)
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
  () => props.value,
  () => {
    initLineChat()
  },
  { immediate: true, deep: true }
)

onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
