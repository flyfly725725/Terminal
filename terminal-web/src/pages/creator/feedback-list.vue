<template>
    <div class="feedback-page">
        <div class="feedback-page-heading">
            <div>
                <h1>反馈中心</h1>
                <p>提交问题、建议或使用体验，所有反馈都会公开展示；状态变更后仅管理员可删除</p>
            </div>
            <button type="button" class="feedback-submit-button" @click="editorRef?.open()">
                <Plus :size="16" aria-hidden="true" />
                提交反馈
            </button>
        </div>

        <div class="feedback-filter-panel">
            <div class="feedback-filter-row">
                <el-input v-model="title" class="feedback-search" placeholder="搜索反馈标题" clearable
                          @clear="searchFeedback" @keyup.enter="searchFeedback">
                    <template #prefix><el-icon><Search /></el-icon></template>
                </el-input>
                <div class="feedback-filter-actions">
                    <el-button type="primary" :icon="Search" :loading="loading" @click="searchFeedback">查询</el-button>
                    <el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button>
                </div>
            </div>
            <div class="feedback-status-tabs" role="tablist" aria-label="反馈状态">
                <button v-for="item in statusOptions" :key="item.value ?? 'all'" type="button" role="tab"
                        :aria-selected="status === item.value" :class="{ active: status === item.value }"
                        @click="selectStatus(item.value)">
                    <span>{{ item.label }}</span>
                    <strong v-if="item.count !== undefined">{{ item.count }}</strong>
                </button>
            </div>
        </div>

        <div ref="listRef" v-loading="loading" class="feedback-list">
            <article v-for="item in records" :key="item.id" class="feedback-item">
                <div class="feedback-item-main">
                    <button type="button" class="feedback-item-title" @click="openDetail(item)">
                        {{ item.title }}
                    </button>
                    <div class="feedback-item-meta">
                        <span class="feedback-status" :class="statusMeta(item.status).className">
                            <component :is="statusMeta(item.status).icon" :size="13" aria-hidden="true" />
                            {{ statusMeta(item.status).label }}
                        </span>
                        <span class="feedback-meta-dot" aria-hidden="true"></span>
                        <span>提交人：{{ item.submitterNickname || '用户已删除' }}</span>
                        <span class="feedback-meta-dot" aria-hidden="true"></span>
                        <span>{{ formatTime(item.createTime) }}</span>
                    </div>
                </div>
                <div class="feedback-item-actions">
                    <button type="button" title="查看反馈详情" @click="openDetail(item)">
                        <Eye :size="15" aria-hidden="true" />
                        查看
                    </button>
                    <button v-if="item.canDelete" type="button" class="danger" title="删除反馈"
                            @click="deleteFeedback(item)">
                        <Trash2 :size="15" aria-hidden="true" />
                        删除
                    </button>
                </div>
            </article>
            <div v-if="!loading && records.length === 0" class="feedback-empty">暂无符合条件的反馈</div>
        </div>

        <div v-if="total > 0" class="feedback-pagination">
            <span>共 {{ total }} 条</span>
            <div class="feedback-pagination-controls">
                <el-select v-model="size" aria-label="每页条数" class="feedback-page-size" @change="changePageSize">
                    <el-option :value="10" label="10 条/页" />
                    <el-option :value="20" label="20 条/页" />
                    <el-option :value="50" label="50 条/页" />
                </el-select>
                <button type="button" aria-label="上一页" :disabled="current <= 1" @click="goToPage(current - 1)">
                    <ChevronLeft :size="17" />
                </button>
                <span>{{ current }} / {{ pageCount }}</span>
                <button type="button" aria-label="下一页" :disabled="current >= pageCount" @click="goToPage(current + 1)">
                    <ChevronRight :size="17" />
                </button>
            </div>
        </div>

        <FeedbackEditorDialog ref="editorRef" @saved="refreshData" />
        <FeedbackDetailDialog v-model="detailVisible" :feedback="selectedFeedback" :loading="detailLoading"
                              @delete="deleteFeedback" />
    </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import {
    ChevronLeft, ChevronRight, CircleCheck, CircleDot, CircleX, Eye, LoaderCircle,
    Plus, Trash2
} from 'lucide-vue-next'
import FeedbackDetailDialog from '@/components/FeedbackDetailDialog.vue'
import FeedbackEditorDialog from '@/components/FeedbackEditorDialog.vue'
import { showMessage, showModel } from '@/composables/util'
import {
    deleteCreatorFeedback,
    getCreatorFeedbackDetail,
    getCreatorFeedbackPageList,
    getCreatorFeedbackStatusSummary
} from '@/api/creator/feedback'

const editorRef = ref(null)
const listRef = ref(null)
const title = ref('')
const status = ref(null)
const records = ref([])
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
    return ({
        1: { label: '待处理', className: 'pending', icon: CircleDot },
        2: { label: '处理中', className: 'processing', icon: LoaderCircle },
        3: { label: '已完成', className: 'completed', icon: CircleCheck },
        4: { label: '已关闭', className: 'closed', icon: CircleX }
    })[value] || { label: '未知状态', className: 'unknown', icon: CircleDot }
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
    listRef.value?.scrollTo({ top: 0 })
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
 * 按后端返回的权限删除本人状态从未变更的待处理反馈。
 */
async function deleteFeedback(row) {
    if (!row?.canDelete) return
    try {
        await showModel('确定删除这条反馈吗？删除后无法恢复。')
    } catch {
        return
    }
    const result = await deleteCreatorFeedback(row.id)
    if (!result.success) return
    showMessage('反馈已删除')
    if (selectedFeedback.value?.id === row.id) detailVisible.value = false
    await refreshData()
}

onMounted(() => refreshData())
</script>

<style scoped>
.feedback-page { display: flex; height: 100%; min-height: 0; flex-direction: column; gap: 16px; }
.feedback-page-heading { display: flex; align-items: flex-start; justify-content: space-between; gap: 20px; }
.feedback-page-heading h1 { margin: 0; color: #1f2937; font-size: 24px; font-weight: 700; }
.feedback-page-heading p { margin: 6px 0 0; color: #888; font-size: 13px; }
.feedback-submit-button {
    display: inline-flex;
    min-height: 38px;
    align-items: center;
    gap: 7px;
    padding: 0 14px;
    border: 0;
    border-radius: 6px;
    color: #fff;
    background: #10b981;
    font-size: 13px;
    font-weight: 500;
    cursor: pointer;
    transition: background-color 150ms ease;
}
.feedback-submit-button:hover { background: #059669; }
.feedback-filter-panel { flex: none; padding-bottom: 2px; border-bottom: 1px solid #eee; container-type: inline-size; }
.feedback-filter-row { display: grid; grid-template-columns: minmax(0, 1fr) auto; align-items: center; gap: 12px; }
.feedback-search { width: 100% !important; min-width: 0; }
.feedback-filter-actions { display: grid; grid-template-columns: repeat(2, minmax(76px, 1fr)); gap: 8px; }
.feedback-filter-actions :deep(.el-button + .el-button) { margin-left: 0; }
.feedback-status-tabs { display: flex; align-items: center; gap: 22px; margin-top: 14px; overflow-x: auto; }
.feedback-status-tabs button {
    display: inline-flex;
    min-height: 40px;
    align-items: center;
    gap: 6px;
    padding: 0 2px;
    border: 0;
    border-bottom: 2px solid transparent;
    color: #888;
    background: transparent;
    font-size: 13px;
    white-space: nowrap;
    cursor: pointer;
}
.feedback-status-tabs button:hover, .feedback-status-tabs button.active { color: #059669; }
.feedback-status-tabs button.active { border-bottom-color: #10b981; font-weight: 600; }
.feedback-status-tabs strong {
    min-width: 18px;
    padding: 1px 5px;
    border-radius: 9px;
    color: #888;
    background: #f0f2f1;
    font-size: 11px;
    font-weight: 600;
    line-height: 16px;
    text-align: center;
}
.feedback-status-tabs button.active strong { color: #047857; background: #d1fae5; }
.feedback-list { min-height: 0; flex: 1; overflow-y: auto; overscroll-behavior: contain; scrollbar-gutter: stable; }
.feedback-item {
    display: flex;
    min-height: 76px;
    align-items: center;
    justify-content: space-between;
    gap: 18px;
    padding: 14px 0;
    border-bottom: 1px solid #eee;
}
.feedback-item-main { min-width: 0; flex: 1; }
.feedback-item-title {
    display: block;
    max-width: 100%;
    overflow: hidden;
    padding: 0;
    border: 0;
    color: #333;
    background: transparent;
    font-size: 15px;
    font-weight: 500;
    text-align: left;
    text-overflow: ellipsis;
    white-space: nowrap;
    cursor: pointer;
}
.feedback-item-title:hover { color: #059669; }
.feedback-item-meta {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px 8px;
    margin-top: 8px;
    color: #999;
    font-size: 12px;
}
.feedback-status { display: inline-flex; align-items: center; gap: 4px; }
.feedback-status.pending { color: #b45309; }
.feedback-status.processing { color: #2563eb; }
.feedback-status.completed { color: #059669; }
.feedback-status.closed { color: #777; }
.feedback-status.unknown { color: #777; }
.feedback-meta-dot { width: 3px; height: 3px; border-radius: 50%; background: #c7cfca; }
.feedback-item-actions { display: flex; flex: 0 0 auto; gap: 4px; }
.feedback-item-actions button {
    display: inline-flex;
    min-height: 34px;
    align-items: center;
    gap: 4px;
    padding: 0 6px;
    border: 0;
    border-radius: 4px;
    color: #777;
    background: transparent;
    font-size: 12px;
    cursor: pointer;
}
.feedback-item-actions button:hover { color: #059669; background: #eef8f3; }
.feedback-item-actions button.danger:hover { color: #dc2626; background: #fef2f2; }
.feedback-empty { padding: 64px 0; color: #999; font-size: 14px; text-align: center; }
.feedback-pagination {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    padding: 12px 0 0;
    border-top: 1px solid #eee;
    color: #888;
    font-size: 12px;
}
.feedback-pagination-controls { display: flex; align-items: center; gap: 8px; }
.feedback-page-size { width: 106px; margin-right: 4px; }
.feedback-pagination-controls button {
    display: flex;
    width: 34px;
    height: 34px;
    align-items: center;
    justify-content: center;
    border: 1px solid #e5e7eb;
    border-radius: 5px;
    color: #666;
    background: transparent;
}
.feedback-pagination-controls button:hover:not(:disabled) { border-color: #10b981; color: #059669; }
.feedback-pagination-controls button:disabled { opacity: .4; cursor: not-allowed; }
:global(.dark .feedback-page-heading h1), :global(.dark .feedback-item-title) { color: #e5e5e5; }
:global(.dark .feedback-page-heading p), :global(.dark .feedback-item-meta) { color: #999; }
:global(.dark .feedback-item-actions button),
:global(.dark .feedback-pagination) { color: #a6b2a9; }
:global(.dark .feedback-filter-panel),
:global(.dark .feedback-pagination),
:global(.dark .feedback-item) { border-color: #252525; }
:global(.dark .feedback-status-tabs strong) { color: #aaa; background: #222; }
:global(.dark .feedback-status-tabs button.active strong) { color: #6ee7b7; background: #123428; }
:global(.dark .feedback-item-actions button:hover) { color: #34d399; background: #123428; }
:global(.dark .feedback-item-actions button.danger:hover) { color: #f87171; background: #3b1717; }
:global(.dark .feedback-pagination-controls button) { border-color: #333; color: #aaa; }
@container (max-width: 500px) {
    .feedback-filter-row { grid-template-columns: minmax(0, 1fr); gap: 10px; }
    .feedback-filter-actions { width: 100%; }
}
@media (max-width: 600px) {
    .feedback-page-heading { align-items: stretch; flex-direction: column; gap: 12px; }
    .feedback-submit-button { align-self: flex-start; }
    .feedback-item { align-items: stretch; flex-direction: column; gap: 4px; }
    .feedback-item-actions { align-self: flex-end; }
    .feedback-pagination { align-items: flex-start; flex-direction: column; }
}
</style>
