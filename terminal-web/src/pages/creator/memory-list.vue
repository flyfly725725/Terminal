<template>
  <div class="memory-page">
    <!-- 页面标题和操作栏 -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">碎记管理</h1>
        <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">管理您发布的所有碎记</p>
      </div>
      <button
        @click="showAddDialog"
        class="inline-flex items-center gap-2 px-4 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors"
      >
        <Plus :size="16" />
        写碎记
      </button>
    </div>

    <!-- 搜索与类型筛选 -->
    <div class="memory-filter-panel">
      <div class="memory-filter-grid">
        <el-input
          v-model="searchTitle"
          placeholder="搜索碎记标题"
          class="memory-filter-search"
          @keyup.enter="searchMemories"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <div class="memory-filter-actions">
          <el-button type="primary" :icon="Search" :loading="tableLoading" @click="searchMemories">查询</el-button>
          <el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button>
        </div>
      </div>
      <div class="memory-type-tabs" role="tablist" aria-label="碎记类型">
        <button
          v-for="option in memoryTypeOptions"
          :key="option.value"
          type="button"
          role="tab"
          :aria-selected="memoryType === option.value"
          :class="{ active: memoryType === option.value }"
          @click="selectType(option.value)"
        >
          {{ option.label }}
        </button>
      </div>
    </div>

    <!-- 碎记列表独立滚动 -->
    <div ref="memoryListRef" v-loading="tableLoading" class="memory-list">
      <article
        v-for="item in tableData"
        :key="item.id"
        class="article-item memory-item"
      >
        <div class="memory-item-content">
          <span class="memory-item-date">{{ formatRecordDate(item.recordTime) }}</span>
          <button type="button" class="memory-item-title" :title="item.title" @click="showUpdateDialog(item)">
            {{ item.title }}
          </button>
          <span class="memory-type" :class="item.type === 2 ? 'cooking' : 'daily'">
            {{ getMemoryTypeText(item.type) }}
          </span>
        </div>
        <div class="memory-item-actions">
          <button type="button" title="编辑碎记" @click="showUpdateDialog(item)">
            <Pencil :size="15" aria-hidden="true" />编辑
          </button>
          <button type="button" class="danger" title="删除碎记" @click="handleDelete(item)">
            <Trash2 :size="15" aria-hidden="true" />删除
          </button>
        </div>
      </article>
      <div v-if="!tableLoading && tableData.length === 0" class="memory-empty">暂无符合条件的碎记</div>
    </div>

    <!-- 分页固定在列表下方 -->
    <div v-if="total > 0" class="memory-pagination">
      <span>共 {{ total }} 条</span>
      <div class="memory-pagination-controls">
        <el-select v-model="size" aria-label="每页条数" class="memory-page-size" @change="handleSizeChange">
          <el-option :value="10" label="10 条/页" />
          <el-option :value="20" label="20 条/页" />
          <el-option :value="50" label="50 条/页" />
        </el-select>
        <button type="button" aria-label="上一页" :disabled="current <= 1" @click="goToPage(current - 1)">
          <ChevronLeft :size="17" />
        </button>
        <span class="memory-page-number">{{ current }} / {{ pageCount }}</span>
        <button type="button" aria-label="下一页" :disabled="current >= pageCount" @click="goToPage(current + 1)">
          <ChevronRight :size="17" />
        </button>
      </div>
    </div>

    <MemoryEditorDialog ref="memoryEditorRef" scope="creator" @saved="loadMemories" />
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import { ChevronLeft, ChevronRight, Pencil, Plus, Trash2 } from 'lucide-vue-next'
import { showMessage, showModel } from '@/composables/util'
import MemoryEditorDialog from '@/components/MemoryEditorDialog.vue'
import {
  getCreatorMemoryPageList,
  deleteCreatorMemory
} from '@/api/creator/memory'

const route = useRoute()
const memoryEditorRef = ref(null)

// 搜索相关
const searchTitle = ref('')
const memoryType = ref(0)
const memoryTypeOptions = [
  { label: '全部', value: 0 },
  { label: '人间碎记', value: 1 },
  { label: '厨神记', value: 2 }
]

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const memoryListRef = ref(null)
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
let listRequestId = 0

// 加载碎记列表
function loadMemories() {
  const requestId = ++listRequestId
  memoryListRef.value?.scrollTo({ top: 0 })
  tableLoading.value = true
  getCreatorMemoryPageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
    type: memoryType.value || null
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

// 查询碎记
const searchMemories = () => {
  current.value = 1
  loadMemories()
}

/**
 * 切换碎记类型时保留标题条件并重新查询。
 */
function selectType(type) {
  memoryType.value = type
  searchMemories()
}

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  memoryType.value = 0
  current.value = 1
  loadMemories()
}

/**
 * 切换到指定的碎记列表页。
 */
function goToPage(page) {
  if (page < 1 || page > pageCount.value || page === current.value) return
  current.value = page
  loadMemories()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  current.value = 1
  loadMemories()
}

// 获取碎记类型文案
const getMemoryTypeText = (type) => {
  if (type === 1) return '人间碎记'
  if (type === 2) return '厨神记'
  return '未知类型'
}

/**
 * 将碎记记录日期格式化为列表中的紧凑显示形式。
 */
function formatRecordDate(value) {
  return value ? String(value).slice(0, 10).replaceAll('-', '/') : '未记录日期'
}

/**
 * 使用列表当前类型打开共用碎记写作区。
 */
const showAddDialog = () => memoryEditorRef.value?.openCreate(memoryType.value || 1)

/**
 * 打开所选碎记的共用编辑区。
 */
const showUpdateDialog = row => memoryEditorRef.value?.openEdit(row.id)

// 删除碎记
const handleDelete = (row) => {
  showModel('是否确定要删除该碎记？').then(() => {
    deleteCreatorMemory(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        loadMemories()
      }
    })
  }).catch(() => {})
}

// 初始加载
loadMemories()

watch(() => route.query.action, action => {
  if (action === 'write') {
    showAddDialog()
  }
}, { immediate: true, flush: 'post' })
</script>

<style scoped>
.memory-page {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  gap: 16px;
}
.memory-filter-panel {
  border-bottom: 1px solid #eee;
  container-type: inline-size;
}
.memory-filter-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: center;
  gap: 12px;
}
.memory-filter-search { width: 100% !important; min-width: 0; }

.memory-filter-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(76px, 1fr));
  gap: 8px;
  min-width: 0;
}
.memory-filter-actions :deep(.el-button + .el-button) { margin-left: 0; }
.memory-filter-actions :deep(.el-button) { min-width: 0; }
.memory-type-tabs { display: flex; align-items: center; gap: 24px; margin-top: 15px; }
.memory-type-tabs button {
  min-height: 42px;
  padding: 0 2px;
  border: 0;
  border-bottom: 2px solid transparent;
  background: transparent;
  color: #888;
  font-size: 13px;
  cursor: pointer;
}
.memory-type-tabs button:hover,
.memory-type-tabs button.active { color: #059669; }
.memory-type-tabs button.active { border-bottom-color: #10b981; font-weight: 600; }
.memory-type-tabs button:focus-visible { outline: 2px solid #10b981; outline-offset: 2px; }
.memory-list {
  min-height: 0;
  flex: 1;
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-gutter: stable;
  container-type: inline-size;
}
.memory-item {
  display: flex;
  min-height: 56px;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 8px 0;
}
.memory-item:last-of-type { border-bottom: 0; }
.memory-item-content { display: flex; min-width: 0; flex: 1; align-items: center; gap: 12px; }
.memory-item-date { flex: 0 0 auto; color: #999; font-size: 12px; white-space: nowrap; }
.memory-item-title {
  min-width: 0;
  flex: 1;
  padding: 0;
  border: 0;
  background: transparent;
  color: #333;
  font-size: 14px;
  font-weight: 400;
  overflow: hidden;
  text-align: left;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}
.memory-item-title:hover { color: #059669; }
.memory-item-title:focus-visible { outline: 2px solid #10b981; outline-offset: 2px; }
.memory-type { flex: 0 0 auto; font-size: 12px; white-space: nowrap; }
.memory-type.daily { color: #059669; }
.memory-type.cooking { color: #b45309; }
.memory-item-actions { display: flex; flex: 0 0 auto; gap: 4px; }
.memory-item-actions button {
  display: inline-flex;
  min-height: 36px;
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
.memory-item-actions button:hover { background: #eef8f3; color: #059669; }
.memory-item-actions button.danger:hover { background: #fef2f2; color: #dc2626; }
.memory-empty { padding: 64px 0; color: #999; font-size: 14px; text-align: center; }
.memory-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 0 0;
  border-top: 1px solid #eee;
  color: #888;
  font-size: 12px;
}
.memory-pagination-controls { display: flex; align-items: center; gap: 8px; }
.memory-page-size { width: 106px; margin-right: 8px; }
.memory-pagination-controls button {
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
.memory-pagination-controls button:hover:not(:disabled) { border-color: #10b981; color: #059669; }
.memory-pagination-controls button:disabled { opacity: .4; cursor: not-allowed; }
.memory-page-number { min-width: 48px; text-align: center; white-space: nowrap; }
:global(.dark .memory-filter-panel),
:global(.dark .memory-pagination) { border-color: #252525; }
:global(.dark .memory-item-title) { color: #e5e5e5; }
:global(.dark .memory-item-title:hover) { color: #34d399; }
:global(.dark .memory-item-date),
:global(.dark .memory-item-actions button),
:global(.dark .memory-pagination) { color: #a6b2a9; }
:global(.dark .memory-type.daily) { color: #34d399; }
:global(.dark .memory-type.cooking) { color: #fbbf24; }
:global(.dark .memory-item-actions button:hover) { background: #123428; color: #34d399; }
:global(.dark .memory-item-actions button.danger:hover) { background: #3b1717; color: #f87171; }
:global(.dark .memory-pagination-controls button) { border-color: #333; color: #aaa; }

@container (max-width: 440px) {
  .memory-filter-grid { grid-template-columns: minmax(0, 1fr); gap: 10px; }
  .memory-filter-actions { width: 100%; }
}
@container (max-width: 600px) {
  .memory-item { min-height: 0; align-items: stretch; flex-direction: column; gap: 0; }
  .memory-item-actions { align-self: flex-end; }
  .memory-item-actions button { min-height: 32px; }
}
@container (max-width: 430px) {
  .memory-pagination { align-items: flex-start; flex-direction: column; }
}

</style>
