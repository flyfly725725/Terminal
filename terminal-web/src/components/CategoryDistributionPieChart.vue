<template>
    <div class="category-donut-wrap">
        <DonutChart v-if="segments.length" v-model:active-id="activeId" :segments="segments"
                    :thickness="28" :gap="3" label="内容分类分布"
                    :format-value="formatValue" :labels="chartLabels" class="category-donut-chart">
            <DonutChartPlot>
                <DonutChartCenter total-label="文章总数" />
            </DonutChartPlot>
            <ul class="category-donut-legend" aria-label="文章数最多的分类">
                <li v-for="segment in leadingSegments" :key="segment.id">
                    <button type="button" class="category-donut-item" :class="{ 'is-active': activeId === segment.id }"
                            :disabled="segment.value === 0"
                            @mouseenter="activeId = segment.value > 0 ? segment.id : null" @mouseleave="activeId = null"
                            @focus="activeId = segment.id" @blur="activeId = null" @click="activeId = segment.id">
                        <span class="category-donut-swatch" :style="{ backgroundColor: segment.color }"
                              aria-hidden="true" />
                        <span class="category-donut-name" :title="segment.name">{{ segment.name }}</span>
                        <span class="category-donut-count">{{ formatValue(segment.value) }}</span>
                    </button>
                </li>
            </ul>
        </DonutChart>
        <div v-else class="category-chart-empty">暂无分类统计数据</div>
    </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { DonutChart, DonutChartCenter, DonutChartPlot } from 'beui-vue'

const props = defineProps({
    value: {
        type: Array,
        default: () => []
    }
})

const segmentPalette = [
    '#2563eb',
    '#38bdf8',
    '#0d9488',
    '#fbbf24',
    '#6366f1',
    '#a1a1aa',
    '#14b8a6',
    '#f59e0b'
]

const chartLabels = {
    label: '内容分类分布',
    total: '文章总数'
}

const activeId = ref(null)
const segments = computed(() => (props.value || [])
    .filter(Boolean)
    .map((item, index) => ({
        id: String(item.id ?? item.name ?? index),
        name: item.name || '未命名分类',
        value: Number(item.value ?? NaN),
        color: segmentPalette[index % segmentPalette.length]
    }))
    .filter(segment => Number.isFinite(segment.value) && segment.value >= 0))
const leadingSegments = computed(() => [...segments.value].sort((a, b) => b.value - a.value).slice(0, 5))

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
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    justify-items: center;
    gap: 12px;
    width: 100%;
}

.category-donut-legend {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    gap: 4px 8px;
    max-width: 100%;
    margin: 0;
    padding: 0;
    list-style: none;
}

.category-donut-legend > li {
    min-width: 0;
    max-width: 100%;
}

.category-donut-item {
    display: flex;
    align-items: center;
    gap: 6px;
    max-width: 100%;
    padding: 6px 8px;
    border-radius: 6px;
    color: var(--beui-foreground);
    font-size: 13px;
    white-space: nowrap;
}

.category-donut-item.is-active {
    background-color: var(--beui-border);
}

.category-donut-item:focus-visible {
    outline: 2px solid var(--beui-accent);
    outline-offset: 1px;
}

.category-donut-swatch {
    flex: 0 0 8px;
    height: 8px;
    border-radius: 50%;
}

.category-donut-name {
    overflow: hidden;
    text-overflow: ellipsis;
}

.category-donut-count {
    color: var(--beui-muted-foreground);
    font-variant-numeric: tabular-nums;
}

.category-chart-empty {
    display: grid;
    place-items: center;
    min-height: 200px;
    color: var(--beui-muted-foreground);
    font-size: 13px;
}
</style>
