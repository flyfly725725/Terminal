<template>
    <main class="admin-dashboard">
        <div class="dashboard-metrics">
            <TiltCard v-for="metric in metrics" :key="metric.key" :max-tilt="4" :scale="1.01" class="metric-tilt">
                <router-link :to="metric.path" class="metric-card">
                    <div class="metric-header">
                        <span class="metric-label">{{ metric.label }}</span>
                        <ArrowRight :size="14" class="metric-arrow" aria-hidden="true" />
                    </div>
                    <NumberTicker :value="statistics[metric.key] || 0" class="metric-value" />
                </router-link>
            </TiltCard>
        </div>

        <div v-if="loadFailed" class="dashboard-retry">
            <span>部分数据暂未加载成功。</span>
            <button type="button" class="admin-link-btn" @click="loadDashboardData(true)">重新加载</button>
        </div>

        <div class="dashboard-charts">
            <div v-if="loading && !hasLoadedOnce" class="dashboard-loading-overlay" role="status" aria-label="加载统计数据">
                <Loader variant="comet" :size="24" />
            </div>
            <div class="dashboard-column">
                <section class="admin-panel dashboard-chart-panel">
                    <div class="admin-panel-heading">
                        <h2>访问趋势</h2>
                        <span class="admin-period-chip">最近一周 · PV</span>
                    </div>
                    <div class="dashboard-chart-body">
                        <ArticlePVLineChat :value="articlePVInfo" :height="210" beui />
                    </div>
                </section>
                <section class="admin-panel dashboard-chart-panel">
                    <div class="admin-panel-heading">
                        <h2>创作日历</h2>
                        <span class="admin-period-chip">文章发布记录</span>
                    </div>
                    <div class="dashboard-chart-body">
                        <ArticlePublishCalendar :value="articlePublishInfo" :months="6" />
                    </div>
                </section>
            </div>
            <div class="dashboard-column">
                <section class="admin-panel dashboard-chart-panel">
                    <div class="admin-panel-heading">
                        <h2>内容分类</h2>
                        <router-link to="/admin/category/list">管理分类</router-link>
                    </div>
                    <div class="dashboard-chart-body">
                        <CategoryDistributionPieChart :value="categoryDistributionInfo" />
                    </div>
                </section>
                <section class="admin-panel dashboard-chart-panel">
                    <div class="admin-panel-heading">
                        <h2>热门标签</h2>
                        <span class="admin-period-chip">TOP 5</span>
                    </div>
                    <div class="dashboard-chart-body">
                        <TagDistributionBarChart :value="tagDistributionInfo" />
                    </div>
                </section>
            </div>
        </div>

        <section class="admin-panel recent-panel">
            <div class="admin-panel-heading recent-heading">
                <h2>最近文章</h2>
                <div class="recent-actions">
                    <router-link to="/admin/article/list">查看全部 →</router-link>
                    <ButtonBase size="sm" @click="articleEditorRef?.openCreate()">
                        <PenLine :size="14" aria-hidden="true" />
                        写文章
                    </ButtonBase>
                </div>
            </div>
            <div class="recent-table-wrap">
                <div v-if="loading && !recentArticles.length" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="20" />
                </div>
                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>文章标题</th>
                            <th style="width: 100px;">状态</th>
                            <th style="width: 180px;">创建时间</th>
                            <th class="is-right" style="width: 90px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in recentArticles" :key="row.id">
                            <td>
                                <router-link class="recent-title"
                                             :to="{ path: '/article/' + row.id, query: { preview: '1' } }">
                                    {{ row.title }}
                                </router-link>
                            </td>
                            <td>
                                <span class="admin-badge"
                                      :class="row.isPublish ? 'admin-badge--success' : 'admin-badge--warning'">
                                    {{ row.isPublish ? '已发布' : '草稿' }}
                                </span>
                            </td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="编辑文章" title="编辑文章"
                                                    @click="articleEditorRef?.openEdit(row.id)">
                                            <Pencil :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!loading && !recentArticles.length">
                            <td colspan="4" class="admin-table-empty">暂无文章</td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </section>

        <ArticleEditorDialog ref="articleEditorRef" scope="admin" beui @saved="loadDashboardData(true)" />
    </main>
</template>

<script setup>
import { defineAsyncComponent, onActivated, onScopeDispose, reactive, ref } from 'vue'
import { ButtonBase, ClickBurst, Loader, NumberTicker, TiltCard } from 'beui-vue'
import { ArrowRight, PenLine, Pencil } from 'lucide-vue-next'
import {
    getArticlePVStatisticsInfo, getBaseStatisticsInfo, getCategoryDistributionInfo,
    getPublishArticleStatisticsInfo, getTagDistributionInfo
} from '@/api/admin/dashboard'
import { getMemoryPageList } from '@/api/admin/memory'
import { getArticlePageList } from '@/api/admin/article'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'

defineOptions({ name: 'AdminIndex' })

const ArticlePublishCalendar = defineAsyncComponent(() => import('@/components/ArticlePublishCalendar.vue'))
const ArticlePVLineChat = defineAsyncComponent(() => import('@/components/ArticlePVLineChat.vue'))
const CategoryDistributionPieChart = defineAsyncComponent(() => import('@/components/CategoryDistributionPieChart.vue'))
const TagDistributionBarChart = defineAsyncComponent(() => import('@/components/TagDistributionBarChart.vue'))

const articleEditorRef = ref(null)
const statistics = reactive({})
const articlePublishInfo = ref({})
const articlePVInfo = ref({})
const categoryDistributionInfo = ref([])
const tagDistributionInfo = ref({})
const recentArticles = ref([])
const loading = ref(false)
const loadFailed = ref(false)
const hasLoadedOnce = ref(false)
let lastLoadedAt = 0
let disposed = false

const metrics = [
    { key: 'articleTotalCount', label: '文章总数', path: '/admin/article/list' },
    { key: 'categoryTotalCount', label: '内容分类', path: '/admin/category/list' },
    { key: 'tagTotalCount', label: '标签总数', path: '/admin/tag/list' },
    { key: 'memoryTotalCount', label: '碎记总数', path: '/admin/memory/list' },
    { key: 'pvTotalCount', label: '累计浏览', path: '/admin/monitor/traffic' }
]

/**
 * 独立加载各项真实统计，保留成功结果，并在返回仪表盘时复用一分钟缓存。
 */
async function loadDashboardData(force = false) {
    if (loading.value || (!force && Date.now() - lastLoadedAt < 60000)) return
    loading.value = true
    const results = await Promise.allSettled([
        getBaseStatisticsInfo(),
        getPublishArticleStatisticsInfo(),
        getArticlePVStatisticsInfo(),
        getCategoryDistributionInfo(),
        getTagDistributionInfo(),
        getMemoryPageList({ current: 1, size: 1 }),
        getArticlePageList({ current: 1, size: 4 })
    ])
    if (disposed) return
    const responses = results.map(result => result.status === 'fulfilled' ? result.value : null)
    const [base, publish, pv, category, tag, memory, articles] = responses
    if (base?.success) Object.assign(statistics, base.data)
    if (publish?.success) articlePublishInfo.value = publish.data || {}
    if (pv?.success) articlePVInfo.value = pv.data || {}
    if (category?.success) categoryDistributionInfo.value = category.data || []
    if (tag?.success) tagDistributionInfo.value = tag.data || {}
    if (memory?.success) statistics.memoryTotalCount = memory.total || 0
    if (articles?.success) recentArticles.value = articles.data || []
    loadFailed.value = responses.some(response => !response?.success)
    hasLoadedOnce.value = true
    if (!loadFailed.value) lastLoadedAt = Date.now()
    loading.value = false
}

onActivated(() => { loadDashboardData() })
onScopeDispose(() => { disposed = true })
</script>

<style scoped>
.dashboard-metrics {
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    gap: 14px;
    margin-bottom: 18px;
}

.metric-tilt {
    display: block;
    min-width: 0;
}

.metric-card {
    display: flex;
    flex-direction: column;
    gap: 10px;
    padding: 18px 20px;
    border: 1px solid var(--admin-border);
    border-radius: 12px;
    background: var(--admin-surface);
    text-decoration: none;
    transition: border-color 160ms ease, background-color 160ms ease;
}

@media (hover: hover) and (pointer: fine) {
    .metric-card:hover {
        border-color: var(--admin-accent);
    }

    .metric-card:hover .metric-arrow {
        color: var(--admin-accent);
        transform: translateX(2px);
    }
}

.metric-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
}

.metric-label {
    font-size: 12px;
    font-weight: 500;
    color: var(--admin-secondary);
}

.metric-arrow {
    color: var(--admin-muted);
    transition: color 160ms ease, transform 160ms ease;
}

.metric-value {
    display: block;
    font-size: 28px;
    line-height: 1.1;
    font-weight: 650;
    font-variant-numeric: tabular-nums;
    color: var(--admin-text);
}

.dashboard-charts {
    position: relative;
    display: grid;
    grid-template-columns: minmax(0, 1.65fr) minmax(0, 1fr);
    gap: 18px;
}

.dashboard-loading-overlay {
    position: absolute;
    inset: 0;
    z-index: 6;
    display: grid;
    place-items: center;
    border-radius: 10px;
    background: color-mix(in srgb, var(--admin-background) 70%, transparent);
    backdrop-filter: blur(2px);
}

.dashboard-column {
    display: flex;
    flex-direction: column;
    gap: 18px;
    min-width: 0;
}

.dashboard-column > section {
    flex: 1;
    min-width: 0;
}

.dashboard-chart-panel {
    overflow: visible;
}

.dashboard-chart-body {
    padding: 16px 22px 20px;
}

.admin-panel-heading a {
    color: var(--admin-accent);
    font-size: 12px;
    text-decoration: none;
}

.recent-panel {
    margin-top: 18px;
}

.recent-heading {
    padding-bottom: 14px;
}

.recent-actions {
    display: flex;
    align-items: center;
    gap: 14px;
}

.recent-table-wrap {
    position: relative;
    width: 100%;
    overflow-x: auto;
    border-top: 1px solid var(--admin-border);
}

.recent-title {
    color: var(--admin-text);
    font-weight: 500;
    text-decoration: none;
}

.recent-title:hover {
    color: var(--admin-accent);
}

.dashboard-retry {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 14px;
    color: var(--admin-secondary);
    font-size: 13px;
}

@media (max-width: 1280px) {
    .dashboard-metrics {
        gap: 10px;
    }

    .metric-card {
        padding: 16px 14px;
    }

    .metric-arrow {
        display: none;
    }
}

@media (max-width: 1100px) {
    .dashboard-charts {
        grid-template-columns: minmax(0, 1fr);
    }

    .dashboard-metrics {
        grid-template-columns: repeat(3, minmax(0, 1fr));
    }
}

@media (max-width: 600px) {
    .dashboard-metrics {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .metric-value {
        font-size: 24px;
    }
}
</style>
