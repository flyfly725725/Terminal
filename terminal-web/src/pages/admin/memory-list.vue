<template>
  <div class="space-y-4">
    <el-card shadow="never" class="!border-gray-200">
      <div class="flex items-center gap-4 flex-wrap">
        <el-input v-model="searchTitle" placeholder="搜索标题关键词" clearable class="!w-52" @keyup.enter="searchTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchType" placeholder="选择类型" class="!w-40">
          <el-option label="人间碎记" :value="1"/>
          <el-option label="厨神记" :value="2"/>
        </el-select>
        <el-button type="primary" @click="searchTableData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200">
      <div class="mb-4">
        <el-button type="primary" @click="addMemoryBtnClick">
          <el-icon class="mr-1"><Plus/></el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="tableLoading">
        <el-table-column prop="title" label="标题" min-width="180"/>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === 1 ? 'info' : 'success'" size="small">
              {{ scope.row.type === 1 ? '人间碎记' : '厨神记' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="260">
          <template #default="scope">
            <div class="truncate">{{ scope.row.content || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="recordTime" label="记录时间" width="140"/>
        <el-table-column prop="createTime" label="创建时间" width="180"/>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showUpdateDialog(scope.row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="deleteMemorySubmit(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>

    <!-- 新增碎记弹窗 -->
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

    <!-- 编辑碎记弹窗 -->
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
import { Search, Plus } from '@element-plus/icons-vue'
import { defineAsyncComponent, reactive, ref } from 'vue'
import 'md-editor-v3/lib/style.css'
import { uploadFile } from '@/api/admin/file'
import { addMemory, deleteMemory, getMemoryDetail, getMemoryPageList, updateMemory } from '@/api/admin/memory'
import { showMessage, showModel } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))

// 搜索参数
const searchTitle = ref('')
const searchType = ref(1)

// 使用通用 CRUD 表格 composable（碎记接口使用 pageNum/pageSize 字段名）
const {
  tableData, tableLoading, current, size, total,
  getTableData, searchTableData, handleSizeChange
} = useCrudTable({
  fetchApi: getMemoryPageList,
  searchParams: () => ({
    title: searchTitle.value,
    type: searchType.value
  }),
  paginationFieldMap: { current: 'pageNum', size: 'pageSize' }
})

// 弹窗状态
const isMemoryAddEditorShow = ref(false)
const isMemoryUpdateEditorShow = ref(false)

// 表单默认值
const addFormDefault = { title: '', type: 1, recordTime: '', content: '' }
const updateFormDefault = { id: '', title: '', type: 1, recordTime: '', content: '' }

// 新增表单
const addForm = reactive({ ...addFormDefault })
const addFormRef = ref(null)

// 编辑表单
const updateForm = reactive({ ...updateFormDefault })
const updateFormRef = ref(null)

// 表单验证规则
const formRules = {
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '类型不能为空', trigger: 'change' }],
  recordTime: [{ required: true, message: '记录时间不能为空', trigger: 'change' }],
  content: [{ required: true, message: '内容不能为空', trigger: 'blur' }]
}

// 重置搜索
const reset = () => {
  searchTitle.value = ''
  searchType.value = 1
  searchTableData()
}

// 新增按钮点击
const addMemoryBtnClick = () => {
  addForm.type = searchType.value
  isMemoryAddEditorShow.value = true
}

// 图片上传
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

// 新增提交
const onAddSubmit = () => {
  addFormRef.value?.validate((valid) => {
    if (!valid) return
    addMemory(addForm).then((res) => {
      if (res.success) {
        showMessage('新增成功')
        Object.assign(addForm, addFormDefault)
        isMemoryAddEditorShow.value = false
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  })
}

// 编辑提交
const onUpdateSubmit = () => {
  updateFormRef.value?.validate((valid) => {
    if (!valid) return
    updateMemory(updateForm).then((res) => {
      if (res.success) {
        showMessage('更新成功')
        Object.assign(updateForm, updateFormDefault)
        isMemoryUpdateEditorShow.value = false
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  })
}

// 显示编辑弹窗
const showUpdateDialog = (row) => {
  getMemoryDetail(row.id).then((res) => {
    if (res.success) {
      Object.assign(updateForm, {
        id: res.data?.id || '',
        title: res.data?.title || '',
        type: res.data?.type || 1,
        recordTime: res.data?.recordTime || '',
        content: res.data?.content || ''
      })
      isMemoryUpdateEditorShow.value = true
    }
  })
}

// 删除碎记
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
  })
}

// 关闭弹窗
const closeAddDialog = () => {
  isMemoryAddEditorShow.value = false
  Object.assign(addForm, addFormDefault)
}

const closeUpdateDialog = () => {
  isMemoryUpdateEditorShow.value = false
  Object.assign(updateForm, updateFormDefault)
}

// 初始加载
getTableData()
</script>

<style scoped>
:deep(.el-form-item__content) { line-height: normal; }
:deep(.el-dialog__body) { padding-top: 20px; }
</style>
