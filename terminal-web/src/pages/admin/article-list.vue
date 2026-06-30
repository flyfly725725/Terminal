<template>
  <div class="space-y-4">
    <el-card shadow="never" class="!border-gray-200">
      <div class="flex items-center gap-4 flex-wrap">
        <el-input v-model="searchArticleTitle" placeholder="搜索文章标题" clearable class="!w-52" @clear="getTableData" @keyup.enter="getTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="articleStatus" placeholder="文章状态" clearable class="!w-32" @change="getTableData">
          <el-option label="已发布" :value="1"/>
          <el-option label="草稿" :value="0"/>
        </el-select>
        <el-date-picker v-model="pickDate" type="daterange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" size="default" :shortcuts="shortcuts" @change="datepickerChange" class="!w-80"/>
        <el-button type="primary" @click="getTableData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200">
      <div class="mb-4">
        <el-button type="primary" @click="isArticlePublishEditorShow = true">
          <el-icon class="mr-1"><EditPen/></el-icon>
          写文章
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="tableLoading">
        <el-table-column prop="id" label="ID" width="80"/>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip/>
        <el-table-column label="封面" width="80">
          <template #default="scope">
            <el-image v-if="scope.row.cover" :src="scope.row.cover" class="w-10 h-10 rounded object-cover" :preview-src-list="[scope.row.cover]" fit="cover"/>
            <span v-else class="text-gray-400">无</span>
          </template>
        </el-table-column>
        <el-table-column label="置顶" width="80" align="center">
          <template #default="scope">
            <el-switch v-model="scope.row.isTop" @change="handleIsTopChange(scope.row)" active-color="#409eff"/>
          </template>
        </el-table-column>
        <el-table-column label="是否发布" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.isPublish" type="success" size="small">已发布</el-tag>
            <el-tag v-else type="warning" size="small">草稿</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160"/>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showArticleUpdateEditor(scope.row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="goArticleDetailPage(scope.row.id)">预览</el-button>
            <el-button type="danger" link size="small" @click="deleteArticleSubmit(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>
  </div>

  <el-dialog v-model="isArticlePublishEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
    <template #header>
      <div class="flex items-center justify-between">
        <h4 class="font-medium">写文章</h4>
        <div class="flex gap-2">
          <el-button @click="isArticlePublishEditorShow = false">取消</el-button>
          <el-button @click="publishArticleSubmit(0)">草稿</el-button>
          <el-button type="primary" @click="publishArticleSubmit(1)">发布</el-button>
        </div>
      </div>
    </template>
    <el-form :model="form" ref="publishArticleFormRef" label-position="top" :rules="rules">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入文章标题" maxlength="40" show-word-limit clearable/>
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <MdEditor v-if="isArticlePublishEditorShow" v-model="form.content" @onUploadImg="onUploadImg" editorId="publishArticleEditor" style="height: 60vh"/>
      </el-form-item>
      <div class="grid grid-cols-2 gap-4">
        <el-form-item label="封面" prop="cover">
          <el-upload class="flex items-center gap-4" action="#" :on-change="handleCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="form.cover" :src="form.cover" class="w-32 h-20 rounded object-cover"/>
            <el-icon v-else class="w-32 h-20 border-2 border-dashed border-gray-300 rounded flex items-center justify-center text-gray-400"><Plus/></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" :rows="3" type="textarea" placeholder="请输入文章摘要，不输入则自动生成"/>
        </el-form-item>
      </div>
      <div class="grid grid-cols-2 gap-4">
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" clearable placeholder="请选择分类" class="w-full">
            <el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value"/>
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-select v-model="form.tags" multiple filterable remote reserve-keyword placeholder="请输入文章标签" :remote-method="remoteMethod" :loading="tagSelectLoading" class="w-full" allow-create default-first-option>
            <el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value"/>
          </el-select>
        </el-form-item>
      </div>
    </el-form>
  </el-dialog>

  <el-dialog v-model="isArticleUpdateEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
    <template #header>
      <div class="flex items-center justify-between">
        <h4 class="font-medium">编辑文章</h4>
        <div class="flex gap-2">
          <el-button @click="isArticleUpdateEditorShow = false">取消</el-button>
          <el-button @click="updateSubmit(0)">草稿</el-button>
          <el-button type="primary" @click="updateSubmit(1)">保存</el-button>
        </div>
      </div>
    </template>
    <el-form :model="updateArticleForm" ref="updateArticleFormRef" label-position="top" :rules="rules">
      <el-form-item label="标题" prop="title">
        <el-input v-model="updateArticleForm.title" placeholder="请输入文章标题" maxlength="40" show-word-limit clearable/>
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <MdEditor v-if="isArticleUpdateEditorShow" v-model="updateArticleForm.content" @onUploadImg="onUploadImg" editorId="updateArticleEditor" style="height: 60vh"/>
      </el-form-item>
      <div class="grid grid-cols-2 gap-4">
        <el-form-item label="封面" prop="cover">
          <el-upload class="flex items-center gap-4" action="#" :on-change="handleUpdateCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="updateArticleForm.cover" :src="updateArticleForm.cover" class="w-32 h-20 rounded object-cover"/>
            <el-icon v-else class="w-32 h-20 border-2 border-dashed border-gray-300 rounded flex items-center justify-center text-gray-400"><Plus/></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="updateArticleForm.summary" :rows="3" type="textarea" placeholder="请输入文章摘要，不输入则自动生成"/>
        </el-form-item>
      </div>
      <div class="grid grid-cols-2 gap-4">
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="updateArticleForm.categoryId" clearable placeholder="请选择分类" class="w-full">
            <el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value"/>
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-select v-model="updateArticleForm.tags" multiple filterable remote reserve-keyword placeholder="请输入文章标签" :remote-method="remoteMethod" :loading="tagSelectLoading" class="w-full" allow-create default-first-option>
            <el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value"/>
          </el-select>
        </el-form-item>
      </div>
    </el-form>
  </el-dialog>
</template>

<script setup>
import {Check, Close, Delete, Edit, EditPen, Plus, RefreshRight, Search} from '@element-plus/icons-vue'
import { defineAsyncComponent } from 'vue'
const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
import 'md-editor-v3/lib/style.css'
import {reactive, ref} from 'vue'
import moment from 'moment'
import { deleteArticle, getArticleDetail, getArticlePageList, publishArticle, updateArticle, updateArticleIsTop } from "@/api/admin/article"
import {showMessage, showModel} from '@/composables/util'
import {uploadFile} from '@/api/admin/file'
import {getCategorySelectList} from '@/api/admin/category'
import {getTagSelectList, searchTags} from '@/api/admin/tag'
import {useRouter} from 'vue-router'

const router = useRouter()

const searchArticleTitle = ref('')
const articleStatus = ref(null)
const pickDate = ref('')
const isArticlePublishEditorShow = ref(false)
const publishArticleFormRef = ref(null)
const startDate = ref(null)
const endDate = ref(null)

const datepickerChange = (e) => {
  startDate.value = e ? moment(e[0]).format('YYYY-MM-DD') : null
  endDate.value = e ? moment(e[1]).format('YYYY-MM-DD') : null
}

const shortcuts = [
  { text: '最近一周', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 7); return [start, end] } },
  { text: '最近一个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 30); return [start, end] } },
  { text: '最近三个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 90); return [start, end] } },
]

const form = reactive({ id: null, title: '', content: '请输入内容', cover: '', categoryId: null, tags: [], summary: "" })
const rules = {
  title: [{required: true, message: '请输入文章标题', trigger: 'blur'}, {min: 1, max: 40, message: '文章标题要求大于1个字符，小于40个字符', trigger: 'blur'}],
  content: [{required: true}],
  categoryId: [{required: true, message: '请选择文章分类', trigger: 'blur'}],
  tags: [{required: true, message: '请选择文章标签', trigger: 'blur'}],
}

const reset = () => {
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  searchArticleTitle.value = ''
  articleStatus.value = null
  getTableData()
}

const tableLoading = ref(false)
const tableData = ref([])
const current = ref(1)
const total = ref(0)
const size = ref(10)

function getTableData() {
  tableLoading.value = true
  getArticlePageList({ current: current.value, size: size.value, startDate: startDate.value, endDate: endDate.value, title: searchArticleTitle.value, status: articleStatus.value })
    .then((res) => {
      if (res.success) {
        tableData.value = res.data
        current.value = res.current
        size.value = res.size
        total.value = res.total
      }
    })
    .finally(() => tableLoading.value = false)
}

const deleteArticleSubmit = (row) => {
  showModel('是否确定要删除该文章？').then(() => {
    deleteArticle(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        getTableData()
      }
    })
  })
}

getTableData()

const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  getTableData()
}

const handleCoverChange = (file) => {
  let formData = new FormData()
  formData.append('file', file.raw)
  uploadFile(formData).then((e) => {
    if (e.success) {
      form.cover = e.data.url
      showMessage('上传成功')
    }
  })
}

const onUploadImg = async (files, callback) => {
  const res = await Promise.all(files.map((file) => {
    return new Promise((rev, rej) => {
      let formData = new FormData()
      formData.append("file", file);
      uploadFile(formData).then((res) => {
        callback([res.data.url]);
      })
    });
  }));
}

const categories = ref([])
getCategorySelectList().then((e) => { categories.value = e.data })

const tagSelectLoading = ref(false)
const tags = ref([])
getTagSelectList().then(res => { tags.value = res.data })

const remoteMethod = (query) => {
  if (query) {
    tagSelectLoading.value = true
    searchTags(query).then((e) => {
      if (e.success) tags.value = e.data
    }).finally(() => tagSelectLoading.value = false)
  }
}

const publishArticleSubmit = (status) => {
  publishArticleFormRef.value?.validate((valid) => {
    if (!valid) return
    publishArticle({ ...form, status }).then((res) => {
      if (res.success) {
        showMessage(status === 1 ? '发布成功' : '已保存为草稿')
        isArticlePublishEditorShow.value = false
        Object.assign(form, { title: '', content: '请输入内容', cover: '', summary: '', categoryId: null, tags: [] })
        getTableData()
      }
    })
  })
}

const isArticleUpdateEditorShow = ref(false)
const updateArticleFormRef = ref(null)
const updateArticleForm = reactive({ id: null, title: '', content: '请输入内容', cover: '', categoryId: null, tags: [], summary: "" })

const handleUpdateCoverChange = (file) => {
  let formData = new FormData()
  formData.append('file', file.raw)
  uploadFile(formData).then((e) => {
    if (e.success) {
      updateArticleForm.cover = e.data.url
      showMessage('上传成功')
    }
  })
}

const showArticleUpdateEditor = (row) => {
  isArticleUpdateEditorShow.value = true
  getArticleDetail(row.id).then((res) => {
    if (res.success) {
      Object.assign(updateArticleForm, { id: res.data.id, title: res.data.title, cover: res.data.cover, content: res.data.content, categoryId: res.data.categoryId, tags: res.data.tagIds, summary: res.data.summary })
    }
  })
}

const updateSubmit = (status) => {
  updateArticleFormRef.value?.validate((valid) => {
    if (!valid) return
    updateArticle({ ...updateArticleForm, status }).then((res) => {
      if (res.success) {
        showMessage(status === 1 ? '保存成功' : '已保存为草稿')
        isArticleUpdateEditorShow.value = false
        getTableData()
      }
    })
  })
}

const goArticleDetailPage = (articleId) => { router.push('/article/' + articleId) }

const handleIsTopChange = (row) => {
  updateArticleIsTop({id: row.id, isTop: row.isTop}).then((res) => {
    if (res.success) showMessage(row.isTop ? '置顶成功' : '已取消置顶')
    getTableData()
  })
}
</script>

<style scoped>
:deep(.el-form-item__content) { line-height: normal; }
:deep(.el-dialog__body) { padding-top: 20px; }
</style>
