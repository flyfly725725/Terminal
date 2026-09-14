<template>
  <div class="space-y-6">
    <header class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between"><div><h1 class="text-2xl font-bold text-gray-900 dark:text-white">碎记管理</h1><p class="mt-1 text-sm text-gray-500 dark:text-gray-400">管理您发布的所有碎记</p></div><button type="button" class="creator-primary-action w-full sm:w-auto" @click="openCreate"><el-icon><Plus /></el-icon>写碎记</button></header>
    <section class="creator-panel"><div class="memory-filter-grid"><div><span class="filter-label">关键词</span><el-input v-model="filters.title" clearable placeholder="搜索标题或内容" @clear="search" @keyup.enter="search"><template #prefix><el-icon><Search /></el-icon></template></el-input></div><div><span class="filter-label">类型</span><el-select v-model="filters.type" class="w-full" clearable placeholder="全部类型" @change="search"><el-option label="人间碎记" :value="1" /><el-option label="厨神记" :value="2" /></el-select></div><div class="flex gap-2"><el-button type="primary" :icon="Search" :loading="loading" @click="search">查询</el-button><el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button></div></div></section>
    <section class="creator-panel hidden overflow-hidden !p-0 md:block"><el-table :data="tableData" stripe v-loading="loading" style="width: 100%"><el-table-column prop="title" label="标题" min-width="190" show-overflow-tooltip /><el-table-column prop="type" label="类型" width="110" align="center"><template #default="scope"><el-tag :type="scope.row.type === 2 ? 'warning' : 'info'" size="small">{{ typeName(scope.row.type) }}</el-tag></template></el-table-column><el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip /><el-table-column prop="recordTime" label="记录日期" width="130" /><el-table-column prop="createTime" label="创建时间" width="170" /><el-table-column label="操作" width="140" fixed="right"><template #default="scope"><el-button type="primary" link size="small" @click="openEdit(scope.row)">编辑</el-button><el-button type="danger" link size="small" @click="remove(scope.row)">删除</el-button></template></el-table-column></el-table><div class="p-4"><el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadTable" @current-change="loadTable" /></div></section>

    <section v-loading="loading" class="space-y-3 md:hidden">
      <article v-for="item in tableData" :key="item.id" class="memory-card">
        <div class="flex items-start justify-between gap-3">
          <div class="min-w-0 flex-1">
            <h2 class="memory-card-title">{{ item.title }}</h2>
            <div class="mt-2 flex flex-wrap items-center gap-2 text-xs text-gray-500 dark:text-gray-400">
              <el-tag :type="item.type === 2 ? 'warning' : 'info'" size="small">{{ typeName(item.type) }}</el-tag>
              <span>{{ item.recordTime || '未记录日期' }}</span>
            </div>
          </div>
        </div>
        <p class="memory-card-content">{{ item.content || '暂无内容' }}</p>
        <div class="flex items-center justify-between gap-3 border-t border-gray-100 pt-3 dark:border-gray-700">
          <span class="truncate text-xs text-gray-400">{{ item.createTime }}</span>
          <div class="flex shrink-0 items-center gap-4">
            <button type="button" class="text-sm text-emerald-600 dark:text-emerald-400" @click="openEdit(item)">编辑</button>
            <button type="button" class="text-sm text-red-500" @click="remove(item)">删除</button>
          </div>
        </div>
      </article>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无碎记，随手写一条吧" />
    </section>

    <div v-if="total > 0" class="flex justify-center md:hidden">
      <el-pagination v-model:current-page="current" v-model:page-size="size" :total="total" small layout="prev, pager, next" @current-change="loadTable" />
    </div>

    <button type="button" class="creator-memory-fab sm:hidden" aria-label="写碎记" @click="openCreate"><el-icon><Plus /></el-icon><span>写碎记</span></button>
    <el-dialog v-model="editorVisible" class="memory-editor-dialog" fullscreen :show-close="false" :close-on-press-escape="false"><template #header><div class="flex items-center justify-between gap-3"><h2 class="text-lg font-semibold">{{ editing ? '编辑碎记' : '写碎记' }}</h2><div class="hidden gap-2 sm:flex"><el-button @click="editorVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">保存</el-button></div></div></template><el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="mx-auto max-w-5xl"><div class="grid grid-cols-1 gap-4 md:grid-cols-2"><el-form-item label="标题" prop="title"><el-input v-model="form.title" maxlength="100" show-word-limit clearable /></el-form-item><el-form-item label="类型" prop="type"><el-select v-model="form.type" class="w-full"><el-option label="人间碎记" :value="1" /><el-option label="厨神记" :value="2" /></el-select></el-form-item></div><el-form-item label="记录时间" prop="recordTime"><el-date-picker v-model="form.recordTime" type="date" value-format="YYYY-MM-DD" class="!w-full" /></el-form-item><el-form-item label="内容" prop="content"><MdEditor v-if="editorVisible" v-model="form.content" editor-id="creator-memory-editor" class="memory-editor" @onUploadImg="onUploadImg" /></el-form-item></el-form><div class="creator-mobile-dialog-actions sm:hidden"><el-button @click="editorVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">保存</el-button></div></el-dialog>
  </div>
</template>

<script setup lang="ts">
import { defineAsyncComponent, reactive, ref } from 'vue'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import { addCreatorMemory, deleteCreatorMemory, getCreatorMemoryDetail, getCreatorMemoryPageList, updateCreatorMemory } from '~/composables/useCreatorMemory'
import { uploadFile } from '~/composables/useBlogSettings'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({ layout: 'creator', middleware: 'creator-auth' })
useSeoMeta({ title: '碎记管理', robots: 'noindex, nofollow' })

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then(module => module.MdEditor))
const route = useRoute()
const filters = reactive<{ title: string; type: number | undefined }>({ title: '', type: undefined })
const tableData = ref<any[]>([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const editorVisible = ref(false)
const editing = ref(false)
const submitting = ref(false)
const formRef = ref<any>(null)
const defaultForm = () => ({ id: null as number | null, title: '', type: 1, recordTime: '', content: '' })
const form = reactive(defaultForm())
const rules = { title: [{ required: true, message: '标题不能为空', trigger: 'blur' }], type: [{ required: true, message: '请选择类型', trigger: 'change' }], recordTime: [{ required: true, message: '请选择记录时间', trigger: 'change' }], content: [{ required: true, message: '内容不能为空', trigger: 'blur' }] }
const typeName = (type: number) => type === 2 ? '厨神记' : '人间碎记'
const loadTable = async () => { loading.value = true; try { const res: any = await getCreatorMemoryPageList({ current: current.value, size: size.value, title: filters.title, type: filters.type }); const page = res?.data?.records ? res.data : res; tableData.value = page?.data || page?.records || []; current.value = Number(page?.current || current.value); size.value = Number(page?.size || size.value); total.value = Number(page?.total || 0) } catch { tableData.value = []; total.value = 0 } finally { loading.value = false } }
const search = () => { current.value = 1; loadTable() }
const resetSearch = () => { filters.title = ''; filters.type = undefined; search() }
const resetForm = () => Object.assign(form, defaultForm())
const openCreate = () => { editing.value = false; resetForm(); form.type = filters.type || 1; editorVisible.value = true }
const openEdit = async (row: any) => { const res: any = await getCreatorMemoryDetail(row.id); if (!res?.success) { showMessage(res?.message || '获取碎记失败', 'error'); return } editing.value = true; Object.assign(form, { id: res.data?.id || row.id, title: res.data?.title || '', type: res.data?.type || 1, recordTime: res.data?.recordTime || '', content: res.data?.content || '' }); editorVisible.value = true }
const onUploadImg = async (files: File[], callback: (urls: string[]) => void) => { const urls = await Promise.all(files.map(async file => { const body = new FormData(); body.append('file', file); const res: any = await uploadFile(body); return res?.success ? res.data?.url : '' })); callback(urls.filter(Boolean)) }
const submit = async () => { const valid = await formRef.value?.validate().catch(() => false); if (!valid || submitting.value) return; submitting.value = true; try { const res: any = await (editing.value ? updateCreatorMemory(form) : addCreatorMemory(form)); if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return } showMessage(editing.value ? '更新成功' : '新增成功'); editorVisible.value = false; resetForm(); await loadTable() } finally { submitting.value = false } }
const remove = async (row: any) => { try { await showModel('是否确定要删除该碎记？'); const res: any = await deleteCreatorMemory(row.id); if (!res?.success) { showMessage(res?.message || '删除失败', 'error'); return } showMessage('删除成功'); loadTable() } catch { /* 用户取消操作。 */ } }

onMounted(async () => { await loadTable(); if (route.query.action === 'write') openCreate() })
</script>

<style scoped>
.creator-panel { border: 1px solid #f3f4f6; border-radius: 12px; background: #fff; padding: 16px; }
.memory-filter-grid { display: grid; grid-template-columns: minmax(240px, 1fr) 220px auto; gap: 16px; align-items: end; }
.filter-label { display: block; margin-bottom: 7px; color: #6b7280; font-size: 12px; }
.memory-card { border: 1px solid #f3f4f6; border-radius: 12px; background: #fff; padding: 16px; }
.memory-card-title, .memory-card-content { display: -webkit-box; -webkit-box-orient: vertical; overflow: hidden; }
.memory-card-title { color: #111827; font-size: 16px; font-weight: 600; -webkit-line-clamp: 2; }
.memory-card-content { margin: 12px 0 0; color: #4b5563; font-size: 14px; line-height: 1.6; white-space: pre-wrap; -webkit-line-clamp: 3; }
.creator-memory-fab { position: fixed; right: 16px; bottom: 20px; z-index: 30; display: inline-flex; min-height: 44px; align-items: center; gap: 8px; padding: 0 20px; border: 0; border-radius: 999px; color: #fff; background: #10b981; box-shadow: 0 8px 20px rgba(16, 185, 129, .3); cursor: pointer; font-size: 14px; font-weight: 500; }
.creator-memory-fab:active { transform: scale(.96); }
:deep(.memory-editor-dialog .el-dialog__header) { position: sticky; top: 0; z-index: 10; padding: 12px 16px; background: var(--el-bg-color); border-bottom: 1px solid var(--el-border-color-lighter); }
:deep(.memory-editor-dialog .el-dialog__body) { padding: 12px 16px 88px; }
.memory-editor { height: 58vh; }
:deep(.creator-mobile-dialog-actions) { position: fixed; right: 0; bottom: 0; left: 0; z-index: 20; display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; padding: 12px; background: var(--el-bg-color); border-top: 1px solid var(--el-border-color-lighter); }
:global(.dark) .creator-panel { border-color: #374151; background: #1f2937; }
:global(.dark) .memory-card { border-color: #374151; background: #1f2937; }
:global(.dark) .memory-card-title { color: #f9fafb; }
:global(.dark) .memory-card-content { color: #d1d5db; }
@media (max-width: 760px) { .memory-filter-grid { grid-template-columns: 1fr; gap: 12px; } .memory-filter-grid > div:last-child :deep(.el-button) { flex: 1; } }
:deep(.md-editor) { min-height: 460px; }
@media (max-width: 640px) { .memory-editor { height: calc(100vh - 330px); min-height: 320px; } }
</style>
