<template>
    <div class="visit-table-content">
        <div class="admin-table-shell" :aria-busy="loading">
            <div v-if="loading" class="admin-table-loading" role="status" aria-label="加载中">
                <Loader variant="comet" :size="22" />
            </div>

            <table class="admin-table visit-log-table">
                <colgroup>
                    <col class="visit-ip-col">
                    <col>
                    <col class="visit-time-col">
                    <col class="visit-browser-col">
                    <col class="visit-bot-col">
                    <col class="visit-action-col">
                </colgroup>
                <thead>
                    <tr>
                        <th scope="col">访问 IP</th>
                        <th scope="col">归属地</th>
                        <th scope="col">访问时间</th>
                        <th scope="col">浏览器类型</th>
                        <th scope="col" class="is-center">疑似机器人</th>
                        <th scope="col" class="is-center visit-action-cell">操作</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="(row, index) in value" :key="row.id ?? index">
                        <td class="admin-cell-num">
                            <span class="admin-cell-truncate" :title="row.ipAddress">{{ row.ipAddress || '-' }}</span>
                        </td>
                        <td>
                            <span class="admin-cell-truncate" :title="row.location || '-'">
                                {{ row.location || '-' }}
                            </span>
                        </td>
                        <td class="admin-cell-num visit-time-cell">{{ row.reportTime || '-' }}</td>
                        <td>
                            <span class="admin-cell-truncate" :title="row.browserType">
                                {{ row.browserType || '-' }}
                            </span>
                        </td>
                        <td class="is-center">
                            <span v-if="row.isBot === true" class="admin-badge admin-badge--warning">是</span>
                            <span v-else-if="row.isBot === false" class="admin-badge">否</span>
                            <span v-else>-</span>
                        </td>
                        <td class="is-center visit-action-cell">
                            <button v-if="row.ipAddress?.trim() && row.ipAddress.trim() !== '未知'"
                                    type="button" class="admin-link-btn"
                                    :class="{ 'admin-link-btn--danger': row.isBanned !== true }"
                                    :disabled="loading || ipActionsDisabled"
                                    @click="$emit('ip-action', row)">
                                {{ row.isBanned === true ? '解封' : '封禁' }}
                            </button>
                            <span v-else>-</span>
                        </td>
                    </tr>
                    <tr v-if="!loading && !value.length">
                        <td colspan="6" class="admin-table-empty">暂无访问明细</td>
                    </tr>
                </tbody>
            </table>
        </div>

        <CreatorPagination class="visit-table-pagination" :current="current" :size="size" :total="total"
                           :loading="loading || ipActionsDisabled" :size-options="sizeOptions" unit="条"
                           @page-change="$emit('page-change', $event)"
                           @size-change="$emit('size-change', $event)" />
    </div>
</template>

<script setup>
import { Loader } from 'beui-vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'

defineProps({
    value: { type: Array, default: () => [] },
    loading: Boolean,
    ipActionsDisabled: Boolean,
    total: { type: Number, default: 0 },
    current: { type: Number, default: 1 },
    size: { type: Number, default: 10 }
})
defineEmits(['page-change', 'size-change', 'ip-action'])
const sizeOptions = [10, 20].map(value => ({ value, label: `${value} 条/页` }))
</script>

<style scoped>
.visit-log-table {
    min-width: 542px;
    table-layout: fixed;
}

.visit-ip-col {
    width: 106px;
}

.visit-time-col {
    width: 134px;
}

.visit-browser-col {
    width: 84px;
}

.visit-bot-col {
    width: 80px;
}

.visit-time-cell {
    white-space: nowrap;
    font-size: 12px;
}

.admin-badge {
    vertical-align: middle;
}
</style>
