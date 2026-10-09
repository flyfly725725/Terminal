<template>
    <div>
        <el-table :data="value" stripe v-loading="loading" empty-text="暂无访问明细">
            <el-table-column prop="ipAddress" label="访问 IP" min-width="160"/>
            <el-table-column label="归属地" min-width="180" show-overflow-tooltip>
                <template #default="scope">{{ scope.row.location || '-' }}</template>
            </el-table-column>
            <el-table-column prop="reportTime" label="访问时间" min-width="180"/>
            <el-table-column prop="browserType" label="浏览器类型" min-width="150"/>
        </el-table>
        <div class="mt-4 flex justify-end">
            <el-pagination :current-page="current" :page-size="size" :page-sizes="[10, 20]" :total="total"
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
    size: {type: Number, default: 10}
})
const emit = defineEmits(['page-change', 'size-change'])
</script>
