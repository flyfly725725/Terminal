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
        class="inline-flex items-center gap-2 px-4 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
        </svg>
        写碎记
      </button>
    </div>

    <!-- 搜索栏 -->
    <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-4">
      <div class="flex flex-col md:flex-row gap-3">
        <el-input
          v-model="searchTitle"
          placeholder="搜索碎记标题"
          clearable
          class="flex-1"
          @clear="loadMemories"
          @keyup.enter="loadMemories"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="memoryType" placeholder="碎记类型" clearable class="w-full md:w-32" @change="loadMemories">
          <el-option label="人间碎记" :value="1"/>
          <el-option label="厨神记" :value="2"/>
        </el-select>
        <button @click="loadMemories" class="px-4 py-2 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 rounded-lg text-sm hover:bg-gray-200 dark:hover:bg-gray-600 transition-colors">
          查询
        </button>
        <button @click="resetSearch" class="px-4 py-2 text-gray-500 dark:text-gray-400 text-sm hover:text-gray-700 dark:hover:text-gray-300 transition-colors">
          重置
        </button>
      </div>
    </div>

    <!-- 碎记列表 -->
    <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 overflow-hidden">
      <el-table :data="tableData" v-loading="tableLoading" stripe>
        <el-table-column prop="id" label="ID" width="120" show-overflow-tooltip/>
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip/>
        <el-table-column prop="content" label="内容" min-width="250" show-overflow-tooltip/>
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

      <!-- 分页 -->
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

    <!-- 新增碎记弹窗 -->
    <el-dialog v-model="isAddEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
      <template #header>
        <div class="flex items-center justify-between">
          <h4 class="font-medium">写碎记</h4>
          <div class="flex gap-2">
            <el-button @click="closeAddDialog">取消</el-button>
            <el-button type="primary" @click="onAddSubmit">保存</el-button>
          </div>
        </div>
      </template>
      <el-form :model="addForm" ref="addFormRef" label-position="top" :rules="formRules">
        <div class="grid grid-cols-2 gap-4">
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
          <MdEditor v-if="isAddEditorShow" v-model="addForm.content" @onUploadImg="onUploadImg" editorId="memoryAddEditor" style="height: 60vh"/>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 编辑碎记弹窗 -->
    <el-dialog v-model="isUpdateEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
      <template #header>
        <div class="flex items-center justify-between">
          <h4 class="font-medium">编辑碎记</h4>
          <div class="flex gap-2">
            <el-button @click="closeUpdateDialog">取消</el-button>
            <el-button type="primary" @click="onUpdateSubmit">保存</el-button>
          </div>
        </div>
      </template>
      <el-form :model="updateForm" ref="updateFormRef" label-position="top" :rules="formRules">
        <div class="grid grid-cols-2 gap-4">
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
          <MdEditor v-if="isUpdateEditorShow" v-model="updateForm.content" @onUploadImg="onUploadImg" editorId="memoryUpdateEditor" style="height: 60vh"/>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, defineAsyncComponent } from 'vue'
import { Search } from '@element-plus/icons-vue'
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

// 搜索相关
const searchTitle = ref('')
const memoryType = ref(null)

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
    type: memoryType.value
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

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  memoryType.value = null
  loadMemories()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  current.value = 1
  loadMemories()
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
const addFormRef = ref(null)
const addForm = reactive({
  title: '',
  type: 1,
  recordTime: '',
  content: ''
})

// 编辑相关
const isUpdateEditorShow = ref(false)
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
  addForm.recordTime = ''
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
  addFormRef.value?.validate((valid) => {
    if (!valid) return
    addCreatorMemory(addForm).then((res) => {
      if (res.success) {
        showMessage('新增成功')
        isAddEditorShow.value = false
        loadMemories()
      }
    })
  })
}

// 提交编辑
const onUpdateSubmit = () => {
  updateFormRef.value?.validate((valid) => {
    if (!valid) return
    updateCreatorMemory(updateForm).then((res) => {
      if (res.success) {
        showMessage('更新成功')
        isUpdateEditorShow.value = false
        loadMemories()
      }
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
</script>

<style scoped>
:deep(.el-form-item__content) { line-height: normal; }
:deep(.el-dialog__body) { padding-top: 20px; }
</style>
