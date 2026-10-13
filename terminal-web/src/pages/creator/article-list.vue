<template>
  <div class="creator-article-page" :class="{ 'editor-only': editorOnly }">
    <!-- 页面标题和操作栏 -->
    <div v-if="!editorOnly" class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">文章管理</h1>
        <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">管理您发布的所有文章</p>
      </div>
      <button
        @click="showPublishDialog"
        class="inline-flex items-center gap-2 px-4 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors"
      >
        <PlusIcon :size="16" />
        写文章
      </button>
    </div>

    <!-- 搜索和筛选栏 -->
    <div v-if="!editorOnly" class="article-filter-panel">
      <div class="article-filter-grid">
        <el-input
          v-model="searchTitle"
          placeholder="搜索文章标题"
          class="filter-control"
          @keyup.enter="searchArticles"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <div class="filter-actions">
          <el-button type="primary" :icon="Search" :loading="tableLoading" @click="searchArticles">查询</el-button>
          <el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button>
        </div>
      </div>
      <div class="article-status-tabs" role="tablist" aria-label="文章状态">
        <button
          v-for="option in statusOptions"
          :key="option.label"
          type="button"
          role="tab"
          :aria-selected="articleStatus === option.value"
          :class="{ active: articleStatus === option.value }"
          @click="selectStatus(option.value)"
        >
          {{ option.label }}
        </button>
      </div>
    </div>

    <!-- 文章列表 -->
    <div v-if="!editorOnly" ref="articleListRef" v-loading="tableLoading" class="creator-article-list">
      <article v-for="article in tableData" :key="article.id" class="article-item creator-article-item">
        <img v-if="article.cover" class="creator-article-cover" :src="article.cover" :alt="article.title + '封面'" />
        <div v-else class="creator-article-cover creator-article-cover-default" role="img" aria-label="暂无封面">
          <img :src="defaultCover" alt="" />
        </div>
        <div class="creator-article-content">
          <button type="button" class="creator-article-title" @click="goArticleDetail(article.id)">
            <span class="article-title">
              {{ article.title }}
            </span>
          </button>
          <div class="creator-article-stats">
            <span><Eye :size="14" aria-hidden="true" /> {{ article.readNum ?? 0 }}</span>
            <span><Heart :size="14" aria-hidden="true" /> {{ article.likeNum ?? 0 }}</span>
            <span><MessageCircle :size="14" aria-hidden="true" /> {{ article.commentNum ?? 0 }}</span>
          </div>
          <div class="article-meta creator-article-meta">
            <span v-if="article.createTime" class="article-date">{{ formatDate(article.createTime) }}</span>
            <span v-if="article.createTime" class="dot"></span>
            <span class="article-status" :class="article.isPublish ? 'published' : 'draft'">
              <CircleCheck v-if="article.isPublish" :size="14" aria-hidden="true" />
              <FilePenLine v-else :size="14" aria-hidden="true" />
              {{ article.isPublish ? '已发布' : '草稿' }}
            </span>
            <span v-if="article.isTop" class="dot"></span>
            <span v-if="article.isTop">置顶</span>
          </div>
        </div>
        <div class="creator-article-actions">
          <button type="button" @click="showUpdateDialog(article)" title="编辑文章">
            <Pencil :size="15" aria-hidden="true" />编辑
          </button>
          <button type="button" class="danger" @click="handleDelete(article)" title="删除文章">
            <Trash2 :size="15" aria-hidden="true" />删除
          </button>
        </div>
      </article>
      <div v-if="!tableLoading && tableData.length === 0" class="creator-article-empty">暂无符合条件的文章</div>
    </div>

    <!-- 分页固定在文章区下方 -->
    <div v-if="!editorOnly && total > 0" class="creator-pagination">
      <span class="creator-pagination-total">共 {{ total }} 篇</span>
      <div class="creator-pagination-controls">
        <el-select v-model="size" aria-label="每页条数" class="creator-page-size" @change="handleSizeChange">
          <el-option :value="10" label="10 条/页" />
          <el-option :value="20" label="20 条/页" />
          <el-option :value="50" label="50 条/页" />
        </el-select>
        <button type="button" aria-label="上一页" :disabled="current <= 1" @click="goToPage(current - 1)">
          <ChevronLeft :size="17" />
        </button>
        <span class="creator-page-number">{{ current }} / {{ pageCount }}</span>
        <button type="button" aria-label="下一页" :disabled="current >= pageCount" @click="goToPage(current + 1)">
          <ChevronRight :size="17" />
        </button>
      </div>
    </div>

    <!-- 发布/编辑文章弹窗 -->
    <el-dialog
      v-model="editorVisible"
      :fullscreen="true"
      :show-close="false"
      :close-on-press-escape="false"
      @closed="handleEditorClosed"
    >
      <template #header>
        <div class="flex items-center justify-between">
          <h4 class="font-medium text-lg">{{ isEditing ? '编辑文章' : '写文章' }}</h4>
          <div class="flex gap-2">
            <el-button @click="editorVisible = false">取消</el-button>
            <el-button @click="handleSubmit(0)">草稿</el-button>
            <el-button type="primary" @click="handleSubmit(1)">发布</el-button>
          </div>
        </div>
      </template>
      <el-form :model="articleForm" ref="articleFormRef" label-position="top" :rules="formRules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="articleForm.title" placeholder="请输入文章标题" maxlength="40" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <MdEditor
            v-if="editorVisible"
            v-model="articleForm.content"
            @onUploadImg="onUploadImg"
            :editor-id="isEditing ? 'updateEditor' : 'publishEditor'"
            style="height: 60vh"
          />
        </el-form-item>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <el-form-item label="封面" prop="cover">
            <el-upload
              class="flex items-center gap-4"
              action="#"
              :on-change="handleCoverChange"
              :auto-upload="false"
              :show-file-list="false"
            >
              <img v-if="articleForm.cover" :src="articleForm.cover" class="w-32 h-20 rounded object-cover"/>
              <el-icon v-else class="w-32 h-20 border-2 border-dashed border-gray-300 rounded flex items-center justify-center text-gray-400 cursor-pointer hover:border-emerald-500 transition-colors">
                <Plus/>
              </el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="摘要" prop="summary">
            <el-input v-model="articleForm.summary" :rows="3" type="textarea" placeholder="请输入文章摘要，不输入则自动生成"/>
          </el-form-item>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="articleForm.categoryId" clearable placeholder="请选择分类" class="w-full">
              <el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value"/>
            </el-select>
          </el-form-item>
          <el-form-item label="标签" prop="tags">
            <el-select
              v-model="articleForm.tags"
              multiple
              filterable
              remote
              reserve-keyword
              placeholder="请输入文章标签"
              :remote-method="remoteSearchTags"
              :loading="tagSelectLoading"
              class="w-full"
              allow-create
              default-first-option
            >
              <el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value"/>
            </el-select>
          </el-form-item>
        </div>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { defineAsyncComponent } from 'vue'
const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
import 'md-editor-v3/lib/style.css'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import {
  ChevronLeft, ChevronRight, CircleCheck, Eye, FilePenLine,
  Heart, MessageCircle, Pencil, Plus as PlusIcon, Trash2
} from 'lucide-vue-next'
import defaultCover from '@/assets/noimage.png'
import { showMessage, showModel } from '@/composables/util'
import { uploadFile } from '@/api/admin/file'
import { getCategorySelectList } from '@/api/creator/article'
import { getTagSelectList, searchTags } from '@/api/creator/article'
import {
  getCreatorArticlePageList,
  getCreatorArticleDetail,
  publishCreatorArticle,
  updateCreatorArticle,
  deleteCreatorArticle
} from '@/api/creator/article'

const router = useRouter()
const props = defineProps({
  editorOnly: {
    type: Boolean,
    default: false
  }
})
const emit = defineEmits(['close'])

// 搜索相关
const searchTitle = ref('')
const articleStatus = ref(null)
const statusOptions = [
  { label: '全部', value: null },
  { label: '已发布', value: 1 },
  { label: '草稿', value: 0 }
]

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const articleListRef = ref(null)
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
let listRequestId = 0

/**
 * 将文章创建时间转换为与前台列表一致的日期格式。
 */
function formatDate(value) {
  return String(value).slice(0, 10).replaceAll('-', '/')
}

// 加载文章列表
function loadArticles() {
  const requestId = ++listRequestId
  articleListRef.value?.scrollTo({ top: 0 })
  tableLoading.value = true
  getCreatorArticlePageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
    status: articleStatus.value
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

function searchArticles() {
  current.value = 1
  loadArticles()
}

/**
 * 切换文章状态时保留已输入的标题条件并重新查询。
 */
function selectStatus(status) {
  articleStatus.value = status
  searchArticles()
}

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  articleStatus.value = null
  current.value = 1
  loadArticles()
}

/**
 * 在文章分页中切换到指定页并刷新列表。
 */
function goToPage(page) {
  if (page < 1 || page > pageCount.value || page === current.value) return
  current.value = page
  loadArticles()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  current.value = 1
  loadArticles()
}

// 编辑器相关
const editorVisible = ref(props.editorOnly)
const isEditing = ref(false)
const articleFormRef = ref(null)
const articleForm = reactive({
  id: null,
  title: '',
  content: '',
  cover: '',
  summary: '',
  categoryId: null,
  tags: []
})

const formRules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 1, max: 40, message: '文章标题要求大于1个字符，小于40个字符', trigger: 'blur' }
  ],
  content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择文章分类', trigger: 'blur' }],
  tags: [{ required: true, message: '请选择文章标签', trigger: 'blur' }]
}

// 分类和标签
const categories = ref([])
const tags = ref([])
const tagSelectLoading = ref(false)

// 加载分类和标签
getCategorySelectList().then((e) => { categories.value = e.data })
getTagSelectList().then(res => { tags.value = res.data })

// 远程搜索标签
const remoteSearchTags = (query) => {
  if (query) {
    tagSelectLoading.value = true
    searchTags(query).then((e) => {
      if (e.success) tags.value = e.data
    }).finally(() => tagSelectLoading.value = false)
  }
}

// 显示发布弹窗
const showPublishDialog = () => {
  isEditing.value = false
  Object.assign(articleForm, { id: null, title: '', content: '', cover: '', summary: '', categoryId: null, tags: [] })
  editorVisible.value = true
}

/**
 * 独立编辑入口关闭后通知首页卸载编辑弹窗。
 */
const handleEditorClosed = () => {
  if (props.editorOnly) emit('close')
}

// 显示编辑弹窗
const showUpdateDialog = (row) => {
  isEditing.value = true
  getCreatorArticleDetail(row.id).then((res) => {
    if (res.success) {
      Object.assign(articleForm, {
        id: res.data.id,
        title: res.data.title,
        cover: res.data.cover,
        content: res.data.content,
        categoryId: res.data.categoryId,
        tags: res.data.tagIds,
        summary: res.data.summary
      })
      editorVisible.value = true
    }
  })
}

// 上传封面
const handleCoverChange = (file) => {
  let formData = new FormData()
  formData.append('file', file.raw)
  uploadFile(formData).then((e) => {
    if (e.success) {
      articleForm.cover = e.data.url
      showMessage('上传成功')
    }
  })
}

// 上传图片
const onUploadImg = async (files, callback) => {
  const res = await Promise.all(files.map((file) => {
    return new Promise((rev, rej) => {
      let formData = new FormData()
      formData.append("file", file)
      uploadFile(formData).then((res) => {
        callback([res.data.url])
      })
    })
  }))
}

// 提交文章
const handleSubmit = (status) => {
  articleFormRef.value?.validate((valid) => {
    if (!valid) return

    const submitFn = isEditing.value ? updateCreatorArticle : publishCreatorArticle
    submitFn({ ...articleForm, status }).then((res) => {
      if (res.success) {
        showMessage(isEditing.value ? '保存成功' : (status === 1 ? '发布成功' : '已保存为草稿'))
        editorVisible.value = false
        if (!props.editorOnly) loadArticles()
      }
    })
  })
}

// 删除文章
const handleDelete = (row) => {
  showModel('是否确定要删除该文章？').then(() => {
    deleteCreatorArticle(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        loadArticles()
      }
    })
  })
}

// 预览文章
const goArticleDetail = (articleId) => {
  router.push('/article/' + articleId)
}

// 初始加载
if (!props.editorOnly) loadArticles()
</script>

<style scoped>
:deep(.el-form-item__content) { line-height: normal; }
:deep(.el-dialog__body) { padding-top: 20px; }
.creator-article-page {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  gap: 16px;
}
.creator-article-page.editor-only { display: block; height: auto; }
.article-filter-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 12px;
  align-items: center;
}
.article-filter-panel {
  padding-bottom: 0;
  border-bottom: 1px solid #eee;
  container-type: inline-size;
}
.filter-control { width: 100% !important; min-width: 0; }
.filter-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(76px, 1fr));
  gap: 8px;
  min-width: 0;
}
.filter-actions :deep(.el-button + .el-button) { margin-left: 0; }
.filter-actions :deep(.el-button) { min-width: 0; }
.article-status-tabs { display: flex; align-items: center; gap: 24px; margin-top: 15px; }
.article-status-tabs button {
  min-height: 42px;
  padding: 0 2px;
  border: 0;
  border-bottom: 2px solid transparent;
  background: transparent;
  color: #888;
  font-size: 13px;
  cursor: pointer;
}
.article-status-tabs button:hover,
.article-status-tabs button.active { color: #059669; }
.article-status-tabs button.active { border-bottom-color: #10b981; font-weight: 600; }
.article-status-tabs button:focus-visible { outline: 2px solid #10b981; outline-offset: 2px; }

.creator-article-list {
  min-height: 0;
  flex: 1;
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-gutter: stable;
  container-type: inline-size;
}
.creator-article-item {
  display: flex;
  min-height: 102px;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
}
.creator-article-item:last-of-type { border-bottom: 0; }
.creator-article-cover {
  width: 108px;
  height: 76px;
  flex: 0 0 108px;
  border-radius: 5px;
  background: #f1f5f9;
  object-fit: cover;
}
.creator-article-cover-default {
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  border: 1px solid #e0e9e3;
  background: #edf2ee;
}
.creator-article-cover-default img { width: 25px; height: 25px; object-fit: contain; }
.creator-article-content { min-width: 0; flex: 1; }
.creator-article-title {
  max-width: 100%;
  padding: 0;
  border: 0;
  background: transparent;
  text-align: left;
  cursor: pointer;
}
.creator-article-title .article-title { margin-bottom: 0; overflow-wrap: anywhere; }
.creator-article-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 16px;
  margin-top: 5px;
  color: #888;
  font-size: 12px;
}
.creator-article-stats span { display: inline-flex; align-items: center; gap: 4px; white-space: nowrap; }
.creator-article-meta { flex-wrap: wrap; gap: 8px; margin-top: 6px; }
.creator-article-meta .article-date { margin-bottom: 0; font-size: 12px; }
.article-status { display: inline-flex; align-items: center; gap: 4px; font-weight: 600; }
.article-status.published { color: #059669; }
.article-status.draft { color: #b45309; }
.creator-article-actions { display: flex; flex: 0 0 auto; align-self: flex-end; gap: 4px; margin-bottom: -8px; }
.creator-article-actions button {
  display: inline-flex;
  min-height: 40px;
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
.creator-article-actions button:hover { background: #eef8f3; color: #059669; }
.creator-article-actions button.danger:hover { background: #fef2f2; color: #dc2626; }
.creator-article-empty { padding: 64px 0; color: #999; font-size: 14px; text-align: center; }
.creator-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 0 0;
  border-top: 1px solid #eee;
  color: #888;
  font-size: 12px;
}
.creator-pagination-controls { display: flex; align-items: center; gap: 8px; }
.creator-page-size { width: 106px; margin-right: 8px; }
.creator-pagination-controls button {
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
.creator-pagination-controls button:hover:not(:disabled) { border-color: #10b981; color: #059669; }
.creator-pagination-controls button:disabled { opacity: .4; cursor: not-allowed; }
.creator-page-number { min-width: 48px; text-align: center; white-space: nowrap; }
:global(.dark) .article-filter-panel,
:global(.dark) .creator-pagination { border-color: #252525; }
:global(.dark) .article-status.published { color: #34d399; }
:global(.dark) .article-status.draft { color: #fbbf24; }
:global(.dark) .creator-article-cover { background: #1e293b; }
:global(.dark) .creator-article-cover-default { border-color: #34443a; background: #202b24; }
:global(.dark) .creator-article-stats { color: #9ca3af; }
:global(.dark) .creator-article-actions button:hover { background: #123428; color: #34d399; }
:global(.dark) .creator-article-actions button.danger:hover { background: #3b1717; color: #f87171; }
:global(.dark) .creator-pagination-controls button { border-color: #333; color: #aaa; }

@container (max-width: 700px) {
  .article-filter-grid { grid-template-columns: minmax(0, 1fr) auto; }
}
@container (max-width: 440px) {
  .article-filter-grid { grid-template-columns: minmax(0, 1fr); gap: 10px; }
  .filter-actions { width: 100%; }
}
@container (max-width: 600px) {
  .creator-article-item { display: grid; grid-template-columns: 84px minmax(0, 1fr); min-height: 0; gap: 4px 12px; }
  .creator-article-cover { width: 84px; height: 70px; }
  .creator-article-actions { grid-column: 2; justify-content: flex-end; margin-left: 0; }
}
@container (max-width: 430px) {
  .creator-pagination { align-items: flex-start; flex-direction: column; }
}
</style>
