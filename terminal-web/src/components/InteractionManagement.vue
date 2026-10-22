<template>
    <div :class="scope === 'creator' ? 'creator-interactions' : 'space-y-4'">
        <header v-if="scope === 'creator'" class="interaction-heading">
            <h1 class="text-2xl font-bold text-gray-900 dark:text-white">互动中心</h1>
            <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">查看文章收到的评论、点赞与收藏</p>
        </header>
        <div :class="scope === 'creator' ? 'interaction-metrics' : 'grid grid-cols-1 sm:grid-cols-3 gap-3'">
            <div v-for="item in metrics" :key="item.key" class="metric-panel">
                <el-icon v-if="scope === 'creator'" class="metric-icon"><component :is="item.icon" /></el-icon>
                <div class="metric-content">
                    <span>{{ item.label }}</span>
                    <strong>{{ formatNumber(overview[item.key]) }}</strong>
                    <small>近 7 天 +{{ formatNumber(overview[item.recentKey]) }}</small>
                </div>
            </div>
        </div>

        <component :is="scope === 'creator' ? 'div' : ElCard" shadow="never"
            :class="scope === 'creator' ? 'interaction-filter-panel' : 'filter-card !border-gray-200 dark:!border-gray-700'">
            <div class="interaction-options" role="tablist" aria-label="互动类型">
                <button v-for="item in tabOptions" :key="item.value" type="button" role="tab"
                    class="interaction-option" :class="{ active: activeTab === item.value }"
                    :aria-selected="activeTab === item.value" @click="handleTabChange(item.value)">
                    <el-icon><component :is="item.icon" /></el-icon>
                    <span>{{ item.label }}</span>
                    <strong>{{ formatNumber(overview[item.totalKey]) }}</strong>
                </button>
            </div>

            <div class="filter-grid" :class="{ 'has-status': activeTab === 'comment', 'admin-filter-bar': scope === 'admin' }">
                <el-input v-model="filters.articleTitle" placeholder="搜索文章标题" :clearable="scope === 'admin'" class="filter-control"
                    @clear="search" @keyup.enter="search">
                    <template #prefix><el-icon><Document /></el-icon></template>
                </el-input>
                <el-input v-model="filters.userKeyword" :placeholder="userSearchPlaceholder" clearable class="filter-control"
                    @clear="search" @keyup.enter="search">
                    <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
                <el-select v-if="activeTab === 'comment'" v-model="filters.status" clearable placeholder="全部评论状态"
                    class="filter-control" @change="search">
                    <template #prefix><el-icon><Filter /></el-icon></template>
                    <el-option v-for="item in commentStatusOptions" :key="item.value" :label="item.label"
                        :value="item.value" />
                </el-select>
                <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" range-separator="至"
                    start-placeholder="开始日期" end-placeholder="结束日期" :shortcuts="dateShortcuts"
                    class="date-filter" @change="search" />
                <div class="filter-actions">
                    <el-button type="primary" :icon="Search" :loading="loading" @click="search">查询</el-button>
                    <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
                </div>
            </div>
        </component>

        <template v-if="scope === 'creator'">
            <div ref="listRef" v-loading="loading" class="interaction-list" aria-live="polite" :aria-busy="loading">
                <article v-for="item in records" :key="item.id" class="interaction-item">
                    <div class="interaction-item-meta">
                        <span class="interaction-user"><User :size="14" aria-hidden="true" />{{ item.nickname || '用户已删除' }}</span>
                        <time>{{ formatTime(item.createTime) }}</time>
                        <span v-if="activeTab === 'comment'" class="interaction-status" :class="statusType(item.status)">
                            <el-icon><component :is="statusIcon(item.status)" /></el-icon>{{ statusText(item.status) }}
                        </span>
                    </div>
                    <p v-if="activeTab === 'comment'" class="interaction-comment">{{ item.content }}</p>
                    <div class="interaction-article-row">
                        <span class="interaction-action-label">{{ activeTab === 'comment' ? '评论了' : activeTab === 'like' ? '点赞了' : '收藏了' }}</span>
                        <button type="button" class="interaction-article-title" @click="openArticle(item.articleId)">
                            {{ item.articleTitle || '未命名文章' }}
                        </button>
                    </div>
                </article>
                <div v-if="!loading && records.length === 0" class="interaction-empty">
                    <el-icon :size="28"><component :is="activeTabOption.icon" /></el-icon>
                    <p>暂无符合条件的{{ activeTabOption.label }}记录</p>
                </div>
            </div>
            <footer v-if="total > 0" class="interaction-pagination">
                <span>共 {{ formatNumber(total) }} 条</span>
                <div class="interaction-pagination-controls">
                    <el-select v-model="size" aria-label="每页条数" class="interaction-page-size" @change="handleSizeChange">
                        <el-option v-for="count in [10, 20, 50]" :key="count" :value="count" :label="`${count} 条/页`" />
                    </el-select>
                    <button type="button" aria-label="上一页" :disabled="current <= 1" @click="goToPage(current - 1)">
                        <ArrowLeft />
                    </button>
                    <span class="interaction-page-number">{{ current }} / {{ pageCount }}</span>
                    <button type="button" aria-label="下一页" :disabled="current >= pageCount" @click="goToPage(current + 1)">
                        <ArrowRight />
                    </button>
                </div>
            </footer>
        </template>
        <el-card v-else shadow="never" class="!border-gray-200 dark:!border-gray-700">
            <el-table :data="records" stripe v-loading="loading">
                <el-table-column prop="articleTitle" label="文章" min-width="190" show-overflow-tooltip>
                    <template #default="scope"><button class="article-link" type="button" @click="openArticle(scope.row.articleId)">{{ scope.row.articleTitle }}</button></template>
                </el-table-column>
                <el-table-column label="用户" min-width="150">
                    <template #default="scope">
                        <div class="flex items-center gap-2">
                            <el-avatar :size="28" :src="scope.row.avatar">{{ scope.row.nickname?.slice(0, 1) }}</el-avatar>
                            <div class="min-w-0"><div class="truncate">{{ scope.row.nickname }}</div><small v-if="scope.row.email" class="text-gray-400">{{ scope.row.email }}</small></div>
                        </div>
                    </template>
                </el-table-column>
                <template v-if="activeTab === 'comment'">
                    <el-table-column prop="content" label="评论内容" min-width="260" show-overflow-tooltip />
                    <el-table-column prop="ipAddress" label="IP" width="135" v-if="scope === 'admin'" />
                    <el-table-column prop="status" label="状态" width="90" align="center">
                        <template #default="scopeData"><el-tag :type="statusType(scopeData.row.status)" size="small">{{ statusText(scopeData.row.status) }}</el-tag></template>
                    </el-table-column>
                </template>
                <el-table-column prop="createTime" label="时间" width="170" />
                <el-table-column v-if="activeTab === 'comment' && scope === 'admin'" label="操作" width="150" fixed="right">
                    <template #default="scopeData">
                        <el-button v-if="scopeData.row.status === 0" type="warning" link @click="changeStatus(scopeData.row, 1)">隐藏</el-button>
                        <el-button v-else-if="scopeData.row.status === 1" type="success" link @click="changeStatus(scopeData.row, 0)">恢复</el-button>
                        <el-button v-if="!scopeData.row.isDeleted" type="danger" link @click="remove(scopeData.row)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>
            <div class="mt-4 flex justify-end">
                <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="fetchRecords" @current-change="fetchRecords" />
            </div>
        </el-card>
    </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import {
    ArrowLeft, ArrowRight, ChatDotRound, CircleCheck, Clock, CollectionTag, Document,
    Filter, Hide, Pointer, RefreshLeft, Search, User
} from '@element-plus/icons-vue'
import { ElCard, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { showMessage } from '@/composables/util'
import * as adminApi from '@/api/admin/interaction'
import * as creatorApi from '@/api/creator/interaction'

const props = defineProps({
    scope: { type: String, required: true, validator: value => ['admin', 'creator'].includes(value) }
})
const router = useRouter()
const activeTab = ref('comment')
const overview = reactive({
    commentTotal: 0, likeTotal: 0, favoriteTotal: 0,
    sevenDayCommentCount: 0, sevenDayLikeCount: 0, sevenDayFavoriteCount: 0
})
const records = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const dateRange = ref([])
const filters = reactive({ articleTitle: '', userKeyword: '', status: null })
const listRef = ref(null)
let listRequestId = 0
const metrics = [
    { label: '评论', key: 'commentTotal', recentKey: 'sevenDayCommentCount', icon: ChatDotRound },
    { label: '点赞', key: 'likeTotal', recentKey: 'sevenDayLikeCount', icon: Pointer },
    { label: '收藏', key: 'favoriteTotal', recentKey: 'sevenDayFavoriteCount', icon: CollectionTag },
]
const api = computed(() => props.scope === 'admin' ? adminApi : creatorApi)
const userSearchPlaceholder = computed(() => props.scope === 'admin' ? '搜索用户昵称或邮箱' : '搜索用户昵称')
const tabOptions = [
    { label: '评论', value: 'comment', totalKey: 'commentTotal', icon: ChatDotRound },
    { label: '点赞', value: 'like', totalKey: 'likeTotal', icon: Pointer },
    { label: '收藏', value: 'favorite', totalKey: 'favoriteTotal', icon: CollectionTag },
]
const activeTabOption = computed(() => tabOptions.find(item => item.value === activeTab.value))
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
const commentStatusOptions = [
    { label: '正常', value: 0 },
    { label: '已隐藏', value: 1 },
    { label: '待审核', value: 2 },
]
const dateShortcuts = [
    { text: '最近 7 天', value: () => createDateRange(6) },
    { text: '最近 30 天', value: () => createDateRange(29) },
    { text: '本月', value: () => [new Date(new Date().getFullYear(), new Date().getMonth(), 1), new Date()] },
]

/**
 * 加载各类互动总量及最近七天的增量。
 */
async function fetchOverview() {
    try {
        const fn = props.scope === 'admin' ? api.value.getAdminInteractionOverview : api.value.getCreatorInteractionOverview
        const res = await fn()
        if (res.success) Object.assign(overview, res.data || {})
    } catch {
        // 请求拦截器已提示错误，统计加载失败不影响列表查询。
    }
}

/**
 * 加载当前互动类型的记录，仅允许最新查询更新列表。
 */
async function fetchRecords() {
    const requestId = ++listRequestId
    listRef.value?.scrollTo({ top: 0 })
    loading.value = true
    const params = {
        current: current.value,
        size: size.value,
        articleTitle: filters.articleTitle,
        userKeyword: filters.userKeyword,
        status: filters.status,
        startDate: dateRange.value?.[0],
        endDate: dateRange.value?.[1]
    }
    try {
        const prefix = props.scope === 'admin' ? 'Admin' : 'Creator'
        const suffix = activeTab.value[0].toUpperCase() + activeTab.value.slice(1)
        const res = await api.value[`get${prefix}${suffix}PageList`](params)
        if (requestId !== listRequestId || !res.success) return
        records.value = res.data || []
        total.value = res.total || 0
    } catch {
        // 请求拦截器统一提示查询错误，结束本次加载状态以便重试。
    } finally {
        if (requestId === listRequestId) loading.value = false
    }
}

/**
 * 使用当前筛选条件从第一页查询互动。
 */
function search() {
    current.value = 1
    fetchRecords()
}

/**
 * 清空文章、用户、状态和日期条件，保留当前互动类型。
 */
function reset() {
    Object.assign(filters, { articleTitle: '', userKeyword: '', status: null })
    dateRange.value = []
    search()
}

/**
 * 切换互动类型并保留通用搜索条件，清除评论专属状态。
 */
function handleTabChange(tab) {
    if (activeTab.value === tab) return
    activeTab.value = tab
    current.value = 1
    filters.status = null
    records.value = []
    total.value = 0
    fetchRecords()
}

/**
 * 在新标签页查看互动对应的文章。
 */
function openArticle(id) {
    window.open(router.resolve(`/article/${id}`).href, '_blank')
}

/**
 * 为互动列表提供评论状态说明。
 */
function statusText(status) {
    return ({ 0: '正常', 1: '已隐藏', 2: '待审核' })[status] || '未知'
}

/**
 * 将评论状态映射为项目支持的状态色。
 */
function statusType(status) {
    return ({ 0: 'success', 1: 'info', 2: 'warning' })[status] || 'info'
}

/**
 * 统一展示互动总量的千分位格式。
 */
function formatNumber(value) {
    return Number(value || 0).toLocaleString('zh-CN')
}

/**
 * 在互动记录中以分钟精度展示时间。
 */
function formatTime(value) {
    return value ? String(value).replace('T', ' ').slice(0, 16) : '—'
}

/**
 * 为评论状态提供可识别的图标，避免只依赖颜色区分。
 */
function statusIcon(status) {
    return ({ 0: CircleCheck, 1: Hide, 2: Clock })[status] || Clock
}

/**
 * 更改每页条数后从首页重新查询互动记录。
 */
function handleSizeChange() {
    search()
}

/**
 * 在有效范围内切换互动记录分页。
 */
function goToPage(page) {
    if (page < 1 || page > pageCount.value || page === current.value) return
    current.value = page
    fetchRecords()
}

/**
 * 为日期快捷筛选生成包含今天的时间区间。
 */
function createDateRange(days) {
    const end = new Date()
    const start = new Date()
    start.setDate(start.getDate() - days)
    return [start, end]
}

/**
 * 在管理员审核评论后同步刷新列表和互动统计。
 */
async function changeStatus(row, status) {
    if (props.scope !== 'admin') return
    await adminApi.updateAdminCommentStatus(row.id, status)
    showMessage(status === 0 ? '评论已恢复' : '评论已隐藏')
    await Promise.all([fetchOverview(), fetchRecords()])
}

/**
 * 确认删除管理员选中的评论并更新互动数据。
 */
async function remove(row) {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除评论', { type: 'warning' })
    await adminApi.deleteAdminComment(row.id)
    showMessage('评论已删除')
    await Promise.all([fetchOverview(), fetchRecords()])
}

onMounted(() => Promise.all([fetchOverview(), fetchRecords()]))
</script>

<style scoped>
.metric-panel { min-height: 104px; padding: 18px 20px; border: 1px solid #e5e7eb; border-radius: 8px; background: white; }
:global(.dark .metric-panel) { border-color: #374151; background: #1f2937; }
.metric-panel span, .metric-panel small { display: block; color: #9ca3af; font-size: 12px; }
.metric-panel strong { display: block; margin: 6px 0 2px; color: #111827; font-size: 26px; line-height: 1; }
:global(.dark .metric-panel strong) { color: #f3f4f6; }
.filter-card { container-type: inline-size; }
.filter-card :deep(.el-card__body) { padding: 16px 18px 18px; }
.interaction-options { display: inline-grid; grid-template-columns: repeat(3, minmax(108px, 1fr)); gap: 4px; padding: 4px; border: 1px solid #e5e7eb; border-radius: 7px; background: #f3f4f6; }
.interaction-option { display: flex; align-items: center; justify-content: center; gap: 7px; min-height: 36px; padding: 0 12px; color: #6b7280; background: transparent; border: 0; border-radius: 5px; cursor: pointer; transition: color 0.2s, background-color 0.2s, box-shadow 0.2s; }
.interaction-option:hover { color: #374151; background: rgb(255 255 255 / 70%); }
.interaction-option:focus-visible { outline: 2px solid #2563eb; outline-offset: 2px; }
.interaction-option.active { color: #2563eb; background: #fff; box-shadow: 0 1px 3px rgb(15 23 42 / 12%); }
.interaction-option span { font-size: 14px; font-weight: 500; }
.interaction-option strong { min-width: 18px; padding: 1px 5px; color: #6b7280; background: #e5e7eb; border-radius: 9px; font-size: 11px; font-weight: 600; line-height: 16px; }
.interaction-option.active strong { color: #1d4ed8; background: #dbeafe; }
.filter-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; margin-top: 16px; }
.filter-control, .date-filter { width: 100% !important; min-width: 0; }
.filter-grid :deep(.el-date-editor),
.filter-grid :deep(.el-range-input) { min-width: 0; }
.filter-actions { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; min-width: 0; }
.filter-actions :deep(.el-button) { min-width: 0; margin-left: 0; }
:global(.dark .interaction-options) { border-color: #374151; background: #111827; }
:global(.dark .interaction-option:hover) { color: #e5e7eb; background: rgb(55 65 81 / 55%); }
:global(.dark .interaction-option.active) { color: #93c5fd; background: #374151; box-shadow: none; }
:global(.dark .interaction-option strong) { color: #9ca3af; background: #4b5563; }
:global(.dark .interaction-option.active strong) { color: #bfdbfe; background: #1e3a8a; }
.article-link { max-width: 100%; overflow: hidden; color: #2563eb; background: none; border: 0; cursor: pointer; text-overflow: ellipsis; white-space: nowrap; }

@container (max-width: 600px) {
  .filter-grid { grid-template-columns: minmax(0, 1fr); gap: 10px; }
}

@media (max-width: 640px) {
  .filter-card :deep(.el-card__body) { padding: 14px; }
  .interaction-options { display: grid; width: 100%; grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .interaction-option { min-width: 0; padding: 0 6px; }
  .interaction-option strong { display: none; }
  .filter-grid { margin-top: 14px; }
}

.creator-interactions {
    --interaction-border: #eee;
    --interaction-text: #333;
    --interaction-muted: #888;
    --interaction-accent: #059669;
    --interaction-surface: #f7faf8;
    display: flex;
    height: 100%;
    min-height: 0;
    flex-direction: column;
    gap: 16px;
    container-type: inline-size;
}
.creator-interactions > :not(.interaction-list) { flex-shrink: 0; }
.interaction-metrics {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    border: 1px solid var(--interaction-border);
    border-radius: 8px;
    background: var(--interaction-surface);
}
.creator-interactions .metric-panel {
    display: flex;
    min-width: 0;
    min-height: 90px;
    align-items: center;
    gap: 12px;
    padding: 14px 18px;
    border: 0;
    border-right: 1px solid var(--interaction-border);
    border-radius: 0;
    background: transparent;
}
.creator-interactions .metric-panel:last-child { border-right: 0; }
.metric-icon {
    width: 32px;
    height: 32px;
    flex: 0 0 auto;
    border: 1px solid var(--interaction-border);
    border-radius: 7px;
    color: var(--interaction-muted);
    font-size: 18px;
}
.creator-interactions .metric-content { min-width: 0; }
.creator-interactions .metric-panel strong {
    margin: 4px 0;
    color: var(--interaction-text);
    font-size: 22px;
    font-weight: 600;
    line-height: 1.25;
    font-variant-numeric: tabular-nums;
    overflow-wrap: anywhere;
}
.creator-interactions .metric-panel span,
.creator-interactions .metric-panel small { color: var(--interaction-muted); }
.creator-interactions .metric-panel small { font-size: 11px; }
.interaction-filter-panel {
    display: flex;
    flex-direction: column;
    border-bottom: 1px solid var(--interaction-border);
    container-type: inline-size;
}
.creator-interactions .filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px 12px;
    margin-top: 0;
}
.creator-interactions .filter-grid.has-status { grid-template-columns: repeat(6, minmax(0, 1fr)); }
.creator-interactions .filter-grid.has-status > :nth-child(-n + 2) { grid-column: span 3; }
.creator-interactions .filter-grid.has-status > :nth-child(n + 3) { grid-column: span 2; }
.creator-interactions .filter-actions { grid-template-columns: repeat(2, minmax(66px, 1fr)); }
.creator-interactions .interaction-options {
    display: flex;
    width: auto;
    order: 1;
    gap: 24px;
    margin-top: 12px;
    padding: 0;
    border: 0;
    border-radius: 0;
    background: transparent;
}
.creator-interactions .interaction-option {
    min-width: 0;
    min-height: 44px;
    gap: 6px;
    padding: 0 2px;
    border-bottom: 2px solid transparent;
    border-radius: 0;
    color: var(--interaction-muted);
    background: transparent;
    box-shadow: none;
}
.creator-interactions .interaction-option span { font-size: 13px; font-weight: 400; }
.creator-interactions .interaction-option strong {
    display: inline;
    min-width: 0;
    padding: 0;
    color: inherit;
    background: transparent;
    font-weight: 400;
    font-variant-numeric: tabular-nums;
}
.creator-interactions .interaction-option:hover,
.creator-interactions .interaction-option.active { color: var(--interaction-accent); }
.creator-interactions .interaction-option.active { border-bottom-color: #10b981; }
.creator-interactions .interaction-option.active span { font-weight: 600; }
.interaction-list {
    min-height: 0;
    flex: 1;
    overflow-y: auto;
    overscroll-behavior: contain;
    scrollbar-gutter: stable;
}
.interaction-item { padding: 16px 0; border-bottom: 1px solid var(--interaction-border); }
.interaction-item:first-child { padding-top: 4px; }
.interaction-item:last-child { border-bottom: 0; }
.interaction-item-meta {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px 14px;
    color: var(--interaction-muted);
    font-size: 12px;
}
.interaction-user { display: inline-flex; min-width: 0; align-items: center; gap: 5px; overflow-wrap: anywhere; }
.interaction-user svg { width: 14px; height: 14px; flex-shrink: 0; }
.interaction-status { display: inline-flex; align-items: center; gap: 4px; }
.interaction-status.success { color: var(--interaction-accent); }
.interaction-status.warning { color: #b45309; }
.interaction-comment {
    margin: 10px 0;
    color: var(--interaction-text);
    font-size: 14px;
    line-height: 1.7;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}
.interaction-article-row { display: flex; align-items: baseline; gap: 6px; margin-top: 8px; font-size: 13px; }
.interaction-action-label { flex-shrink: 0; color: var(--interaction-muted); }
.interaction-article-title {
    min-width: 0;
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--interaction-text);
    text-align: left;
    overflow-wrap: anywhere;
    cursor: pointer;
}
.interaction-article-title:hover { color: var(--interaction-accent); }
.interaction-empty { padding: 56px 0; color: var(--interaction-muted); font-size: 14px; text-align: center; }
.interaction-empty p { margin-top: 10px; }
.interaction-pagination {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    justify-content: space-between;
    gap: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--interaction-border);
    color: var(--interaction-muted);
    font-size: 12px;
}
.interaction-pagination-controls { display: flex; align-items: center; gap: 8px; }
.interaction-page-size { width: 106px; margin-right: 8px; }
.interaction-pagination-controls button {
    display: flex;
    width: 34px;
    height: 34px;
    align-items: center;
    justify-content: center;
    border: 1px solid var(--interaction-border);
    border-radius: 5px;
    background: transparent;
    color: var(--interaction-muted);
}
.interaction-pagination-controls button svg { width: 17px; height: 17px; }
.interaction-pagination-controls button:hover:not(:disabled) { border-color: #10b981; color: var(--interaction-accent); }
.interaction-pagination-controls button:disabled { opacity: .4; cursor: not-allowed; }
.interaction-page-number { min-width: 48px; text-align: center; white-space: nowrap; }
.creator-interactions button:focus-visible { outline: 2px solid #10b981; outline-offset: 2px; }
:global(.dark .creator-interactions) {
    --interaction-border: #2b342f;
    --interaction-text: #e5ece7;
    --interaction-muted: #a1ada5;
    --interaction-accent: #34d399;
    --interaction-surface: #1b211e;
}
:global(.dark .interaction-status.warning) { color: #fbbf24; }
@container (max-width: 600px) {
    .creator-interactions .metric-panel { gap: 8px; padding: 12px; }
    .creator-interactions .metric-icon { display: none; }
    .creator-interactions .filter-grid.has-status > :nth-child(3) { grid-column: span 2; }
    .creator-interactions .filter-grid.has-status > :nth-child(4) { grid-column: span 4; }
    .creator-interactions .filter-grid.has-status > :last-child { grid-column: 1 / -1; }
}
@container (max-width: 440px) {
    .creator-interactions .filter-grid,
    .creator-interactions .filter-grid.has-status { grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .creator-interactions .filter-grid.has-status > :nth-child(n) { grid-column: auto; }
    .creator-interactions .filter-grid .date-filter { grid-column: 1 / -1; }
    .creator-interactions .filter-grid.has-status .date-filter { order: 1; }
    .creator-interactions .filter-grid:not(.has-status) .filter-actions { grid-column: 1 / -1; }
    .creator-interactions .interaction-options { justify-content: space-between; gap: 8px; }
    .interaction-pagination { gap: 6px; }
    .interaction-pagination-controls { gap: 5px; }
    .interaction-page-size { width: 96px; margin-right: 0; }
    .interaction-pagination-controls button { width: 30px; height: 32px; }
    .interaction-page-number { min-width: 38px; }
}
</style>
