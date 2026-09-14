<template>
  <div class="p-4">
    <el-card shadow="never" class="mb-5">
      <div class="flex items-center gap-3 flex-wrap">
        <el-text>文章标题</el-text>
        <div class="w-52">
          <el-input v-model="searchArticleTitle" placeholder="请输入（模糊查询）" clearable />
        </div>

        <el-text>创建日期</el-text>
        <el-date-picker
          v-model="pickDate"
          type="daterange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          :shortcuts="shortcuts"
          @change="datepickerChange"
        />

        <el-button type="primary" :icon="Search" @click="getTableData">查询</el-button>
        <el-button :icon="RefreshRight" @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <div class="mb-5">
        <el-button type="primary" @click="isArticlePublishEditorShow = true">
          <el-icon class="mr-1"><EditPen /></el-icon>
          写文章
        </el-button>
      </div>

      <el-table :data="tableData" border stripe style="width: 100%" v-loading="tableLoading">
        <el-table-column prop="id" label="ID" min-width="50" />
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="cover" label="封面" max-width="180">
          <template #default="scope">
            <el-image style="width: 50px" :src="scope.row.cover || defaultImage" />
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="是否置顶" max-width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.isTop"
              inline-prompt
              :active-icon="Check"
              :inactive-icon="Close"
              @change="handleIsTopChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" max-width="180" />
        <el-table-column label="操作" min-width="220">
          <template #default="scope">
            <el-button size="small" @click="showArticleUpdateEditor(scope.row)">
              <el-icon class="mr-1"><Edit /></el-icon>
              编辑
            </el-button>
            <el-button size="small" @click="goArticleDetailPage(scope.row.id)">
              <el-icon class="mr-1"><View /></el-icon>
              预览
            </el-button>
            <el-button type="danger" size="small" @click="deleteArticleSubmit(scope.row)">
              <el-icon class="mr-1"><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-10 flex justify-center">
        <el-pagination
          v-model:current-page="current"
          v-model:page-size="size"
          :page-sizes="[10, 20, 50]"
          :background="true"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="getTableData"
        />
      </div>
    </el-card>

    <el-dialog v-model="isArticlePublishEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
      <template #header>
        <el-affix :offset="20" style="width: 100%">
          <div class="flex h-10 bg-white dark:bg-gray-900 items-center">
            <h4 class="font-bold dark:text-white">写文章</h4>
            <div class="ml-auto flex gap-2">
              <el-button @click="isArticlePublishEditorShow = false">取消</el-button>
              <el-button type="primary" @click="publishArticleSubmit">
                <el-icon class="mr-1"><Promotion /></el-icon>
                发布
              </el-button>
            </div>
          </div>
        </el-affix>
      </template>

      <el-form ref="publishArticleFormRef" :model="form" label-position="top" size="large" :rules="rules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" autocomplete="off" maxlength="40" show-word-limit clearable />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <MdEditor
            v-if="isArticlePublishEditorShow"
            v-model="form.content"
            :toolbars-exclude="['github']"
            :preview-theme="'github'"
            @onUploadImg="onUploadImg"
            editor-id="publishArticleEditor"
            style="height: 500px"
          />
        </el-form-item>
        <el-form-item label="封面" prop="cover">
          <el-upload class="avatar-uploader" action="#" :on-change="handleCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="form.cover" :src="form.cover" alt="cover" class="avatar">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" :rows="1" type="textarea" placeholder="请输入文章摘要，不输入则自动生成..." />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" clearable placeholder="---请选择---" size="large">
            <el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <span class="w-60">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              remote
              reserve-keyword
              placeholder="请输入文章标签"
              remote-show-suffix
              allow-create
              default-first-option
              :remote-method="remoteMethod"
              :loading="tagSelectLoading"
              size="large"
            >
              <el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </span>
        </el-form-item>
      </el-form>
    </el-dialog>

    <el-dialog v-model="isArticleUpdateEditorShow" :fullscreen="true" :show-close="false" :close-on-press-escape="false">
      <template #header>
        <el-affix :offset="20" style="width: 100%">
          <div class="flex h-10 bg-white dark:bg-gray-900 items-center">
            <h4 class="font-bold dark:text-white">编辑文章</h4>
            <div class="ml-auto flex gap-2">
              <el-button @click="isArticleUpdateEditorShow = false">取消</el-button>
              <el-button type="primary" @click="updateSubmit">
                <el-icon class="mr-1"><Promotion /></el-icon>
                保存
              </el-button>
            </div>
          </div>
        </el-affix>
      </template>

      <el-form ref="updateArticleFormRef" :model="updateArticleForm" label-position="top" size="large" :rules="rules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="updateArticleForm.title" autocomplete="off" maxlength="40" show-word-limit clearable />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <MdEditor
            v-if="isArticleUpdateEditorShow"
            v-model="updateArticleForm.content"
            :toolbars-exclude="['github']"
            :preview-theme="'github'"
            @onUploadImg="onUploadImg"
            editor-id="updateArticleEditor"
            style="height: 500px"
          />
        </el-form-item>
        <el-form-item label="封面" prop="cover">
          <el-upload class="avatar-uploader" action="#" :on-change="handleUpdateCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="updateArticleForm.cover" :src="updateArticleForm.cover" alt="cover" class="avatar">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="updateArticleForm.summary" :rows="1" type="textarea" placeholder="请输入文章摘要，不输入则自动生成..." />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="updateArticleForm.categoryId" clearable placeholder="---请选择---" size="large">
            <el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <span class="w-60">
            <el-select
              v-model="updateArticleForm.tags"
              multiple
              filterable
              remote
              reserve-keyword
              placeholder="请输入文章标签"
              remote-show-suffix
              allow-create
              default-first-option
              :remote-method="remoteMethod"
              :loading="tagSelectLoading"
              size="large"
            >
              <el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </span>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { defineAsyncComponent } from 'vue'
import { Check, Close, Delete, Edit, EditPen, Plus, Promotion, RefreshRight, Search, View } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import 'md-editor-v3/lib/style.css'
import defaultImage from '~/assets/no-image.png'
import {
  deleteArticle,
  getAdminArticleDetail,
  getAdminArticlePageList,
  publishArticle,
  updateArticle,
  updateArticleIsTop,
  uploadArticleImage
} from '~/composables/useAdminArticle'
import { getCategorySelectList } from '~/composables/useAdminCategory'
import { getTagSelectList, searchTags } from '~/composables/useAdminTag'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({
  layout: 'admin',
  middleware: 'auth'
})

useSeoMeta({ title: '文章管理', robots: 'noindex, nofollow' })

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then(module => module.MdEditor))
const router = useRouter()
const searchArticleTitle = ref('')
const pickDate = ref<any>('')
const startDate = ref<string | null>(null)
const endDate = ref<string | null>(null)

const isArticlePublishEditorShow = ref(false)
const publishArticleFormRef = ref<any>(null)
const isArticleUpdateEditorShow = ref(false)
const updateArticleFormRef = ref<any>(null)

const form = reactive({
  id: null as number | null,
  title: '',
  content: '请输入内容',
  cover: '',
  categoryId: null as number | null,
  tags: [] as Array<number | string>,
  summary: ''
})

const updateArticleForm = reactive({
  id: null as number | null,
  title: '',
  content: '请输入内容',
  cover: '',
  categoryId: null as number | null,
  tags: [] as Array<number | string>,
  summary: ''
})

const rules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 1, max: 40, message: '文章标题要求大于1个字符，小于40个字符', trigger: 'blur' }
  ],
  content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择文章分类', trigger: 'change' }],
  tags: [{ required: true, message: '请选择文章标签', trigger: 'change' }]
}

const shortcuts = [
  {
    text: '最近一周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    }
  },
  {
    text: '最近一个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    }
  },
  {
    text: '最近三个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 90)
      return [start, end]
    }
  }
]

const datepickerChange = (value: Date[]) => {
  if (!value?.length) {
    startDate.value = null
    endDate.value = null
    return
  }

  startDate.value = dayjs(value[0]).format('YYYY-MM-DD')
  endDate.value = dayjs(value[1]).format('YYYY-MM-DD')
}

const reset = () => {
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  searchArticleTitle.value = ''
  current.value = 1
  getTableData()
}

const tableLoading = ref(false)
const tableData = ref<any[]>([])
const current = ref(1)
const total = ref(0)
const size = ref(10)

const getTableData = () => {
  tableLoading.value = true
  getAdminArticlePageList({
    current: current.value,
    size: size.value,
    startDate: startDate.value,
    endDate: endDate.value,
    title: searchArticleTitle.value
  }).then((res: any) => {
    if (res.success) {
      tableData.value = res.data || []
      current.value = res.current
      size.value = res.size
      total.value = res.total
    }
  }).finally(() => {
    tableLoading.value = false
  })
}

const handleSizeChange = (chooseSize: number) => {
  size.value = chooseSize
  getTableData()
}

const deleteArticleSubmit = async (row: any) => {
  try {
    await showModel('是否确定要删除该文章？')
    const res: any = await deleteArticle({ id: row.id })
    if (!res.success) {
      showMessage(res.message, 'error')
      return
    }

    showMessage('删除成功')
    getTableData()
  } catch {
    // ignore
  }
}

const uploadFile = async (file: any) => {
  const formData = new FormData()
  formData.append('file', file.raw ?? file)
  return uploadArticleImage(formData)
}

const handleCoverChange = async (file: any) => {
  const res: any = await uploadFile(file)
  if (!res.success) {
    showMessage(res.message, 'error')
    return
  }
  form.cover = res.data.url
  showMessage('上传成功')
}

const handleUpdateCoverChange = async (file: any) => {
  const res: any = await uploadFile(file)
  if (!res.success) {
    showMessage(res.message, 'error')
    return
  }
  updateArticleForm.cover = res.data.url
  showMessage('上传成功')
}

const onUploadImg = async (files: File[], callback: (urls: string[]) => void) => {
  const uploadedUrls = await Promise.all(files.map(async (file) => {
    const formData = new FormData()
    formData.append('file', file)
    const res: any = await uploadArticleImage(formData)
    return res?.data?.url || ''
  }))

  callback(uploadedUrls.filter(Boolean))
}

const categories = ref<any[]>([])
const loadCategories = () => {
  getCategorySelectList().then((res: any) => {
    categories.value = res.data || []
  })
}

const tagSelectLoading = ref(false)
const tags = ref<any[]>([])

const loadTags = () => {
  getTagSelectList().then((res: any) => {
    tags.value = res.data || []
  })
}

const remoteMethod = (query: string) => {
  if (!query) return
  tagSelectLoading.value = true
  searchTags(query).then((res: any) => {
    if (res.success) {
      tags.value = res.data || []
    }
  }).finally(() => {
    tagSelectLoading.value = false
  })
}

const resetPublishForm = () => {
  form.id = null
  form.title = ''
  form.content = ''
  form.cover = ''
  form.summary = ''
  form.categoryId = null
  form.tags = []
  publishArticleFormRef.value?.clearValidate?.()
}

const publishArticleSubmit = async () => {
  const valid = await publishArticleFormRef.value?.validate().catch(() => false)
  if (!valid) return

  const res: any = await publishArticle(form)
  if (!res.success) {
    showMessage(res.message, 'error')
    return
  }

  showMessage('发布成功')
  isArticlePublishEditorShow.value = false
  resetPublishForm()
  getTableData()
}

const showArticleUpdateEditor = (row: any) => {
  isArticleUpdateEditorShow.value = true
  getAdminArticleDetail({ id: row.id }).then((res: any) => {
    if (!res.success) return

    updateArticleForm.id = res.data.id
    updateArticleForm.title = res.data.title
    updateArticleForm.cover = res.data.cover
    updateArticleForm.content = res.data.content
    updateArticleForm.categoryId = res.data.categoryId
    updateArticleForm.tags = res.data.tagIds || []
    updateArticleForm.summary = res.data.summary
  })
}

const resetUpdateForm = () => {
  updateArticleForm.id = null
  updateArticleForm.title = ''
  updateArticleForm.content = ''
  updateArticleForm.cover = ''
  updateArticleForm.summary = ''
  updateArticleForm.categoryId = null
  updateArticleForm.tags = []
  updateArticleFormRef.value?.clearValidate?.()
}

const updateSubmit = async () => {
  const valid = await updateArticleFormRef.value?.validate().catch(() => false)
  if (!valid) return

  const res: any = await updateArticle(updateArticleForm)
  if (!res.success) {
    showMessage(res.message, 'error')
    return
  }

  showMessage('保存成功')
  isArticleUpdateEditorShow.value = false
  resetUpdateForm()
  getTableData()
}

const goArticleDetailPage = (articleId: number) => {
  router.push('/article/' + articleId)
}

const handleIsTopChange = (row: any) => {
  const originalIsTop = !row.isTop
  updateArticleIsTop({ id: row.id, isTop: row.isTop }).then((res: any) => {
    if (!res.success) {
      row.isTop = originalIsTop
      showMessage(res.message, 'error')
      return
    }

    showMessage(row.isTop ? '置顶成功' : '已取消置顶')
  }).catch(() => {
    row.isTop = originalIsTop
    showMessage('操作失败', 'error')
  })
}

watch(isArticlePublishEditorShow, (visible) => {
  if (!visible) {
    resetPublishForm()
  }
})

watch(isArticleUpdateEditorShow, (visible) => {
  if (!visible) {
    resetUpdateForm()
  }
})

loadCategories()
loadTags()
getTableData()
</script>

<style scoped>
.avatar-uploader .avatar {
  width: 200px;
  height: 100px;
  display: block;
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 200px;
  height: 100px;
  text-align: center;
}

:deep(.el-select--large) {
  width: 600px;
}
</style>

<style>
.md-editor-footer {
  height: 40px;
}

.el-dialog__body .md-editor {
  height: 500px !important;
}
</style>
