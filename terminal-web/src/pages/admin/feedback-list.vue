<template>
    <div class="admin-page-stack">
        <div class="feedback-metrics-grid">
            <div v-for="item in metrics" :key="item.key" class="feedback-metric-card">
                <span class="feedback-metric-label">{{ item.label }}</span>
                <NumberTicker :value="Number(summary[item.key] || 0)" class="feedback-metric-value" />
            </div>
        </div>

        <section class="admin-surface-card" aria-label="反馈筛选">
            <form class="admin-toolbar" @submit.prevent="search">
                <Input v-model="filters.title" class="admin-toolbar-input"
                       placeholder="搜索反馈标题" aria-label="反馈标题">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <CreatorSelect class="admin-toolbar-select" :model-value="filters.status"
                               :options="statusFilterOptions" label="反馈状态"
                               @update:model-value="handleFilterStatusChange" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>

                <div class="admin-toolbar-spacer">
                    <ButtonBase type="button" @click="editorRef?.open()">
                        <Plus :size="15" aria-hidden="true" />
                        提交反馈
                    </ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="反馈列表">
            <div class="admin-table-shell feedback-table-shell">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th style="min-width: 220px;">反馈标题</th>
                            <th style="width: 136px;">提交人</th>
                            <th class="is-center" style="width: 140px;">状态</th>
                            <th style="width: 136px;">处理人</th>
                            <th style="width: 168px;">提交时间</th>
                            <th style="width: 168px;">处理时间</th>
                            <th class="is-right" style="width: 168px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in tableData" :key="row.id">
                            <td>
                                <button type="button" class="feedback-title-link" :title="row.title"
                                        @click="openDetail(row)">
                                    {{ row.title }}
                                </button>
                            </td>
                            <td>
                                <span class="admin-cell-truncate" :title="row.submitterNickname || ''">
                                    {{ row.submitterNickname || '—' }}
                                </span>
                            </td>
                            <td class="is-center">
                                <CreatorSelect class="feedback-status-select" :model-value="row.status"
                                               :options="statusOptions" label="更新反馈状态"
                                               @update:model-value="val => changeStatus(row, val)" />
                            </td>
                            <td>
                                <span class="admin-cell-truncate">
                                    {{ row.handlerNickname === '用户已删除' ? '—' : (row.handlerNickname || '—') }}
                                </span>
                            </td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="admin-cell-num">{{ row.handleTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="查看反馈详情" title="查看反馈详情"
                                                    @click="openDetail(row)">
                                            <Eye :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => deleteFeedbackDirect(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="7" class="admin-table-empty">暂无反馈记录</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="条"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <FeedbackDetailDialog v-model="detailVisible" :feedback="selectedFeedback" :loading="detailLoading"
                              beui @delete="deleteFeedback" />
        <FeedbackEditorDialog ref="editorRef" admin @saved="refreshFeedback" />
    </div>
</template>

<script setup>
import { inject, onMounted, reactive, ref } from 'vue'
import { ButtonBase, ClickBurst, DeleteButton, Input, Loader, NumberTicker } from 'beui-vue'
import { Eye, Plus, Search } from 'lucide-vue-next'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import FeedbackDetailDialog from '@/components/FeedbackDetailDialog.vue'
import FeedbackEditorDialog from '@/components/FeedbackEditorDialog.vue'
import { showMessage } from '@/composables/util'
import {
    deleteAdminFeedback,
    getAdminFeedbackDetail,
    getAdminFeedbackPageList,
    getAdminFeedbackStatusSummary,
    updateAdminFeedbackStatus
} from '@/api/admin/feedback'
import { useCrudTable } from '@/composables/useCrudTable'

const confirmAction = inject('confirmCreatorAction')
const deleteLabels = { delete: '删除反馈', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const filters = reactive({ title: '', status: null })
const summary = reactive({ total: 0, pending: 0, processing: 0, completed: 0, closed: 0 })

const statusOptions = [
    { label: '待处理', value: 1 },
    { label: '处理中', value: 2 },
    { label: '已完成', value: 3 },
    { label: '已关闭', value: 4 }
]
const statusFilterOptions = [{ label: '全部状态', value: null }, ...statusOptions]

const metrics = [
    { label: '全部反馈', key: 'total' },
    { label: '待处理', key: 'pending' },
    { label: '处理中', key: 'processing' },
    { label: '已完成', key: 'completed' },
    { label: '已关闭', key: 'closed' }
]

const {
    tableData, tableLoading, current, size, total,
    getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getAdminFeedbackPageList,
    searchParams: () => ({ title: filters.title, status: filters.status })
})

const detailVisible = ref(false)
const editorRef = ref(null)
const detailLoading = ref(false)
const selectedFeedback = ref(null)

/**
 * 切换反馈分页页码并加载目标页数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 切换状态下拉筛选项并重新从第一页查询。
 */
function handleFilterStatusChange(value) {
    filters.status = value
    searchTableData()
}

/**
 * 新反馈提交后同步刷新管理员列表与状态汇总。
 */
function refreshFeedback() {
    return Promise.all([loadSummary(), getTableData()])
}

/**
 * 加载管理员页面上的反馈状态汇总统计。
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
 * 清空管理员反馈筛选条件并重新查询。
 */
function reset() {
    Object.assign(filters, { title: '', status: null })
    searchTableData()
}

/**
 * 打开反馈详情弹窗并加载 Markdown 正文。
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
 * 更新反馈处理状态并同步列表与顶部汇总。
 */
async function changeStatus(row, status) {
    if (status === row.status || status == null) return
    const result = await updateAdminFeedbackStatus(row.id, status)
    if (!result.success) return
    showMessage('反馈状态已更新')
    await Promise.all([loadSummary(), getTableData()])
}

/**
 * 行内二次确认后直接删除目标反馈并刷新列表与汇总统计。
 */
async function deleteFeedbackDirect(row) {
    const result = await deleteAdminFeedback(row.id)
    if (!result.success) throw new Error(result.message || '删除反馈失败')
    showMessage('反馈已删除')
    if (selectedFeedback.value?.id === row.id) detailVisible.value = false
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await Promise.all([loadSummary(), getTableData()])
}

/**
 * 详情弹窗中确认删除目标反馈并刷新列表与汇总统计。
 */
async function deleteFeedback(row) {
    try {
        await confirmAction('确定删除这条反馈吗？删除后无法恢复。', '删除反馈')
    } catch {
        return
    }
    await deleteFeedbackDirect(row)
}

onMounted(() => Promise.all([loadSummary(), getTableData()]))
</script>

<style scoped>
.feedback-metrics-grid {
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    gap: 12px;
}

.feedback-metric-card {
    display: flex;
    flex-direction: column;
    gap: 8px;
    padding: 16px 18px;
    border: 1px solid var(--admin-border);
    border-radius: 12px;
    background: var(--admin-surface);
}

.feedback-metric-label {
    font-size: 12px;
    color: var(--admin-secondary);
}

.feedback-metric-value {
    font-size: 26px;
    font-weight: 650;
    line-height: 1.1;
    font-variant-numeric: tabular-nums;
    color: var(--admin-text);
}

.feedback-title-link {
    display: block;
    max-width: 280px;
    overflow: hidden;
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--admin-accent);
    font-size: 13px;
    font-weight: 500;
    text-align: left;
    text-overflow: ellipsis;
    white-space: nowrap;
    cursor: pointer;
}

.feedback-title-link:hover {
    text-decoration: underline;
}

.feedback-status-select {
    position: relative;
    width: 112px;
    margin-inline: auto;
}

.feedback-status-select:has([aria-expanded='true']) {
    z-index: 35;
}

@media (min-width: 1024px) {
    .feedback-table-shell {
        overflow: visible;
    }
}

@media (max-width: 1024px) {
    .feedback-metrics-grid {
        grid-template-columns: repeat(3, minmax(0, 1fr));
    }
}

@media (max-width: 639px) {
    .feedback-metrics-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}
</style>
