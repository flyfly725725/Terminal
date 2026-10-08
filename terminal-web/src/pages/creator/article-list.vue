<template>
  <div class="space-y-6">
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
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
        </svg>
        写文章
      </button>
    </div>

    <!-- 搜索和筛选栏 -->
    <div v-if="!editorOnly" class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-4">
      <div class="article-filter-grid">
        <el-date-picker
          v-model="pickDate"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          :shortcuts="shortcuts"
          placement="bottom-start"
          :fallback-placements="['bottom-start']"
          popper-class="creator-article-date-popper"
          class="filter-control"
          @change="handleDateChange"
        />
        <el-input
          v-model="searchTitle"
          placeholder="搜索文章标题"
          clearable
          class="filter-control"
          @clear="searchArticles"
          @keyup.enter="searchArticles"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="articleStatus" placeholder="全部文章状态" clearable class="filter-control"
          @change="searchArticles">
          <el-option label="已发布" :value="1"/>
          <el-option label="草稿" :value="0"/>
        </el-select>
        <div class="filter-actions">
          <el-button type="primary" :icon="Search" :loading="tableLoading" @click="searchArticles">查询</el-button>
          <el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button>
        </div>
      </div>
    </div>

    <!-- 文章列表 -->
    <div v-if="!editorOnly" class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 overflow-hidden">
      <el-table :data="tableData" v-loading="tableLoading" stripe>
        <el-table-column prop="id" label="ID" width="80"/>
        <el-table-column prop="title" label="标题" max-width="140" show-overflow-tooltip/>
        <el-table-column label="封面" width="120">
          <template #default="scope">
            <el-image
              v-if="scope.row.cover"
              :src="scope.row.cover"
              class="w-10 h-10 rounded object-cover"
              :preview-src-list="[scope.row.cover]"
              fit="cover"
            />
            <span v-else class="text-gray-400">无</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="140" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.isPublish" type="success" size="small">已发布</el-tag>
            <el-tag v-else type="warning" size="small">草稿</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="200"/>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showUpdateDialog(scope.row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="goArticleDetail(scope.row.id)">预览</el-button>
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
          @current-change="loadArticles"
        />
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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { defineAsyncComponent } from 'vue'
const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
import 'md-editor-v3/lib/style.css'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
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
const pickDate = ref([])
const startDate = ref(null)
const endDate = ref(null)

const shortcuts = [
  { text: '最近一周', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 7); return [start, end] } },
  { text: '最近一个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 30); return [start, end] } },
  { text: '最近三个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 90); return [start, end] } },
]

const handleDateChange = (range) => {
  startDate.value = range?.[0] || null
  endDate.value = range?.[1] || null
  searchArticles()
}

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const current = ref(1)
const total = ref(0)
const size = ref(10)

// 加载文章列表
function loadArticles() {
  tableLoading.value = true
  getCreatorArticlePageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
    status: articleStatus.value,
    startDate: startDate.value,
    endDate: endDate.value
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

function searchArticles() {
  current.value = 1
  loadArticles()
}

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  articleStatus.value = null
  pickDate.value = []
  startDate.value = null
  endDate.value = null
  current.value = 1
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
.article-filter-grid {
  display: grid;
  grid-template-columns: minmax(260px, 320px) minmax(180px, 1fr) 150px minmax(168px, max-content);
  gap: 12px;
  align-items: center;
}
.filter-control { width: 100% !important; min-width: 0; }
.filter-actions {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(2, max-content);
  gap: 12px;
  min-width: 168px;
  white-space: nowrap;
}
.filter-actions :deep(.el-button + .el-button) { margin-left: 0; }

@media (max-width: 1100px) {
  .article-filter-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .filter-actions { justify-content: end; }
}

@media (max-width: 640px) {
  .article-filter-grid { grid-template-columns: 1fr; gap: 10px; }
  .filter-actions { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .filter-actions :deep(.el-button) { flex: 1; }
}
</style>
