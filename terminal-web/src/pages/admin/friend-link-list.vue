<template>
  <div>
    <el-card shadow="never" class="mb-5">
      <div class="flex items-center">
        <el-text>友链名称</el-text>
        <div class="ml-3 w-52 mr-5">
          <el-input v-model="searchName" placeholder="请输入（模糊查询）"/>
        </div>

        <el-text>友链地址</el-text>
        <div class="ml-3 w-52 mr-5">
          <el-input v-model="searchUrl" placeholder="请输入（模糊查询）"/>
        </div>

        <el-text>友链状态</el-text>
        <div class="ml-3 w-40 mr-5">
          <el-select v-model="searchStatus" clearable placeholder="请选择">
            <el-option label="待审核" :value="0"/>
            <el-option label="审核通过" :value="1"/>
            <el-option label="审核未通过" :value="2"/>
          </el-select>
        </div>

        <el-button type="primary" class="ml-3" :icon="Search" @click="getTableData">查询</el-button>
        <el-button class="ml-3" :icon="RefreshRight" @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <div class="mb-5">
        <el-button type="primary" @click="addFriendLinkBtnClick">
          <el-icon class="mr-1">
            <Plus/>
          </el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" border stripe style="width: 100%" v-loading="tableLoading">
        <el-table-column prop="id" label="ID" min-width="50"/>
        <el-table-column prop="name" label="友链名称" min-width="120"/>
        <el-table-column prop="url" label="友链地址" min-width="200">
          <template #default="scope">
            <a :href="scope.row.url" target="_blank" class="text-blue-500 hover:text-blue-700">{{ scope.row.url }}</a>
          </template>
        </el-table-column>
        <el-table-column prop="logo" label="Logo" min-width="100">
          <template #default="scope">
            <el-image v-if="scope.row.logo" style="width: 60px; height: 60px;" :src="scope.row.logo" fit="cover" :preview-src-list="[scope.row.logo]" :initial-index="0"/>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150"/>
        <el-table-column prop="email" label="站长邮箱" min-width="150"/>
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="success">审核通过</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="danger">审核未通过</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="拒绝理由" min-width="120"/>
        <el-table-column prop="createTime" label="创建时间" min-width="150"/>
        <el-table-column label="操作" min-width="220">
          <template #default="scope">
            <el-button size="small" @click="showUpdateDialog(scope.row)">
              <el-icon class="mr-1">
                <Edit/>
              </el-icon>
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteFriendLinkSubmit(scope.row)">
              <el-icon class="mr-1">
                <Delete/>
              </el-icon>
              删除
            </el-button>
            <el-button v-if="scope.row.status === 0" size="small" type="success" @click="showAuditDialog(scope.row)">
              <el-icon class="mr-1">
                <Check/>
              </el-icon>
              审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-10 flex justify-center">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]"
                       :small="false" :background="true" layout="total, sizes, prev, pager, next, jumper"
                       :total="total" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>

    <FormDialog ref="addFormDialogRef" title="添加友链" destroyOnClose @submit="onAddSubmit" @close="closeAddDialog">
      <el-form ref="addFormRef" :rules="addRules" :model="addForm" label-position="top" size="large">
        <el-form-item label="站点名称" prop="name" label-width="100px">
          <el-input v-model="addForm.name" placeholder="请输入站点名称" maxlength="50" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站点链接" prop="url" label-width="100px">
          <el-input v-model="addForm.url" placeholder="请输入站点链接" clearable/>
        </el-form-item>
        <el-form-item label="站点Logo" prop="logo" label-width="100px">
          <el-input v-model="addForm.logo" placeholder="请输入站点Logo地址" clearable/>
        </el-form-item>
        <el-form-item label="站点描述" prop="description" label-width="100px">
          <el-input v-model="addForm.description" type="textarea" :rows="3" placeholder="请输入站点描述（最长200字）" maxlength="200" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站长邮箱" prop="email" label-width="100px">
          <el-input v-model="addForm.email" placeholder="请输入站长邮箱" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>

    <FormDialog ref="updateFormDialogRef" title="编辑友链" destroyOnClose @submit="onUpdateSubmit" @close="closeUpdateDialog">
      <el-form ref="updateFormRef" :rules="addRules" :model="updateForm" label-position="top" size="large">
        <el-form-item label="站点名称" prop="name" label-width="100px">
          <el-input v-model="updateForm.name" placeholder="请输入站点名称" maxlength="50" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站点链接" prop="url" label-width="100px">
          <el-input v-model="updateForm.url" placeholder="请输入站点链接" clearable/>
        </el-form-item>
        <el-form-item label="站点Logo" prop="logo" label-width="100px">
          <el-input v-model="updateForm.logo" placeholder="请输入站点Logo地址" clearable/>
        </el-form-item>
        <el-form-item label="站点描述" prop="description" label-width="100px">
          <el-input v-model="updateForm.description" type="textarea" :rows="3" placeholder="请输入站点描述（最长200字）" maxlength="200" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站长邮箱" prop="email" label-width="100px">
          <el-input v-model="updateForm.email" placeholder="请输入站长邮箱" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>

    <FormDialog ref="auditFormDialogRef" title="审核友链" destroyOnClose @submit="onAuditSubmit" @close="closeAuditDialog">
      <el-form ref="auditFormRef" :model="auditForm" label-position="top" size="large">
        <el-form-item label="审核结果" label-width="100px">
          <el-radio-group v-model="auditForm.status">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="auditForm.status === 2" label="拒绝原因" prop="reason" label-width="100px">
          <el-input v-model="auditForm.reason" type="textarea" :rows="3" placeholder="请输入拒绝原因" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup>
import {Check, Delete, Edit, Plus, RefreshRight, Search} from '@element-plus/icons-vue'
import {reactive, ref} from 'vue'

import FormDialog from '@/components/FormDialog.vue'

import {
  getFriendLinkPageList,
  addFriendLink,
  deleteFriendLink,
  updateFriendLink,
  auditFriendLink
} from '@/api/admin/friend-link'
import {showMessage, showModel} from '@/composables/util'

const searchName = ref('')
const searchUrl = ref('')
const searchStatus = ref('')

const tableData = reactive([])

const addForm = reactive({
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const updateForm = reactive({
  id: null,
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const auditForm = reactive({
  id: null,
  status: 1,
  reason: ''
})

const tableLoading = ref(false)

const addFormDialogRef = ref(null)
const updateFormDialogRef = ref(null)
const auditFormDialogRef = ref(null)

const addFormRef = ref(null)
const updateFormRef = ref(null)
const auditFormRef = ref(null)

const addRules = {
  name: [
    {required: true, message: '站点名称不能为空', trigger: 'blur'}
  ],
  url: [
    {required: true, message: '站点链接不能为空', trigger: 'blur'}
  ],
  logo: [
    {required: true, message: '站点Logo不能为空', trigger: 'blur'}
  ]
}

const addFriendLinkBtnClick = () => {
  addFormDialogRef.value.open()
}

const showUpdateDialog = (row) => {
  updateForm.id = row.id
  updateForm.name = row.name
  updateForm.url = row.url
  updateForm.logo = row.logo
  updateForm.description = row.description
  updateForm.email = row.email
  updateFormDialogRef.value.open()
}

const showAuditDialog = (row) => {
  auditForm.id = row.id
  auditForm.status = 1
  auditForm.reason = ''
  auditFormDialogRef.value.open()
}

const onAddSubmit = () => {
  addFormRef.value.validate((valid) => {
    if (!valid) {
      return false
    }
    addFormDialogRef.value.showBtnLoading()

    addFriendLink(addForm).then((res) => {
      if (res.success) {
        showMessage('添加成功')
        resetAddForm()
        addFormDialogRef.value.close()
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    }).finally(() => addFormDialogRef.value.closeBtnLoading())
  })
}

const onUpdateSubmit = () => {
  updateFormRef.value.validate((valid) => {
    if (!valid) {
      return false
    }
    updateFormDialogRef.value.showBtnLoading()

    updateFriendLink(updateForm).then((res) => {
      if (res.success) {
        showMessage('更新成功')
        resetUpdateForm()
        updateFormDialogRef.value.close()
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    }).finally(() => updateFormDialogRef.value.closeBtnLoading())
  })
}

const onAuditSubmit = () => {
  if (auditForm.status === 2 && !auditForm.reason) {
    showMessage('请填写拒绝原因', 'error')
    return
  }
  auditFormDialogRef.value.showBtnLoading()

  auditFriendLink(auditForm).then((res) => {
    if (res.success) {
      showMessage('审核成功')
      resetAuditForm()
      auditFormDialogRef.value.close()
      getTableData()
    } else {
      showMessage(res.message, 'error')
    }
  }).finally(() => auditFormDialogRef.value.closeBtnLoading())
}

const deleteFriendLinkSubmit = (row) => {
  showModel('是否确定要删除该友链？').then(() => {
    deleteFriendLink(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  }).catch(() => {})
}

const current = ref(1)
const total = ref(0)
const size = ref(10)

function getTableData() {
  tableLoading.value = true
  getFriendLinkPageList({
    current: current.value,
    size: size.value,
    name: searchName.value,
    url: searchUrl.value,
    status: searchStatus.value
  }).then((res) => {
    if (res.success) {
      tableData.splice(0, tableData.length, ...(res.data.records || []))
      current.value = res.data.current
      size.value = res.data.size
      total.value = res.data.total
    }
  }).finally(() => tableLoading.value = false)
}

getTableData()

const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  getTableData()
}

const reset = () => {
  searchName.value = ''
  searchUrl.value = ''
  searchStatus.value = ''
  getTableData()
}

const resetAddForm = () => {
  addForm.name = ''
  addForm.url = ''
  addForm.logo = ''
  addForm.description = ''
  addForm.email = ''
}

const resetUpdateForm = () => {
  updateForm.id = null
  updateForm.name = ''
  updateForm.url = ''
  updateForm.logo = ''
  updateForm.description = ''
  updateForm.email = ''
}

const resetAuditForm = () => {
  auditForm.id = null
  auditForm.status = 1
  auditForm.reason = ''
}

const closeAddDialog = () => {
  addFormDialogRef.value.close()
  resetAddForm()
}

const closeUpdateDialog = () => {
  updateFormDialogRef.value.close()
  resetUpdateForm()
}

const closeAuditDialog = () => {
  auditFormDialogRef.value.close()
  resetAuditForm()
}

defineExpose({
  closeAddDialog,
  closeUpdateDialog,
  closeAuditDialog
})
</script>