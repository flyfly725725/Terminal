<template>
  <div ref="chartRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import { BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { watch, onMounted, ref, onBeforeUnmount } from 'vue'
import { useDark, useThrottleFn } from '@vueuse/core'

use([GridComponent, TooltipComponent, BarChart, CanvasRenderer])

const isDark = useDark()

const props = defineProps({
  value: {
    type: Object,
    default: () => ({})
  }
})

const chartRef = ref(null)
let myChart = null
let resizeObserver = null

/**
 * 用横向条形图展示真实标签及文章数量，给标签名称保留完整空间。
 */
function getOption() {
  const names = props.value?.name || []
  const counts = props.value?.count || []

  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: isDark.value ? '#333' : '#fff',
      borderColor: isDark.value ? '#555' : '#e5e7eb',
      textStyle: {
        color: isDark.value ? '#eee' : '#333',
        fontSize: 12
      },
      formatter: '{b}<br/>文章数: {c}',
      axisPointer: {
        type: 'shadow',
        shadowStyle: {
          color: isDark.value ? 'rgba(118, 123, 250, 0.1)' : 'rgba(118, 123, 250, 0.08)'
        }
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '8%',
      top: '10%',
      outerBoundsMode: 'same',
      outerBoundsContain: 'axisLabel'
    },
    xAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: {
        lineStyle: {
          color: isDark.value ? '#4b5563' : '#d1d5db'
        }
      },
      axisLabel: {
        color: isDark.value ? '#9ca3af' : '#6b7280',
        fontSize: 11,
        interval: 0
      },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'category',
      data: names,
      inverse: true,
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
        data: counts,
        type: 'bar',
        barMaxWidth: 12,
        itemStyle: {
          borderRadius: [0, 4, 4, 0],
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#4666d9' },
              { offset: 1, color: '#8099e6' }
            ]
          }
        },
        emphasis: {
          itemStyle: {
            color: {
              type: 'linear',
              x: 0, y: 0, x2: 0, y2: 1,
              colorStops: [
                { offset: 0, color: '#6366f1' },
                { offset: 1, color: '#818cf8' }
              ]
            }
          }
        }
      }
    ],
    animationDuration: 800,
    animationEasing: 'cubicOut'
  }
}

/**
 * 复用标签图表实例，在数据或主题变化时重绘。
 */
function initBarChart() {
  if (!chartRef.value) return

  if (!myChart) {
    myChart = init(chartRef.value)
  }

  myChart.setOption(getOption(), true)
}

onMounted(() => {
  initBarChart()
  resizeObserver = new ResizeObserver(useThrottleFn(() => myChart?.resize(), 180, true))
  resizeObserver.observe(chartRef.value)
})

watch(
  () => [props.value?.name, props.value?.count],
  () => {
    initBarChart()
  },
  { immediate: true }
)

watch(isDark, () => {
  initBarChart()
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
