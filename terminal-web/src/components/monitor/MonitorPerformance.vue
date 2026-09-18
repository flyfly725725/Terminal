<template>
    <div class="space-y-6">
        <section>
            <h3 class="section-title">Core Web Vitals（P75）</h3>
            <div class="metric-grid">
                <div v-for="item in metrics" :key="item.name" class="metric-item">
                    <div class="flex items-center justify-between gap-2">
                        <span class="text-xs text-gray-500 dark:text-gray-400">{{ item.name }}</span>
                        <el-tag v-if="item.statusText" :type="item.tagType" size="small" effect="plain">
                            {{ item.statusText }}
                        </el-tag>
                    </div>
                    <div class="mt-2 text-xl font-semibold text-gray-900 dark:text-gray-100">
                        {{ item.value }}
                        <small v-if="item.unit" class="ml-1 text-xs font-normal text-gray-400">
                            {{ item.unit }}
                        </small>
                    </div>
                </div>
            </div>
        </section>

        <section>
            <h3 class="section-title">慢页面排行</h3>
            <el-table :data="value.slowRoutes || []" stripe empty-text="暂无慢页面数据">
                <el-table-column type="index" label="排名" width="70" align="center"/>
                <el-table-column prop="pageTitle" label="页面" min-width="180" show-overflow-tooltip>
                    <template #default="scope">{{ scope.row.pageTitle || '-' }}</template>
                </el-table-column>
                <el-table-column prop="pagePath" label="路径" min-width="220" show-overflow-tooltip/>
                <el-table-column label="LCP P75" width="130" align="right">
                    <template #default="scope">{{ formatMetric(scope.row.lcpP75, 'ms') }}</template>
                </el-table-column>
                <el-table-column label="INP P75" width="130" align="right">
                    <template #default="scope">{{ formatMetric(scope.row.inpP75, 'ms') }}</template>
                </el-table-column>
                <el-table-column label="CLS P75" width="120" align="right">
                    <template #default="scope">{{ formatMetric(scope.row.clsP75) }}</template>
                </el-table-column>
            </el-table>
        </section>
    </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({value: {type: Object, default: () => ({})}})
const definitions = [
    {key: 'fcp', good: 1800, poor: 3000, unit: 'ms'},
    {key: 'lcp', good: 2500, poor: 4000, unit: 'ms'},
    {key: 'inp', good: 200, poor: 500, unit: 'ms'},
    {key: 'cls', good: 0.1, poor: 0.25, unit: ''},
    {key: 'ttfb', good: 800, poor: 1800, unit: 'ms'}
]

const metrics = computed(() => definitions.map(definition => {
    const rawValue = props.value[`${definition.key}P75`]
    const status = metricStatus(rawValue, definition.good, definition.poor)
    return {
        name: definition.key.toUpperCase(),
        value: rawValue ?? '-',
        unit: rawValue == null ? '' : definition.unit,
        statusText: ({good: '良好', warning: '需改进', poor: '较差'})[status],
        tagType: ({good: 'success', warning: 'warning', poor: 'danger'})[status]
    }
}))

/**
 * 按 Web Vitals 阈值判断指标质量等级。
 */
function metricStatus(value, good, poor) {
    if (value == null || Number.isNaN(Number(value))) return null
    if (Number(value) <= good) return 'good'
    if (Number(value) <= poor) return 'warning'
    return 'poor'
}

/**
 * 格式化可空性能指标及其单位。
 */
function formatMetric(value, unit = '') {
    return value == null ? '-' : `${value}${unit}`
}
</script>

<style scoped>
.section-title { margin-bottom: 12px; color: #374151; font-size: 14px; font-weight: 600; }
.metric-grid { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); border: 1px solid #e5e7eb;
    border-radius: 6px; overflow: hidden; }
.metric-item { min-width: 0; padding: 16px; border-right: 1px solid #e5e7eb; background: #f9fafb; }
.metric-item:last-child { border-right: 0; }
:global(.dark) .section-title { color: #e5e7eb; }
:global(.dark) .metric-grid { border-color: #374151; }
:global(.dark) .metric-item { border-color: #374151; background: #111827; }

@media (max-width: 900px) {
    .metric-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .metric-item { border-bottom: 1px solid #e5e7eb; }
    .metric-item:nth-child(2n) { border-right: 0; }
    .metric-item:last-child { border-bottom: 0; }
    :global(.dark) .metric-item { border-bottom-color: #374151; }
}

@media (max-width: 520px) {
    .metric-grid { grid-template-columns: 1fr; }
    .metric-item { border-right: 0; }
}
</style>
