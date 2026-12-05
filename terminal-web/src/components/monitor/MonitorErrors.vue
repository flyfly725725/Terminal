<template>
    <div>
        <div class="admin-table-shell">
            <div v-if="loading" class="admin-table-loading" role="status" aria-label="加载中">
                <Loader variant="comet" :size="22" />
            </div>

            <table class="admin-table">
                <thead>
                    <tr>
                        <th style="width: 112px;">类型</th>
                        <th style="min-width: 240px;">错误信息</th>
                        <th style="min-width: 180px;">页面</th>
                        <th class="is-center" style="width: 96px;">状态码</th>
                        <th style="width: 124px;">版本</th>
                        <th style="width: 174px;">时间</th>
                        <th class="is-right" style="width: 80px;">操作</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="row in value" :key="row.id">
                        <td>
                            <span class="admin-badge" :class="errorTypeBadge(row.errorType)">
                                {{ errorTypeText(row.errorType) }}
                            </span>
                        </td>
                        <td>
                            <span class="admin-cell-truncate error-msg-cell" :title="row.message || ''">
                                {{ row.message || '-' }}
                            </span>
                        </td>
                        <td>
                            <span class="admin-cell-truncate error-path-cell" :title="row.pagePath || ''">
                                {{ row.pagePath || '-' }}
                            </span>
                        </td>
                        <td class="is-center">
                            <span v-if="row.httpStatus" class="admin-badge" :class="statusBadge(row.httpStatus)">
                                {{ row.httpStatus }}
                            </span>
                            <span v-else class="error-empty-dash">-</span>
                        </td>
                        <td>{{ row.releaseVersion || '-' }}</td>
                        <td class="admin-cell-num">{{ row.reportTime || '-' }}</td>
                        <td class="is-right">
                            <div class="admin-row-actions">
                                <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                    <ButtonBase variant="ghost" size="icon" aria-label="查看错误详情" title="查看错误详情"
                                                @click="emit('detail', row.id)">
                                        <Eye :size="16" aria-hidden="true" />
                                    </ButtonBase>
                                </ClickBurst>
                            </div>
                        </td>
                    </tr>
                    <tr v-if="!loading && !value.length">
                        <td colspan="7" class="admin-table-empty">暂无错误日志</td>
                    </tr>
                </tbody>
            </table>
        </div>

        <CreatorPagination :current="current" :size="size" :total="total" :loading="loading" unit="条"
                           @page-change="page => emit('page-change', page)"
                           @size-change="val => emit('size-change', val)" />
    </div>
</template>

<script setup>
import { ButtonBase, ClickBurst, Loader } from 'beui-vue'
import { Eye } from 'lucide-vue-next'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'

defineProps({
    value: { type: Array, default: () => [] },
    loading: Boolean,
    total: { type: Number, default: 0 },
    current: { type: Number, default: 1 },
    size: { type: Number, default: 10 }
})
const emit = defineEmits(['detail', 'page-change', 'size-change'])

/**
 * 将错误类型编码转换为列表展示文本。
 */
function errorTypeText(type) {
    return ({
        VUE: 'Vue', ROUTE: '路由', API: '接口', RESOURCE: '资源',
        JS: 'JavaScript', PROMISE: 'Promise', CUSTOM: '自定义'
    })[type] || type || '未知'
}

/**
 * 根据错误类型选择对应的徽标样式类。
 */
function errorTypeBadge(type) {
    return ({
        API: 'admin-badge--danger', RESOURCE: 'admin-badge--warning', ROUTE: 'admin-badge--warning',
        VUE: 'admin-badge--danger', JS: 'admin-badge--danger', PROMISE: 'admin-badge--warning',
        CUSTOM: ''
    })[type] || ''
}

/**
 * 根据 HTTP 状态码选择徽标样式类。
 */
function statusBadge(status) {
    if (status >= 500) return 'admin-badge--danger'
    if (status >= 400) return 'admin-badge--warning'
    if (status >= 200 && status < 400) return 'admin-badge--success'
    return ''
}
</script>

<style scoped>
.error-msg-cell {
    max-width: 320px;
}

.error-path-cell {
    max-width: 220px;
}

.error-empty-dash {
    color: var(--admin-muted);
}
</style>
