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
import { useDark, useThrottleFn } from '@vueuse/core'

use([GridComponent, TooltipComponent, LineChart, CanvasRenderer])

const isDark = useDark()

// 对外暴露的属性值
const props = defineProps({
  value: {
    type: Object,
    default: () => ({})
  }
})

const chartRef = ref(null)
let myChart = null
let resizeObserver = null

function getOption() {
  const pvDates = props.value?.pvDates || []
  const pvCounts = props.value?.pvCounts || []

  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: isDark.value ? '#333' : '#fff',
      borderColor: isDark.value ? '#555' : '#e5e7eb',
      textStyle: {
        color: isDark.value ? '#eee' : '#333',
        fontSize: 12
      },
      formatter: '{b}<br/>PV: {c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      outerBoundsMode: 'same',
      outerBoundsContain: 'axisLabel'
    },
    xAxis: {
      type: 'category',
      data: pvDates,
      axisLine: {
        lineStyle: {
          color: isDark.value ? '#4b5563' : '#d1d5db'
        }
      },
      axisLabel: {
        color: isDark.value ? '#9ca3af' : '#6b7280',
        fontSize: 11,
        rotate: 30
      },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      min: 0,
      minInterval: 1,
      axisLine: { show: false },
      axisLabel: {
        color: isDark.value ? '#9ca3af' : '#6b7280',
        fontSize: 11
      },
      splitLine: {
        lineStyle: {
          color: isDark.value ? '#374151' : '#f3f4f6',
          type: 'dashed'
        }
      }
    },
    series: [
      {
        data: pvCounts,
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: {
          width: 2,
          color: '#767BFA'
        },
        itemStyle: {
          color: '#767BFA',
          borderWidth: 2,
          borderColor: '#fff'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(118, 123, 250, 0.3)' },
              { offset: 1, color: 'rgba(118, 123, 250, 0.02)' }
            ]
          }
        }
      }
    ],
    animationDuration: 800,
    animationEasing: 'cubicOut'
  }
}

function initLineChat() {
  if (!chartRef.value) return

  if (!myChart) {
    myChart = init(chartRef.value)
  }

  myChart.setOption(getOption(), true)
}

onMounted(() => {
  initLineChat()
  resizeObserver = new ResizeObserver(useThrottleFn(() => myChart?.resize(), 180, true))
  resizeObserver.observe(chartRef.value)
})

watch(
  () => [props.value?.pvDates, props.value?.pvCounts],
  () => {
    initLineChat()
  },
  { immediate: true }
)

watch(isDark, () => {
  initLineChat()
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
