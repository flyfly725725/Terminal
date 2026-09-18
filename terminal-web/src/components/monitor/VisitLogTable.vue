<template>
    <div>
        <el-table :data="value" stripe v-loading="loading" empty-text="暂无访问明细">
            <el-table-column label="用户" min-width="130">
                <template #default="scope">
                    <div class="flex items-center gap-2">
                        <span class="truncate">{{ scope.row.nickName || '游客' }}</span>
                        <el-tag v-if="scope.row.isBot" type="warning" size="small" effect="plain">Bot</el-tag>
                    </div>
                </template>
            </el-table-column>
            <el-table-column prop="pageTitle" label="页面" min-width="160" show-overflow-tooltip/>
            <el-table-column prop="pagePath" label="路径" min-width="220" show-overflow-tooltip/>
            <el-table-column label="页面类型" width="130" align="center">
                <template #default="scope">
                    <el-tag size="small" type="info" effect="plain">{{ scope.row.pageType || '未知' }}</el-tag>
                </template>
            </el-table-column>
            <el-table-column prop="ipAddress" label="IP" width="145"/>
            <el-table-column label="归属地" min-width="120" show-overflow-tooltip>
                <template #default="scope">{{ scope.row.location || '-' }}</template>
            </el-table-column>
            <el-table-column prop="reportTime" label="访问时间" width="180"/>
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
const emit = defineEmits(['page-change', 'size-change'])
</script>
