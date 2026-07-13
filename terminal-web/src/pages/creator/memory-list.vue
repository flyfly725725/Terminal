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

    <!-- 新增/编辑碎记弹窗 -->
    <FormDialog ref="formDialogRef" :title="isEditing ? '编辑碎记' : '写碎记'" @submit="handleSubmit">
      <el-form :model="memoryForm" ref="memoryFormRef" label-width="80px" :rules="formRules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="memoryForm.title" placeholder="请输入碎记标题" maxlength="50" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="memoryForm.content" :rows="5" type="textarea" placeholder="请输入碎记内容" maxlength="1000" show-word-limit/>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="memoryForm.type" placeholder="请选择碎记类型" class="w-full">
            <el-option label="人间碎记" :value="1"/>
            <el-option label="厨神记" :value="2"/>
          </el-select>
        </el-form-item>
        <el-form-item label="记录日期" prop="recordTime">
          <el-date-picker
            v-model="memoryForm.recordTime"
            type="date"
            placeholder="选择记录日期"
            value-format="YYYY-MM-DD"
            class="w-full"
          />
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { showMessage, showModel } from '@/composables/util'
import FormDialog from '@/components/FormDialog.vue'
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
  loadMemories()
}

// 表单相关
const formDialogRef = ref(null)
const memoryFormRef = ref(null)
const isEditing = ref(false)
const memoryForm = reactive({
  id: null,
  title: '',
  content: '',
  type: 1,
  recordTime: ''
})

const formRules = {
  type: [{ required: true, message: '请选择碎记类型', trigger: 'blur' }]
}

// 显示新增弹窗
const showAddDialog = () => {
  isEditing.value = false
  Object.assign(memoryForm, { id: null, title: '', content: '', type: 1, recordTime: '' })
  formDialogRef.value.open()
}

// 显示编辑弹窗
const showUpdateDialog = (row) => {
  isEditing.value = true
  getCreatorMemoryDetail(row.id).then((res) => {
    if (res.success) {
      Object.assign(memoryForm, {
        id: res.data.id,
        title: res.data.title,
        content: res.data.content,
        type: res.data.type,
        recordTime: res.data.recordTime
      })
      formDialogRef.value.open()
    }
  })
}

// 提交表单
const handleSubmit = () => {
  memoryFormRef.value?.validate((valid) => {
    if (!valid) return

    formDialogRef.value.showBtnLoading()
    const submitFn = isEditing.value ? updateCreatorMemory : addCreatorMemory
    submitFn(memoryForm).then((res) => {
      if (res.success) {
        showMessage(isEditing.value ? '更新成功' : '创建成功')
        formDialogRef.value.close()
        loadMemories()
      }
    }).finally(() => {
      formDialogRef.value.closeBtnLoading()
    })
  })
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
  })
}

// 初始加载
loadMemories()
</script>
