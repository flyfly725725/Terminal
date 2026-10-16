<template>
    <div class="space-y-6">
        <section>
            <h3 class="section-title">核心网页指标（P75）</h3>
            <div class="metric-grid">
                <div v-for="item in metrics" :key="item.name" class="metric-item">
                    <div class="metric-label text-xs">
                        <span class="metric-code">{{ item.name }}</span>
                        <span class="metric-name">{{ item.label }}</span>
                        <el-tooltip :content="item.description" placement="top">
                            <el-icon class="metric-help"><InfoFilled/></el-icon>
                        </el-tooltip>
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
                <el-table-column width="130" align="right">
                    <template #header>
                        <span class="metric-table-header">
                            LCP P75
                            <el-tooltip content="最大内容绘制：页面开始加载到最大内容元素完成渲染的时间。" placement="top">
                                <el-icon class="metric-help"><InfoFilled/></el-icon>
                            </el-tooltip>
                        </span>
                    </template>
                    <template #default="scope">{{ formatMetric(scope.row.lcpP75, 'ms') }}</template>
                </el-table-column>
                <el-table-column width="130" align="right">
                    <template #header>
                        <span class="metric-table-header">
                            INP P75
                            <el-tooltip content="交互到下一次绘制：用户交互后页面完成下一次绘制的响应延迟。" placement="top">
                                <el-icon class="metric-help"><InfoFilled/></el-icon>
                            </el-tooltip>
                        </span>
                    </template>
                    <template #default="scope">{{ formatMetric(scope.row.inpP75, 'ms') }}</template>
                </el-table-column>
                <el-table-column width="120" align="right">
                    <template #header>
                        <span class="metric-table-header">
                            CLS P75
                            <el-tooltip content="累积布局偏移：页面中非预期布局移动的累计分数。" placement="top">
                                <el-icon class="metric-help"><InfoFilled/></el-icon>
                            </el-tooltip>
                        </span>
                    </template>
                    <template #default="scope">{{ formatMetric(scope.row.clsP75) }}</template>
                </el-table-column>
            </el-table>
        </section>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { InfoFilled } from '@element-plus/icons-vue'

const props = defineProps({value: {type: Object, default: () => ({})}})
const definitions = [
    {
        key: 'fcp', name: 'FCP', label: '首次内容绘制',
        description: '从页面开始加载到首次渲染出文本、图片或非白色画布的时间。', good: 1800, poor: 3000,
        unit: 'ms'
    },
    {
        key: 'lcp', name: 'LCP', label: '最大内容绘制',
        description: '从页面开始加载到视口内最大的文本或图片元素完成渲染的时间。', good: 2500, poor: 4000,
        unit: 'ms'
    },
    {
        key: 'inp', name: 'INP', label: '交互到下一次绘制',
        description: '用户交互后页面完成下一次绘制所需的响应延迟。', good: 200, poor: 500, unit: 'ms'
    },
    {
        key: 'cls', name: 'CLS', label: '累积布局偏移',
        description: '页面生命周期内非预期布局移动的累计分数，数值越低越稳定。', good: 0.1, poor: 0.25,
        unit: ''
    },
    {
        key: 'ttfb', name: 'TTFB', label: '首字节时间',
        description: '浏览器发出请求到收到服务器响应第一个字节的时间。', good: 800, poor: 1800, unit: 'ms'
    }
]

const metrics = computed(() => definitions.map(definition => {
    const rawValue = props.value[`${definition.key}P75`]
    const status = metricStatus(rawValue, definition.good, definition.poor)
    return {
        name: definition.name,
        label: definition.label,
        description: definition.description,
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
.metric-label { display: flex; min-width: 0; align-items: center; gap: 4px; flex-wrap: wrap; }
.metric-code { color: #6b7280; font-weight: 600; }
.metric-name { color: #6b7280; }
.metric-help { flex: 0 0 auto; color: #9ca3af; cursor: help; }
.metric-table-header { display: inline-flex; align-items: center; gap: 4px; }
.metric-grid { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); border: 1px solid #e5e7eb;
    border-radius: 6px; overflow: hidden; }
.metric-item { min-width: 0; padding: 16px; border-right: 1px solid #e5e7eb; background: #f9fafb; }
.metric-item:last-child { border-right: 0; }
:global(.dark .section-title) { color: #e5e7eb; }
:global(.dark .metric-code), :global(.dark .metric-name) { color: #9ca3af; }
:global(.dark .metric-help) { color: #6b7280; }
:global(.dark .metric-grid) { border-color: #374151; }
:global(.dark .metric-item) { border-color: #374151; background: #111827; }

@media (max-width: 900px) {
    .metric-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .metric-item { border-bottom: 1px solid #e5e7eb; }
    .metric-item:nth-child(2n) { border-right: 0; }
    .metric-item:last-child { border-bottom: 0; }
    :global(.dark .metric-item) { border-bottom-color: #374151; }
}

@media (max-width: 520px) {
    .metric-grid { grid-template-columns: 1fr; }
    .metric-item { border-right: 0; }
}
</style>
