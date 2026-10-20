<template>
  <div class="w-full overflow-x-auto">
    <div ref="calendarRef" class="w-full" :class="months >= 12 ? 'h-44' : 'h-60'"
         :style="{ minWidth: months >= 12 ? '840px' : '600px' }"></div>
  </div>
</template>

<script setup>
import { HeatmapChart } from 'echarts/charts'
import { CalendarComponent, TooltipComponent, VisualMapComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { eachDayOfInterval, format, subMonths } from 'date-fns'
import { useDark, useThrottleFn } from '@vueuse/core'

use([CalendarComponent, TooltipComponent, VisualMapComponent, HeatmapChart, CanvasRenderer])

const isDark = useDark()

// 对外暴露的属性值
const props = defineProps({
  value: {
    type: Object,
    default: null
  },
  months: {
    type: Number,
    default: 6
  }
})

const calendarRef = ref(null)
let myChart = null
let resizeObserver = null

/**
 * 将范围内没有发文的日期补为零，保证日历每天都有颜色与提示。
 */
function buildCalendarData() {
  const map = props.value || {}
  const endDate = new Date()
  const startDate = subMonths(endDate, props.months)
  return eachDayOfInterval({ start: startDate, end: endDate }).map(date => {
    const key = format(date, 'yyyy-MM-dd')
    return [key, Number(map[key] || 0)]
  })
}

/**
 * 按当前主题与日期范围生成文章发布日历配置。
 */
function getOption() {
  const data = buildCalendarData()
  return {
    tooltip: {
      position: 'top',
      backgroundColor: isDark.value ? '#333' : '#fff',
      borderColor: isDark.value ? '#555' : '#e5e7eb',
      textStyle: {
        color: isDark.value ? '#eee' : '#333',
        fontSize: 12
      },
      formatter: function (params) {
        return `${params.data[0]}<br/>发布: ${params.data[1]} 篇`
      }
    },
    visualMap: {
      show: false,
      min: 0,
      max: Math.max(4, ...data.map(item => item[1])),
      inRange: {
        color: isDark.value
          ? ['#26312b', '#1b5f45', '#21845a', '#31a56b', '#6ee7a8']
          : ['#ebedf0', '#9be9a8', '#40c463', '#30a14e', '#216e39']
      }
    },
    calendar: {
      range: [data[0][0], data[data.length - 1][0]],
      left: 40,
      right: 20,
      top: 30,
      bottom: 10,
      cellSize: ['auto', 13],
      yearLabel: { show: false },
      monthLabel: {
        color: isDark.value ? '#9ca3af' : '#6b7280',
        fontSize: 11
      },
      dayLabel: {
        color: isDark.value ? '#9ca3af' : '#6b7280',
        fontSize: 10,
        nameMap: ['日', '一', '二', '三', '四', '五', '六']
      },
      itemStyle: {
        borderWidth: 2,
        borderColor: isDark.value ? '#1f2937' : '#fff'
      }
    },
    series: {
      type: 'heatmap',
      coordinateSystem: 'calendar',
      data
    }
  }
}

/**
 * 初始化或刷新文章发布日历，并复用已创建的图表实例。
 */
function initCalendar() {
  if (!calendarRef.value) return

  if (!myChart) {
    myChart = init(calendarRef.value)
  }

  myChart.setOption(getOption(), true)
}

onMounted(() => {
  initCalendar()
  resizeObserver = new ResizeObserver(useThrottleFn(() => myChart?.resize(), 180, true))
  resizeObserver.observe(calendarRef.value)
})

// 侦听属性变化
watch(() => props.value, () => initCalendar())
watch(() => props.months, () => initCalendar())
watch(isDark, () => initCalendar())

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
