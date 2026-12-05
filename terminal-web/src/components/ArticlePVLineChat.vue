<template>
    <div class="pv-line-chart">
        <LineChart v-if="categories.length" :series="series" :categories="categories" variant="area"
                   curve="monotone" label="最近一周文章访问量趋势" :format-value="formatValue"
                   :format-tick="formatTick" :labels="chartLabels">
            <LineChartPlot :height="height" show-grid :stroke-width="2" />
            <LineChartTooltip />
        </LineChart>
        <div v-else class="pv-chart-empty" :style="{ minHeight: `${height}px` }">暂无访问趋势数据</div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { LineChart, LineChartPlot, LineChartTooltip } from 'beui-vue'

const props = defineProps({
    beui: Boolean,
    height: {
        type: Number,
        default: 210
    },
    value: {
        type: Object,
        default: () => ({})
    }
})

const categories = computed(() => (props.value?.pvDates || []).map(String))
const counts = computed(() => (props.value?.pvCounts || []).map(item => Number(item ?? 0)))

const series = computed(() => [
    {
        id: 'pv',
        name: '访问量',
        color: 'var(--beui-accent)',
        values: counts.value
    }
])

const chartLabels = {
    label: '文章访问趋势',
    loading: '加载中',
    loadingStatus: '加载中',
    inspect: '查看数据',
    noData: '暂无访问趋势数据',
    missing: '—',
    dataCaption: '文章访问趋势数据',
    category: '日期',
    series: '指标',
    seriesValue: '{name}：{value}'
}

/**
 * 格式化悬浮提示中的访问次数，保留千分位整数展示。
 */
function formatValue(value) {
    return `${Math.round(Number(value || 0)).toLocaleString('zh-CN')} 次`
}

/**
 * 格式化纵轴刻度，避免小数值出现小数点。
 */
function formatTick(value) {
    return Math.round(Number(value || 0)).toLocaleString('zh-CN')
}
</script>

<style scoped>
.pv-line-chart {
    width: 100%;
    min-width: 0;
}

.pv-chart-empty {
    display: grid;
    place-items: center;
    color: var(--beui-muted-foreground);
    font-size: 13px;
}
</style>
