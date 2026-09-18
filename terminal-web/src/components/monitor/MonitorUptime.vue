<template>
    <el-table :data="value" stripe empty-text="暂无可用性监控数据">
        <el-table-column prop="targetCode" label="监控目标" min-width="150"/>
        <el-table-column label="运行状态" width="110" align="center">
            <template #default="scope">
                <el-tag :type="availabilityTag(scope.row.latestStatusCode)" size="small">
                    {{ availabilityText(scope.row.latestStatusCode) }}
                </el-tag>
            </template>
        </el-table-column>
        <el-table-column label="可用率" min-width="170">
            <template #default="scope">
                <el-progress :percentage="percentage(scope.row.uptimeRate)" :stroke-width="8"
                             :status="progressStatus(scope.row.uptimeRate)"/>
            </template>
        </el-table-column>
        <el-table-column label="状态码" width="100" align="center">
            <template #default="scope">
                <el-tag :type="statusTag(scope.row.latestStatusCode)" size="small" effect="plain">
                    {{ scope.row.latestStatusCode || '-' }}
                </el-tag>
            </template>
        </el-table-column>
        <el-table-column label="响应时间" width="130" align="right">
            <template #default="scope">
                {{ scope.row.latestResponseTimeMs == null ? '-' : `${scope.row.latestResponseTimeMs} ms` }}
            </template>
        </el-table-column>
        <el-table-column label="证书到期" width="180">
            <template #default="scope">{{ scope.row.sslExpireTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="最近检查" width="180">
            <template #default="scope">{{ scope.row.latestCheckTime || '-' }}</template>
        </el-table-column>
    </el-table>
</template>

<script setup>
defineProps({value: {type: Array, default: () => []}})

/**
 * 判断 HTTP 状态码是否代表目标可用。
 */
function isAvailable(status) {
    return status >= 200 && status < 400
}

/**
 * 将心跳状态转换为可用性展示文本。
 */
function availabilityText(status) {
    if (status == null) return '未知'
    return isAvailable(status) ? '正常' : '异常'
}

/**
 * 根据可用性选择状态标签。
 */
function availabilityTag(status) {
    if (status == null) return 'info'
    return isAvailable(status) ? 'success' : 'danger'
}

/**
 * 根据 HTTP 状态码选择状态标签。
 */
function statusTag(status) {
    if (isAvailable(status)) return 'success'
    if (status >= 500) return 'danger'
    if (status >= 400) return 'warning'
    return 'info'
}

/**
 * 将可用率约束在进度条允许的百分比范围内。
 */
function percentage(value) {
    return Math.min(100, Math.max(0, Number(value || 0)))
}

/**
 * 根据可用率阈值选择进度条状态。
 */
function progressStatus(value) {
    const rate = percentage(value)
    if (rate >= 99) return 'success'
    if (rate < 95) return 'exception'
    return 'warning'
}
</script>
