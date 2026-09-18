<template>
    <div>
        <el-table :data="value" stripe v-loading="loading" empty-text="暂无错误日志">
            <el-table-column label="类型" width="130">
                <template #default="scope">
                    <el-tag :type="errorTypeTag(scope.row.errorType)" size="small" effect="plain">
                        {{ errorTypeText(scope.row.errorType) }}
                    </el-tag>
                </template>
            </el-table-column>
            <el-table-column prop="message" label="错误信息" min-width="260" show-overflow-tooltip/>
            <el-table-column prop="pagePath" label="页面" min-width="190" show-overflow-tooltip/>
            <el-table-column label="状态码" width="100" align="center">
                <template #default="scope">
                    <el-tag v-if="scope.row.httpStatus" :type="statusTag(scope.row.httpStatus)" size="small">
                        {{ scope.row.httpStatus }}
                    </el-tag>
                    <span v-else class="text-gray-400">-</span>
                </template>
            </el-table-column>
            <el-table-column label="版本" width="130">
                <template #default="scope">{{ scope.row.releaseVersion || '-' }}</template>
            </el-table-column>
            <el-table-column prop="reportTime" label="时间" width="180"/>
            <el-table-column label="操作" width="80" fixed="right" align="center">
                <template #default="scope">
                    <el-button type="primary" link size="small" @click="emit('detail', scope.row.id)">详情</el-button>
                </template>
            </el-table-column>
        </el-table>
        <div class="mt-4 flex justify-end">
            <el-pagination :current-page="current" :page-size="size" :page-sizes="[10, 20, 50]" :total="total"
                           layout="total, sizes, prev, pager, next" @size-change="value => emit('size-change', value)"
                           @current-change="page => emit('page-change', page)"/>
        </div>
    </div>
</template>

<script setup>
defineProps({
    value: {type: Array, default: () => []},
    loading: Boolean,
    total: {type: Number, default: 0},
    current: {type: Number, default: 1},
    size: {type: Number, default: 20}
})
const emit = defineEmits(['detail', 'page-change', 'size-change'])

/**
 * 将错误类型编码转换为列表展示文本。
 */
function errorTypeText(type) {
    return ({VUE: 'Vue', ROUTE: '路由', API: '接口', RESOURCE: '资源', JS: 'JavaScript',
        PROMISE: 'Promise', CUSTOM: '自定义'})[type] || type || '未知'
}

/**
 * 根据错误类型选择标签状态。
 */
function errorTypeTag(type) {
    return ({API: 'danger', RESOURCE: 'warning', ROUTE: 'warning', VUE: 'danger', JS: 'danger',
        PROMISE: 'warning', CUSTOM: 'info'})[type] || 'info'
}

/**
 * 根据 HTTP 状态码选择标签状态。
 */
function statusTag(status) {
    if (status >= 500) return 'danger'
    if (status >= 400) return 'warning'
    if (status >= 200 && status < 400) return 'success'
    return 'info'
}
</script>
