<template>
  <div class="space-y-4">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="!border-gray-200">
      <div class="flex items-center gap-4 flex-wrap">
        <el-input v-model="searchWikiTitle" placeholder="搜索知识库标题" clearable class="!w-52"
                  @keyup.enter="searchTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-date-picker v-model="pickDate" type="daterange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" :shortcuts="dateShortcuts" @change="datepickerChange" class="!w-80"/>
        <el-button type="primary" @click="searchTableData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200">
      <div class="mb-4">
        <el-button type="primary" @click="addWikiBtnClick">
          <el-icon class="mr-1"><Plus/></el-icon>
          新增知识库
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="tableLoading">
        <el-table-column type="index" label="序号" width="60"/>
        <el-table-column prop="title" label="标题" min-width="180"/>
        <el-table-column prop="cover" label="封面" width="120">
          <template #default="scope">
            <el-image style="width: 80px;" :src="scope.row.cover"/>
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="是否置顶" width="100" align="center">
          <template #default="scope">
            <el-switch @change="handleIsTopChange(scope.row)" v-model="scope.row.isTop" inline-prompt :active-icon="Check" :inactive-icon="Close"/>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180"/>
        <el-table-column prop="isPublish" label="是否发布" width="100" align="center">
          <template #default="scope">
            <el-switch @change="handleIsPublishChange(scope.row)" v-model="scope.row.isPublish" inline-prompt :active-icon="Check" :inactive-icon="Close"/>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="160">
          <template #default="scope">
            <el-button size="small" @click="showEditWikiDialog(scope.row)" :icon="Edit" circle/>
            <el-button size="small" @click="showEditWikiCatalogDialog(scope.row)" :icon="Tickets" circle/>
            <el-button type="danger" size="small" @click="deleteWikiSubmit(scope.row)" :icon="Delete" circle/>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>

    <!-- 新增知识库弹窗 -->
    <FormDialog ref="formDialogRef" title="新增知识库" destroyOnClose @submit="onSubmit">
      <el-form ref="formRef" :rules="rules" :model="form">
        <el-form-item label="标题" prop="title" label-width="80px">
          <el-input v-model="form.title" placeholder="请输入知识库标题" maxlength="20" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="封面" prop="cover" label-width="80px">
          <el-upload class="avatar-uploader" action="#" :on-change="handleCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="form.cover" :src="form.cover" class="avatar"/>
            <el-icon v-else class="avatar-uploader-icon"><Plus/></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary" label-width="80px">
          <el-input v-model="form.summary" type="textarea" :rows="3" maxlength="30" show-word-limit placeholder="请输入知识库摘要" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>

    <!-- 编辑知识库弹窗 -->
    <FormDialog ref="editFormDialogRef" title="编辑知识库" destroyOnClose @submit="onEditWikiSubmit">
      <el-form ref="editFormRef" :rules="rules" :model="editForm">
        <el-form-item label="标题" prop="title" label-width="80px">
          <el-input v-model="editForm.title" placeholder="请输入知识库标题" maxlength="20" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="封面" prop="cover" label-width="80px">
          <el-upload class="avatar-uploader" action="#" :on-change="handleUpdateCoverChange" :auto-upload="false" :show-file-list="false">
            <img v-if="editForm.cover" :src="editForm.cover" class="avatar"/>
            <el-icon v-else class="avatar-uploader-icon"><Plus/></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="摘要" prop="summary" label-width="80px">
          <el-input v-model="editForm.summary" :rows="3" maxlength="30" show-word-limit type="textarea" placeholder="请输入知识库摘要" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>

    <!-- 目录编辑 -->
    <WikiCatalogEditDialog ref="editCatalogFormDialogRef" title="编辑目录" width="40%" destroyOnClose/>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { Check, Close, Delete, Edit, Plus, Tickets } from '@element-plus/icons-vue'
import { addWiki, getWikiPageList, deleteWiki, updateWikiIsTop, updateWikiIsPublish, updateWiki } from '@/api/admin/wiki'
import FormDialog from '@/components/FormDialog.vue'
import { showMessage, showModel } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'
import { useFileUpload } from '@/composables/useFileUpload'
import { dateShortcuts } from '@/constants/dateShortcuts'
import WikiCatalogEditDialog from '@/components/WikiCatalogEditDialog.vue'

// 搜索参数
const searchWikiTitle = ref('')
const pickDate = ref('')
const startDate = ref(null)
const endDate = ref(null)

// 使用通用 CRUD 表格 composable
const {
  tableData, tableLoading, current, size, total,
  getTableData, searchTableData, handleSizeChange
} = useCrudTable({
  fetchApi: getWikiPageList,
  searchParams: () => ({
    title: searchWikiTitle.value,
    startDate: startDate.value,
    endDate: endDate.value
  })
})

// 使用文件上传 composable
const { createUploader } = useFileUpload()

// 日期选择变化
const datepickerChange = (e) => {
  startDate.value = e ? e[0].toISOString().slice(0, 10) : null
  endDate.value = e ? e[1].toISOString().slice(0, 10) : null
}

// 重置搜索
const reset = () => {
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  searchWikiTitle.value = ''
  searchTableData()
}

// 表单默认值
const formDefaultValues = { title: '', cover: '', summary: '' }
const editFormDefaultValues = { id: null, title: '', cover: '', summary: '' }

// 新增表单
const formDialogRef = ref(null)
const formRef = ref(null)
const form = reactive({ ...formDefaultValues })

// 编辑表单
const editFormDialogRef = ref(null)
const editFormRef = ref(null)
const editForm = reactive({ ...editFormDefaultValues })

// 目录编辑
const editCatalogFormDialogRef = ref(null)

// 表单校验规则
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

// 上传封面（新增）
const handleCoverChange = createUploader((url) => { form.cover = url })

// 上传封面（编辑）
const handleUpdateCoverChange = createUploader((url) => { editForm.cover = url })

// 新增按钮点击
const addWikiBtnClick = () => {
  formDialogRef.value.open()
}

// 新增提交
const onSubmit = () => {
  formRef.value.validate((valid) => {
    if (!valid) return
    formDialogRef.value.showBtnLoading()
    addWiki(form).then((res) => {
      if (!res.success) {
        showMessage(res.message, 'error')
        return
      }
      showMessage('添加成功')
      Object.assign(form, formDefaultValues)
      formDialogRef.value.close()
      getTableData()
    }).finally(() => formDialogRef.value.closeBtnLoading())
  })
}

// 编辑按钮点击
const showEditWikiDialog = (row) => {
  Object.assign(editForm, { id: row.id, title: row.title, cover: row.cover, summary: row.summary })
  editFormDialogRef.value.open()
}

// 编辑提交
const onEditWikiSubmit = () => {
  editFormRef.value.validate((valid) => {
    if (!valid) return
    editFormDialogRef.value.showBtnLoading()
    updateWiki(editForm).then((res) => {
      if (!res.success) {
        showMessage(res.message, 'error')
        return
      }
      showMessage('更新成功')
      Object.assign(editForm, editFormDefaultValues)
      editFormDialogRef.value.close()
      getTableData()
    }).finally(() => editFormDialogRef.value.closeBtnLoading())
  })
}

// 目录编辑按钮点击
const showEditWikiCatalogDialog = (row) => {
  editCatalogFormDialogRef.value.open(row.id)
}

// 更新置顶
const handleIsTopChange = (row) => {
  const originalIsTop = row.isTop
  updateWikiIsTop({ id: row.id, isTop: row.isTop }).then((res) => {
    if (res.success === false) {
      row.isTop = !originalIsTop
      showMessage(res.message, 'error')
      return
    }
    showMessage(row.isTop ? '置顶成功' : '已取消置顶')
  }).catch(() => {
    row.isTop = !originalIsTop
  })
}

// 更新发布状态
const handleIsPublishChange = (row) => {
  updateWikiIsPublish({ id: row.id, isPublish: row.isPublish }).then((res) => {
    getTableData()
    if (res.success === false) {
      showMessage(res.message, 'error')
      return
    }
    showMessage(row.isPublish ? '发布成功' : '已取消发布')
  })
}

// 删除知识库
const deleteWikiSubmit = (row) => {
  showModel('是否确定要删除该知识库？').then(() => {
    deleteWiki(row.id).then((res) => {
      if (res.success === false) {
        showMessage(res.message, 'error')
        return
      }
      showMessage('删除成功')
      getTableData()
    })
  })
}

// 初始加载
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
