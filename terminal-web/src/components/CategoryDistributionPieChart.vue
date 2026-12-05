<template>
    <div class="category-donut-wrap">
        <DonutChart v-if="segments.length" :segments="segments" :thickness="28" :gap="3"
                    label="内容分类分布" :format-value="formatValue" :labels="chartLabels"
                    class="category-donut-chart">
            <DonutChartPlot>
                <DonutChartCenter total-label="文章总数" />
            </DonutChartPlot>
            <DonutChartLegend />
        </DonutChart>
        <div v-else class="category-chart-empty">暂无分类统计数据</div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { DonutChart, DonutChartCenter, DonutChartLegend, DonutChartPlot } from 'beui-vue'

const props = defineProps({
    value: {
        type: Array,
        default: () => []
    }
})

const segmentPalette = [
    'var(--beui-accent)',
    'var(--beui-primary)',
    'var(--beui-success)',
    'var(--beui-warning-text)',
    'var(--beui-destructive)',
    '#6366f1',
    '#14b8a6',
    '#8b5cf6'
]

const chartLabels = {
    label: '内容分类分布',
    total: '文章总数'
}

const segments = computed(() => (props.value || [])
    .filter(item => Number(item?.value || 0) > 0)
    .map((item, index) => ({
        id: String(item.id ?? item.name ?? index),
        name: item.name || '未命名分类',
        value: Number(item.value || 0),
        color: segmentPalette[index % segmentPalette.length]
    })))

/**
 * 格式化分类占比与中心统计中的文章数量。
 */
function formatValue(value) {
    return `${Math.round(Number(value || 0)).toLocaleString('zh-CN')} 篇`
}
</script>

<style scoped>
.category-donut-wrap {
    width: 100%;
    min-width: 0;
}

.category-donut-chart {
    width: 100%;
}

.category-chart-empty {
    display: grid;
    place-items: center;
    min-height: 200px;
    color: var(--beui-muted-foreground);
    font-size: 13px;
}
</style>
