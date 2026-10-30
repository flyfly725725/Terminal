<template>
  <div class="creator-article-page">
    <!-- 页面标题和操作栏 -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">文章管理</h1>
        <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">管理您发布的所有文章</p>
      </div>
      <button
        @click="showPublishDialog"
        class="inline-flex items-center gap-2 px-4 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors"
      >
        <PlusIcon :size="16" />
        写文章
      </button>
    </div>

    <!-- 搜索和筛选栏 -->
    <div class="article-filter-panel">
      <div class="article-filter-grid">
        <el-input
          v-model="searchTitle"
          placeholder="搜索文章标题"
          class="filter-control"
          @keyup.enter="searchArticles"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <div class="filter-actions">
          <el-button type="primary" :icon="Search" :loading="tableLoading" @click="searchArticles">查询</el-button>
          <el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button>
        </div>
      </div>
      <div class="article-status-tabs" role="tablist" aria-label="文章状态">
        <button
          v-for="option in statusOptions"
          :key="option.label"
          type="button"
          role="tab"
          :aria-selected="articleStatus === option.value"
          :class="{ active: articleStatus === option.value }"
          @click="selectStatus(option.value)"
        >
          {{ option.label }}
        </button>
      </div>
      <div class="article-source-filters" role="group" aria-label="文章来源">
        <span>文章来源</span>
        <button v-for="option in sourceOptions" :key="String(option.value)" type="button"
                :class="{ active: articleSourceType === option.value }"
                :aria-pressed="articleSourceType === option.value" @click="selectSourceType(option.value)">
          {{ option.label }}
        </button>
      </div>
    </div>

    <!-- 文章列表 -->
    <div ref="articleListRef" v-loading="tableLoading" class="creator-article-list">
      <article v-for="article in tableData" :key="article.id" class="article-item creator-article-item">
        <img v-if="article.cover" class="creator-article-cover" :src="article.cover" :alt="article.title + '封面'" />
        <div v-else class="creator-article-cover creator-article-cover-default" role="img" aria-label="暂无封面">
          <img :src="defaultCover" alt="" />
        </div>
        <div class="creator-article-content">
          <button type="button" class="creator-article-title" @click="goArticleDetail(article.id)">
            <span class="article-title">
              {{ article.title }}
            </span>
          </button>
          <div class="creator-article-stats">
            <span><Eye :size="14" aria-hidden="true" /> {{ article.readNum ?? 0 }}</span>
            <span><Heart :size="14" aria-hidden="true" /> {{ article.likeNum ?? 0 }}</span>
            <span><MessageCircle :size="14" aria-hidden="true" /> {{ article.commentNum ?? 0 }}</span>
          </div>
          <div class="article-meta creator-article-meta">
            <ArticleSourceInfo :source-type="article.sourceType" />
            <span v-if="article.createTime" class="article-date">{{ formatDate(article.createTime) }}</span>
            <span v-if="article.createTime" class="dot"></span>
            <span class="article-status" :class="article.isPublish ? 'published' : 'draft'">
              <CircleCheck v-if="article.isPublish" :size="14" aria-hidden="true" />
              <FilePenLine v-else :size="14" aria-hidden="true" />
              {{ article.isPublish ? '已发布' : '草稿' }}
            </span>
            <span v-if="article.isTop" class="dot"></span>
            <span v-if="article.isTop">置顶</span>
          </div>
        </div>
        <div class="creator-article-actions">
          <button type="button" @click="showUpdateDialog(article)" title="编辑文章">
            <Pencil :size="15" aria-hidden="true" />编辑
          </button>
          <button type="button" class="danger" @click="handleDelete(article)" title="删除文章">
            <Trash2 :size="15" aria-hidden="true" />删除
          </button>
        </div>
      </article>
      <div v-if="!tableLoading && tableData.length === 0" class="creator-article-empty">暂无符合条件的文章</div>
    </div>

    <!-- 分页固定在文章区下方 -->
    <div v-if="total > 0" class="creator-pagination">
      <span class="creator-pagination-total">共 {{ total }} 篇</span>
      <div class="creator-pagination-controls">
        <el-select v-model="size" aria-label="每页条数" class="creator-page-size" @change="handleSizeChange">
          <el-option :value="10" label="10 条/页" />
          <el-option :value="20" label="20 条/页" />
          <el-option :value="50" label="50 条/页" />
        </el-select>
        <button type="button" aria-label="上一页" :disabled="current <= 1" @click="goToPage(current - 1)">
          <ChevronLeft :size="17" />
        </button>
        <span class="creator-page-number">{{ current }} / {{ pageCount }}</span>
        <button type="button" aria-label="下一页" :disabled="current >= pageCount" @click="goToPage(current + 1)">
          <ChevronRight :size="17" />
        </button>
      </div>
    </div>

    <ArticleEditorDialog ref="articleEditorRef" scope="creator" @saved="loadArticles" />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import {
  ChevronLeft, ChevronRight, CircleCheck, Eye, FilePenLine,
  Heart, MessageCircle, Pencil, Plus as PlusIcon, Trash2
} from 'lucide-vue-next'
import defaultCover from '@/assets/noimage.png'
import { showMessage, showModel } from '@/composables/util'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import { ARTICLE_SOURCE_OPTIONS } from '@/composables/articleSource'
import {
  getCreatorArticlePageList,
  deleteCreatorArticle
} from '@/api/creator/article'

const router = useRouter()
const articleEditorRef = ref(null)

// 搜索相关
const searchTitle = ref('')
const articleStatus = ref(null)
const articleSourceType = ref(null)
const sourceOptions = [{ label: '全部', value: null }, ...ARTICLE_SOURCE_OPTIONS]
const statusOptions = [
  { label: '全部', value: null },
  { label: '已发布', value: 1 },
  { label: '草稿', value: 0 }
]

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const articleListRef = ref(null)
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
let listRequestId = 0

/**
 * 将文章创建时间转换为与前台列表一致的日期格式。
 */
function formatDate(value) {
  return String(value).slice(0, 10).replaceAll('-', '/')
}

// 加载文章列表
function loadArticles() {
  const requestId = ++listRequestId
  articleListRef.value?.scrollTo({ top: 0 })
  tableLoading.value = true
  getCreatorArticlePageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
    status: articleStatus.value,
    sourceType: articleSourceType.value
  }).then((res) => {
    if (requestId !== listRequestId) return
    if (res.success) {
      tableData.value = res.data || []
      current.value = res.current
      size.value = res.size
      total.value = res.total
      if (total.value > 0 && current.value > pageCount.value) {
        goToPage(pageCount.value)
      }
    }
  }).finally(() => {
    if (requestId === listRequestId) tableLoading.value = false
  })
}

function searchArticles() {
  current.value = 1
  loadArticles()
}

/**
 * 切换文章状态时保留已输入的标题条件并重新查询。
 */
function selectStatus(status) {
  articleStatus.value = status
  searchArticles()
}

/**
 * 切换文章来源时保留标题和发布状态条件，从第一页重新查询。
 */
function selectSourceType(sourceType) {
    articleSourceType.value = sourceType
    searchArticles()
}

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  articleStatus.value = null
  articleSourceType.value = null
  current.value = 1
  loadArticles()
}

/**
 * 在文章分页中切换到指定页并刷新列表。
 */
function goToPage(page) {
  if (page < 1 || page > pageCount.value || page === current.value) return
  current.value = page
  loadArticles()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  current.value = 1
  loadArticles()
}

/**
 * 从文章管理打开共享的新文章编辑器。
 */
const showPublishDialog = () => {
  articleEditorRef.value?.openCreate()
}

/**
 * 从文章管理打开共享的文章编辑器并加载详情。
 */
const showUpdateDialog = (row) => {
  articleEditorRef.value?.openEdit(row.id)
}

// 删除文章
const handleDelete = (row) => {
  showModel('是否确定要删除该文章？').then(() => {
    deleteCreatorArticle(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        loadArticles()
      }
    })
  })
}

// 预览文章
const goArticleDetail = (articleId) => {
  router.push({ path: '/article/' + articleId, query: { preview: '1' } })
}

// 初始加载
loadArticles()
</script>

<style scoped>
.article-source-filters { display: flex; flex-wrap: wrap; align-items: center; gap: 8px 16px;
    margin-top: 10px; color: var(--el-text-color-secondary); font-size: 12px; }
.article-source-filters button { min-height: 32px; padding: 0 4px; border: 0; background: transparent;
    color: inherit; cursor: pointer; }
.article-source-filters button.active { color: var(--el-color-primary); font-weight: 500; }
.creator-article-page {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  gap: 16px;
}
.article-filter-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 12px;
  align-items: center;
}
.article-filter-panel {
  padding-bottom: 0;
  border-bottom: 1px solid #eee;
  container-type: inline-size;
}
.filter-control { width: 100% !important; min-width: 0; }
.filter-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(76px, 1fr));
  gap: 8px;
  min-width: 0;
}
.filter-actions :deep(.el-button + .el-button) { margin-left: 0; }
.filter-actions :deep(.el-button) { min-width: 0; }
.article-status-tabs { display: flex; align-items: center; gap: 24px; margin-top: 15px; }
.article-status-tabs button {
  min-height: 42px;
  padding: 0 2px;
  border: 0;
  border-bottom: 2px solid transparent;
  background: transparent;
  color: #888;
  font-size: 13px;
  cursor: pointer;
}
.article-status-tabs button:hover,
.article-status-tabs button.active { color: #059669; }
.article-status-tabs button.active { border-bottom-color: #10b981; font-weight: 600; }
.article-status-tabs button:focus-visible { outline: 2px solid #10b981; outline-offset: 2px; }

.creator-article-list {
  min-height: 0;
  flex: 1;
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-gutter: stable;
  container-type: inline-size;
}
.creator-article-item {
  display: flex;
  min-height: 102px;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
}
.creator-article-item:last-of-type { border-bottom: 0; }
.creator-article-cover {
  width: 108px;
  height: 76px;
  flex: 0 0 108px;
  border-radius: 5px;
  background: #f1f5f9;
  object-fit: cover;
}
.creator-article-cover-default {
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  border: 1px solid #e0e9e3;
  background: #edf2ee;
}
.creator-article-cover-default img { width: 25px; height: 25px; object-fit: contain; }
.creator-article-content { min-width: 0; flex: 1; }
.creator-article-title {
  max-width: 100%;
  padding: 0;
  border: 0;
  background: transparent;
  text-align: left;
  cursor: pointer;
}
.creator-article-title .article-title { margin-bottom: 0; overflow-wrap: anywhere; }
.creator-article-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 16px;
  margin-top: 5px;
  color: #888;
  font-size: 12px;
}
.creator-article-stats span { display: inline-flex; align-items: center; gap: 4px; white-space: nowrap; }
.creator-article-meta { flex-wrap: wrap; gap: 8px; margin-top: 6px; }
.creator-article-meta .article-date { margin-bottom: 0; font-size: 12px; }
.article-status { display: inline-flex; align-items: center; gap: 4px; font-weight: 600; }
.article-status.published { color: #059669; }
.article-status.draft { color: #b45309; }
.creator-article-actions { display: flex; flex: 0 0 auto; align-self: flex-end; gap: 4px; margin-bottom: -8px; }
.creator-article-actions button {
  display: inline-flex;
  min-height: 40px;
  align-items: center;
  gap: 4px;
  padding: 0 6px;
  border: 0;
  border-radius: 4px;
  background: transparent;
  color: #777;
  font-size: 12px;
  cursor: pointer;
}
.creator-article-actions button:hover { background: #eef8f3; color: #059669; }
.creator-article-actions button.danger:hover { background: #fef2f2; color: #dc2626; }
.creator-article-empty { padding: 64px 0; color: #999; font-size: 14px; text-align: center; }
.creator-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 0 0;
  border-top: 1px solid #eee;
  color: #888;
  font-size: 12px;
}
.creator-pagination-controls { display: flex; align-items: center; gap: 8px; }
.creator-page-size { width: 106px; margin-right: 8px; }
.creator-pagination-controls button {
  display: flex;
  width: 34px;
  height: 34px;
  align-items: center;
  justify-content: center;
  border: 1px solid #e5e7eb;
  border-radius: 5px;
  background: transparent;
  color: #666;
}
.creator-pagination-controls button:hover:not(:disabled) { border-color: #10b981; color: #059669; }
.creator-pagination-controls button:disabled { opacity: .4; cursor: not-allowed; }
.creator-page-number { min-width: 48px; text-align: center; white-space: nowrap; }
:global(.dark .article-filter-panel),
:global(.dark .creator-pagination) { border-color: #252525; }
:global(.dark .article-status.published) { color: #34d399; }
:global(.dark .article-status.draft) { color: #fbbf24; }
:global(.dark .creator-article-cover) { background: #1e293b; }
:global(.dark .creator-article-cover-default) { border-color: #34443a; background: #202b24; }
:global(.dark .creator-article-stats) { color: #9ca3af; }
:global(.dark .creator-article-meta .article-date),
:global(.dark .creator-article-actions button),
:global(.dark .creator-pagination) { color: #a6b2a9; }
:global(.dark .creator-article-actions button:hover) { background: #123428; color: #34d399; }
:global(.dark .creator-article-actions button.danger:hover) { background: #3b1717; color: #f87171; }
:global(.dark .creator-pagination-controls button) { border-color: #333; color: #aaa; }

@container (max-width: 700px) {
  .article-filter-grid { grid-template-columns: minmax(0, 1fr) auto; }
}
@container (max-width: 440px) {
  .article-filter-grid { grid-template-columns: minmax(0, 1fr); gap: 10px; }
  .filter-actions { width: 100%; }
}
@container (max-width: 600px) {
  .creator-article-item { display: grid; grid-template-columns: 84px minmax(0, 1fr); min-height: 0; gap: 4px 12px; }
  .creator-article-cover { width: 84px; height: 70px; }
  .creator-article-actions { grid-column: 2; justify-content: flex-end; margin-left: 0; }
}
@container (max-width: 430px) {
  .creator-pagination { align-items: flex-start; flex-direction: column; }
}
</style>
