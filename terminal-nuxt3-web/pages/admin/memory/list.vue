<template>
  <div class="space-y-4">
    <el-card shadow="never">
      <div class="flex flex-wrap items-center gap-3">
        <el-input v-model="searchTitle" class="!w-56" clearable placeholder="搜索标题关键词" @keyup.enter="loadTable">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="searchType" class="!w-40" clearable placeholder="全部类型">
          <el-option label="人间碎记" :value="1" />
          <el-option label="厨神记" :value="2" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="loadTable">查询</el-button>
        <el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <div class="mb-4 flex items-center justify-between gap-3">
        <div>
          <h1 class="text-lg font-semibold text-gray-900 dark:text-white">碎记管理</h1>
          <p class="mt-1 text-xs text-gray-400">记录日常片段与生活灵感。</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openAdd">新增碎记</el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="110" align="center">
          <template #default="scope"><el-tag :type="scope.row.type === 2 ? 'success' : 'info'" size="small">{{ memoryTypeName(scope.row.type) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
        <el-table-column prop="recordTime" label="记录时间" width="130" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="remove(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadTable" @current-change="loadTable" />
      </div>
    </el-card>

    <el-dialog v-model="editorVisible" fullscreen :show-close="false" :close-on-press-escape="false">
      <template #header>
        <div class="flex items-center justify-between gap-3">
          <h2 class="text-lg font-semibold">{{ editing ? '编辑碎记' : '新增碎记' }}</h2>
          <div class="flex gap-2"><el-button @click="editorVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="submit">保存</el-button></div>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="mx-auto max-w-5xl">
        <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
          <el-form-item label="标题" prop="title"><el-input v-model="form.title" maxlength="100" show-word-limit clearable placeholder="请输入标题" /></el-form-item>
          <el-form-item label="类型" prop="type"><el-select v-model="form.type" class="w-full"><el-option label="人间碎记" :value="1" /><el-option label="厨神记" :value="2" /></el-select></el-form-item>
        </div>
        <el-form-item label="记录时间" prop="recordTime"><el-date-picker v-model="form.recordTime" type="date" value-format="YYYY-MM-DD" class="!w-full" placeholder="请选择记录时间" /></el-form-item>
        <el-form-item label="内容" prop="content"><MdEditor v-if="editorVisible" v-model="form.content" editor-id="admin-memory-editor" @onUploadImg="onUploadImg" /></el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { defineAsyncComponent, reactive, ref } from 'vue'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import { getAdminMemoryDetail, getAdminMemoryPageList, addAdminMemory, updateAdminMemory, deleteAdminMemory } from '~/composables/useAdminMemory'
import { uploadFile } from '~/composables/useBlogSettings'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({ layout: 'admin', middleware: 'auth' })
useSeoMeta({ title: '碎记管理', robots: 'noindex, nofollow' })

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then(module => module.MdEditor))
const searchTitle = ref('')
const searchType = ref<number | undefined>(undefined)
const tableData = ref<any[]>([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const editorVisible = ref(false)
const editing = ref(false)
const submitLoading = ref(false)
const formRef = ref<any>(null)
const defaultForm = () => ({ id: null as number | null, title: '', type: 1, recordTime: '', content: '' })
const form = reactive(defaultForm())
const rules = {
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  recordTime: [{ required: true, message: '请选择记录时间', trigger: 'change' }],
  content: [{ required: true, message: '内容不能为空', trigger: 'blur' }]
}

const memoryTypeName = (type: number) => type === 2 ? '厨神记' : '人间碎记'
const loadTable = async () => {
  loading.value = true
  try {
    const res: any = await getAdminMemoryPageList({ current: current.value, size: size.value, title: searchTitle.value, type: searchType.value })
    const page = res?.data?.records ? res.data : res
    tableData.value = page?.data || page?.records || []
    current.value = Number(page?.current || current.value)
    size.value = Number(page?.size || size.value)
    total.value = Number(page?.total || 0)
  } catch {
    tableData.value = []
    total.value = 0
  } finally { loading.value = false }
}
const resetSearch = () => { searchTitle.value = ''; searchType.value = undefined; current.value = 1; loadTable() }
const resetForm = () => Object.assign(form, defaultForm())
const openAdd = () => { editing.value = false; resetForm(); form.type = searchType.value || 1; editorVisible.value = true }
const openEdit = async (row: any) => {
  const res: any = await getAdminMemoryDetail(row.id)
  if (!res?.success) { showMessage(res?.message || '获取碎记失败', 'error'); return }
  editing.value = true
  Object.assign(form, { id: res.data?.id || row.id, title: res.data?.title || '', type: res.data?.type || 1, recordTime: res.data?.recordTime || '', content: res.data?.content || '' })
  editorVisible.value = true
}
const onUploadImg = async (files: File[], callback: (urls: string[]) => void) => {
  const urls = await Promise.all(files.map(async file => {
    const body = new FormData(); body.append('file', file)
    const res: any = await uploadFile(body)
    return res?.success ? res.data?.url : ''
  }))
  callback(urls.filter(Boolean))
}
const submit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid || submitLoading.value) return
  submitLoading.value = true
  try {
    const res: any = await (editing.value ? updateAdminMemory(form) : addAdminMemory(form))
    if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return }
    showMessage(editing.value ? '更新成功' : '新增成功')
    editorVisible.value = false
    resetForm()
    await loadTable()
  } finally { submitLoading.value = false }
}
const remove = async (row: any) => {
  try {
    await showModel('是否确定要删除该碎记？')
    const res: any = await deleteAdminMemory(row.id)
    if (!res?.success) { showMessage(res?.message || '删除失败', 'error'); return }
    showMessage('删除成功')
    loadTable()
  } catch { /* 用户取消操作。 */ }
}

onMounted(loadTable)
</script>

<style scoped>
:deep(.md-editor) { min-height: 460px; }
@media (max-width: 640px) { :deep(.md-editor) { min-height: 55vh; } }
</style>
