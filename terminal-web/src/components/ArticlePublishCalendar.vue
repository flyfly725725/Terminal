<template>
  <!-- 日历热点图容器 -->
  <div ref="calendarRef" class="overflow-x-auto w-full h-60"></div>
</template>

<script setup>
import { HeatmapChart } from 'echarts/charts'
import { CalendarComponent, TooltipComponent, VisualMapComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { init, use } from 'echarts/core'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { format, subMonths } from 'date-fns'
import { useDark } from '@vueuse/core'

use([CalendarComponent, TooltipComponent, VisualMapComponent, HeatmapChart, CanvasRenderer])

const isDark = useDark()

// 对外暴露的属性值
const props = defineProps({
  value: {
    type: Object,
    default: null
  }
})

const calendarRef = ref(null)
let myChart = null

// 当前日期
const currentDate = new Date()
// 半年前
const sixMonthsAgo = subMonths(currentDate, 6)

// 格式化后的开始、结束日期
const startDate = format(sixMonthsAgo, 'yyyy-MM-dd')
const endDate = format(currentDate, 'yyyy-MM-dd')

function buildCalendarData() {
  const map = props.value || {}
  return Object.keys(map).map((key) => [key, map[key]])
}

function getOption() {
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
      max: 10,
      inRange: {
        color: isDark.value
          ? ['#1a1a2e', '#16213e', '#0f3460', '#533483', '#e94560']
          : ['#ebedf0', '#9be9a8', '#40c463', '#30a14e', '#216e39']
      }
    },
    calendar: {
      range: [startDate, endDate],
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
      data: buildCalendarData()
    }
  }
}

// 初始化日历热点图
function initCalendar() {
  if (!calendarRef.value) return

  if (!myChart) {
    myChart = init(calendarRef.value, null, { width: 600 })
  }

  myChart.setOption(getOption(), true)
}

onMounted(() => {
  initCalendar()
})

// 侦听属性变化
watch(() => props.value, () => initCalendar())
watch(isDark, () => initCalendar())

onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
