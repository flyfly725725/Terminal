<template>
    <div class="visit-table-content">
        <div class="admin-table-shell" :aria-busy="loading">
            <div v-if="loading" class="admin-table-loading" role="status" aria-label="加载访问 IP 统计">
                <Loader variant="comet" :size="22" />
            </div>

            <table class="admin-table visit-ip-stats-table">
                <colgroup>
                    <col class="visit-rank-col">
                    <col class="visit-ip-col">
                    <col>
                    <col class="visit-count-col">
                </colgroup>
                <thead>
                    <tr>
                        <th scope="col" class="is-center">排名</th>
                        <th scope="col">访问 IP</th>
                        <th scope="col">归属地</th>
                        <th scope="col" class="is-right">访问次数</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="(row, index) in value" :key="row.ipAddress">
                        <td class="admin-cell-num is-center">{{ (current - 1) * size + index + 1 }}</td>
                        <td class="admin-cell-num">
                            <span class="admin-cell-truncate" :title="row.ipAddress">
                                {{ row.ipAddress || '未知' }}
                            </span>
                        </td>
                        <td>
                            <span class="admin-cell-truncate" :title="row.location">{{ row.location || '未知' }}</span>
                        </td>
                        <td class="admin-cell-num is-right">{{ countFormatter.format(row.visitCount ?? 0) }}</td>
                    </tr>
                    <tr v-if="!loading && !value.length">
                        <td colspan="4" class="admin-table-empty">暂无访问 IP 统计</td>
                    </tr>
                </tbody>
            </table>
        </div>

        <CreatorPagination class="visit-table-pagination" :current="current" :size="size" :total="total"
                           :loading="loading" :size-options="sizeOptions" unit="条"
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
    total: { type: Number, default: 0 },
    current: { type: Number, default: 1 },
    size: { type: Number, default: 10 }
})
defineEmits(['page-change', 'size-change'])
const sizeOptions = [10, 20].map(value => ({ value, label: `${value} 条/页` }))
const countFormatter = new Intl.NumberFormat('zh-CN')
</script>

<style scoped>
.visit-ip-stats-table {
    min-width: 320px;
    table-layout: fixed;
}

.visit-rank-col {
    width: 48px;
}

.visit-ip-col {
    width: 34%;
}

.visit-count-col {
    width: 96px;
}
</style>
