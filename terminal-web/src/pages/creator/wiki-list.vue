<template>
  <div class="space-y-6">
    <!-- 页面标题和操作栏 -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">知识库管理</h1>
        <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">管理您创建的所有知识库</p>
      </div>
      <button
        @click="showAddDialog"
        class="inline-flex items-center gap-2 px-4 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
        </svg>
        新建知识库
      </button>
    </div>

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
          <button @click="loadWikis" class="px-4 py-2 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 rounded-lg text-sm hover:bg-gray-200 dark:hover:bg-gray-600 transition-colors">
            查询
          </button>
          <button @click="resetSearch" class="px-4 py-2 text-gray-500 dark:text-gray-400 text-sm hover:text-gray-700 dark:hover:text-gray-300 transition-colors">
            重置
          </button>
        </div>
      </div>
    </div>

    <!-- 知识库列表 -->
    <div class="bg-white dark:bg-gray-800 rounded-xl border border-gray-100 dark:border-gray-700 overflow-hidden">
      <el-table :data="tableData" v-loading="tableLoading" stripe>
        <el-table-column prop="id" label="ID" width="80"/>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip/>
        <el-table-column label="封面" width="80">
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
        <el-table-column prop="summary" label="简介" min-width="200" show-overflow-tooltip/>
        <el-table-column label="发布状态" width="100" align="center">
          <template #default="scope">
            <el-switch
              v-model="scope.row.isPublish"
              @change="handlePublishStatusChange(scope.row)"
              active-color="#10b981"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160"/>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showUpdateDialog(scope.row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="showCatalogDialog(scope.row)">目录管理</el-button>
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

    <!-- 目录管理弹窗 -->
    <el-dialog v-model="catalogDialogVisible" title="目录管理" width="600px" :close-on-click-modal="false">
      <div class="space-y-4">
        <div class="flex justify-end">
          <el-button type="primary" size="small" @click="addCatalogItem">添加一级目录</el-button>
        </div>
        <div v-if="catalogList.length === 0" class="text-center text-gray-400 py-8">
          暂无目录，请点击上方按钮添加
        </div>
        <div v-else class="space-y-2">
          <div v-for="(item, index) in catalogList" :key="index" class="border border-gray-200 dark:border-gray-600 rounded-lg p-3">
            <div class="flex items-center gap-2">
              <el-input v-model="item.title" placeholder="目录标题" size="small" class="flex-1"/>
              <el-button type="danger" size="small" link @click="removeCatalogItem(index)">删除</el-button>
              <el-button type="primary" size="small" link @click="addSubCatalogItem(index)">添加子目录</el-button>
            </div>
            <!-- 子目录 -->
            <div v-if="item.children && item.children.length > 0" class="ml-6 mt-2 space-y-2">
              <div v-for="(child, childIndex) in item.children" :key="childIndex" class="flex items-center gap-2">
                <el-input v-model="child.title" placeholder="子目录标题" size="small" class="flex-1"/>
                <el-button type="danger" size="small" link @click="removeSubCatalogItem(index, childIndex)">删除</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="catalogDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCatalog" :loading="catalogSaving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { format } from 'date-fns'
import { showMessage, showModel } from '@/composables/util'
import { uploadFile } from '@/api/admin/file'
import FormDialog from '@/components/FormDialog.vue'
import {
  getCreatorWikiPageList,
  addCreatorWiki,
  updateCreatorWiki,
  deleteCreatorWiki,
  updateCreatorWikiPublishStatus,
  getCreatorWikiCatalogList,
  updateCreatorWikiCatalog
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

// 目录管理相关
const catalogDialogVisible = ref(false)
const catalogSaving = ref(false)
const catalogList = ref([])
const currentWikiId = ref(null)

// 显示目录管理弹窗
const showCatalogDialog = (row) => {
  currentWikiId.value = row.id
  catalogDialogVisible.value = true
  // 加载目录
  getCreatorWikiCatalogList(row.id).then((res) => {
    if (res.success) {
      catalogList.value = res.data || []
    }
  })
}

// 添加一级目录
const addCatalogItem = () => {
  catalogList.value.push({
    title: '',
    sort: catalogList.value.length + 1,
    children: []
  })
}

// 添加子目录
const addSubCatalogItem = (index) => {
  if (!catalogList.value[index].children) {
    catalogList.value[index].children = []
  }
  catalogList.value[index].children.push({
    title: '',
    sort: catalogList.value[index].children.length + 1
  })
}

// 删除一级目录
const removeCatalogItem = (index) => {
  catalogList.value.splice(index, 1)
}

// 删除子目录
const removeSubCatalogItem = (parentIndex, childIndex) => {
  catalogList.value[parentIndex].children.splice(childIndex, 1)
}

// 保存目录
const saveCatalog = () => {
  catalogSaving.value = true
  updateCreatorWikiCatalog(currentWikiId.value, catalogList.value).then((res) => {
    if (res.success) {
      showMessage('目录保存成功')
      catalogDialogVisible.value = false
    }
  }).finally(() => {
    catalogSaving.value = false
  })
}

// 初始加载
loadWikis()
</script>

<style scoped>
.wiki-filter-panel { container-type: inline-size; }
.wiki-filter-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  align-items: center;
  gap: 12px;
}
.wiki-filter-control { width: 100% !important; min-width: 0; }
.wiki-filter-grid :deep(.el-date-editor),
.wiki-filter-grid :deep(.el-range-input) { min-width: 0; }
.wiki-filter-actions { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
.wiki-filter-actions button { min-width: 0; min-height: 34px; }
@container (max-width: 600px) {
  .wiki-filter-grid { grid-template-columns: minmax(0, 1fr); }
}
</style>
