<template>
  <div ref="chartRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import { PieChart } from 'echarts/charts'
import { LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { watch, onMounted, ref, onBeforeUnmount } from 'vue'
import { useDark, useThrottleFn } from '@vueuse/core'

use([LegendComponent, TooltipComponent, PieChart, CanvasRenderer])

const isDark = useDark()

const props = defineProps({
  value: {
    type: Array,
    default: () => []
  }
})

const chartRef = ref(null)
let myChart = null
let resizeObserver = null

// 项目主题色系
const colors = ['#4666d9', '#8099e6', '#adc0f1', '#5eaaa0', '#d0b478', '#a798c5', '#88accc', '#c4cfdf']

/**
 * 根据真实分类统计生成适配明暗主题的环形图。
 */
function getOption() {
  return {
    tooltip: {
      trigger: 'item',
      backgroundColor: isDark.value ? '#333' : '#fff',
      borderColor: isDark.value ? '#555' : '#e5e7eb',
      textStyle: {
        color: isDark.value ? '#eee' : '#333',
        fontSize: 12
      },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: {
        color: isDark.value ? '#d1d5db' : '#4b5563',
        fontSize: 12
      },
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 8
    },
    color: colors,
    series: [
      {
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['35%', '50%'],
        data: props.value,
        label: { show: false },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.2)'
          },
          scaleSize: 8
        },
        itemStyle: {
          borderRadius: 4,
          borderColor: isDark.value ? '#1f2937' : '#fff',
          borderWidth: 2
        }
      }
    ],
    animationDuration: 800,
    animationEasing: 'cubicOut'
  }
}

/**
 * 复用分类图表实例，更新数据与主题。
 */
function initPieChart() {
  if (!chartRef.value) return

  if (!myChart) {
    myChart = init(chartRef.value)
  }

  myChart.setOption(getOption(), true)
}

onMounted(() => {
  initPieChart()
  resizeObserver = new ResizeObserver(useThrottleFn(() => myChart?.resize(), 180, true))
  resizeObserver.observe(chartRef.value)
})

watch(
  () => props.value,
  () => {
    initPieChart()
  },
  { immediate: true }
)

watch(isDark, () => {
  initPieChart()
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
