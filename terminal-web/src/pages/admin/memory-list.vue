<template>
  <div>
    <el-card shadow="never" class="mb-5">
      <div class="flex items-center flex-wrap gap-4">
        <div class="w-52">
          <el-input v-model="searchTitle" placeholder="请输入标题关键词" clearable @keyup.enter="getTableData"/>
        </div>

        <div class="w-40">
          <el-select v-model="searchType" placeholder="请选择类型">
            <el-option label="人间碎记" :value="1"/>
            <el-option label="厨神记" :value="2"/>
          </el-select>
        </div>

        <el-button type="primary" :icon="Search" @click="getTableData">查询</el-button>
        <el-button :icon="RefreshRight" @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <div class="mb-5">
        <el-button type="primary" @click="addMemoryBtnClick">
          <el-icon class="mr-1">
            <Plus/>
          </el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" border stripe style="width: 100%" v-loading="tableLoading">
        <el-table-column prop="title" label="标题" min-width="180"/>
        <el-table-column prop="type" label="类型" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.type === 1 ? 'primary' : 'success'">
              {{ scope.row.type === 1 ? '人间碎记' : '厨神记' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="260">
          <template #default="scope">
            <div class="truncate">{{ scope.row.content || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="recordTime" label="记录时间" min-width="140"/>
        <el-table-column prop="createTime" label="创建时间" min-width="180"/>
        <el-table-column label="操作" min-width="180">
          <template #default="scope">
            <el-button size="small" @click="showUpdateDialog(scope.row)">
              <el-icon class="mr-1">
                <Edit/>
              </el-icon>
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteMemorySubmit(scope.row)">
              <el-icon class="mr-1">
                <Delete/>
              </el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-10 flex justify-center">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]"
                       :small="false" :background="true" layout="total, sizes, prev, pager, next, jumper"
                       :total="total" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>

    <el-dialog v-model="isMemoryAddEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
      <template #header>
        <div class="flex items-center justify-between">
          <h4 class="font-medium">新增碎记</h4>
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
          <MdEditor v-if="isMemoryAddEditorShow" v-model="addForm.content" @onUploadImg="onUploadImg" editorId="memoryAddEditor" style="height: 60vh"/>
        </el-form-item>
      </el-form>
    </el-dialog>

    <el-dialog v-model="isMemoryUpdateEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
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
          <MdEditor v-if="isMemoryUpdateEditorShow" v-model="updateForm.content" @onUploadImg="onUploadImg" editorId="memoryUpdateEditor" style="height: 60vh"/>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import {Delete, Edit, Plus, RefreshRight, Search} from '@element-plus/icons-vue'
import {defineAsyncComponent, reactive, ref} from 'vue'
import 'md-editor-v3/lib/style.css'

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))

import {uploadFile} from '@/api/admin/file'
import {addMemory, deleteMemory, getMemoryDetail, getMemoryPageList, updateMemory} from '@/api/admin/memory'
import {showMessage, showModel} from '@/composables/util'

const searchTitle = ref('')
const searchType = ref(1)
const tableData = reactive([])
const tableLoading = ref(false)
const isMemoryAddEditorShow = ref(false)
const isMemoryUpdateEditorShow = ref(false)

const addForm = reactive({
  title: '',
  type: 1,
  recordTime: '',
  content: ''
})

const updateForm = reactive({
  id: '',
  title: '',
  type: 1,
  recordTime: '',
  content: ''
})

const addFormRef = ref(null)
const updateFormRef = ref(null)

const formRules = {
  title: [
    {required: true, message: '标题不能为空', trigger: 'blur'}
  ],
  type: [
    {required: true, message: '类型不能为空', trigger: 'change'}
  ],
  recordTime: [
    {required: true, message: '记录时间不能为空', trigger: 'change'}
  ],
  content: [
    {required: true, message: '内容不能为空', trigger: 'blur'}
  ]
}

const current = ref(1)
const total = ref(0)
const size = ref(10)

const addMemoryBtnClick = () => {
  addForm.type = searchType.value
  isMemoryAddEditorShow.value = true
}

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

const onAddSubmit = () => {
  addFormRef.value?.validate((valid) => {
    if (!valid) {
      return false
    }

    addMemory(addForm).then((res) => {
      if (res.success) {
        showMessage('新增成功')
        resetAddForm()
        isMemoryAddEditorShow.value = false
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  })
}

const onUpdateSubmit = () => {
  updateFormRef.value?.validate((valid) => {
    if (!valid) {
      return false
    }

    updateMemory(updateForm).then((res) => {
      if (res.success) {
        showMessage('更新成功')
        resetUpdateForm()
        isMemoryUpdateEditorShow.value = false
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  })
}

const showUpdateDialog = (row) => {
  getMemoryDetail(row.id).then((res) => {
    if (res.success) {
      updateForm.id = res.data?.id || ''
      updateForm.title = res.data?.title || ''
      updateForm.type = res.data?.type || 1
      updateForm.recordTime = res.data?.recordTime || ''
      updateForm.content = res.data?.content || ''
      isMemoryUpdateEditorShow.value = true
    }
  })
}

const deleteMemorySubmit = (row) => {
  showModel('是否确定要删除该碎记？').then(() => {
    deleteMemory(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  }).catch(() => {})
}

function getTableData() {
  tableLoading.value = true
  getMemoryPageList({
    pageNum: current.value,
    pageSize: size.value,
    title: searchTitle.value,
    type: searchType.value
  }).then((res) => {
    if (res.success) {
      tableData.splice(0, tableData.length, ...(res.data || []))
      current.value = res.current || current.value
      size.value = res.size || size.value
      total.value = res.total || 0
    }
  }).finally(() => tableLoading.value = false)
}

const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  current.value = 1
  getTableData()
}

const reset = () => {
  searchTitle.value = ''
  searchType.value = 1
  current.value = 1
  getTableData()
}

const resetAddForm = () => {
  addForm.title = ''
  addForm.type = searchType.value
  addForm.recordTime = ''
  addForm.content = ''
}

const resetUpdateForm = () => {
  updateForm.id = ''
  updateForm.title = ''
  updateForm.type = 1
  updateForm.recordTime = ''
  updateForm.content = ''
}

const closeAddDialog = () => {
  isMemoryAddEditorShow.value = false
  resetAddForm()
}

const closeUpdateDialog = () => {
  isMemoryUpdateEditorShow.value = false
  resetUpdateForm()
}

getTableData()
</script>

<style scoped>
:deep(.el-form-item__content) { line-height: normal; }
:deep(.el-dialog__body) { padding-top: 20px; }
</style>
