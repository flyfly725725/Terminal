<template>
  <div class="space-y-6">
    <header class="flex flex-wrap items-center justify-between gap-4"><div><h1 class="text-2xl font-bold text-gray-900 dark:text-white">知识库管理</h1><p class="mt-1 text-sm text-gray-500 dark:text-gray-400">管理您创建的所有知识库</p></div><button type="button" class="creator-primary-action" @click="openCreate"><el-icon><Plus /></el-icon>新建知识库</button></header>
    <section class="creator-panel"><div class="flex flex-wrap items-center gap-3"><el-input v-model="filters.title" class="!w-60" clearable placeholder="搜索知识库标题" @keyup.enter="loadTable"><template #prefix><el-icon><Search /></el-icon></template></el-input><el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" class="!w-72" @change="loadTable" /><el-button type="primary" :icon="Search" @click="loadTable">查询</el-button><el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button></div></section>
    <section class="creator-panel overflow-hidden !p-0"><el-table :data="tableData" stripe v-loading="loading" style="width: 100%"><el-table-column prop="id" label="ID" width="80" /><el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip /><el-table-column label="封面" width="86"><template #default="scope"><el-image v-if="scope.row.cover" :src="scope.row.cover" :preview-src-list="[scope.row.cover]" class="h-10 w-14 rounded" fit="cover" /><span v-else class="text-xs text-gray-400">无</span></template></el-table-column><el-table-column prop="summary" label="简介" min-width="220" show-overflow-tooltip /><el-table-column label="发布状态" width="110" align="center"><template #default="scope"><el-switch v-model="scope.row.isPublish" @change="togglePublish(scope.row)" /></template></el-table-column><el-table-column prop="createTime" label="创建时间" width="170" /><el-table-column label="操作" width="230" fixed="right"><template #default="scope"><el-button type="primary" link size="small" @click="openEdit(scope.row)">编辑</el-button><el-button type="primary" link size="small" @click="openCatalog(scope.row)">目录管理</el-button><el-button type="danger" link size="small" @click="remove(scope.row)">删除</el-button></template></el-table-column></el-table><div class="p-4"><el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadTable" @current-change="loadTable" /></div></section>

    <FormDialog ref="formDialogRef" :title="editing ? '编辑知识库' : '新建知识库'" width="560px" @submit="submitWiki"><el-form ref="formRef" :model="wikiForm" :rules="rules" label-position="top"><el-form-item label="标题" prop="title"><el-input v-model="wikiForm.title" maxlength="50" show-word-limit clearable /></el-form-item><el-form-item label="封面"><el-upload action="#" :auto-upload="false" :show-file-list="false" :on-change="handleCoverChange"><img v-if="wikiForm.cover" :src="wikiForm.cover" alt="知识库封面" class="h-20 w-32 rounded object-cover"><el-icon v-else class="flex h-20 w-32 items-center justify-center rounded border-2 border-dashed text-gray-400"><Plus /></el-icon></el-upload></el-form-item><el-form-item label="简介" prop="summary"><el-input v-model="wikiForm.summary" type="textarea" :rows="3" maxlength="250" show-word-limit /></el-form-item></el-form></FormDialog>

    <el-dialog v-model="catalogVisible" title="目录管理" width="620px" :close-on-click-modal="false"><div class="space-y-3"><div class="flex justify-end"><el-button type="primary" size="small" :icon="Plus" @click="addCatalog">添加一级目录</el-button></div><p v-if="!catalogs.length" class="py-8 text-center text-sm text-gray-400">暂无目录</p><div v-for="(item, index) in catalogs" :key="item.id || `root-${index}`" class="rounded border border-gray-200 p-3 dark:border-gray-700"><div class="flex gap-2"><el-input v-model="item.title" placeholder="目录标题" /><el-button type="danger" link @click="removeCatalog(index)">删除</el-button><el-button type="primary" link @click="addChild(index)">添加子目录</el-button></div><div v-for="(child, childIndex) in item.children || []" :key="child.id || `child-${index}-${childIndex}`" class="mt-2 flex gap-2 pl-6"><el-input v-model="child.title" placeholder="子目录标题" /><el-button type="danger" link @click="removeChild(index, childIndex)">删除</el-button></div></div></div><template #footer><el-button @click="catalogVisible = false">取消</el-button><el-button type="primary" :loading="catalogSaving" @click="saveCatalog">保存</el-button></template></el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import FormDialog from '~/components/FormDialog.vue'
import { uploadFile } from '~/composables/useBlogSettings'
import { addCreatorWiki, deleteCreatorWiki, getCreatorWikiCatalogList, getCreatorWikiPageList, updateCreatorWiki, updateCreatorWikiCatalog, updateCreatorWikiPublishStatus } from '~/composables/useCreatorWiki'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({ layout: 'creator', middleware: 'creator-auth' })
useSeoMeta({ title: '知识库管理', robots: 'noindex, nofollow' })

const route = useRoute()
const filters = reactive({ title: '' })
const dateRange = ref<string[]>([])
const tableData = ref<any[]>([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const loadTable = async () => { loading.value = true; try { const res: any = await getCreatorWikiPageList({ current: current.value, size: size.value, title: filters.title, startDate: dateRange.value?.[0], endDate: dateRange.value?.[1] }); const page = res?.data?.records ? res.data : res; tableData.value = page?.data || page?.records || []; current.value = Number(page?.current || current.value); size.value = Number(page?.size || size.value); total.value = Number(page?.total || 0) } catch { tableData.value = []; total.value = 0 } finally { loading.value = false } }
const resetSearch = () => { filters.title = ''; dateRange.value = []; current.value = 1; loadTable() }

const formDialogRef = ref<any>(null)
const formRef = ref<any>(null)
const editing = ref(false)
const defaultForm = () => ({ id: null as number | null, title: '', cover: '', summary: '' })
const wikiForm = reactive(defaultForm())
const rules = { title: [{ required: true, message: '请输入知识库标题', trigger: 'blur' }] }
const openCreate = () => { editing.value = false; Object.assign(wikiForm, defaultForm()); formDialogRef.value?.open() }
const openEdit = (row: any) => { editing.value = true; Object.assign(wikiForm, { id: row.id, title: row.title || '', cover: row.cover || '', summary: row.summary || '' }); formDialogRef.value?.open() }
const handleCoverChange = async (file: any) => { if (!file.raw) return; const body = new FormData(); body.append('file', file.raw); const res: any = await uploadFile(body); if (!res?.success) { showMessage(res?.message || '上传失败', 'error'); return } wikiForm.cover = res.data?.url || ''; showMessage('上传成功') }
const submitWiki = async () => { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; formDialogRef.value?.showBtnLoading(); try { const res: any = await (editing.value ? updateCreatorWiki(wikiForm) : addCreatorWiki(wikiForm)); if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return } showMessage(editing.value ? '更新成功' : '创建成功'); formDialogRef.value?.close(); await loadTable() } finally { formDialogRef.value?.closeBtnLoading() } }
const togglePublish = async (row: any) => { const next = Boolean(row.isPublish); const res: any = await updateCreatorWikiPublishStatus(row.id, next); if (!res?.success) { row.isPublish = !next; showMessage(res?.message || '操作失败', 'error'); return } showMessage(next ? '已发布' : '已取消发布') }
const remove = async (row: any) => { try { await showModel('是否确定要删除该知识库？'); const res: any = await deleteCreatorWiki(row.id); if (!res?.success) { showMessage(res?.message || '删除失败', 'error'); return } showMessage('删除成功'); loadTable() } catch { /* 用户取消操作。 */ } }

const catalogVisible = ref(false)
const catalogSaving = ref(false)
const currentWikiId = ref<number | null>(null)
const catalogs = ref<any[]>([])
const openCatalog = async (row: any) => { currentWikiId.value = row.id; catalogVisible.value = true; const res: any = await getCreatorWikiCatalogList(row.id); catalogs.value = res?.success ? res.data || [] : [] }
const addCatalog = () => catalogs.value.push({ title: '', sort: catalogs.value.length + 1, children: [] })
const addChild = (index: number) => { catalogs.value[index].children ||= []; catalogs.value[index].children.push({ title: '', sort: catalogs.value[index].children.length + 1 }) }
const removeCatalog = (index: number) => catalogs.value.splice(index, 1)
const removeChild = (index: number, childIndex: number) => catalogs.value[index].children.splice(childIndex, 1)
const saveCatalog = async () => { if (!currentWikiId.value) return; catalogSaving.value = true; try { const res: any = await updateCreatorWikiCatalog(currentWikiId.value, catalogs.value); if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return } showMessage('目录保存成功'); catalogVisible.value = false } finally { catalogSaving.value = false } }

onMounted(async () => { await loadTable(); if (route.query.action === 'write') openCreate() })
</script>

<style scoped>
.creator-panel { border: 1px solid #f3f4f6; border-radius: 12px; background: #fff; padding: 16px; }
:global(.dark) .creator-panel { border-color: #374151; background: #1f2937; }
</style>
