<template>
  <div class="space-y-7">
    <div class="dashboard-heading">
      <h1 class="text-2xl font-bold text-gray-900 dark:text-white">数据看板</h1>
    </div>

    <div class="dashboard-stats grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
              @click="router.push('/creator/article/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="stat-icon bg-blue-50 dark:bg-blue-900/20 text-blue-500"><FileText :size="24" /></div>
          <span class="text-xs text-gray-400">文章</span>
        </div>
        <div class="stat-value">{{ stats.articleCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">篇文章</div>
      </button>
      <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
              @click="router.push('/creator/wiki/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="stat-icon bg-emerald-50 dark:bg-emerald-900/20 text-emerald-500"><BookOpen :size="24" /></div>
          <span class="text-xs text-gray-400">知识库</span>
        </div>
        <div class="stat-value">{{ stats.wikiCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">个知识库</div>
      </button>
      <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
              @click="router.push('/creator/memory/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="stat-icon bg-rose-50 dark:bg-rose-900/20 text-rose-500"><NotebookPen :size="24" /></div>
          <span class="text-xs text-gray-400">碎记</span>
        </div>
        <div class="stat-value">{{ stats.memoryCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">条碎记</div>
      </button>
      <div class="dashboard-stat">
        <div class="flex items-center justify-between mb-4">
          <div class="stat-icon bg-amber-50 dark:bg-amber-900/20 text-amber-500"><Eye :size="24" /></div>
          <span class="text-xs text-gray-400">浏览量</span>
        </div>
        <div class="stat-value">{{ stats.viewCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">次浏览</div>
      </div>
    </div>

    <section v-if="frontendUserStore.isCreator" class="dashboard-actions">
      <h2 class="text-lg font-semibold text-gray-900 dark:text-white mb-4">快捷操作</h2>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <button type="button" class="action-button" @click="articleEditorRef?.openCreate()">
          <Plus :size="28" /><span>写文章</span>
        </button>
        <router-link to="/creator/wiki/list" class="action-button">
          <BookOpen :size="28" /><span>新建知识库</span>
        </router-link>
        <router-link to="/creator/memory/list?action=write" class="action-button">
          <NotebookPen :size="28" /><span>写碎记</span>
        </router-link>
        <router-link to="/" class="action-button">
          <Eye :size="28" /><span>预览博客</span>
        </router-link>
      </div>
    </section>

    <section class="dashboard-calendar">
      <div class="flex items-center justify-between gap-3 flex-wrap mb-3">
        <h2 class="text-lg font-semibold text-gray-900 dark:text-white">近一年文章发布</h2>
        <div class="calendar-legend" aria-label="颜色越深，发布文章越多">
          <span>少</span>
          <i v-for="level in 5" :key="level" :class="`legend-level-${level}`"></i>
          <span>多</span>
        </div>
      </div>
      <ArticlePublishCalendar :value="stats.publishCalendar" :months="12" />
    </section>

    <section class="dashboard-pv">
      <h2 class="text-lg font-semibold text-gray-900 dark:text-white mb-3">近一周文章访问 PV</h2>
      <ArticlePVLineChat :value="stats.pvStatistics" />
    </section>
  </div>

  <ArticleEditorDialog v-if="frontendUserStore.isCreator" ref="articleEditorRef" scope="creator"
                       @saved="refreshStatistics" />
</template>

<script setup>
import { defineAsyncComponent, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { BookOpen, Eye, FileText, NotebookPen, Plus } from 'lucide-vue-next'
import { format, subDays } from 'date-fns'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { getCreatorStatistics } from '@/api/creator/dashboard'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'

const ArticlePublishCalendar = defineAsyncComponent(() => import('@/components/ArticlePublishCalendar.vue'))
const ArticlePVLineChat = defineAsyncComponent(() => import('@/components/ArticlePVLineChat.vue'))
const frontendUserStore = useFrontendUserStore()
const router = useRouter()
const articleEditorRef = ref(null)

/**
 * 为没有创作权限的用户生成最近七天的零值 PV 曲线。
 */
function createEmptyPVStatistics() {
  const today = new Date()
  return {
    pvDates: Array.from({ length: 7 }, (_, index) => format(subDays(today, 6 - index), 'MM-dd')),
    pvCounts: Array(7).fill(0)
  }
}

const stats = ref({
  articleCount: 0,
  wikiCount: 0,
  memoryCount: 0,
  viewCount: 0,
  publishCalendar: {},
  pvStatistics: createEmptyPVStatistics()
})

/**
 * 读取当前创作者的内容统计，文章保存后同步刷新看板。
 */
function refreshStatistics() {
  if (!frontendUserStore.isCreator) return
  getCreatorStatistics().then(res => {
    if (res.success && res.data) stats.value = res.data
  })
}

onMounted(refreshStatistics)
</script>

<style scoped>
.dashboard-heading { padding-bottom: 24px; border-bottom: 1px solid #eaeaea; }
.dashboard-stat {
  min-width: 0;
  padding: 8px 20px 8px 0;
  border-right: 1px solid #eaeaea;
  color: inherit;
  text-decoration: none;
}
.dashboard-stat:last-child { border-right: 0; }
.dashboard-stat:not(:disabled) { cursor: pointer; }
.dashboard-stat:not(:disabled):hover .stat-value { color: #047857; }
.stat-icon { display: flex; width: 48px; height: 48px; align-items: center; justify-content: center; border-radius: 6px; }
.stat-value { margin-bottom: 4px; color: #111827; font-size: 27px; font-weight: 700; }
.dashboard-calendar { padding-bottom: 24px; border-bottom: 1px solid #eaeaea; }
.dashboard-pv { padding-bottom: 24px; }
.calendar-legend { display: flex; align-items: center; gap: 4px; color: #9ca3af; font-size: 11px; }
.calendar-legend i { width: 12px; height: 12px; border-radius: 2px; }
.legend-level-1 { background: #ebedf0; }
.legend-level-2 { background: #9be9a8; }
.legend-level-3 { background: #40c463; }
.legend-level-4 { background: #30a14e; }
.legend-level-5 { background: #216e39; }
.dashboard-actions { padding-bottom: 28px; border-bottom: 1px solid #eaeaea; }
.action-button {
  display: flex;
  min-height: 112px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  color: #6b7280;
  font-size: 14px;
  text-decoration: none;
  transition: border-color 150ms ease, background-color 150ms ease;
}
.action-button:hover { border-color: #10b981; background: #ecfdf5; }
:global(.dark .dashboard-heading), :global(.dark .dashboard-stat),
:global(.dark .dashboard-calendar), :global(.dark .dashboard-actions) { border-color: #252525; }
:global(.dark .stat-value) { color: #fff; }
:global(.dark .legend-level-1) { background: #26312b; }
:global(.dark .legend-level-2) { background: #1b5f45; }
:global(.dark .legend-level-3) { background: #21845a; }
:global(.dark .legend-level-4) { background: #31a56b; }
:global(.dark .legend-level-5) { background: #6ee7a8; }
:global(.dark .action-button) { border-color: #374151; color: #9ca3af; }
:global(.dark .action-button:hover) { border-color: #10b981; background: #123428; }
@media (min-width: 640px) and (max-width: 1023px) {
  .dashboard-stat:nth-child(2) { border-right: 0; }
}
@media (max-width: 639px) {
  .dashboard-stat { padding: 12px 0; border-right: 0; border-bottom: 1px solid #eaeaea; }
  .dashboard-stat:last-child { border-bottom: 0; }
}
</style>
