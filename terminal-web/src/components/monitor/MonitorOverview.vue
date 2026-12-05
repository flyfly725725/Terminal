<template>
    <div class="overview-grid">
        <div v-for="item in metrics" :key="item.label" class="overview-item">
            <div class="overview-label">{{ item.label }}</div>
            <div class="overview-value-row">
                <strong class="overview-value">{{ item.value }}</strong>
                <span v-if="item.note" class="overview-note">{{ item.note }}</span>
            </div>
        </div>
    </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ value: { type: Object, default: () => ({}) } })

const metrics = computed(() => [
    { label: '页面访问量', value: formatNumber(props.value.pvCount), note: 'PV' },
    { label: '独立访客', value: formatNumber(props.value.uvCount), note: 'UV' },
    { label: '登录用户', value: formatNumber(props.value.loginUserCount) },
    { label: '会话数', value: formatNumber(props.value.sessionCount) },
    { label: '错误率', value: formatPercent(props.value.errorRate) },
    { label: '可用率', value: formatPercent(props.value.uptimeRate) }
])

/**
 * 将计数指标格式化为中文千分位文本。
 */
function formatNumber(value) {
    return Number(value || 0).toLocaleString('zh-CN')
}

/**
 * 将比率指标格式化为最多两位小数的百分比。
 */
function formatPercent(value) {
    return `${Number(value || 0).toLocaleString('zh-CN', { maximumFractionDigits: 2 })}%`
}
</script>

<style scoped>
.overview-grid {
    display: grid;
    grid-template-columns: repeat(6, minmax(0, 1fr));
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    overflow: hidden;
}

.overview-item {
    min-width: 0;
    padding: 16px 18px;
    border-right: 1px solid var(--admin-border);
    background: var(--admin-soft);
}

.overview-item:last-child {
    border-right: 0;
}

.overview-label {
    font-size: 12px;
    color: var(--beui-muted-foreground);
}

.overview-value-row {
    display: flex;
    align-items: flex-end;
    gap: 6px;
    margin-top: 8px;
}

.overview-value {
    font-size: 24px;
    font-weight: 650;
    line-height: 1;
    font-variant-numeric: tabular-nums;
    color: var(--beui-foreground);
}

.overview-note {
    font-size: 12px;
    color: var(--beui-muted-foreground);
}

@media (max-width: 1100px) {
    .overview-grid {
        grid-template-columns: repeat(3, minmax(0, 1fr));
    }

    .overview-item:nth-child(3) {
        border-right: 0;
    }

    .overview-item:nth-child(-n + 3) {
        border-bottom: 1px solid var(--admin-border);
    }
}

@media (max-width: 640px) {
    .overview-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .overview-item {
        padding: 14px;
        border-right: 1px solid var(--admin-border);
        border-bottom: 1px solid var(--admin-border);
    }

    .overview-item:nth-child(odd) {
        border-right: 1px solid var(--admin-border);
    }

    .overview-item:nth-child(2n) {
        border-right: 0;
    }

    .overview-item:nth-last-child(-n + 2) {
        border-bottom: 0;
    }
}
</style>
