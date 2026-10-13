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

    <!-- 新增碎记弹窗 -->
    <el-dialog v-model="isAddEditorShow" class="memory-editor-dialog" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
      <template #header>
        <div class="flex items-center justify-between">
          <h4 class="font-medium text-gray-900 dark:text-white">写碎记</h4>
          <div class="hidden sm:flex gap-2">
            <el-button @click="closeAddDialog">取消</el-button>
            <el-button type="primary" :loading="addSubmitting" @click="onAddSubmit">保存</el-button>
          </div>
        </div>
      </template>
      <el-form :model="addForm" ref="addFormRef" label-position="top" :rules="formRules">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
          <el-form-item label="标题" prop="title">
            <el-input v-model="addForm.title" placeholder="请输入标题" maxlength="100" show-word-limit clearable/>
          </el-form-item>
          <el-form-item label="类型" prop="type">
            <el-select v-model="addForm.type" placeholder="请选择类型" class="w-full">
              <el-option label="人间碎记" :value="1"/>
              <el-option label="厨神记" :value="2"/>
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="记录时间" prop="recordTime">
          <el-date-picker v-model="addForm.recordTime" type="date" value-format="YYYY-MM-DD" placeholder="请选择记录时间" class="!w-full"/>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <MdEditor v-if="isAddEditorShow" v-model="addForm.content" @onUploadImg="onUploadImg" editorId="memoryAddEditor" class="memory-editor"/>
        </el-form-item>
      </el-form>
      <div class="sm:hidden fixed left-0 right-0 bottom-0 z-20 bg-white dark:bg-gray-800 border-t border-gray-100 dark:border-gray-700 p-3">
        <div class="grid grid-cols-2 gap-3">
          <el-button class="!h-11" @click="closeAddDialog">取消</el-button>
          <el-button class="!h-11" type="primary" :loading="addSubmitting" @click="onAddSubmit">保存</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 编辑碎记弹窗 -->
    <el-dialog v-model="isUpdateEditorShow" class="memory-editor-dialog" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
      <template #header>
        <div class="flex items-center justify-between">
          <h4 class="font-medium text-gray-900 dark:text-white">编辑碎记</h4>
          <div class="hidden sm:flex gap-2">
            <el-button @click="closeUpdateDialog">取消</el-button>
            <el-button type="primary" :loading="updateSubmitting" @click="onUpdateSubmit">保存</el-button>
          </div>
        </div>
      </template>
      <el-form :model="updateForm" ref="updateFormRef" label-position="top" :rules="formRules">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
          <el-form-item label="标题" prop="title">
            <el-input v-model="updateForm.title" placeholder="请输入标题" maxlength="100" show-word-limit clearable/>
          </el-form-item>
          <el-form-item label="类型" prop="type">
            <el-select v-model="updateForm.type" placeholder="请选择类型" class="w-full">
              <el-option label="人间碎记" :value="1"/>
              <el-option label="厨神记" :value="2"/>
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="记录时间" prop="recordTime">
          <el-date-picker v-model="updateForm.recordTime" type="date" value-format="YYYY-MM-DD" placeholder="请选择记录时间" class="!w-full"/>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <MdEditor v-if="isUpdateEditorShow" v-model="updateForm.content" @onUploadImg="onUploadImg" editorId="memoryUpdateEditor" class="memory-editor"/>
        </el-form-item>
      </el-form>
      <div class="sm:hidden fixed left-0 right-0 bottom-0 z-20 bg-white dark:bg-gray-800 border-t border-gray-100 dark:border-gray-700 p-3">
        <div class="grid grid-cols-2 gap-3">
          <el-button class="!h-11" @click="closeUpdateDialog">取消</el-button>
          <el-button class="!h-11" type="primary" :loading="updateSubmitting" @click="onUpdateSubmit">保存</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref, reactive, defineAsyncComponent } from 'vue'
import { useRoute } from 'vue-router'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import { ChevronLeft, ChevronRight, Pencil, Plus, Trash2 } from 'lucide-vue-next'
import 'md-editor-v3/lib/style.css'
const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
import { showMessage, showModel } from '@/composables/util'
import { uploadFile } from '@/api/admin/file'
import {
  getCreatorMemoryPageList,
  getCreatorMemoryDetail,
  addCreatorMemory,
  updateCreatorMemory,
  deleteCreatorMemory
} from '@/api/creator/memory'

const route = useRoute()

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

// 获取今天日期
const getToday = () => {
  const date = new Date()
  const month = `${date.getMonth() + 1}`.padStart(2, '0')
  const day = `${date.getDate()}`.padStart(2, '0')
  return `${date.getFullYear()}-${month}-${day}`
}

// 表单验证规则
const formRules = {
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '类型不能为空', trigger: 'change' }],
  recordTime: [{ required: true, message: '记录时间不能为空', trigger: 'change' }],
  content: [{ required: true, message: '内容不能为空', trigger: 'blur' }]
}

// 新增相关
const isAddEditorShow = ref(false)
const addSubmitting = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  title: '',
  type: 1,
  recordTime: '',
  content: ''
})

// 编辑相关
const isUpdateEditorShow = ref(false)
const updateSubmitting = ref(false)
const updateFormRef = ref(null)
const updateForm = reactive({
  id: '',
  title: '',
  type: 1,
  recordTime: '',
  content: ''
})

// 上传图片
const onUploadImg = async (files, callback) => {
  const urls = []
  for (const file of files) {
    const formData = new FormData()
    formData.append('file', file)
    const res = await uploadFile(formData)
    if (res.success) {
      urls.push(res.data.url)
    }
  }
  if (urls.length > 0) {
    callback(urls)
  }
}

// 显示新增弹窗
const showAddDialog = () => {
  addForm.title = ''
  addForm.type = memoryType.value || 1
  addForm.recordTime = getToday()
  addForm.content = ''
  isAddEditorShow.value = true
}

// 显示编辑弹窗
const showUpdateDialog = (row) => {
  getCreatorMemoryDetail(row.id).then((res) => {
    if (res.success) {
      updateForm.id = res.data?.id || ''
      updateForm.title = res.data?.title || ''
      updateForm.type = res.data?.type || 1
      updateForm.recordTime = res.data?.recordTime || ''
      updateForm.content = res.data?.content || ''
      isUpdateEditorShow.value = true
    }
  })
}

// 提交新增
const onAddSubmit = () => {
  if (addSubmitting.value) return

  addFormRef.value?.validate((valid) => {
    if (!valid) return

    addSubmitting.value = true
    addCreatorMemory(addForm).then((res) => {
      if (res.success) {
        showMessage('新增成功')
        isAddEditorShow.value = false
        loadMemories()
      }
    }).finally(() => {
      addSubmitting.value = false
    })
  })
}

// 提交编辑
const onUpdateSubmit = () => {
  if (updateSubmitting.value) return

  updateFormRef.value?.validate((valid) => {
    if (!valid) return

    updateSubmitting.value = true
    updateCreatorMemory(updateForm).then((res) => {
      if (res.success) {
        showMessage('更新成功')
        isUpdateEditorShow.value = false
        loadMemories()
      }
    }).finally(() => {
      updateSubmitting.value = false
    })
  })
}

// 关闭新增弹窗
const closeAddDialog = () => {
  isAddEditorShow.value = false
  addForm.title = ''
  addForm.type = memoryType.value || 1
  addForm.recordTime = ''
  addForm.content = ''
}

// 关闭编辑弹窗
const closeUpdateDialog = () => {
  isUpdateEditorShow.value = false
  updateForm.id = ''
  updateForm.title = ''
  updateForm.type = 1
  updateForm.recordTime = ''
  updateForm.content = ''
}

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

// 从创作者首页快捷入口进入时，直接打开写作弹窗
if (route.query.action === 'write') {
  showAddDialog()
}
</script>

<style scoped>
:deep(.el-form-item__content) { line-height: normal; }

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
:global(.dark) .memory-filter-panel,
:global(.dark) .memory-pagination { border-color: #252525; }
:global(.dark) .memory-item-title { color: #e5e5e5; }
:global(.dark) .memory-item-title:hover { color: #34d399; }
:global(.dark) .memory-type.daily { color: #34d399; }
:global(.dark) .memory-type.cooking { color: #fbbf24; }
:global(.dark) .memory-item-actions button:hover { background: #123428; color: #34d399; }
:global(.dark) .memory-item-actions button.danger:hover { background: #3b1717; color: #f87171; }
:global(.dark) .memory-pagination-controls button { border-color: #333; color: #aaa; }

:deep(.memory-editor-dialog .el-dialog__header) {
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 12px 16px;
  background: var(--el-bg-color);
  border-bottom: 1px solid var(--el-border-color-lighter);
}

:deep(.memory-editor-dialog .el-dialog__body) {
  padding: 12px 16px 88px;
}

.memory-editor {
  height: 58vh;
}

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

@media (max-width: 640px) {
  .memory-editor {
    height: calc(100vh - 330px);
    min-height: 320px;
  }
}

</style>
