<template>
    <div class="creator-data-table-page">
        <div class="creator-page-filters">
            <form class="creator-list-filters" @submit.prevent="searchFeedback">
                <Input v-model="title" class="creator-filter-search" aria-label="搜索反馈标题"
                       placeholder="搜索反馈标题">
                    <template #leftIcon><Search :size="16" aria-hidden="true" /></template>
                </Input>
                <div class="creator-list-actions">
                    <ButtonBase type="submit" variant="outline" :disabled="loading">查询</ButtonBase>
                    <ButtonBase variant="ghost" @click="resetSearch">重置</ButtonBase>
                    <ButtonBase @click="editorRef?.open()"><Plus :size="16" />提交反馈</ButtonBase>
                </div>
            </form>
            <Tabs :model-value="String(status ?? 'all')" class="creator-panel-tabs" variant="underline"
                  @update:model-value="selectStatus($event === 'all' ? null : Number($event))">
                <TabsList aria-label="反馈状态">
                    <TabsTrigger v-for="option in statusOptions" :key="option.label" :value="String(option.value ?? 'all')">
                        {{ option.label }} <AnimatedNumber :value="option.count ?? 0" />
                    </TabsTrigger>
                </TabsList>
            </Tabs>
        </div>

        <div ref="listRef" class="creator-data-table-area">
            <Table :data="records" :columns="columns" :get-row-id="row => String(row.id)"
                   :height="Math.max(48, tableHeight - 2)" :row-height="56"
                   :min-column-width="176" :loading="loading" label="反馈列表">
                <template #empty>暂无符合条件的反馈</template>
                <template #cell-number="{ index }">
                    <span class="beui-table-number">{{ (current - 1) * size + index + 1 }}</span>
                </template>
                <template #cell-title="{ row }">
                    <button type="button" class="creator-table-title" :title="row.title" @click="openDetail(row)">
                        {{ row.title }}
                    </button>
                </template>
                <template #cell-status="{ row }">
                    <span class="creator-table-status" :class="statusMeta(row.status).className"
                          :title="statusMeta(row.status).label">
                        <AgentIcon :name="statusMeta(row.status).icon" :size="16" aria-hidden="true" />
                        <span class="sr-only">{{ statusMeta(row.status).label }}</span>
                    </span>
                </template>
                <template #cell-submitterNickname="{ row }">
                    <span :title="row.submitterNickname">{{ row.submitterNickname || '用户已删除' }}</span>
                </template>
                <template #cell-createTime="{ row }">{{ formatTime(row.createTime) }}</template>
                <template #cell-actions="{ row }">
                    <div class="creator-table-actions">
                        <ButtonBase variant="ghost" size="icon" aria-label="查看反馈详情" title="查看反馈详情"
                                    @click="openDetail(row)">
                            <Eye :size="16" aria-hidden="true" />
                        </ButtonBase>
                        <DeleteButton v-if="row.canDelete" :labels="deleteLabels" :disabled="loading"
                                      :on-delete="() => deleteFeedback(row)" />
                    </div>
                </template>
            </Table>
        </div>

        <CreatorPagination :current="current" :size="size" :total="total" :loading="loading"
                           @page-change="goToPage" @size-change="changePageSize" />

        <FeedbackEditorDialog ref="editorRef" @saved="refreshData" />
        <FeedbackDetailDialog v-model="detailVisible" beui :feedback="selectedFeedback" :loading="detailLoading"
                              @delete="confirmDeleteFeedback" />
    </div>
</template>

<script setup>
import { AgentIcon, AnimatedNumber, ButtonBase, DeleteButton, Input, Table, Tabs, TabsList, TabsTrigger } from 'beui-vue'
import { useElementSize } from '@vueuse/core'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import { computed, inject, onMounted, reactive, ref } from 'vue'
import { Eye, Plus, Search } from 'lucide-vue-next'
import FeedbackDetailDialog from '@/components/FeedbackDetailDialog.vue'
import FeedbackEditorDialog from '@/components/FeedbackEditorDialog.vue'
import {
    deleteCreatorFeedback,
    getCreatorFeedbackDetail,
    getCreatorFeedbackPageList,
    getCreatorFeedbackStatusSummary
} from '@/api/creator/feedback'

const showMessage = inject('showFrontendToast')
const showModel = inject('confirmCreatorAction')

const editorRef = ref(null)
const listRef = ref(null)
const { height: tableHeight } = useElementSize(listRef)
const title = ref('')
const status = ref(null)
const records = ref([])
const deleteLabels = {
    delete: '删除反馈',
    confirm: '确认删除',
    cancel: '取消删除',
    deleting: '删除中',
    deleted: '已删除'
}
const feedbackStatuses = {
    1: { label: '待处理', className: 'pending', icon: 'Clock3' },
    2: { label: '处理中', className: 'processing', icon: 'LoaderCircle' },
    3: { label: '已完成', className: 'completed', icon: 'CircleCheck' },
    4: { label: '已关闭', className: 'closed', icon: 'CircleX' }
}
const unknownFeedbackStatus = { label: '未知状态', className: 'unknown', icon: 'CircleHelp' }
const columns = [
    { key: 'number', header: 'ID', width: '48px', align: 'center' },
    { key: 'title', header: '标题' },
    { key: 'status', header: '处理状态', width: '108px', align: 'center' },
    { key: 'submitterNickname', header: '提交人', width: '132px' },
    { key: 'createTime', header: '提交时间', width: '160px' },
    { key: 'actions', header: '操作', width: '148px', align: 'right' }
]
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const summary = reactive({ total: 0, pending: 0, processing: 0, completed: 0, closed: 0 })
const detailVisible = ref(false)
const detailLoading = ref(false)
const selectedFeedback = ref(null)
let listRequestId = 0

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
const statusOptions = computed(() => [
    { label: '全部', value: null, count: summary.total },
    { label: '待处理', value: 1, count: summary.pending },
    { label: '处理中', value: 2, count: summary.processing },
    { label: '已完成', value: 3, count: summary.completed },
    { label: '已关闭', value: 4, count: summary.closed }
])

/**
 * 将反馈状态转换为创作者中心使用的图标和颜色。
 */
function statusMeta(value) {
    return feedbackStatuses[value] ?? unknownFeedbackStatus
}

/**
 * 格式化反馈时间，保持列表信息紧凑。
 */
function formatTime(value) {
    return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

/**
 * 加载当前筛选条件下的反馈列表。
 */
async function loadFeedbacks() {
    const requestId = ++listRequestId
    loading.value = true
    listRef.value?.querySelector('.table-scroll')?.scrollTo({ top: 0 })
    try {
        const result = await getCreatorFeedbackPageList({
            current: current.value,
            size: size.value,
            title: title.value,
            status: status.value
        })
        if (requestId !== listRequestId || !result.success) return
        records.value = result.data || []
        current.value = result.current || current.value
        size.value = result.size || size.value
        total.value = result.total || 0
        if (total.value > 0 && current.value > pageCount.value) {
            current.value = pageCount.value
            await loadFeedbacks()
        }
    } catch {
        // 请求拦截器已经提示错误，保留上一次列表数据。
    } finally {
        if (requestId === listRequestId) loading.value = false
    }
}

/**
 * 加载反馈状态汇总，用于筛选标签上的数量提示。
 */
async function loadSummary() {
    try {
        const result = await getCreatorFeedbackStatusSummary()
        if (result.success) Object.assign(summary, result.data || {})
    } catch {
        // 列表接口仍可独立使用。
    }
}

/**
 * 同步刷新反馈列表和状态汇总。
 */
function refreshData() {
    return Promise.all([loadSummary(), loadFeedbacks()])
}

/**
 * 按当前输入条件从第一页搜索反馈。
 */
function searchFeedback() {
    current.value = 1
    return loadFeedbacks()
}

/**
 * 重置标题和状态筛选。
 */
function resetSearch() {
    title.value = ''
    status.value = null
    current.value = 1
    loadFeedbacks()
}

/**
 * 切换反馈状态筛选。
 */
function selectStatus(value) {
    if (status.value === value) return
    status.value = value
    current.value = 1
    loadFeedbacks()
}

/**
 * 切换反馈分页大小并回到第一页。
 */
function changePageSize(value) {
    size.value = value
    current.value = 1
    loadFeedbacks()
}

/**
 * 切换到指定反馈分页。
 */
function goToPage(page) {
    if (page < 1 || page > pageCount.value || page === current.value) return
    current.value = page
    loadFeedbacks()
}

/**
 * 打开反馈详情弹窗并读取 Markdown 原文。
 */
async function openDetail(row) {
    detailVisible.value = true
    detailLoading.value = true
    selectedFeedback.value = null
    try {
        const result = await getCreatorFeedbackDetail(row.id)
        if (result.success) selectedFeedback.value = result.data
    } catch {
        detailVisible.value = false
    } finally {
        detailLoading.value = false
    }
}

/**
 * 保留反馈详情弹窗的删除确认，确认后复用表格的删除请求。
 */
async function confirmDeleteFeedback(row) {
    if (!row?.canDelete) return
    try {
        await showModel('确定删除这条反馈吗？删除后无法恢复。')
        await deleteFeedback(row)
    } catch {
        // 取消或请求失败时保留当前反馈。
    }
}

/**
 * 删除已确认的反馈，并同步详情弹窗、列表和状态统计。
 */
async function deleteFeedback(row) {
    if (!row?.canDelete) throw new Error('当前反馈无法删除')
    const result = await deleteCreatorFeedback(row.id)
    if (!result.success) throw new Error('删除反馈失败')
    showMessage('反馈已删除')
    if (selectedFeedback.value?.id === row.id) detailVisible.value = false
    await refreshData()
}

onMounted(() => refreshData())
</script>
