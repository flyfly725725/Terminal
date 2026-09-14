<template>
  <div class="space-y-6">
    <header class="flex flex-wrap items-center justify-between gap-4"><div><h1 class="text-2xl font-bold text-gray-900 dark:text-white">文章管理</h1><p class="mt-1 text-sm text-gray-500 dark:text-gray-400">管理您发布的所有文章</p></div><button type="button" class="creator-primary-action" @click="openCreate"><el-icon><EditPen /></el-icon>写文章</button></header>

    <section class="creator-panel"><div class="article-filter-grid"><el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" :shortcuts="shortcuts" class="filter-control" @change="search" /><el-input v-model="filters.title" class="filter-control" clearable placeholder="搜索文章标题" @clear="search" @keyup.enter="search"><template #prefix><el-icon><Search /></el-icon></template></el-input><el-select v-model="filters.status" class="filter-control" clearable placeholder="全部状态" @change="search"><el-option label="已发布" :value="1" /><el-option label="草稿" :value="0" /></el-select><div class="flex gap-2"><el-button type="primary" :icon="Search" :loading="loading" @click="search">查询</el-button><el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button></div></div></section>

    <section class="creator-panel overflow-hidden !p-0"><el-table :data="tableData" stripe v-loading="loading" style="width: 100%"><el-table-column prop="id" label="ID" width="80" /><el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip /><el-table-column label="封面" width="86"><template #default="scope"><el-image v-if="scope.row.cover" :src="scope.row.cover" :preview-src-list="[scope.row.cover]" fit="cover" class="h-10 w-14 rounded" /><span v-else class="text-xs text-gray-400">无</span></template></el-table-column><el-table-column label="状态" width="100" align="center"><template #default="scope"><el-tag :type="scope.row.isPublish ? 'success' : 'warning'" size="small">{{ scope.row.isPublish ? '已发布' : '草稿' }}</el-tag></template></el-table-column><el-table-column prop="createTime" label="创建时间" width="170" /><el-table-column label="操作" width="220" fixed="right"><template #default="scope"><el-button type="primary" link size="small" @click="openEdit(scope.row)">编辑</el-button><el-button type="primary" link size="small" @click="preview(scope.row.id)">预览</el-button><el-button type="danger" link size="small" @click="remove(scope.row)">删除</el-button></template></el-table-column></el-table><div class="p-4"><el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadTable" @current-change="loadTable" /></div></section>

    <el-dialog v-model="editorVisible" fullscreen :show-close="false" :close-on-press-escape="false"><template #header><div class="flex items-center justify-between gap-3"><h2 class="text-lg font-semibold">{{ editing ? '编辑文章' : '写文章' }}</h2><div class="flex gap-2"><el-button @click="editorVisible = false">取消</el-button><el-button @click="submit(0)">保存草稿</el-button><el-button type="primary" :loading="submitting" @click="submit(1)">发布</el-button></div></div></template><el-form ref="formRef" :model="articleForm" :rules="rules" label-position="top" class="mx-auto max-w-6xl"><el-form-item label="标题" prop="title"><el-input v-model="articleForm.title" maxlength="40" show-word-limit clearable placeholder="请输入文章标题" /></el-form-item><el-form-item label="内容" prop="content"><MdEditor v-if="editorVisible" v-model="articleForm.content" :editor-id="editing ? 'creator-article-edit' : 'creator-article-new'" @onUploadImg="onUploadImg" /></el-form-item><div class="grid grid-cols-1 gap-4 md:grid-cols-2"><el-form-item label="封面"><el-upload action="#" :auto-upload="false" :show-file-list="false" :on-change="handleCoverChange"><img v-if="articleForm.cover" :src="articleForm.cover" alt="文章封面" class="h-20 w-32 rounded object-cover"><el-icon v-else class="flex h-20 w-32 items-center justify-center rounded border-2 border-dashed text-gray-400"><Plus /></el-icon></el-upload></el-form-item><el-form-item label="摘要"><el-input v-model="articleForm.summary" type="textarea" :rows="3" placeholder="请输入摘要，不填写则自动生成" /></el-form-item></div><div class="grid grid-cols-1 gap-4 md:grid-cols-2"><el-form-item label="分类" prop="categoryId"><el-select v-model="articleForm.categoryId" class="w-full" clearable placeholder="请选择分类"><el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item><el-form-item label="标签" prop="tags"><el-select v-model="articleForm.tags" class="w-full" multiple filterable remote reserve-keyword allow-create default-first-option :remote-method="searchTagOptions" :loading="tagLoading" placeholder="选择或创建标签"><el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item></div></el-form></el-dialog>
  </div>
</template>

<script setup lang="ts">
import { defineAsyncComponent, reactive, ref } from 'vue'
import { EditPen, Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import { getCreatorArticleDetail, getCreatorArticlePageList, publishCreatorArticle, updateCreatorArticle, deleteCreatorArticle, getCreatorCategorySelectList, getCreatorTagSelectList, searchCreatorTags } from '~/composables/useCreatorArticle'
import { uploadFile } from '~/composables/useBlogSettings'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({ layout: 'creator', middleware: 'creator-auth' })
useSeoMeta({ title: '文章管理', robots: 'noindex, nofollow' })

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then(module => module.MdEditor))
const route = useRoute()
const router = useRouter()
const filters = reactive<{ title: string; status: number | undefined }>({ title: '', status: undefined })
const dateRange = ref<string[]>([])
const tableData = ref<any[]>([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const editorVisible = ref(false)
const editing = ref(false)
const submitting = ref(false)
const formRef = ref<any>(null)
const defaultForm = () => ({ id: null as number | null, title: '', content: '', cover: '', summary: '', categoryId: null as number | null, tags: [] as Array<string | number> })
const articleForm = reactive(defaultForm())
const categories = ref<any[]>([])
const tags = ref<any[]>([])
const tagLoading = ref(false)
const rules = { title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }], content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }], categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }], tags: [{ required: true, message: '请选择标签', trigger: 'change' }] }
const shortcuts = [{ text: '最近一周', value: () => dateRangeFrom(7) }, { text: '最近一个月', value: () => dateRangeFrom(30) }, { text: '最近三个月', value: () => dateRangeFrom(90) }]
const dateRangeFrom = (days: number) => { const end = new Date(); const start = new Date(); start.setDate(start.getDate() - days); return [start, end] }

const loadTable = async () => { loading.value = true; try { const res: any = await getCreatorArticlePageList({ current: current.value, size: size.value, title: filters.title, status: filters.status, startDate: dateRange.value?.[0], endDate: dateRange.value?.[1] }); const page = res?.data?.records ? res.data : res; tableData.value = page?.data || page?.records || []; current.value = Number(page?.current || current.value); size.value = Number(page?.size || size.value); total.value = Number(page?.total || 0) } catch { tableData.value = []; total.value = 0 } finally { loading.value = false } }
const search = () => { current.value = 1; loadTable() }
const resetSearch = () => { filters.title = ''; filters.status = undefined; dateRange.value = []; search() }
const loadOptions = async () => { const [categoryRes, tagRes] = await Promise.allSettled([getCreatorCategorySelectList(), getCreatorTagSelectList()]); if (categoryRes.status === 'fulfilled') categories.value = (categoryRes.value as any)?.data || []; if (tagRes.status === 'fulfilled') tags.value = (tagRes.value as any)?.data || [] }
const resetForm = () => Object.assign(articleForm, defaultForm())
const openCreate = () => { editing.value = false; resetForm(); editorVisible.value = true }
const openEdit = async (row: any) => { const res: any = await getCreatorArticleDetail(row.id); if (!res?.success) { showMessage(res?.message || '获取文章失败', 'error'); return } editing.value = true; Object.assign(articleForm, { id: res.data?.id || row.id, title: res.data?.title || '', content: res.data?.content || '', cover: res.data?.cover || '', summary: res.data?.summary || '', categoryId: res.data?.categoryId || null, tags: res.data?.tagIds || [] }); editorVisible.value = true }
const upload = async (file: File) => { const body = new FormData(); body.append('file', file); return uploadFile(body) }
const handleCoverChange = async (file: any) => { if (!file.raw) return; const res: any = await upload(file.raw); if (!res?.success) { showMessage(res?.message || '上传失败', 'error'); return } articleForm.cover = res.data?.url || ''; showMessage('上传成功') }
const onUploadImg = async (files: File[], callback: (urls: string[]) => void) => { const urls = await Promise.all(files.map(async file => { const res: any = await upload(file); return res?.success ? res.data?.url : '' })); callback(urls.filter(Boolean)) }
const searchTagOptions = async (query: string) => { if (!query) return; tagLoading.value = true; try { const res: any = await searchCreatorTags(query); if (res?.success) tags.value = res.data || [] } finally { tagLoading.value = false } }
const submit = async (status: number) => { const valid = await formRef.value?.validate().catch(() => false); if (!valid || submitting.value) return; submitting.value = true; try { const payload = { ...articleForm, status }; const res: any = await (editing.value ? updateCreatorArticle(payload) : publishCreatorArticle(payload)); if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return } showMessage(editing.value ? '保存成功' : status === 1 ? '发布成功' : '草稿已保存'); editorVisible.value = false; resetForm(); await loadTable() } finally { submitting.value = false } }
const remove = async (row: any) => { try { await showModel('是否确定要删除该文章？'); const res: any = await deleteCreatorArticle(row.id); if (!res?.success) { showMessage(res?.message || '删除失败', 'error'); return } showMessage('删除成功'); loadTable() } catch { /* 用户取消操作。 */ } }
const preview = (id: number) => router.push('/article/' + id)

onMounted(async () => { await Promise.all([loadOptions(), loadTable()]); if (route.query.action === 'write') openCreate() })
</script>

<style scoped>
.creator-panel { border: 1px solid #f3f4f6; border-radius: 12px; background: #fff; padding: 16px; }
.article-filter-grid { display: grid; grid-template-columns: minmax(240px, 1.1fr) minmax(180px, 1fr) 150px auto; gap: 12px; align-items: center; }
.filter-control { width: 100% !important; min-width: 0; }
:global(.dark) .creator-panel { border-color: #374151; background: #1f2937; }
@media (max-width: 1050px) { .article-filter-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } .article-filter-grid > div:last-child { justify-content: flex-end; } }
@media (max-width: 640px) { .article-filter-grid { grid-template-columns: 1fr; } .article-filter-grid > div:last-child :deep(.el-button) { flex: 1; } }
:deep(.md-editor) { min-height: 480px; }
</style>
