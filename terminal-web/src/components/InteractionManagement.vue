<template>
    <div :class="scope === 'creator' ? 'creator-interactions' : 'admin-page-stack'">
        <!-- 顶部互动统计 -->
        <section v-if="scope === 'creator'" class="interaction-metrics" aria-label="互动概览">
            <Card v-for="item in metrics" :key="item.key" size="compact" class="metric-panel">
                <CardContent class="metric-content">
                    <div class="metric-heading">
                        <span>{{ item.label }}</span>
                        <component :is="item.icon" :size="16" aria-hidden="true" />
                    </div>
                    <strong class="metric-value">
                        <AnimatedNumber :value="Number(overview[item.key] || 0)" :format="formatNumber" />
                    </strong>
                    <small class="metric-recent">
                        <span>近 7 天</span>
                        <span>+{{ formatNumber(overview[item.recentKey]) }}</span>
                    </small>
                </CardContent>
            </Card>
        </section>
        <div v-else class="admin-interaction-metrics">
            <div v-for="item in metrics" :key="item.key" class="admin-interaction-metric">
                <span class="admin-interaction-label">{{ item.label }}</span>
                <NumberTicker :value="Number(overview[item.key] || 0)" class="admin-interaction-value" />
                <small class="admin-interaction-recent">近 7 天 +{{ formatNumber(overview[item.recentKey]) }}</small>
            </div>
        </div>

        <!-- 筛选区域 -->
        <section v-if="scope === 'admin'" class="admin-surface-card admin-surface-card--flush" aria-label="互动筛选">
            <div class="admin-interaction-tabs">
                <Tabs :model-value="activeTab" variant="underline" @update:model-value="handleTabChange">
                    <TabsList aria-label="互动类型">
                        <TabsTrigger v-for="item in tabOptions" :key="item.value" :value="item.value">
                            {{ item.label }}
                            <span class="admin-tab-badge">{{ formatNumber(overview[item.totalKey]) }}</span>
                        </TabsTrigger>
                    </TabsList>
                </Tabs>
            </div>

            <form class="admin-toolbar admin-interaction-toolbar" @submit.prevent="search">
                <Input v-model="filters.articleTitle" class="admin-toolbar-input"
                       placeholder="搜索文章标题" aria-label="文章标题">
                    <template #leftIcon>
                        <FileText :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <Input v-model="filters.userKeyword" class="admin-toolbar-input"
                       placeholder="搜索用户昵称或邮箱" aria-label="用户昵称或邮箱">
                    <template #leftIcon>
                        <LucideUser :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <CreatorSelect v-if="activeTab === 'comment'" class="admin-toolbar-select"
                               :model-value="filters.status" :options="commentStatusFilterOptions"
                               label="评论状态" @update:model-value="handleAdminStatusChange" />

                <CreatorDatePicker :model-value="dateRange" :presets="creatorDatePresets"
                                   class="admin-toolbar-date" @update:model-value="changeDateRange" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="loading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>
            </form>
        </section>

        <!-- 创作者列表视图 -->
        <Card v-if="scope === 'creator'" size="compact" class="interaction-history" role="region" aria-label="互动记录">
            <form class="creator-list-filters interaction-filter-panel" aria-label="互动筛选" @submit.prevent="search">
                <CreatorSelect :model-value="activeTab" :options="tabOptions" label="互动类型"
                               class="creator-filter-select" @update:model-value="handleTabChange" />
                <CreatorDatePicker :model-value="dateRange" :presets="creatorDatePresets" class="creator-filter-date"
                                   @update:model-value="changeDateRange" />
                <div class="creator-list-actions">
                    <ButtonBase type="button" variant="ghost" @click="reset">重置</ButtonBase>
                    <ButtonBase type="submit" variant="outline" :disabled="loading">查询</ButtonBase>
                </div>
            </form>

            <div ref="listRef" class="interaction-list" aria-live="polite" :aria-busy="loading">
                <div v-if="loading" class="interaction-empty" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="24" />
                </div>
                <SharedLayoutBg v-else-if="records.length" as="ul" :inset="0">
                    <li v-for="item in records" :key="item.id" class="interaction-item">
                        <div class="interaction-record">
                            <Avatar :name="item.nickname || '用户已删除'" :src="item.avatar || undefined"
                                    size="sm" class="interaction-avatar" aria-hidden="true" />
                            <div class="interaction-record-body">
                                <div class="interaction-item-header">
                                    <span class="interaction-user">{{ item.nickname || '用户已删除' }}</span>
                                    <div class="interaction-item-meta">
                                        <span v-if="activeTab === 'comment'" class="interaction-status"
                                              :class="statusType(item.status)">
                                            <component :is="statusIcon(item.status)" :size="12" aria-hidden="true" />
                                            {{ statusText(item.status) }}
                                        </span>
                                        <time :datetime="item.createTime || undefined">
                                            {{ formatTime(item.createTime) }}
                                        </time>
                                    </div>
                                </div>
                                <p v-if="activeTab === 'comment'" class="interaction-comment">{{ item.content }}</p>
                                <RouterLink :to="`/article/${item.articleId}`" target="_blank" rel="noopener"
                                            class="interaction-article-title">
                                    <FileText :size="14" aria-hidden="true" />
                                    <span>{{ item.articleTitle || '未命名文章' }}</span>
                                    <ArrowUpRight :size="13" aria-hidden="true" />
                                </RouterLink>
                            </div>
                        </div>
                    </li>
                </SharedLayoutBg>
                <div v-else class="interaction-empty">
                    <component :is="activeTabOption.icon" :size="26" aria-hidden="true" />
                    <p>暂无符合条件的{{ activeTabOption.label }}记录</p>
                </div>
            </div>
            <CreatorPagination class="interaction-pagination" :current="current" :size="size" :total="total"
                               :loading="loading"
                               @page-change="goToPage" @size-change="handleSizeChange" />
        </Card>

        <!-- 管理员表格视图 -->
        <section v-else class="admin-surface-card admin-surface-card--table" aria-label="互动明细列表">
            <div class="admin-table-shell">
                <div v-if="loading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th style="min-width: 190px;">文章</th>
                            <th style="min-width: 160px;">用户</th>
                            <template v-if="activeTab === 'comment'">
                                <th style="min-width: 240px;">评论内容</th>
                                <th style="width: 132px;">IP</th>
                                <th class="is-center" style="width: 90px;">状态</th>
                            </template>
                            <th style="width: 170px;">时间</th>
                            <th v-if="activeTab === 'comment'" class="is-right" style="width: 168px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in records" :key="row.id">
                            <td>
                                <button class="article-link" type="button" :title="row.articleTitle"
                                        @click="openArticle(row.articleId)">
                                    {{ row.articleTitle }}
                                </button>
                            </td>
                            <td>
                                <div class="admin-interaction-user">
                                    <span class="admin-thumb admin-thumb--avatar admin-interaction-avatar">
                                        <img v-if="row.avatar" :src="row.avatar" :alt="row.nickname || '用户'" />
                                        <span v-else>{{ (row.nickname || '?').slice(0, 1).toUpperCase() }}</span>
                                    </span>
                                    <div class="min-w-0">
                                        <div class="admin-cell-truncate admin-interaction-nick">
                                            {{ row.nickname || '用户已删除' }}
                                        </div>
                                        <small v-if="row.email" class="admin-cell-truncate admin-interaction-email">
                                            {{ row.email }}
                                        </small>
                                    </div>
                                </div>
                            </td>
                            <template v-if="activeTab === 'comment'">
                                <td>
                                    <span class="admin-cell-truncate admin-interaction-comment" :title="row.content">
                                        {{ row.content }}
                                    </span>
                                </td>
                                <td class="admin-cell-num">{{ row.ipAddress || '—' }}</td>
                                <td class="is-center">
                                    <span class="admin-badge" :class="badgeClass(row.status)">
                                        {{ statusText(row.status) }}
                                    </span>
                                </td>
                            </template>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td v-if="activeTab === 'comment'" class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst v-if="row.status === 0 || row.status === 1" origin="center" :count="4"
                                                :spread="12"
                                                :colors="[row.status === 0 ? 'var(--beui-warning-text)' : 'var(--beui-success)']">
                                        <ButtonBase variant="ghost" size="icon"
                                                    :aria-label="row.status === 0 ? '隐藏评论' : '恢复评论'"
                                                    :title="row.status === 0 ? '隐藏评论' : '恢复评论'"
                                                    @click="changeStatus(row, row.status === 0 ? 1 : 0)">
                                            <EyeOff v-if="row.status === 0" :size="16" aria-hidden="true" />
                                            <Eye v-else :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <DeleteButton v-if="!row.isDeleted" :labels="deleteLabels" :disabled="loading"
                                                  :on-delete="() => remove(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!loading && !records.length">
                            <td :colspan="activeTab === 'comment' ? 7 : 3" class="admin-table-empty">
                                暂无符合条件的{{ activeTabOption.label }}记录
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="loading" unit="条"
                               @page-change="goToPage" @size-change="handleSizeChange" />
        </section>
    </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { format } from 'date-fns'
import {
    AnimatedNumber, Avatar, ButtonBase, Card, CardContent, ClickBurst, DeleteButton, Input, Loader, NumberTicker,
    SharedLayoutBg, Tabs, TabsList, TabsTrigger
} from 'beui-vue'
import {
    ArrowUpRight, Bookmark, CircleCheck as LucideCircleCheck, Clock as LucideClock,
    Eye, EyeOff, FileText, MessageSquare, ThumbsUp, User as LucideUser
} from 'lucide-vue-next'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import { showMessage } from '@/composables/util'
import * as adminApi from '@/api/admin/interaction'
import * as creatorApi from '@/api/creator/interaction'

const props = defineProps({
    scope: { type: String, required: true, validator: value => ['admin', 'creator'].includes(value) }
})

const deleteLabels = { delete: '删除评论', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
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
    { label: '评论', key: 'commentTotal', recentKey: 'sevenDayCommentCount', icon: MessageSquare },
    { label: '点赞', key: 'likeTotal', recentKey: 'sevenDayLikeCount', icon: ThumbsUp },
    { label: '收藏', key: 'favoriteTotal', recentKey: 'sevenDayFavoriteCount', icon: Bookmark }
]
const api = computed(() => props.scope === 'admin' ? adminApi : creatorApi)
const tabOptions = [
    { label: '评论', value: 'comment', totalKey: 'commentTotal', icon: MessageSquare },
    { label: '点赞', value: 'like', totalKey: 'likeTotal', icon: ThumbsUp },
    { label: '收藏', value: 'favorite', totalKey: 'favoriteTotal', icon: Bookmark }
]
const activeTabOption = computed(() => tabOptions.find(item => item.value === activeTab.value))
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))

const commentStatusFilterOptions = [
    { label: '全部评论状态', value: null },
    { label: '正常', value: 0 },
    { label: '已隐藏', value: 1 },
    { label: '待审核', value: 2 }
]

const creatorDatePresets = [
    { label: '最近 7 天', range: createDateRange(6) },
    { label: '最近 30 天', range: createDateRange(29) },
    { label: '本月', range: [new Date(new Date().getFullYear(), new Date().getMonth(), 1), new Date()] }
].map(({ label, range }) => ({
    label,
    value: { from: format(range[0], 'yyyy-MM-dd'), to: format(range[1], 'yyyy-MM-dd') }
}))

/**
 * 日期范围完整选择或清空后，立即按新条件重新查询互动列表。
 */
function changeDateRange(value) {
    dateRange.value = value
    search()
}

/**
 * 切换管理员评论状态筛选项并从第一页刷新列表。
 */
function handleAdminStatusChange(value) {
    filters.status = value
    search()
}

/**
 * 加载各类互动总量及最近七天的增量。
 */
async function fetchOverview() {
    try {
        const fn = props.scope === 'admin' ? api.value.getAdminInteractionOverview : api.value.getCreatorInteractionOverview
        const res = await fn()
        if (res.success) Object.assign(overview, res.data || {})
    } catch {
        // 请求拦截器已提示错误，统计加载失败不影响列表查询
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
        startDate: dateRange.value?.[0],
        endDate: dateRange.value?.[1]
    }
    if (props.scope === 'admin') {
        Object.assign(params, filters)
    }
    try {
        const prefix = props.scope === 'admin' ? 'Admin' : 'Creator'
        const suffix = activeTab.value[0].toUpperCase() + activeTab.value.slice(1)
        const res = await api.value[`get${prefix}${suffix}PageList`](params)
        if (requestId !== listRequestId || !res.success) return
        records.value = res.data || []
        total.value = res.total || 0
    } catch {
        // 请求拦截器统一提示查询错误
    } finally {
        if (requestId === listRequestId) loading.value = false
    }
}

/**
 * 使用当前筛选条件从第一页查询互动记录。
 */
function search() {
    current.value = 1
    fetchRecords()
}

/**
 * 清空文章、用户、状态和日期筛选条件，保留当前互动类型。
 */
function reset() {
    Object.assign(filters, { articleTitle: '', userKeyword: '', status: null })
    dateRange.value = []
    search()
}

/**
 * 切换互动类型并清空评论专属状态筛选。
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
 * 为互动列表提供评论状态说明文案。
 */
function statusText(status) {
    return ({ 0: '正常', 1: '已隐藏', 2: '待审核' })[status] || '未知'
}

/**
 * 将评论状态映射为创作者列表的状态样式类。
 */
function statusType(status) {
    return ({ 0: 'success', 1: 'info', 2: 'warning' })[status] || 'info'
}

/**
 * 将评论状态映射为管理后台徽标样式类。
 */
function badgeClass(status) {
    return ({ 0: 'admin-badge--success', 1: '', 2: 'admin-badge--warning' })[status] || ''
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
 * 为评论状态提供可识别的图标。
 */
function statusIcon(status) {
    return ({ 0: LucideCircleCheck, 1: EyeOff, 2: LucideClock })[status] || LucideClock
}

/**
 * 更改每页条数后从第一页重新查询互动记录。
 */
function handleSizeChange(chooseSize) {
    if (typeof chooseSize === 'number') size.value = chooseSize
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
 * 管理员修改评论展示状态后同步刷新列表和统计。
 */
async function changeStatus(row, status) {
    if (props.scope !== 'admin') return
    await adminApi.updateAdminCommentStatus(row.id, status)
    showMessage(status === 0 ? '评论已恢复' : '评论已隐藏')
    await Promise.all([fetchOverview(), fetchRecords()])
}

/**
 * 行内二次确认后删除管理员选中的评论并刷新互动数据。
 */
async function remove(row) {
    const res = await adminApi.deleteAdminComment(row.id)
    if (res && res.success === false) throw new Error(res.message || '删除评论失败')
    showMessage('评论已删除')
    await Promise.all([fetchOverview(), fetchRecords()])
}

onMounted(() => Promise.all([fetchOverview(), fetchRecords()]))
</script>

<style scoped>
/* 管理后台互动视图样式 */
.admin-interaction-metrics {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 12px;
}

.admin-interaction-metric {
    display: flex;
    flex-direction: column;
    gap: 6px;
    padding: 16px 20px;
    border: 1px solid var(--admin-border);
    border-radius: 12px;
    background: var(--admin-surface);
}

.admin-interaction-label {
    font-size: 12px;
    color: var(--admin-secondary);
}

.admin-interaction-value {
    font-size: 26px;
    font-weight: 650;
    line-height: 1.1;
    font-variant-numeric: tabular-nums;
    color: var(--admin-text);
}

.admin-interaction-recent {
    font-size: 12px;
    color: var(--admin-muted);
}

.admin-interaction-tabs {
    padding: 8px 20px 0;
    border-bottom: 1px solid var(--admin-border);
}

.admin-tab-badge {
    margin-left: 6px;
    padding: 1px 6px;
    border-radius: 999px;
    background: var(--admin-soft);
    color: var(--admin-secondary);
    font-size: 11px;
    font-weight: 600;
}

.admin-interaction-toolbar {
    padding: 16px 20px;
}

.article-link {
    display: block;
    max-width: 240px;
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

.article-link:hover {
    text-decoration: underline;
}

.admin-interaction-user {
    display: flex;
    align-items: center;
    gap: 10px;
    min-width: 0;
}

.admin-interaction-avatar {
    width: 30px;
    height: 30px;
    flex: none;
    background: var(--admin-accent-soft);
    color: var(--admin-accent);
    font-size: 12px;
    font-weight: 600;
}

.admin-interaction-nick {
    font-size: 13px;
    font-weight: 500;
    color: var(--admin-text);
    max-width: 140px;
}

.admin-interaction-email {
    font-size: 11px;
    color: var(--admin-muted);
    max-width: 140px;
}

.admin-interaction-comment {
    max-width: 280px;
}

@media (max-width: 639px) {
    .admin-interaction-metrics {
        grid-template-columns: 1fr;
    }

    .admin-interaction-tabs {
        padding: 8px 14px 0;
    }

    .admin-interaction-toolbar {
        padding: 14px;
    }
}

/* 创作者中心互动视图样式 */
.creator-interactions {
    display: flex;
    height: 100%;
    min-height: 0;
    flex-direction: column;
    gap: 16px;
    container-type: inline-size;
}

.interaction-metrics {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    flex-shrink: 0;
    gap: 12px;
}

.metric-panel {
    --be-card-inset: 14px;
    border-radius: 12px;
    background: var(--beui-card);
}

.metric-content {
    display: grid;
    gap: 6px;
}

.metric-heading,
.metric-recent {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 2px 6px;
    color: var(--beui-muted-foreground);
    font-size: 12px;
}

.metric-heading { justify-content: space-between; }

.metric-value {
    font-size: 26px;
    font-weight: 650;
    line-height: 1.15;
    font-variant-numeric: tabular-nums;
    overflow-wrap: anywhere;
}

.metric-recent > :last-child {
    color: var(--beui-accent-text);
    font-variant-numeric: tabular-nums;
    overflow-wrap: anywhere;
}

.interaction-history {
    min-height: 0;
    flex: 1;
    gap: 0;
    padding: 0;
    border-radius: 12px;
}

.interaction-filter-panel {
    flex-shrink: 0;
    padding: 12px 16px;
    border-bottom: 1px solid var(--beui-border);
}

.interaction-filter-panel .creator-list-actions { margin-inline-start: auto; }

.interaction-list {
    min-height: 0;
    flex: 1;
    padding: 4px 8px;
    overflow-y: auto;
    overscroll-behavior: contain;
    scrollbar-gutter: stable;
}

.interaction-item {
    padding: 12px 8px;
    border-bottom: 1px solid var(--beui-border);
}

.interaction-item:last-child { border-bottom: 0; }

.interaction-record {
    display: grid;
    grid-template-columns: auto minmax(0, 1fr);
    align-items: start;
    gap: 10px;
}

.interaction-avatar { margin-top: 1px; }

.interaction-record-body { display: grid; gap: 6px; }

.interaction-item-header,
.interaction-item-meta {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 4px 10px;
}

.interaction-item-header { justify-content: space-between; }

.interaction-user {
    min-width: 0;
    font-size: 14px;
    font-weight: 600;
    overflow-wrap: anywhere;
}

.interaction-item-meta {
    color: var(--beui-muted-foreground);
    font-size: 12px;
    font-variant-numeric: tabular-nums;
}

.interaction-status {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 2px 6px;
    border-radius: 999px;
    background: var(--beui-muted);
    white-space: nowrap;
}

.interaction-status.success { color: var(--beui-accent-text); }
.interaction-status.warning { color: var(--beui-warning-text); }

.interaction-comment {
    font-size: 14px;
    line-height: 1.6;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}

.interaction-article-title {
    display: inline-flex;
    width: fit-content;
    min-width: 0;
    max-width: 100%;
    align-items: flex-start;
    gap: 6px;
    color: var(--beui-muted-foreground);
    font-size: 13px;
    overflow-wrap: anywhere;
    transition: color 150ms ease;
}

.interaction-article-title svg { flex-shrink: 0; margin-top: 3px; }
.interaction-article-title:is(:hover, :focus-visible) { color: var(--beui-accent-text); }

.interaction-empty {
    display: grid;
    min-height: 100%;
    place-content: center;
    justify-items: center;
    gap: 10px;
    padding: 24px 12px;
    color: var(--beui-muted-foreground);
    font-size: 14px;
    text-align: center;
}

.interaction-history .interaction-pagination {
    flex-shrink: 0;
    padding: 10px 16px;
}

@container (max-width: 600px) {
    .interaction-metrics { gap: 8px; }
    .interaction-metrics .metric-panel { --be-card-inset: 10px; }
    .metric-value { font-size: 21px; }
    .interaction-filter-panel,
    .interaction-history .interaction-pagination { padding-inline: 12px; }
}

@container (max-width: 440px) {
    .interaction-filter-panel .creator-filter-date { flex: 1 1 200px; }
    .interaction-item-header { align-items: flex-start; }
}
</style>
