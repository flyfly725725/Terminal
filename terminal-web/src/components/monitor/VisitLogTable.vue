<template>
    <div>
        <div class="admin-table-shell">
            <div v-if="loading" class="admin-table-loading" role="status" aria-label="加载中">
                <Loader variant="comet" :size="22" />
            </div>

            <table class="admin-table">
                <thead>
                    <tr>
                        <th style="min-width: 150px;">访问 IP</th>
                        <th style="min-width: 170px;">归属地</th>
                        <th style="width: 180px;">访问时间</th>
                        <th style="min-width: 150px;">浏览器类型</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="(row, index) in value" :key="(row.id || row.reportTime || '') + ':' + index">
                        <td class="admin-cell-num">{{ row.ipAddress || '-' }}</td>
                        <td>
                            <span class="admin-cell-truncate" :title="row.location || '-'">
                                {{ row.location || '-' }}
                            </span>
                        </td>
                        <td class="admin-cell-num">{{ row.reportTime || '-' }}</td>
                        <td>{{ row.browserType || '-' }}</td>
                    </tr>
                    <tr v-if="!loading && !value.length">
                        <td colspan="4" class="admin-table-empty">暂无访问明细</td>
                    </tr>
                </tbody>
            </table>
        </div>

        <CreatorPagination :current="current" :size="size" :total="total" :loading="loading"
                           :size-options="sizeOptions" unit="条"
                           @page-change="page => emit('page-change', page)"
                           @size-change="val => emit('size-change', val)" />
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
const emit = defineEmits(['page-change', 'size-change'])
const sizeOptions = [10, 20].map(value => ({ value, label: `${value} 条/页` }))
</script>
