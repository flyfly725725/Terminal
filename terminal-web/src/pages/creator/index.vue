<template>
    <div class="creator-dashboard">
        <div class="dashboard-heading">
            <h1 class="text-2xl font-bold text-gray-900 dark:text-white">数据看板</h1>
        </div>

        <div class="dashboard-stats">
            <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
                    @click="router.push('/creator/article/list')">
                <span class="stat-icon"><FileText :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">文章</span>
                    <span class="stat-number">
                        <strong class="stat-value">{{ stats.articleCount }}</strong><span class="stat-unit">篇</span>
                    </span>
                </span>
            </button>
            <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
                    @click="router.push('/creator/wiki/list')">
                <span class="stat-icon"><BookOpen :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">知识库</span>
                    <span class="stat-number">
                        <strong class="stat-value">{{ stats.wikiCount }}</strong><span class="stat-unit">个</span>
                    </span>
                </span>
            </button>
            <button type="button" class="dashboard-stat text-left" :disabled="!frontendUserStore.isCreator"
                    @click="router.push('/creator/memory/list')">
                <span class="stat-icon"><NotebookPen :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">碎记</span>
                    <span class="stat-number">
                        <strong class="stat-value">{{ stats.memoryCount }}</strong><span class="stat-unit">条</span>
                    </span>
                </span>
            </button>
            <div class="dashboard-stat">
                <span class="stat-icon"><Eye :size="18" aria-hidden="true" /></span>
                <span class="stat-content">
                    <span class="stat-label">浏览量</span>
                    <span class="stat-number">
                        <strong class="stat-value">{{ stats.viewCount }}</strong><span class="stat-unit">次</span>
                    </span>
                </span>
            </div>
        </div>

        <section v-if="frontendUserStore.isCreator" class="dashboard-actions">
            <h2 class="text-lg font-semibold text-gray-900 dark:text-white mb-4">快捷操作</h2>
            <div class="dashboard-action-list">
                <router-link to="/" class="action-button">
                    <Home :size="28" aria-hidden="true" /><span>首页</span>
                </router-link>
                <button type="button" class="action-button" @click="articleEditorRef?.openCreate()">
                    <Plus :size="28" aria-hidden="true" /><span>写文章</span>
                </button>
                <button type="button" class="action-button" @click="memoryEditorRef?.openCreate()">
                    <NotebookPen :size="28" aria-hidden="true" /><span>写碎记</span>
                </button>
                <router-link to="/creator/wiki/list" class="action-button">
                    <BookOpen :size="28" aria-hidden="true" /><span>新建知识库</span>
                </router-link>
            </div>
        </section>

        <section class="dashboard-calendar">
            <div class="flex items-center justify-between gap-3 flex-wrap mb-3">
                <h2 class="dashboard-section-title">近一年文章发布</h2>
                <div class="calendar-legend" aria-label="颜色越深，发布文章越多">
                    <span>少</span>
                    <i v-for="level in 5" :key="level" :class="`legend-level-${level}`"></i>
                    <span>多</span>
                </div>
            </div>
            <ArticlePublishCalendar :value="stats.publishCalendar" :months="12" />
        </section>

        <section class="dashboard-pv">
            <h2 class="dashboard-section-title mb-3">近一周文章访问 PV</h2>
            <ArticlePVLineChat :value="stats.pvStatistics" />
        </section>
    </div>

    <ArticleEditorDialog v-if="frontendUserStore.isCreator" ref="articleEditorRef" scope="creator"
            @saved="refreshStatistics" />
    <MemoryEditorDialog v-if="frontendUserStore.isCreator" ref="memoryEditorRef" scope="creator"
            @saved="refreshStatistics" />
</template>

<script setup>
import { defineAsyncComponent, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { BookOpen, Eye, FileText, Home, NotebookPen, Plus } from 'lucide-vue-next'
import { format, subDays } from 'date-fns'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { getCreatorStatistics } from '@/api/creator/dashboard'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'
import MemoryEditorDialog from '@/components/MemoryEditorDialog.vue'

const ArticlePublishCalendar = defineAsyncComponent(() => import('@/components/ArticlePublishCalendar.vue'))
const ArticlePVLineChat = defineAsyncComponent(() => import('@/components/ArticlePVLineChat.vue'))
const frontendUserStore = useFrontendUserStore()
const router = useRouter()
const articleEditorRef = ref(null)
const memoryEditorRef = ref(null)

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
 * 读取当前创作者的内容统计，文章或碎记保存后同步刷新看板。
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
.creator-dashboard {
    --dashboard-border: #e7ece9;
    --dashboard-surface: #f8faf9;
    --dashboard-hover: #eff7f2;
    --dashboard-text: #1f2923;
    --dashboard-muted: #738078;
    display: flex;
    flex-direction: column;
    gap: 22px;
    container-type: inline-size;
}
.dashboard-heading { padding-bottom: 18px; border-bottom: 1px solid var(--dashboard-border); }
.dashboard-stats {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    overflow: hidden;
    border: 1px solid var(--dashboard-border);
    border-radius: 8px;
    background: var(--dashboard-surface);
}
.dashboard-stat {
    display: flex;
    min-width: 0;
    min-height: 84px;
    align-items: center;
    gap: 12px;
    padding: 14px 18px;
    border: 0;
    border-right: 1px solid var(--dashboard-border);
    background: transparent;
    color: var(--dashboard-text);
    text-decoration: none;
    transition: background-color 150ms ease;
}
.dashboard-stat:nth-child(2n) { border-right: 0; }
.dashboard-stat:nth-child(n + 3) { border-top: 1px solid var(--dashboard-border); }
button.dashboard-stat:not(:disabled) { cursor: pointer; }
button.dashboard-stat:not(:disabled):hover { background: var(--dashboard-hover); }
.stat-icon {
    display: flex;
    width: 32px;
    height: 32px;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    border: 1px solid var(--dashboard-border);
    border-radius: 7px;
    background: var(--el-bg-color, #fff);
    color: var(--dashboard-muted);
}
.stat-content { display: flex; min-width: 0; flex-direction: column; gap: 3px; }
.stat-label { color: var(--dashboard-muted); font-size: 12px; line-height: 1.5; }
.stat-number { display: flex; min-width: 0; align-items: baseline; flex-wrap: wrap; column-gap: 5px; }
.stat-value {
    min-width: 0;
    color: var(--dashboard-text);
    font-size: 22px;
    font-weight: 600;
    font-variant-numeric: tabular-nums;
    line-height: 1.25;
    overflow-wrap: anywhere;
}
.stat-unit { color: var(--dashboard-muted); font-size: 11px; }
.dashboard-section-title { color: var(--dashboard-text); font-size: 14px; font-weight: 600; line-height: 1.5; }
.dashboard-calendar { padding-bottom: 20px; border-bottom: 1px solid var(--dashboard-border); }
.dashboard-pv { padding-bottom: 24px; }
.calendar-legend { display: flex; align-items: center; gap: 4px; color: #9ca3af; font-size: 11px; }
.calendar-legend i { width: 12px; height: 12px; border-radius: 2px; }
.legend-level-1 { background: #ebedf0; }
.legend-level-2 { background: #9be9a8; }
.legend-level-3 { background: #40c463; }
.legend-level-4 { background: #30a14e; }
.legend-level-5 { background: #216e39; }
.dashboard-actions {
    padding-bottom: 28px;
    border-bottom: 1px solid var(--dashboard-border);
}
.dashboard-action-list { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; }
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
    background: transparent;
    color: #6b7280;
    font-size: 14px;
    text-decoration: none;
    transition: border-color 150ms ease, background-color 150ms ease;
}
.action-button:hover { border-color: #10b981; background: #ecfdf5; }
button.dashboard-stat:focus-visible, .action-button:focus-visible {
    outline: 2px solid #10b981;
    outline-offset: -3px;
}
:global(.dark .creator-dashboard) {
    --dashboard-border: #2b342f;
    --dashboard-surface: #1b211e;
    --dashboard-hover: #22372b;
    --dashboard-text: #e5ece7;
    --dashboard-muted: #a1ada5;
}
:global(.dark .legend-level-1) { background: #26312b; }
:global(.dark .legend-level-2) { background: #1b5f45; }
:global(.dark .legend-level-3) { background: #21845a; }
:global(.dark .legend-level-4) { background: #31a56b; }
:global(.dark .legend-level-5) { background: #6ee7a8; }
:global(.dark .action-button) { border-color: #374151; color: #9ca3af; }
:global(.dark .action-button:hover) { border-color: #10b981; background: #123428; }
@media (min-width: 768px) {
    .dashboard-action-list { grid-template-columns: repeat(4, minmax(0, 1fr)); }
}
@container (min-width: 640px) {
    .dashboard-stats { grid-template-columns: repeat(4, minmax(0, 1fr)); }
    .dashboard-stat:nth-child(n) { border-top: 0; border-right: 1px solid var(--dashboard-border); }
    .dashboard-stat:last-child { border-right: 0; }
}
@container (max-width: 520px) {
    .dashboard-stat { min-height: 78px; gap: 10px; padding: 12px; }
    .stat-icon { width: 28px; height: 28px; }
}
</style>
