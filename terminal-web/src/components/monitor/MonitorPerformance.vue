<template>
    <TooltipProvider :delay="200" :skip-delay="260">
        <div class="perf-stack">
            <section>
                <h3 class="section-title">核心网页指标（P75）</h3>
                <div class="metric-grid">
                    <div v-for="item in metrics" :key="item.name" class="metric-item">
                        <div class="metric-label">
                            <span class="metric-code">{{ item.name }}</span>
                            <span class="metric-name">{{ item.label }}</span>
                            <Tooltip side="top" :side-offset="6">
                                <TooltipTrigger as-child>
                                    <button type="button" class="metric-help" :aria-label="item.label + '说明'">
                                        <Info :size="13" aria-hidden="true" />
                                    </button>
                                </TooltipTrigger>
                                <TooltipContent>{{ item.description }}</TooltipContent>
                            </Tooltip>
                            <span v-if="item.statusText" class="admin-badge" :class="item.badgeClass">
                                {{ item.statusText }}
                            </span>
                        </div>
                        <div class="metric-value">
                            {{ item.value }}
                            <small v-if="item.unit" class="metric-unit">{{ item.unit }}</small>
                        </div>
                    </div>
                </div>
            </section>

            <section>
                <h3 class="section-title">慢页面排行</h3>
                <div class="admin-table-shell">
                    <table class="admin-table">
                        <thead>
                            <tr>
                                <th class="is-center" style="width: 68px;">排名</th>
                                <th style="min-width: 170px;">页面</th>
                                <th style="min-width: 210px;">路径</th>
                                <th class="is-right" style="width: 130px;">
                                    <span class="metric-table-header">
                                        LCP P75
                                        <Tooltip side="top" :side-offset="6">
                                            <TooltipTrigger as-child>
                                                <button type="button" class="metric-help" aria-label="LCP 说明">
                                                    <Info :size="13" aria-hidden="true" />
                                                </button>
                                            </TooltipTrigger>
                                            <TooltipContent>最大内容绘制：页面开始加载到最大内容元素完成渲染的时间。</TooltipContent>
                                        </Tooltip>
                                    </span>
                                </th>
                                <th class="is-right" style="width: 130px;">
                                    <span class="metric-table-header">
                                        INP P75
                                        <Tooltip side="top" :side-offset="6">
                                            <TooltipTrigger as-child>
                                                <button type="button" class="metric-help" aria-label="INP 说明">
                                                    <Info :size="13" aria-hidden="true" />
                                                </button>
                                            </TooltipTrigger>
                                            <TooltipContent>交互到下一次绘制：用户交互后页面完成下一次绘制的响应延迟。</TooltipContent>
                                        </Tooltip>
                                    </span>
                                </th>
                                <th class="is-right" style="width: 120px;">
                                    <span class="metric-table-header">
                                        CLS P75
                                        <Tooltip side="top" :side-offset="6">
                                            <TooltipTrigger as-child>
                                                <button type="button" class="metric-help" aria-label="CLS 说明">
                                                    <Info :size="13" aria-hidden="true" />
                                                </button>
                                            </TooltipTrigger>
                                            <TooltipContent>累积布局偏移：页面中非预期布局移动的累计分数。</TooltipContent>
                                        </Tooltip>
                                    </span>
                                </th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="(row, index) in (value.slowRoutes || [])" :key="row.pagePath + ':' + index">
                                <td class="is-center admin-cell-num">{{ index + 1 }}</td>
                                <td>
                                    <span class="admin-cell-truncate" :title="row.pageTitle || '-'">
                                        {{ row.pageTitle || '-' }}
                                    </span>
                                </td>
                                <td>
                                    <span class="admin-cell-truncate" :title="row.pagePath || '-'">
                                        {{ row.pagePath || '-' }}
                                    </span>
                                </td>
                                <td class="is-right admin-cell-num">{{ formatMetric(row.lcpP75, 'ms') }}</td>
                                <td class="is-right admin-cell-num">{{ formatMetric(row.inpP75, 'ms') }}</td>
                                <td class="is-right admin-cell-num">{{ formatMetric(row.clsP75) }}</td>
                            </tr>
                            <tr v-if="!(value.slowRoutes || []).length">
                                <td colspan="6" class="admin-table-empty">暂无慢页面数据</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </section>
        </div>
    </TooltipProvider>
</template>

<script setup>
import { computed } from 'vue'
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from 'beui-vue'
import { Info } from 'lucide-vue-next'

const props = defineProps({ value: { type: Object, default: () => ({}) } })

const definitions = [
    {
        key: 'fcp', name: 'FCP', label: '首次内容绘制',
        description: '从页面开始加载到首次渲染出文本、图片或非白色画布的时间。',
        good: 1800, poor: 3000, unit: 'ms'
    },
    {
        key: 'lcp', name: 'LCP', label: '最大内容绘制',
        description: '从页面开始加载到视口内最大的文本或图片元素完成渲染的时间。',
        good: 2500, poor: 4000, unit: 'ms'
    },
    {
        key: 'inp', name: 'INP', label: '交互到下一次绘制',
        description: '用户交互后页面完成下一次绘制所需的响应延迟。',
        good: 200, poor: 500, unit: 'ms'
    },
    {
        key: 'cls', name: 'CLS', label: '累积布局偏移',
        description: '页面生命周期内非预期布局移动的累计分数，数值越低越稳定。',
        good: 0.1, poor: 0.25, unit: ''
    },
    {
        key: 'ttfb', name: 'TTFB', label: '首字节时间',
        description: '浏览器发出请求到收到服务器响应第一个字节的时间。',
        good: 800, poor: 1800, unit: 'ms'
    }
]

const metrics = computed(() => definitions.map((definition) => {
    const rawValue = props.value[`${definition.key}P75`]
    const status = metricStatus(rawValue, definition.good, definition.poor)
    return {
        name: definition.name,
        label: definition.label,
        description: definition.description,
        value: rawValue ?? '-',
        unit: rawValue == null ? '' : definition.unit,
        statusText: ({ good: '良好', warning: '需改进', poor: '较差' })[status],
        badgeClass: ({
            good: 'admin-badge--success',
            warning: 'admin-badge--warning',
            poor: 'admin-badge--danger'
        })[status]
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
.perf-stack {
    display: flex;
    flex-direction: column;
    gap: 24px;
}

.section-title {
    margin: 0 0 12px;
    color: var(--admin-text);
    font-size: 14px;
    font-weight: 600;
}

.metric-grid {
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    overflow: hidden;
}

.metric-item {
    min-width: 0;
    padding: 16px;
    border-right: 1px solid var(--admin-border);
    background: var(--admin-soft);
}

.metric-item:last-child {
    border-right: 0;
}

.metric-label {
    display: flex;
    min-width: 0;
    align-items: center;
    gap: 5px;
    flex-wrap: wrap;
    font-size: 12px;
}

.metric-code {
    color: var(--admin-secondary);
    font-weight: 600;
}

.metric-name {
    color: var(--admin-muted);
}

.metric-help {
    display: inline-grid;
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--admin-muted);
    cursor: help;
}

.metric-value {
    margin-top: 10px;
    font-size: 22px;
    font-weight: 650;
    font-variant-numeric: tabular-nums;
    color: var(--admin-text);
}

.metric-unit {
    margin-left: 3px;
    font-size: 12px;
    font-weight: 400;
    color: var(--admin-muted);
}

.metric-table-header {
    display: inline-flex;
    align-items: center;
    gap: 4px;
}

@media (max-width: 900px) {
    .metric-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .metric-item {
        border-bottom: 1px solid var(--admin-border);
    }

    .metric-item:nth-child(2n) {
        border-right: 0;
    }

    .metric-item:last-child {
        border-bottom: 0;
    }
}

@media (max-width: 520px) {
    .metric-grid {
        grid-template-columns: 1fr;
    }

    .metric-item {
        border-right: 0;
    }
}
</style>
