<template>
    <div class="location-chart-wrap">
        <BarChart v-if="hasData" :series="series" :categories="categories" orientation="horizontal"
                  sort="descending" label="访客归属地分布" :format-value="formatValue"
                  :format-tick="formatTick" :labels="barLabels">
            <BarChartPlot :label-width="110" show-grid />
            <BarChartTooltip />
        </BarChart>
        <div v-else class="chart-empty">暂无归属地数据</div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { BarChart, BarChartPlot, BarChartTooltip } from 'beui-vue'

const props = defineProps({ value: { type: Array, default: () => [] } })

const locationStats = computed(() => buildLocationStats(props.value))
const hasData = computed(() => locationStats.value.length > 0)
const categories = computed(() => locationStats.value.map(item => item.location))
const series = computed(() => [
    {
        id: 'visits',
        name: '访问量',
        color: 'var(--beui-accent)',
        values: locationStats.value.map(item => item.visitCount)
    }
])

const barLabels = {
    label: '访客归属地分布',
    inspect: '查看归属地访问量',
    noData: '暂无归属地数据',
    missing: '—',
    dataCaption: '访客归属地统计',
    category: '归属地',
    total: '合计',
    series: '指标',
    seriesValue: '{name}：{value}',
    totalValue: '共 {value}'
}

/**
 * 按访问量整理归属地统计，并限制图表展示的前 8 个地区。
 */
function buildLocationStats(values) {
    return (values || [])
        .filter(item => Number(item.visitCount || 0) > 0)
        .map(item => ({ location: item.location || '未知', visitCount: Number(item.visitCount || 0) }))
        .sort((left, right) => right.visitCount - left.visitCount)
        .slice(0, 8)
}

/**
 * 格式化悬浮提示中的归属地访问次数。
 */
function formatValue(value) {
    return `${Math.round(Number(value || 0)).toLocaleString('zh-CN')} 次`
}

/**
 * 格式化数值轴整数刻度。
 */
function formatTick(value) {
    return Math.round(Number(value || 0)).toLocaleString('zh-CN')
}
</script>

<style scoped>
.location-chart-wrap {
    width: 100%;
    min-width: 0;
}

.chart-empty {
    display: grid;
    min-height: 280px;
    place-items: center;
    color: var(--admin-muted);
    font-size: 13px;
}
</style>
