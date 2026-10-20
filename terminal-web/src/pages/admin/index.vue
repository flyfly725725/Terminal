<template>
    <main class="admin-dashboard">
        <div class="dashboard-metrics">
            <router-link v-for="metric in metrics" :key="metric.key" :to="metric.path" class="metric-card">
                <span class="metric-icon" :class="metric.key"><component :is="metric.icon" /></span>
                <div><span class="metric-label">{{ metric.label }}</span>
                    <CountTo :value="statistics[metric.key] || 0" customClass="metric-value" />
                </div>
                <el-icon class="metric-arrow"><ArrowRight /></el-icon>
            </router-link>
        </div>
        <div v-if="loadFailed" class="dashboard-retry">
            部分数据暂未加载成功。<el-button link type="primary" @click="loadDashboardData(true)">重新加载</el-button>
        </div>
        <div class="dashboard-charts" v-loading="loading">
            <div class="dashboard-column">
                <section class="admin-panel">
                    <div class="admin-panel-heading"><h2>访问趋势</h2><span class="admin-period-chip">最近一周 · PV</span></div>
                    <ArticlePVLineChat :value="articlePVInfo" />
                </section>
                <section class="admin-panel">
                    <div class="admin-panel-heading"><h2>创作日历</h2><span class="admin-period-chip">文章发布记录</span></div>
                    <ArticlePublishCalendar :value="articlePublishInfo" :months="6" />
                </section>
            </div>
            <div class="dashboard-column">
                <section class="admin-panel">
                    <div class="admin-panel-heading"><h2>内容分类</h2><router-link to="/admin/category/list">管理分类</router-link></div>
                    <CategoryDistributionPieChart :value="categoryDistributionInfo" />
                </section>
                <section class="admin-panel">
                    <div class="admin-panel-heading"><h2>热门标签</h2><span class="admin-period-chip">TOP 5</span></div>
                    <TagDistributionBarChart :value="tagDistributionInfo" />
                </section>
            </div>
        </div>
        <section class="admin-panel recent-panel">
            <div class="admin-panel-heading"><h2>最近文章</h2>
                <div class="recent-actions">
                    <router-link to="/admin/article/list">查看全部 →</router-link>
                    <el-button type="primary" :icon="EditPen" @click="articleEditorRef?.openCreate()">写文章</el-button>
                </div>
            </div>
            <el-table :data="recentArticles" v-loading="loading">
                <el-table-column label="文章标题" min-width="230">
                    <template #default="{ row }"><router-link class="recent-title"
                        :to="{ path: '/article/' + row.id, query: { preview: '1' } }">{{ row.title }}</router-link></template>
                </el-table-column>
                <el-table-column label="状态" width="100"><template #default="{ row }">
                    <el-tag :type="row.isPublish ? 'success' : 'warning'" size="small">
                        {{ row.isPublish ? '已发布' : '草稿' }}</el-tag>
                </template></el-table-column>
                <el-table-column prop="createTime" label="创建时间" min-width="170" />
                <el-table-column label="操作" width="80"><template #default="{ row }">
                    <el-button type="primary" link @click="articleEditorRef?.openEdit(row.id)">编辑</el-button>
                </template></el-table-column>
            </el-table>
        </section>
        <ArticleEditorDialog ref="articleEditorRef" scope="admin" @saved="loadDashboardData(true)" />
    </main>
</template>

<script setup>
import { defineAsyncComponent, onActivated, onScopeDispose, reactive, ref } from 'vue'
import { ArrowRight, Collection, Document, EditPen, Memo, PriceTag, View } from '@element-plus/icons-vue'
import { getBaseStatisticsInfo, getPublishArticleStatisticsInfo, getArticlePVStatisticsInfo,
    getCategoryDistributionInfo, getTagDistributionInfo } from '@/api/admin/dashboard'
import { getMemoryPageList } from '@/api/admin/memory'
import { getArticlePageList } from '@/api/admin/article'
import CountTo from '@/components/CountTo.vue'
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
let lastLoadedAt = 0
let disposed = false
const metrics = [
    { key: 'articleTotalCount', label: '文章总数', icon: Document, path: '/admin/article/list' },
    { key: 'categoryTotalCount', label: '内容分类', icon: Collection, path: '/admin/category/list' },
    { key: 'tagTotalCount', label: '标签总数', icon: PriceTag, path: '/admin/tag/list' },
    { key: 'memoryTotalCount', label: '碎记总数', icon: Memo, path: '/admin/memory/list' },
    { key: 'pvTotalCount', label: '累计浏览', icon: View, path: '/admin/monitor/traffic' }
]

/**
 * 独立加载各项真实统计，保留成功结果，并在返回仪表盘时复用一分钟缓存。
 */
async function loadDashboardData(force = false) {
    if (loading.value || (!force && Date.now() - lastLoadedAt < 60000)) return
    loading.value = true
    const results = await Promise.allSettled([
        getBaseStatisticsInfo(), getPublishArticleStatisticsInfo(), getArticlePVStatisticsInfo(),
        getCategoryDistributionInfo(), getTagDistributionInfo(),
        getMemoryPageList({ current: 1, size: 1 }), getArticlePageList({ current: 1, size: 4 })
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
    if (!loadFailed.value) lastLoadedAt = Date.now()
    loading.value = false
}

onActivated(() => { loadDashboardData() })
onScopeDispose(() => { disposed = true })
</script>

<style scoped>
.dashboard-metrics { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 16px; margin-bottom: 24px; }
.metric-card { display: flex; align-items: center; gap: 14px; padding: 22px 18px;
    border: 1px solid var(--admin-border); border-radius: 10px; background: var(--admin-surface); }
.metric-card:hover { border-color: var(--admin-accent); }
.metric-icon { display: grid; flex: none; width: 42px; height: 42px; place-items: center;
    border-radius: 10px; background: var(--admin-accent-soft); color: var(--admin-accent); }
.metric-icon svg { width: 21px; height: 21px; }
.metric-label { display: block; margin-bottom: 7px; font-size: 12px; color: var(--admin-secondary); }
:deep(.metric-value) { display: block; font-size: 27px; line-height: 1.1; font-weight: 650; color: var(--admin-text); }
.metric-arrow { margin-left: auto; font-size: 13px; color: var(--admin-muted); }
.dashboard-charts { display: grid; grid-template-columns: minmax(0, 1.65fr) minmax(0, 1fr); gap: 20px; }
.dashboard-column { display: flex; flex-direction: column; gap: 20px; min-width: 0; }
.dashboard-column > section { flex: 1; min-width: 0; overflow: hidden; }
.admin-panel-heading a { color: var(--admin-accent); font-size: 12px; }
.recent-panel { margin-top: 20px; }
.recent-actions { display: flex; align-items: center; gap: 16px; }
.recent-title { color: var(--admin-text); font-weight: 500; }
.recent-title:hover { color: var(--admin-accent); }
.dashboard-retry { margin-bottom: 16px; color: var(--admin-secondary); font-size: 13px; }
@media (max-width: 1280px) {
    .dashboard-metrics { gap: 10px; }
    .metric-card { padding: 18px 12px; gap: 10px; }
    .metric-arrow { display: none; }
}
@media (max-width: 1100px) {
    .dashboard-charts { grid-template-columns: minmax(0, 1fr); }
    .dashboard-metrics { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
@media (max-width: 600px) {
    .dashboard-metrics { grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .metric-card { padding: 18px 12px; }
    :deep(.metric-value) { font-size: 24px; }
}
</style>
