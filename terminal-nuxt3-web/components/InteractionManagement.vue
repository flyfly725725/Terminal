<template>
  <div class="space-y-4">
    <div class="grid grid-cols-1 gap-3 sm:grid-cols-3">
      <div v-for="item in metrics" :key="item.key" class="metric-panel">
        <span>{{ item.label }}</span>
        <strong>{{ formatNumber(overview[item.key]) }}</strong>
        <small>近 7 天 +{{ formatNumber(overview[item.recentKey]) }}</small>
      </div>
    </div>

    <el-card shadow="never" class="filter-card !border-gray-200 dark:!border-gray-700">
      <div class="interaction-options" role="tablist" aria-label="互动类型">
        <button
          v-for="item in tabOptions"
          :key="item.value"
          type="button"
          role="tab"
          class="interaction-option"
          :class="{ active: activeTab === item.value }"
          :aria-selected="activeTab === item.value"
          @click="handleTabChange(item.value)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
          <strong>{{ formatNumber(overview[item.totalKey]) }}</strong>
        </button>
      </div>

      <div class="filter-grid" :class="{ 'has-status': activeTab === 'comment' }">
        <el-input v-model="filters.articleTitle" placeholder="搜索文章标题" clearable @clear="search" @keyup.enter="search">
          <template #prefix><el-icon><Document /></el-icon></template>
        </el-input>
        <el-input v-model="filters.userKeyword" :placeholder="userSearchPlaceholder" clearable @clear="search" @keyup.enter="search">
          <template #prefix><el-icon><User /></el-icon></template>
        </el-input>
        <el-select v-if="activeTab === 'comment'" v-model="filters.status" clearable placeholder="全部评论状态" @change="search">
          <template #prefix><el-icon><Filter /></el-icon></template>
          <el-option v-for="item in commentStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :shortcuts="dateShortcuts"
          class="date-filter"
          @change="search"
        />
        <div class="filter-actions">
          <el-button type="primary" :icon="Search" :loading="loading" @click="search">查询</el-button>
          <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200 dark:!border-gray-700">
      <el-table :data="records" stripe v-loading="loading">
        <el-table-column prop="articleTitle" label="文章" min-width="190" show-overflow-tooltip>
          <template #default="scope"><button type="button" class="article-link" @click="openArticle(scope.row.articleId)">{{ scope.row.articleTitle }}</button></template>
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
          <el-table-column v-if="scope === 'admin'" prop="ipAddress" label="IP" width="135" />
          <el-table-column prop="status" label="状态" width="90" align="center">
            <template #default="scopeData"><el-tag :type="statusType(scopeData.row.status)" size="small">{{ statusText(scopeData.row.status) }}</el-tag></template>
          </el-table-column>
        </template>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column v-if="activeTab === 'comment'" label="操作" width="150" fixed="right">
          <template #default="scopeData">
            <el-button v-if="scopeData.row.status === 0" type="warning" link @click="changeStatus(scopeData.row, 1)">隐藏</el-button>
            <el-button v-else-if="scopeData.row.status === 1" type="success" link @click="changeStatus(scopeData.row, 0)">恢复</el-button>
            <el-button v-if="scope === 'admin' && !scopeData.row.isDeleted" type="danger" link @click="remove(scopeData.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="current"
          v-model:page-size="size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchRecords"
          @current-change="fetchRecords"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ChatDotRound, CollectionTag, Document, Filter, Pointer, RefreshLeft, Search, User } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { getAdminCommentPageList, getAdminFavoritePageList, getAdminInteractionOverview, getAdminLikePageList, updateAdminCommentStatus, deleteAdminComment } from '~/composables/useAdminInteraction'
import { getCreatorCommentPageList, getCreatorFavoritePageList, getCreatorInteractionOverview, getCreatorLikePageList, updateCreatorCommentStatus } from '~/composables/useCreatorInteraction'
import { showMessage } from '~/composables/useUtil'

const props = defineProps<{
  scope: 'admin' | 'creator'
}>()

type TabName = 'comment' | 'like' | 'favorite'
const activeTab = ref<TabName>('comment')
const overview = reactive<Record<string, number>>({
  commentTotal: 0,
  likeTotal: 0,
  favoriteTotal: 0,
  sevenDayCommentCount: 0,
  sevenDayLikeCount: 0,
  sevenDayFavoriteCount: 0
})
const records = ref<any[]>([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const dateRange = ref<string[]>([])
const filters = reactive<{ articleTitle: string; userKeyword: string; status: number | undefined }>({ articleTitle: '', userKeyword: '', status: undefined })

const metrics = [
  { label: '评论', key: 'commentTotal', recentKey: 'sevenDayCommentCount' },
  { label: '点赞', key: 'likeTotal', recentKey: 'sevenDayLikeCount' },
  { label: '收藏', key: 'favoriteTotal', recentKey: 'sevenDayFavoriteCount' }
]
const tabOptions = [
  { label: '评论', value: 'comment' as TabName, totalKey: 'commentTotal', icon: ChatDotRound },
  { label: '点赞', value: 'like' as TabName, totalKey: 'likeTotal', icon: Pointer },
  { label: '收藏', value: 'favorite' as TabName, totalKey: 'favoriteTotal', icon: CollectionTag }
]
const commentStatusOptions = [
  { label: '正常', value: 0 },
  { label: '已隐藏', value: 1 },
  { label: '待审核', value: 2 }
]
const userSearchPlaceholder = computed(() => props.scope === 'admin' ? '搜索用户昵称或邮箱' : '搜索用户昵称')
const dateShortcuts = [
  { text: '最近 7 天', value: () => createDateRange(6) },
  { text: '最近 30 天', value: () => createDateRange(29) },
  { text: '本月', value: () => [new Date(new Date().getFullYear(), new Date().getMonth(), 1), new Date()] }
]

const fetchOverview = async () => {
  const res: any = await (props.scope === 'admin' ? getAdminInteractionOverview() : getCreatorInteractionOverview())
  Object.assign(overview, res?.data || {})
}

const fetchRecords = async () => {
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
    let res: any
    if (props.scope === 'admin') {
      res = activeTab.value === 'comment'
        ? await getAdminCommentPageList(params)
        : activeTab.value === 'like' ? await getAdminLikePageList(params) : await getAdminFavoritePageList(params)
    } else {
      res = activeTab.value === 'comment'
        ? await getCreatorCommentPageList(params)
        : activeTab.value === 'like' ? await getCreatorLikePageList(params) : await getCreatorFavoritePageList(params)
    }
    const page = res?.data?.records ? res.data : res
    records.value = page?.data || page?.records || []
    current.value = Number(page?.current || current.value)
    size.value = Number(page?.size || size.value)
    total.value = Number(page?.total || 0)
  } catch {
    records.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const search = () => {
  current.value = 1
  fetchRecords()
}

const reset = () => {
  Object.assign(filters, { articleTitle: '', userKeyword: '', status: undefined })
  dateRange.value = []
  search()
}

const handleTabChange = (tab: TabName) => {
  if (activeTab.value === tab) return
  activeTab.value = tab
  filters.status = undefined
  current.value = 1
  fetchRecords()
}

const openArticle = (id: string | number) => {
  if (import.meta.client) window.open(useRouter().resolve(`/article/${id}`).href, '_blank', 'noopener')
}

const statusText = (status: number) => ({ 0: '正常', 1: '已隐藏', 2: '待审核' } as Record<number, string>)[status] || '未知'
const statusType = (status: number) => ({ 0: 'success', 1: 'info', 2: 'warning' } as Record<number, string>)[status] || 'info'
const formatNumber = (value: number) => Number(value || 0).toLocaleString('zh-CN')

const createDateRange = (days: number) => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - days)
  return [start, end]
}

const changeStatus = async (row: any, status: number) => {
  const fn = props.scope === 'admin' ? updateAdminCommentStatus : updateCreatorCommentStatus
  const res: any = await fn(row.id, status)
  if (!res?.success) {
    showMessage(res?.message || '操作失败', 'error')
    return
  }
  showMessage(status === 0 ? '评论已恢复' : '评论已隐藏')
  await Promise.all([fetchOverview(), fetchRecords()])
}

const remove = async (row: any) => {
  try {
    await ElMessageBox.confirm('删除后评论内容将不再展示，确定继续吗？', '删除评论', { type: 'warning' })
    const res: any = await deleteAdminComment(row.id)
    if (!res?.success) {
      showMessage(res?.message || '删除失败', 'error')
      return
    }
    showMessage('评论已删除')
    await Promise.all([fetchOverview(), fetchRecords()])
  } catch {
    // 用户取消操作。
  }
}

onMounted(() => Promise.all([fetchOverview(), fetchRecords()]))
</script>

<style scoped>
.metric-panel { min-height: 104px; padding: 18px 20px; border: 1px solid #e5e7eb; border-radius: 8px; background: #fff; }
:global(.dark) .metric-panel { border-color: #374151; background: #1f2937; }
.metric-panel span, .metric-panel small { display: block; color: #9ca3af; font-size: 12px; }
.metric-panel strong { display: block; margin: 6px 0 2px; color: #111827; font-size: 26px; line-height: 1; }
:global(.dark) .metric-panel strong { color: #f3f4f6; }
.filter-card :deep(.el-card__body) { padding: 16px 18px 18px; }
.interaction-options { display: inline-grid; grid-template-columns: repeat(3, minmax(108px, 1fr)); gap: 4px; padding: 4px; border: 1px solid #e5e7eb; border-radius: 7px; background: #f3f4f6; }
.interaction-option { display: flex; align-items: center; justify-content: center; gap: 7px; min-height: 36px; padding: 0 12px; color: #6b7280; background: transparent; border: 0; border-radius: 5px; cursor: pointer; }
.interaction-option:hover, .interaction-option.active { color: #2563eb; background: #fff; }
.interaction-option span { font-size: 14px; font-weight: 500; }
.interaction-option strong { min-width: 18px; padding: 1px 5px; color: #6b7280; background: #e5e7eb; border-radius: 9px; font-size: 11px; line-height: 16px; }
.filter-grid { display: grid; grid-template-columns: minmax(180px, 1fr) minmax(180px, 1fr) minmax(260px, 1.25fr) auto; gap: 12px; margin-top: 16px; }
.filter-grid.has-status { grid-template-columns: minmax(180px, 1fr) minmax(180px, 1fr) 160px minmax(260px, 1.25fr) auto; }
.date-filter, .filter-grid > .el-input, .filter-grid > .el-select { width: 100% !important; }
.filter-actions { display: flex; white-space: nowrap; }
.article-link { max-width: 100%; overflow: hidden; color: #2563eb; background: none; border: 0; cursor: pointer; text-overflow: ellipsis; white-space: nowrap; }
:global(.dark) .interaction-options { border-color: #374151; background: #111827; }
:global(.dark) .interaction-option:hover, :global(.dark) .interaction-option.active { color: #93c5fd; background: #374151; }
@media (max-width: 1100px) { .filter-grid, .filter-grid.has-status { grid-template-columns: repeat(2, minmax(0, 1fr)); } .filter-actions { justify-content: flex-end; } }
@media (max-width: 640px) { .filter-card :deep(.el-card__body) { padding: 14px; } .interaction-options { display: grid; width: 100%; grid-template-columns: repeat(3, minmax(0, 1fr)); } .interaction-option { min-width: 0; padding: 0 6px; } .interaction-option strong { display: none; } .filter-grid, .filter-grid.has-status { grid-template-columns: 1fr; gap: 10px; margin-top: 14px; } .filter-actions { justify-content: stretch; } .filter-actions :deep(.el-button) { flex: 1; } }
</style>
