<template>
  <div class="space-y-6">
    <!-- 页面标题和操作栏 -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">碎记管理</h1>
        <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">管理您发布的所有碎记</p>
      </div>
      <button
        @click="showAddDialog"
        class="inline-flex w-full sm:w-auto justify-center items-center gap-2 px-4 py-3 sm:py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
        </svg>
        写碎记
      </button>
    </div>

    <!-- 搜索栏 -->
    <div class="memory-filter-bar">
      <div class="memory-filter-field memory-filter-search">
        <span class="memory-filter-label">关键词</span>
        <el-input
          v-model="searchTitle"
          placeholder="搜索碎记标题或内容"
          clearable
          @clear="searchMemories"
          @keyup.enter="searchMemories"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
      <div class="memory-filter-field memory-filter-type">
        <span class="memory-filter-label">类型</span>
        <el-segmented v-model="memoryType" :options="memoryTypeOptions" @change="searchMemories"/>
      </div>
      <div class="memory-filter-actions">
        <el-button type="primary" :icon="Search" :loading="tableLoading" @click="searchMemories">
          查询
        </el-button>
        <el-button :icon="RefreshRight" @click="resetSearch">重置</el-button>
      </div>
    </div>

    <!-- 桌面端碎记列表 -->
    <div class="hidden md:block bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 overflow-hidden">
      <el-table :data="tableData" v-loading="tableLoading" stripe>
        <el-table-column prop="id" label="ID" width="120" show-overflow-tooltip/>
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip/>
        <el-table-column prop="content" label="内容" min-width="250">
          <template #default="scope">
            <div class="truncate">{{ scope.row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.type === 1" type="info" size="small">人间碎记</el-tag>
            <el-tag v-else-if="scope.row.type === 2" type="warning" size="small">厨神记</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="recordTime" label="记录日期" width="120"/>
        <el-table-column prop="createTime" label="创建时间" width="160"/>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showUpdateDialog(scope.row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 桌面端分页 -->
      <div class="p-4 flex justify-end">
        <el-pagination
          v-model:current-page="current"
          v-model:page-size="size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="loadMemories"
        />
      </div>
    </div>

    <!-- 手机端碎记卡片列表 -->
    <div v-loading="tableLoading" class="md:hidden space-y-3 min-h-[160px]">
      <div
        v-for="item in tableData"
        :key="item.id"
        class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-4 space-y-3"
      >
        <div class="flex items-start justify-between gap-3">
          <div class="min-w-0 flex-1">
            <h3 class="memory-card-title text-base font-semibold text-gray-900 dark:text-white">
              {{ item.title }}
            </h3>
            <div class="mt-2 flex flex-wrap items-center gap-2 text-xs text-gray-500 dark:text-gray-400">
              <el-tag :type="getMemoryTypeTagType(item.type)" size="small">
                {{ getMemoryTypeText(item.type) }}
              </el-tag>
              <span>{{ item.recordTime || '未记录日期' }}</span>
            </div>
          </div>
        </div>

        <p class="memory-card-content text-sm text-gray-600 dark:text-gray-300 whitespace-pre-wrap">
          {{ item.content || '暂无内容' }}
        </p>

        <div class="flex items-center justify-between gap-3 pt-2 border-t border-gray-100 dark:border-gray-700">
          <span class="text-xs text-gray-400 truncate">{{ item.createTime }}</span>
          <div class="flex items-center gap-4 flex-shrink-0">
            <button class="text-sm text-emerald-600 dark:text-emerald-400" @click="showUpdateDialog(item)">
              编辑
            </button>
            <button class="text-sm text-red-500" @click="handleDelete(item)">
              删除
            </button>
          </div>
        </div>
      </div>

      <el-empty v-if="!tableLoading && tableData.length === 0" description="暂无碎记，随手写一条吧" />
    </div>

    <!-- 手机端分页 -->
    <div v-if="total > 0" class="md:hidden flex justify-center">
      <el-pagination
        v-model:current-page="current"
        v-model:page-size="size"
        :total="total"
        small
        layout="prev, pager, next"
        @current-change="loadMemories"
      />
    </div>

    <!-- 手机端悬浮写作按钮 -->
    <button
      @click="showAddDialog"
      class="sm:hidden fixed right-4 bottom-5 z-30 inline-flex items-center gap-2 px-5 py-3 rounded-full bg-emerald-500 text-white text-sm font-medium shadow-lg shadow-emerald-500/30 active:scale-95 transition"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
      </svg>
      写碎记
    </button>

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
import { ref, reactive, defineAsyncComponent } from 'vue'
import { useRoute } from 'vue-router'
import { RefreshRight, Search } from '@element-plus/icons-vue'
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
const current = ref(1)
const total = ref(0)
const size = ref(10)

// 加载碎记列表
function loadMemories() {
  tableLoading.value = true
  getCreatorMemoryPageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
    type: memoryType.value || null
  }).then((res) => {
    if (res.success) {
      tableData.value = res.data
      current.value = res.current
      size.value = res.size
      total.value = res.total
    }
  }).finally(() => {
    tableLoading.value = false
  })
}

// 查询碎记
const searchMemories = () => {
  current.value = 1
  loadMemories()
}

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  memoryType.value = 0
  current.value = 1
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

// 获取碎记类型标签样式
const getMemoryTypeTagType = (type) => {
  if (type === 1) return 'info'
  if (type === 2) return 'warning'
  return ''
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

.memory-filter-bar {
  display: grid;
  grid-template-columns: minmax(260px, 1fr) auto auto;
  gap: 16px;
  align-items: end;
  padding: 16px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
}

.memory-filter-field {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 7px;
}

.memory-filter-label {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  font-weight: 500;
  line-height: 1;
}

.memory-filter-type {
  min-width: 320px;
}

.memory-filter-actions {
  display: flex;
  gap: 8px;
}

.memory-filter-actions :deep(.el-button) {
  min-width: 88px;
  height: 40px;
  margin-left: 0;
}

.memory-filter-search :deep(.el-input__wrapper) {
  min-height: 40px;
}

.memory-filter-type :deep(.el-segmented) {
  width: 100%;
  min-height: 40px;
  padding: 4px;
}

.memory-filter-type :deep(.el-segmented__item) {
  min-width: 96px;
}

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

.memory-card-title,
.memory-card-content {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.memory-card-title {
  -webkit-line-clamp: 2;
}

.memory-card-content {
  -webkit-line-clamp: 3;
}

@media (max-width: 640px) {
  .memory-filter-bar {
    grid-template-columns: minmax(0, 1fr);
    gap: 14px;
    padding: 14px;
  }

  .memory-filter-type {
    min-width: 0;
  }

  .memory-filter-type :deep(.el-segmented__item) {
    min-width: 0;
  }

  .memory-filter-actions {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .memory-filter-actions :deep(.el-button) {
    width: 100%;
  }

  .memory-editor {
    height: calc(100vh - 330px);
    min-height: 320px;
  }
}

@media (min-width: 641px) and (max-width: 1100px) {
  .memory-filter-bar {
    grid-template-columns: minmax(240px, 1fr) auto;
  }

  .memory-filter-actions {
    grid-column: 1 / -1;
    justify-content: flex-end;
  }
}
</style>
