<template>
    <div class="space-y-4">
        <div class="grid grid-cols-2 gap-3 lg:grid-cols-5">
            <div v-for="item in metrics" :key="item.key" class="feedback-metric">
                <span>{{ item.label }}</span>
                <strong>{{ summary[item.key] || 0 }}</strong>
            </div>
        </div>

        <el-card shadow="never" class="!border-gray-200 dark:!border-gray-700">
            <div class="feedback-admin-filter admin-filter-bar">
                <el-input v-model="filters.title" placeholder="搜索反馈标题" clearable @keyup.enter="search">
                    <template #prefix><el-icon><Search /></el-icon></template>
                </el-input>
                <el-select v-model="filters.status" clearable placeholder="全部状态" @change="search">
                    <el-option v-for="item in statusOptions" :key="item.value" :label="item.label"
                               :value="item.value" />
                </el-select>
                <div class="feedback-admin-filter-actions">
                    <el-button type="primary" @click="editorRef?.open()">提交反馈</el-button>
                    <el-button type="primary" :icon="Search" :loading="tableLoading" @click="search">查询</el-button>
                    <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
                </div>
            </div>
        </el-card>

        <el-card shadow="never" class="!border-gray-200 dark:!border-gray-700">
            <el-table class="feedback-admin-table" :data="tableData" stripe v-loading="tableLoading">
                <el-table-column prop="title" label="反馈标题" min-width="220" show-overflow-tooltip>
                    <template #default="scope">
                        <button type="button" class="feedback-title-link" @click="openDetail(scope.row)">
                            {{ scope.row.title }}
                        </button>
                    </template>
                </el-table-column>
                <el-table-column prop="submitterNickname" label="提交人" width="140" show-overflow-tooltip />
                <el-table-column label="状态" width="140" align="center">
                    <template #default="scope">
                        <el-select :model-value="scope.row.status" size="small" class="feedback-status-select"
                                   @change="changeStatus(scope.row, $event)">
                            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label"
                                       :value="item.value" />
                        </el-select>
                    </template>
                </el-table-column>
                <el-table-column prop="handlerNickname" label="处理人" width="140" show-overflow-tooltip>
                    <template #default="scope">
                        {{ scope.row.handlerNickname === '用户已删除' ? '-' : (scope.row.handlerNickname || '-') }}
                    </template>
                </el-table-column>
                <el-table-column prop="createTime" label="提交时间" width="170" />
                <el-table-column prop="handleTime" label="处理时间" width="170">
                    <template #default="scope">{{ scope.row.handleTime || '-' }}</template>
                </el-table-column>
                <el-table-column label="操作" width="130" fixed="right">
                    <template #default="scope">
                        <el-button type="primary" link size="small" @click="openDetail(scope.row)">查看</el-button>
                        <el-button type="danger" link size="small" @click="deleteFeedback(scope.row)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>
            <div class="mt-4 flex justify-end">
                <el-pagination v-model:current-page="current" v-model:page-size="size"
                               :page-sizes="[10, 20, 50]" :total="total"
                               layout="total, sizes, prev, pager, next"
                               @size-change="handleSizeChange" @current-change="getTableData" />
            </div>
        </el-card>

        <FeedbackDetailDialog v-model="detailVisible" :feedback="selectedFeedback" :loading="detailLoading"
                              @delete="deleteFeedback" />
        <FeedbackEditorDialog ref="editorRef" admin @saved="refreshFeedback" />
    </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import FeedbackDetailDialog from '@/components/FeedbackDetailDialog.vue'
import FeedbackEditorDialog from '@/components/FeedbackEditorDialog.vue'
import { showMessage, showModel } from '@/composables/util'
import {
    deleteAdminFeedback,
    getAdminFeedbackDetail,
    getAdminFeedbackPageList,
    getAdminFeedbackStatusSummary,
    updateAdminFeedbackStatus
} from '@/api/admin/feedback'
import { useCrudTable } from '@/composables/useCrudTable'

const filters = reactive({ title: '', status: null })
const summary = reactive({ total: 0, pending: 0, processing: 0, completed: 0, closed: 0 })
const statusOptions = [
    { label: '待处理', value: 1 },
    { label: '处理中', value: 2 },
    { label: '已完成', value: 3 },
    { label: '已关闭', value: 4 }
]
const metrics = [
    { label: '全部反馈', key: 'total' },
    { label: '待处理', key: 'pending' },
    { label: '处理中', key: 'processing' },
    { label: '已完成', key: 'completed' },
    { label: '已关闭', key: 'closed' }
]
const {
    tableData, tableLoading, current, size, total, getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getAdminFeedbackPageList,
    searchParams: () => ({ title: filters.title, status: filters.status })
})
const detailVisible = ref(false)
const editorRef = ref(null)
const detailLoading = ref(false)
const selectedFeedback = ref(null)

/**
 * 新反馈提交后刷新管理员列表与状态汇总。
 */
function refreshFeedback() {
    return Promise.all([loadSummary(), getTableData()])
}

/**
 * 加载管理员页面上的反馈状态汇总。
 */
async function loadSummary() {
    const result = await getAdminFeedbackStatusSummary()
    if (result.success) Object.assign(summary, result.data || {})
}

/**
 * 按筛选条件从第一页刷新反馈列表。
 */
function search() {
    return searchTableData()
}

/**
 * 清空管理员反馈筛选条件。
 */
function reset() {
    Object.assign(filters, { title: '', status: null })
    searchTableData()
}

/**
 * 打开反馈详情弹窗并读取 Markdown 内容。
 */
async function openDetail(row) {
    detailVisible.value = true
    detailLoading.value = true
    selectedFeedback.value = null
    try {
        const result = await getAdminFeedbackDetail(row.id)
        if (result.success) selectedFeedback.value = result.data
    } catch {
        detailVisible.value = false
    } finally {
        detailLoading.value = false
    }
}

/**
 * 更新管理员处理状态并同步列表和汇总。
 */
async function changeStatus(row, status) {
    const result = await updateAdminFeedbackStatus(row.id, status)
    if (!result.success) return
    showMessage('反馈状态已更新')
    await Promise.all([loadSummary(), getTableData()])
}

/**
 * 删除任意状态的反馈，管理员删除仍然使用逻辑删除。
 */
async function deleteFeedback(row) {
    try {
        await showModel('确定删除这条反馈吗？删除后无法恢复。')
    } catch {
        return
    }
    const result = await deleteAdminFeedback(row.id)
    if (!result.success) return
    showMessage('反馈已删除')
    if (selectedFeedback.value?.id === row.id) detailVisible.value = false
    await Promise.all([loadSummary(), getTableData()])
}

onMounted(() => Promise.all([loadSummary(), getTableData()]))
</script>

<style scoped>
.feedback-metric {
    min-height: 92px;
    padding: 16px 18px;
    border: 1px solid #e5e7eb;
    border-radius: 8px;
    background: #fff;
}
.feedback-metric span { display: block; color: #6b7280; font-size: 12px; }
.feedback-metric strong {
    display: block;
    margin-top: 10px;
    color: #111827;
    font-size: 26px;
    font-weight: 600;
    line-height: 1;
}
:global(.dark .feedback-metric) { border-color: #374151; background: #1f2937; }
:global(.dark .feedback-metric span) { color: #9ca3af; }
:global(.dark .feedback-metric strong) { color: #f3f4f6; }
.feedback-admin-filter {
    display: grid;
    grid-template-columns: minmax(180px, 1fr) 160px auto;
    align-items: center;
    gap: 12px;
}
.feedback-admin-filter-actions { display: grid; grid-template-columns: repeat(2, minmax(76px, 1fr)); gap: 8px; }
.feedback-admin-filter-actions :deep(.el-button + .el-button) { margin-left: 0; }
.feedback-title-link {
    max-width: 100%;
    overflow: hidden;
    padding: 0;
    border: 0;
    color: #2563eb;
    background: transparent;
    font-size: 13px;
    text-align: left;
    text-overflow: ellipsis;
    white-space: nowrap;
    cursor: pointer;
}
.feedback-title-link:hover { color: #1d4ed8; text-decoration: underline; }
.feedback-status-select { width: 112px; }
:deep(.el-table) { --el-table-header-bg-color: #fff; --el-table-tr-bg-color: #fff; }
:global(.dark .feedback-admin-table) { --el-table-header-bg-color: #1f2937; --el-table-tr-bg-color: #1f2937; }
@media (max-width: 760px) {
    .feedback-admin-filter { grid-template-columns: minmax(0, 1fr); }
    .feedback-admin-filter-actions { width: 100%; }
}
</style>
