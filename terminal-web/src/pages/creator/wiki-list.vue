<template>
  <div class="space-y-6">
    <!-- 搜索栏 -->
    <div class="wiki-filter-panel bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 p-4">
      <div class="wiki-filter-grid">
        <el-input
          v-model="searchTitle"
          placeholder="搜索知识库标题"
          clearable
          class="wiki-filter-control"
          @clear="loadWikis"
          @keyup.enter="loadWikis"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-date-picker
          v-model="pickDate"
          type="daterange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          :shortcuts="shortcuts"
          @change="datepickerChange"
          class="wiki-filter-control"
        />
        <div class="wiki-filter-actions">
          <el-button type="primary" :loading="tableLoading" @click="loadWikis">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <button type="button" @click="showAddDialog"
                  class="inline-flex items-center justify-center gap-2 whitespace-nowrap px-3 py-2
                         bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
            </svg>
            新建知识库
          </button>
        </div>
      </div>
    </div>

    <!-- 知识库列表 -->
    <div class="wiki-list-panel bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700">
      <el-table :data="tableData" v-loading="tableLoading" class="wiki-table" stripe>
        <el-table-column type="index" label="ID" width="48"
                         :index="index => (current - 1) * size + index + 1"/>
        <el-table-column prop="title" label="标题" width="120" show-overflow-tooltip/>
        <el-table-column label="封面" width="52">
          <template #default="scope">
            <el-image
              v-if="scope.row.cover"
              :src="scope.row.cover"
              class="w-7 h-7 rounded object-cover"
              :preview-src-list="[scope.row.cover]"
              fit="cover"
            />
            <span v-else class="text-gray-400">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="summary" label="简介" min-width="120"
                         class-name="wiki-summary-column" show-overflow-tooltip/>
        <el-table-column label="发布状态" width="70" align="center" class-name="wiki-publish-column">
          <template #default="scope">
            <el-switch
              v-model="scope.row.isPublish"
              @change="handlePublishStatusChange(scope.row)"
              active-color="#10b981"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="150"/>
        <el-table-column label="操作" width="148" align="right" header-align="center">
          <template #default="scope">
            <div class="wiki-row-actions">
              <el-button type="primary" link size="small" @click="showUpdateDialog(scope.row)">编辑</el-button>
              <el-button type="primary" link size="small" @click="showCatalogDialog(scope.row)">管理</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-loading="tableLoading" class="wiki-compact-list">
        <article v-for="(item, index) in tableData" :key="item.id" class="wiki-compact-item">
          <div class="wiki-compact-heading">
            <el-image v-if="item.cover" :src="item.cover" class="wiki-compact-cover"
                      :preview-src-list="[item.cover]" fit="cover" />
            <h2>{{ item.title }}</h2>
          </div>
          <p class="wiki-compact-summary">{{ item.summary || '暂无简介' }}</p>
          <div class="wiki-compact-meta">
            <span>ID：{{ (current - 1) * size + index + 1 }}</span>
            <span>创建时间：{{ item.createTime }}</span>
          </div>
          <div class="wiki-compact-footer">
            <label class="wiki-compact-status">
              <span>发布状态</span>
              <el-switch v-model="item.isPublish" aria-label="发布状态"
                         @change="handlePublishStatusChange(item)" active-color="#10b981" />
            </label>
            <div class="wiki-row-actions">
              <el-button type="primary" link size="small" @click="showUpdateDialog(item)">编辑</el-button>
              <el-button type="primary" link size="small" @click="showCatalogDialog(item)">目录管理</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(item)">删除</el-button>
            </div>
          </div>
        </article>
        <el-empty v-if="!tableLoading && !tableData.length" description="暂无知识库" />
      </div>

      <!-- 分页 -->
      <div class="wiki-pagination">
        <el-pagination
          v-model:current-page="current"
          v-model:page-size="size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          :pager-count="5"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="loadWikis"
        />
      </div>
    </div>

    <!-- 新增/编辑知识库弹窗 -->
    <FormDialog ref="formDialogRef" :title="isEditing ? '编辑知识库' : '新建知识库'" @submit="handleSubmit">
      <el-form :model="wikiForm" ref="wikiFormRef" label-width="80px" :rules="formRules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="wikiForm.title" placeholder="请输入知识库标题" maxlength="50" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="封面" prop="cover">
          <el-upload
            class="flex items-center gap-4"
            action="#"
            :on-change="handleCoverChange"
            :auto-upload="false"
            :show-file-list="false"
          >
            <img v-if="wikiForm.cover" :src="wikiForm.cover" class="w-32 h-20 rounded object-cover"/>
            <el-icon v-else class="w-32 h-20 border-2 border-dashed border-gray-300 rounded flex items-center justify-center text-gray-400 cursor-pointer hover:border-emerald-500 transition-colors">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="简介" prop="summary">
          <el-input v-model="wikiForm.summary" :rows="3" type="textarea" placeholder="请输入知识库简介" maxlength="250" show-word-limit/>
        </el-form-item>
      </el-form>
    </FormDialog>

    <CreatorWikiCatalogDialog ref="catalogDialogRef" @saved="loadWikis"/>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { format } from 'date-fns'
import { showMessage, showModel } from '@/composables/util'
import { uploadFile } from '@/api/admin/file'
import FormDialog from '@/components/FormDialog.vue'
import CreatorWikiCatalogDialog from '@/components/CreatorWikiCatalogDialog.vue'
import {
  getCreatorWikiPageList,
  addCreatorWiki,
  updateCreatorWiki,
  deleteCreatorWiki,
  updateCreatorWikiPublishStatus
} from '@/api/creator/wiki'

// 搜索相关
const searchTitle = ref('')
const pickDate = ref('')
const startDate = ref(null)
const endDate = ref(null)

const shortcuts = [
  { text: '最近一周', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 7); return [start, end] } },
  { text: '最近一个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 30); return [start, end] } },
  { text: '最近三个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 90); return [start, end] } },
]

const datepickerChange = (e) => {
  startDate.value = e ? format(e[0], 'yyyy-MM-dd') : null
  endDate.value = e ? format(e[1], 'yyyy-MM-dd') : null
}

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const current = ref(1)
const total = ref(0)
const size = ref(10)

// 加载知识库列表
function loadWikis() {
  tableLoading.value = true
  getCreatorWikiPageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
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

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  loadWikis()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  loadWikis()
}

// 表单相关
const formDialogRef = ref(null)
const wikiFormRef = ref(null)
const isEditing = ref(false)
const wikiForm = reactive({
  id: null,
  title: '',
  cover: '',
  summary: ''
})

const formRules = {
  title: [{ required: true, message: '请输入知识库标题', trigger: 'blur' }]
}

// 显示新增弹窗
const showAddDialog = () => {
  isEditing.value = false
  Object.assign(wikiForm, { id: null, title: '', cover: '', summary: '' })
  formDialogRef.value.open()
}

// 显示编辑弹窗
const showUpdateDialog = (row) => {
  isEditing.value = true
  Object.assign(wikiForm, { id: row.id, title: row.title, cover: row.cover, summary: row.summary })
  formDialogRef.value.open()
}

// 上传封面
const handleCoverChange = (file) => {
  let formData = new FormData()
  formData.append('file', file.raw)
  uploadFile(formData).then((e) => {
    if (e.success) {
      wikiForm.cover = e.data.url
      showMessage('上传成功')
    }
  })
}

// 提交表单
const handleSubmit = () => {
  wikiFormRef.value?.validate((valid) => {
    if (!valid) return

    formDialogRef.value.showBtnLoading()
    const submitFn = isEditing.value ? updateCreatorWiki : addCreatorWiki
    submitFn(wikiForm).then((res) => {
      if (res.success) {
        showMessage(isEditing.value ? '更新成功' : '创建成功')
        formDialogRef.value.close()
        loadWikis()
      }
    }).finally(() => {
      formDialogRef.value.closeBtnLoading()
    })
  })
}

// 删除知识库
const handleDelete = (row) => {
  showModel('是否确定要删除该知识库？').then(() => {
    deleteCreatorWiki(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        loadWikis()
      }
    })
  })
}

// 更新发布状态
const handlePublishStatusChange = (row) => {
  updateCreatorWikiPublishStatus(row.id, row.isPublish).then((res) => {
    if (res.success) {
      showMessage(row.isPublish ? '已发布' : '已取消发布')
    } else {
      // 恢复状态
      row.isPublish = !row.isPublish
    }
  })
}

const catalogDialogRef = ref(null)

/**
 * 打开创作者专用的文章选择与知识库目录整理弹窗。
 */
const showCatalogDialog = (row) => {
    catalogDialogRef.value.open(row)
}

loadWikis()
</script>

<style scoped>
.wiki-list-panel { min-width: 0; overflow: hidden; container-type: inline-size; }
.wiki-table { width: 100%; }
.wiki-table :deep(.wiki-summary-column .cell) { max-width: 140px; }
.wiki-table :deep(.wiki-publish-column .cell) { padding-right: 4px; padding-left: 4px; }
.wiki-row-actions { display: flex; flex-wrap: wrap; align-items: center; justify-content: flex-end; gap: 8px; }
.wiki-row-actions :deep(.el-button + .el-button) { margin-left: 0; }
.wiki-compact-list { display: none; }
.wiki-compact-item { padding: 16px; border-bottom: 1px solid var(--el-border-color-light); }
.wiki-compact-heading { display: flex; min-width: 0; align-items: center; gap: 12px; }
.wiki-compact-heading h2 {
  min-width: 0;
  margin: 0;
  color: var(--el-text-color-primary);
  font-size: 14px;
  font-weight: 500;
  overflow-wrap: anywhere;
}
.wiki-compact-cover { width: 28px; height: 28px; flex-shrink: 0; border-radius: 4px; }
.wiki-compact-summary {
  margin: 10px 0;
  color: var(--el-text-color-regular);
  font-size: 13px;
  overflow-wrap: anywhere;
}
.wiki-compact-meta { display: flex; flex-wrap: wrap; gap: 4px 16px; color: var(--el-text-color-secondary); font-size: 12px; }
.wiki-compact-meta span { overflow-wrap: anywhere; }
.wiki-compact-footer { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 8px; }
.wiki-compact-status { display: flex; align-items: center; gap: 8px; color: var(--el-text-color-regular); font-size: 12px; }
.wiki-pagination { display: flex; min-width: 0; justify-content: flex-end; padding: 16px; }
.wiki-pagination :deep(.el-pagination) { max-width: 100%; flex-wrap: wrap; justify-content: flex-end; gap: 8px; }
.wiki-pagination :deep(.el-pagination__sizes) { margin-right: 0; }
@container (max-width: 720px) {
  .wiki-table { display: none; }
  .wiki-compact-list { display: block; }
}
.wiki-filter-panel { container-type: inline-size; }
.wiki-filter-grid {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}
.wiki-filter-control { flex: 0 1 200px; width: 200px !important; min-width: 0; }
.wiki-filter-grid :deep(.el-date-editor) { flex-basis: 240px; width: 240px !important; min-width: 0; }
.wiki-filter-grid :deep(.el-range-input) { min-width: 0; }
.wiki-filter-actions { display: flex; min-width: 0; flex-wrap: wrap; align-items: center; gap: 8px; }
.wiki-filter-actions button { flex-shrink: 0; min-height: 34px; white-space: nowrap; }
.wiki-filter-actions :deep(.el-button + .el-button) { margin-left: 0; }
@container (max-width: 480px) {
  .wiki-filter-control,
  .wiki-filter-grid :deep(.el-date-editor) { flex-basis: 100%; width: 100% !important; }
}
</style>
