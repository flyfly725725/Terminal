<template>
  <div class="p-4">
    <el-card shadow="never" class="mb-5">
      <div class="flex items-center gap-3 flex-wrap">
        <el-text>知识库标题</el-text>
        <div class="w-52">
          <el-input v-model="searchWikiTitle" placeholder="请输入（模糊查询）" clearable />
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
        <el-button type="primary" @click="addWikiBtnClick">
          <el-icon class="mr-1"><Plus /></el-icon>
          新增知识库
        </el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="tableLoading" table-layout="auto">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="cover" label="封面">
          <template #default="scope">
            <el-image style="width: 100px" :src="scope.row.cover" />
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="是否置顶">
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
        <el-table-column prop="createTime" label="发布时间" />
        <el-table-column prop="isPublish" label="是否发布">
          <template #default="scope">
            <el-switch
              v-model="scope.row.isPublish"
              inline-prompt
              :active-icon="Check"
              :inactive-icon="Close"
              @change="handleIsPublishChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="240">
          <template #default="scope">
            <el-tooltip effect="dark" content="编辑目录" placement="bottom">
              <el-button size="small" circle :icon="Collection" @click="openCatalogDialog(scope.row)" />
            </el-tooltip>
            <el-tooltip effect="dark" content="编辑" placement="bottom">
              <el-button size="small" circle :icon="Edit" @click="showEditWikiDialog(scope.row)" />
            </el-tooltip>
            <el-tooltip effect="dark" content="预览" placement="bottom">
              <el-button size="small" circle :icon="View" @click="goWikiDetailPage(scope.row.id)" />
            </el-tooltip>
            <el-tooltip effect="dark" content="删除" placement="bottom">
              <el-button type="danger" size="small" circle :icon="Delete" @click="deleteWikiSubmit(scope.row)" />
            </el-tooltip>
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

    <WikiCatalogEditDialog ref="wikiCatalogEditDialogRef" />

    <el-dialog v-model="addDialogVisible" title="新增知识库" width="600px" @closed="resetAddForm">
      <el-form ref="addFormRef" :rules="rules" :model="addForm">
        <el-form-item label="标题" prop="title" label-width="80px" size="large">
          <el-input v-model="addForm.title" placeholder="请输入知识库标题" maxlength="20" show-word-limit clearable />
        </el-form-item>
        <el-form-item label="封面" prop="cover" label-width="80px" size="large">
          <el-upload class="avatar-uploader" action="#" :on-change="handleCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="addForm.cover" :src="addForm.cover" class="avatar" alt="cover">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary" label-width="80px" size="large">
          <el-input v-model="addForm.summary" type="textarea" :rows="3" maxlength="30" show-word-limit placeholder="请输入知识库摘要" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="addLoading" @click="onAddSubmit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDialogVisible" title="编辑知识库" width="600px" @closed="resetEditForm">
      <el-form ref="editFormRef" :rules="rules" :model="editForm">
        <el-form-item label="标题" prop="title" label-width="80px" size="large">
          <el-input v-model="editForm.title" placeholder="请输入知识库标题" maxlength="20" show-word-limit clearable />
        </el-form-item>
        <el-form-item label="封面" prop="cover" label-width="80px" size="large">
          <el-upload class="avatar-uploader" action="#" :on-change="handleUpdateCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="editForm.cover" :src="editForm.cover" class="avatar" alt="cover">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary" label-width="80px" size="large">
          <el-input v-model="editForm.summary" type="textarea" :rows="3" maxlength="30" show-word-limit placeholder="请输入知识库摘要" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="onEditSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { Check, Close, Collection, Delete, Edit, Plus, RefreshRight, Search, View } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import WikiCatalogEditDialog from '~/components/WikiCatalogEditDialog.vue'
import { uploadFile } from '~/composables/useBlogSettings'
import {
  addWiki,
  deleteWiki,
  getWikiPageList,
  updateWiki,
  updateWikiIsPublish,
  updateWikiIsTop
} from '~/composables/useAdminWiki'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({
  layout: 'admin',
  middleware: 'auth'
})

useSeoMeta({ title: '知识库管理', robots: 'noindex, nofollow' })

const router = useRouter()
const searchWikiTitle = ref('')
const pickDate = ref<any>('')
const startDate = ref<string | null>(null)
const endDate = ref<string | null>(null)

const tableData = ref<any[]>([])
const tableLoading = ref(false)
const current = ref(1)
const total = ref(0)
const size = ref(10)

const addDialogVisible = ref(false)
const editDialogVisible = ref(false)
const wikiCatalogEditDialogRef = ref<any>(null)
const addLoading = ref(false)
const editLoading = ref(false)
const addFormRef = ref<any>(null)
const editFormRef = ref<any>(null)

const addForm = reactive({
  title: '',
  cover: '',
  summary: ''
})

const editForm = reactive({
  id: null as number | null,
  title: '',
  cover: '',
  summary: ''
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 1, max: 20, message: '标题要求大于1个字符，小于20个字符', trigger: 'blur' }
  ],
  summary: [
    { required: true, message: '请输入摘要', trigger: 'blur' },
    { min: 1, max: 30, message: '摘要要求大于1个字符，小于30个字符', trigger: 'blur' }
  ],
  cover: [{ required: true, message: '请上传封面', trigger: 'blur' }]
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

const getTableData = () => {
  tableLoading.value = true
  getWikiPageList({
    current: current.value,
    size: size.value,
    startDate: startDate.value,
    endDate: endDate.value,
    title: searchWikiTitle.value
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

const reset = () => {
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  searchWikiTitle.value = ''
  current.value = 1
  getTableData()
}

const uploadWikiImage = async (file: any, target: 'add' | 'edit') => {
  const formData = new FormData()
  formData.append('file', file.raw)
  const res: any = await uploadFile(formData)
  if (!res.success) {
    showMessage(res.message, 'error')
    return
  }

  if (target === 'add') {
    addForm.cover = res.data.url
  } else {
    editForm.cover = res.data.url
  }

  showMessage('上传成功')
}

const handleCoverChange = (file: any) => uploadWikiImage(file, 'add')
const handleUpdateCoverChange = (file: any) => uploadWikiImage(file, 'edit')

const addWikiBtnClick = () => {
  addDialogVisible.value = true
}

const onAddSubmit = async () => {
  const valid = await addFormRef.value?.validate().catch(() => false)
  if (!valid) return

  addLoading.value = true
  addWiki(addForm).then((res: any) => {
    if (!res.success) {
      showMessage(res.message, 'error')
      return
    }

    showMessage('添加成功')
    addDialogVisible.value = false
    resetAddForm()
    getTableData()
  }).finally(() => {
    addLoading.value = false
  })
}

const showEditWikiDialog = (row: any) => {
  editForm.id = row.id
  editForm.title = row.title
  editForm.cover = row.cover
  editForm.summary = row.summary
  editDialogVisible.value = true
}

const openCatalogDialog = (row: any) => {
  wikiCatalogEditDialogRef.value?.open?.(row.id)
}

const onEditSubmit = async () => {
  const valid = await editFormRef.value?.validate().catch(() => false)
  if (!valid) return

  editLoading.value = true
  updateWiki(editForm).then((res: any) => {
    if (!res.success) {
      showMessage(res.message, 'error')
      return
    }

    showMessage('更新成功')
    editDialogVisible.value = false
    resetEditForm()
    getTableData()
  }).finally(() => {
    editLoading.value = false
  })
}

const handleIsTopChange = (row: any) => {
  const originalIsTop = !row.isTop
  updateWikiIsTop({ id: row.id, isTop: row.isTop }).then((res: any) => {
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

const handleIsPublishChange = (row: any) => {
  const originalIsPublish = !row.isPublish
  updateWikiIsPublish({ id: row.id, isPublish: row.isPublish }).then((res: any) => {
    if (!res.success) {
      row.isPublish = originalIsPublish
      showMessage(res.message, 'error')
      return
    }
    showMessage(row.isPublish ? '发布成功' : '已取消发布')
  }).catch(() => {
    row.isPublish = originalIsPublish
    showMessage('操作失败', 'error')
  })
}

const deleteWikiSubmit = async (row: any) => {
  try {
    await showModel('是否确定要删除该知识库？')
    const res: any = await deleteWiki({ id: row.id })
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

const goWikiDetailPage = (wikiId: number) => {
  router.push(`/wiki/${wikiId}`)
}

const resetAddForm = () => {
  addForm.title = ''
  addForm.cover = ''
  addForm.summary = ''
  addFormRef.value?.clearValidate?.()
}

const resetEditForm = () => {
  editForm.id = null
  editForm.title = ''
  editForm.cover = ''
  editForm.summary = ''
  editFormRef.value?.clearValidate?.()
}

getTableData()
</script>

<style scoped>
.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader:hover {
  border-color: var(--el-color-primary);
}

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
</style>
