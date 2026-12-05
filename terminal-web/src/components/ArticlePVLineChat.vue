<template>
  <!-- PV 折线图容器 -->
  <div ref="chartRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { watch, onActivated, onMounted, ref, onBeforeUnmount } from 'vue'
import { useDark, useThrottleFn } from '@vueuse/core'

use([GridComponent, TooltipComponent, LineChart, CanvasRenderer])

const isDark = useDark()

// 对外暴露的属性值
const props = defineProps({
  beui: Boolean,
  value: {
    type: Object,
    default: () => ({})
  }
})

const chartRef = ref(null)
let myChart = null
let resizeObserver = null
let lastWidth = 0
let lastHeight = 0
let themeDirty = false

/**
 * 生成访问趋势图，创作者入口使用站点的 BeUI 主题色。
 */
function getOption() {
  const pvDates = props.value?.pvDates || []
  const pvCounts = props.value?.pvCounts || []
  const styles = getComputedStyle(chartRef.value)
  const primary = props.beui ? styles.getPropertyValue('--beui-primary').trim() : '#767BFA'
  const labelColor = props.beui ? styles.getPropertyValue('--beui-muted-foreground').trim() : isDark.value ? '#9ca3af' : '#6b7280'
  const panelColor = props.beui ? styles.getPropertyValue('--beui-background').trim() : isDark.value ? '#333' : '#fff'
  const borderColor = props.beui ? styles.getPropertyValue('--beui-border-strong').trim() : isDark.value ? '#555' : '#e5e7eb'

  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: panelColor,
      borderColor,
      textStyle: {
        color: props.beui ? primary : isDark.value ? '#eee' : '#333',
        fontSize: 12
      },
      formatter: props.beui ? '{b}<br/>访问量：{c}' : '{b}<br/>PV: {c}'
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
          color: props.beui ? borderColor : isDark.value ? '#4b5563' : '#d1d5db'
        }
      },
      axisLabel: {
        color: labelColor,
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
        color: labelColor,
        fontSize: 11
      },
      splitLine: {
        lineStyle: {
          color: props.beui ? borderColor : isDark.value ? '#374151' : '#f3f4f6',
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
          color: primary
        },
        itemStyle: {
          color: primary,
          borderWidth: 2,
          borderColor: props.beui ? panelColor : '#fff'
        },
        areaStyle: props.beui ? { color: primary, opacity: 0.08 } : {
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

/**
 * 仅在图表容器尺寸实际变化且可见时触发重绘，避免初始化和隐藏态的无效 resize。
 */
const resizeChart = useThrottleFn(() => {
  const el = chartRef.value
  if (!el || !myChart) return
  const width = el.clientWidth
  const height = el.clientHeight
  if (!width || !height || (width === lastWidth && height === lastHeight)) return
  lastWidth = width
  lastHeight = height
  myChart.resize()
}, 180, true)

onMounted(() => {
  initLineChat()
  lastWidth = chartRef.value?.clientWidth || 0
  lastHeight = chartRef.value?.clientHeight || 0
  resizeObserver = new ResizeObserver(resizeChart)
  resizeObserver.observe(chartRef.value)
})

onActivated(() => {
  if (themeDirty) {
    themeDirty = false
    initLineChat()
  }
  resizeChart()
})

watch(
  () => [props.value?.pvDates, props.value?.pvCounts],
  () => {
    initLineChat()
  }
)

watch(isDark, () => {
  if (!chartRef.value?.isConnected) {
    themeDirty = true
    return
  }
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
