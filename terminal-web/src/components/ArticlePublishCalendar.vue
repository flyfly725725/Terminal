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

use([CalendarComponent, TooltipComponent, VisualMapComponent, HeatmapChart, CanvasRenderer])

// 对外暴露的属性值
const props = defineProps({
  value: { // 属性值名称
    type: Object, // 类型为对象
    default: null // 默认为 null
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

// 初始化日历热点图
function initCalendar() {
  if (!calendarRef.value) return

  if (!myChart) {
    myChart = init(calendarRef.value, null, { width: 600 })
  }

  const option = {
    tooltip: {
      position: 'top'
    },
    visualMap: {
      show: false,
      min: 0,
      max: 10
    },
    calendar: { // 日历显示的范围：开始日期 - 结束日期
      range: [startDate, endDate],
    },
    series: {
      type: 'heatmap',
      coordinateSystem: 'calendar',
      data: buildCalendarData()
    },
    gradientColor: [ // 自定义热点颜色，参考了 GitHub 代码提交的颜色
      '#fff',
      '#40c463',
      '#30a14e',
      '#216e39',
    ]
  }

  myChart.setOption(option)
}

onMounted(() => {
  initCalendar()
})

// 侦听属性, 监听 props.value 的变化，一旦 props.value 发生变化，就调用 initCalendar 初始化日历热点图
watch(() => props.value, () => initCalendar())

onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>
