<template>
    <div class="chart-wrap">
        <LineChart v-if="hasVisits" :series="series" :categories="categories" variant="area"
                   curve="monotone" label="逐小时访问趋势" :format-value="formatValue"
                   :format-tick="formatTick" :labels="lineLabels">
            <LineChartPlot :height="280" show-grid :stroke-width="2" />
            <LineChartTooltip />
        </LineChart>
        <div v-else class="chart-empty">暂无访问时段数据</div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { LineChart, LineChartPlot, LineChartTooltip } from 'beui-vue'

const props = defineProps({ value: { type: Array, default: () => [] } })

const hasVisits = computed(() => (props.value || []).some(item => Number(item.visitCount) > 0))
const categories = computed(() =>
    (props.value || []).map(item => String(item.time || '').replace('T', ' ').slice(5, 16))
)
const series = computed(() => [
    {
        id: 'visits',
        name: '访问量',
        color: 'var(--beui-accent)',
        values: (props.value || []).map(item => Number(item.visitCount) || 0)
    }
])

const lineLabels = {
    label: '逐小时访问趋势',
    loading: '加载中',
    loadingStatus: '加载中',
    inspect: '查看时段访问量',
    noData: '暂无访问时段数据',
    missing: '—',
    dataCaption: '逐小时访问趋势数据',
    category: '时段',
    series: '指标',
    seriesValue: '{name}：{value}'
}

/**
 * 格式化悬浮提示中的访问次数。
 */
function formatValue(value) {
    return `${Math.round(Number(value || 0)).toLocaleString('zh-CN')} 次`
}

/**
 * 格式化纵轴整数刻度。
 */
function formatTick(value) {
    return Math.round(Number(value || 0)).toLocaleString('zh-CN')
}
</script>

<style scoped>
.chart-wrap {
    width: 100%;
    min-width: 0;
}

.chart-empty {
    display: grid;
    min-height: 260px;
    place-items: center;
    color: var(--admin-muted);
    font-size: 13px;
}
</style>
