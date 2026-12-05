<template>
    <div class="tag-bar-wrap">
        <BarChart v-if="categories.length" :series="series" :categories="categories"
                  orientation="horizontal" sort="descending" label="热门标签排行"
                  :format-value="formatValue" :format-tick="formatTick" :labels="chartLabels">
            <BarChartPlot :label-width="88" show-grid />
            <BarChartTooltip />
        </BarChart>
        <div v-else class="tag-chart-empty">暂无标签统计数据</div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { BarChart, BarChartPlot, BarChartTooltip } from 'beui-vue'

const props = defineProps({
    value: {
        type: Object,
        default: () => ({})
    }
})

const categories = computed(() => (props.value?.name || []).map(String))
const counts = computed(() => (props.value?.count || []).map(item => Number(item ?? 0)))

const series = computed(() => [
    {
        id: 'articles',
        name: '文章数',
        color: 'var(--beui-accent)',
        values: counts.value
    }
])

const chartLabels = {
    label: '热门标签排行',
    inspect: '查看标签文章数',
    noData: '暂无标签统计数据',
    missing: '—',
    dataCaption: '热门标签统计数据',
    category: '标签',
    total: '合计',
    series: '指标',
    seriesValue: '{name}：{value}',
    totalValue: '共 {value}'
}

/**
 * 格式化标签条形图悬浮提示中的文章数。
 */
function formatValue(value) {
    return `${Math.round(Number(value || 0)).toLocaleString('zh-CN')} 篇`
}

/**
 * 格式化数值轴整数刻度。
 */
function formatTick(value) {
    return Math.round(Number(value || 0)).toLocaleString('zh-CN')
}
</script>

<style scoped>
.tag-bar-wrap {
    width: 100%;
    min-width: 0;
}

.tag-chart-empty {
    display: grid;
    place-items: center;
    min-height: 180px;
    color: var(--beui-muted-foreground);
    font-size: 13px;
}
</style>
