<template>
  <main class="admin-dashboard container p-4">
    <section class="dashboard-stats" aria-label="博客统计">
      <article class="dashboard-stat-card">
        <AdminDashboardIcon name="article" class="dashboard-stat-svg" />
        <div class="ml-5"><h2>文章</h2><CountTo :value="Number(statistics.articleTotalCount || 0)" custom-class="font-bold text-2xl" /></div>
      </article>
      <article class="dashboard-stat-card">
        <AdminDashboardIcon name="category" class="dashboard-stat-svg" />
        <div class="ml-5"><h2>分类</h2><CountTo :value="Number(statistics.categoryTotalCount || 0)" custom-class="font-bold text-2xl" /></div>
      </article>
      <article class="dashboard-stat-card">
        <AdminDashboardIcon name="tag" class="dashboard-stat-svg" />
        <div class="ml-5"><h2>标签</h2><CountTo :value="Number(statistics.tagTotalCount || 0)" custom-class="font-bold text-2xl" /></div>
      </article>
      <article class="dashboard-stat-card">
        <AdminDashboardIcon name="views" class="dashboard-stat-svg" />
        <div class="ml-5"><h2>总浏览量</h2><CountTo :value="Number(statistics.pvTotalCount || 0)" custom-class="font-bold text-2xl" /></div>
      </article>
    </section>

    <section class="dashboard-chart-grid" aria-label="数据图表">
      <article class="dashboard-card">
        <h2 class="dashboard-card-title"><AdminDashboardIcon name="calendar" class="dashboard-card-svg" />近半年文章发布热点图</h2>
        <ArticlePublishCalendar :value="articlePublishInfo" />
      </article>
      <article class="dashboard-card">
        <h2 class="dashboard-card-title"><AdminDashboardIcon name="trend" class="dashboard-card-svg" />近一周 PV 访问量</h2>
        <ArticlePVLineChat :value="articlePVInfo" />
      </article>
      <article class="dashboard-card">
        <h2 class="dashboard-card-title"><AdminDashboardIcon name="pie" class="dashboard-card-svg" />分类统计图</h2>
        <CategoryDistributionPieChart :value="categoryDistributionInfo" />
      </article>
      <article class="dashboard-card">
        <h2 class="dashboard-card-title"><AdminDashboardIcon name="bar" class="dashboard-card-svg" />标签统计图TOP-5</h2>
        <TagDistributionBarChart :value="tagDistributionInfo" />
      </article>
    </section>
  </main>
</template>

<script setup lang="ts">
import ArticlePublishCalendar from '~/components/charts/ArticlePublishCalendar.vue'
import ArticlePVLineChat from '~/components/charts/ArticlePVLineChat.vue'
import CategoryDistributionPieChart from '~/components/charts/CategoryDistributionPieChart.vue'
import TagDistributionBarChart from '~/components/charts/TagDistributionBarChart.vue'
import {
  getArticlePVStatisticsInfo,
  getBaseStatisticsInfo,
  getCategoryDistributionInfo,
  getPublishArticleStatisticsInfo,
  getTagDistributionInfo
} from '~/composables/useAdminDashboard'

definePageMeta({
  layout: 'admin',
  middleware: 'auth'
})

useSeoMeta({ title: '仪表盘', robots: 'noindex, nofollow' })

const statistics = ref<any>({
  articleTotalCount: 0,
  categoryTotalCount: 0,
  tagTotalCount: 0,
  pvTotalCount: 0
})
const articlePublishInfo = ref<Record<string, number>>({})
const articlePVInfo = ref<{ pvDates: string[]; pvCounts: number[] }>({ pvDates: [], pvCounts: [] })
const categoryDistributionInfo = ref<any[]>([])
const tagDistributionInfo = ref<{ name: string[]; count: number[] }>({ name: [], count: [] })

const loadDashboardData = async () => {
  const [baseRes, publishRes, pvRes, categoryRes, tagRes] = await Promise.allSettled([
    getBaseStatisticsInfo(),
    getPublishArticleStatisticsInfo(),
    getArticlePVStatisticsInfo(),
    getCategoryDistributionInfo(),
    getTagDistributionInfo()
  ])

  if (baseRes.status === 'fulfilled' && (baseRes.value as any)?.success) statistics.value = (baseRes.value as any).data || statistics.value
  if (publishRes.status === 'fulfilled' && (publishRes.value as any)?.success) articlePublishInfo.value = (publishRes.value as any).data || {}
  if (pvRes.status === 'fulfilled' && (pvRes.value as any)?.success) articlePVInfo.value = (pvRes.value as any).data || { pvDates: [], pvCounts: [] }
  if (categoryRes.status === 'fulfilled' && (categoryRes.value as any)?.success) categoryDistributionInfo.value = (categoryRes.value as any).data || []
  if (tagRes.status === 'fulfilled' && (tagRes.value as any)?.success) tagDistributionInfo.value = (tagRes.value as any).data || { name: [], count: [] }
}

onMounted(loadDashboardData)
</script>

<style scoped>
.admin-dashboard {
  padding: 16px;
}

.dashboard-stats,
.dashboard-chart-grid {
  display: grid;
  gap: 28px;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.dashboard-chart-grid {
  margin-top: 28px;
}

.dashboard-stat-card,
.dashboard-card {
  min-width: 0;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.dashboard-stat-card {
  display: flex;
  height: 100%;
  align-items: center;
  gap: 20px;
  padding: 28px 20px;
}

.dashboard-stat-svg {
  display: block;
  width: 40px;
  height: 40px;
  flex: 0 0 40px;
}

.dashboard-stat-card h2 {
  margin: 0 0 4px;
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
}

.dashboard-stat-card strong {
  color: #111827;
  font-size: 24px;
  font-weight: 700;
  line-height: 1.2;
}

.dashboard-card {
  grid-column: span 2;
  min-height: 300px;
  padding: 28px 20px;
}

.dashboard-card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 8px;
  color: #374151;
  font-size: 16px;
  font-weight: 700;
}

.dashboard-card-svg {
  display: block;
  width: 20px;
  height: 20px;
  flex: 0 0 20px;
}

.dashboard-card:first-child .dashboard-card-title { color: #111827; }

:global(.dark) .dashboard-stat-card,
:global(.dark) .dashboard-card {
  border-color: #374151;
  background: #1f2937;
}

:global(.dark) .dashboard-stat-card h2,
:global(.dark) .dashboard-card-title {
  color: #f9fafb;
}

:global(.dark) .dashboard-stat-card strong {
  color: #fff;
}

@media (max-width: 767px) {
  .admin-dashboard { padding: 16px; }
  .dashboard-stats,
  .dashboard-chart-grid { grid-template-columns: minmax(0, 1fr); gap: 16px; }
  .dashboard-card { grid-column: span 1; }
}
</style>
