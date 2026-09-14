<template>
  <div class="p-4">
    <el-card shadow="never" class="mb-5">
      <div class="flex items-center gap-3 flex-wrap">
        <el-text>友链名称</el-text>
        <div class="w-52">
          <el-input v-model="searchName" placeholder="请输入（模糊查询）" clearable />
        </div>

        <el-text>友链地址</el-text>
        <div class="w-52">
          <el-input v-model="searchUrl" placeholder="请输入（模糊查询）" clearable />
        </div>

        <el-text>友链状态</el-text>
        <div class="w-40">
          <el-select v-model="searchStatus" clearable placeholder="请选择">
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核未通过" :value="2" />
          </el-select>
        </div>

        <el-button type="primary" :icon="Search" @click="getTableData">查询</el-button>
        <el-button :icon="RefreshRight" @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <div class="mb-5">
        <el-button type="primary" @click="addFriendLinkBtnClick">
          <el-icon class="mr-1"><Plus /></el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="tableLoading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="50" />
        <el-table-column prop="name" label="友链名称" min-width="120" />
        <el-table-column prop="url" label="友链地址" min-width="200">
          <template #default="scope">
            <a :href="scope.row.url" target="_blank" class="text-blue-500 hover:text-blue-700">{{ scope.row.url }}</a>
          </template>
        </el-table-column>
        <el-table-column prop="logo" label="Logo" min-width="100">
          <template #default="scope">
            <el-image
              v-if="scope.row.logo"
              style="width: 60px; height: 60px"
              :src="scope.row.logo"
              fit="cover"
              :preview-src-list="[scope.row.logo]"
              :initial-index="0"
            />
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" />
        <el-table-column prop="email" label="站长邮箱" min-width="150" />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="success">审核通过</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="danger">审核未通过</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="拒绝理由" min-width="120" />
        <el-table-column prop="createTime" label="创建时间" min-width="150" />
        <el-table-column label="操作" min-width="220">
          <template #default="scope">
            <el-button size="small" @click="showUpdateDialog(scope.row)">
              <el-icon class="mr-1"><Edit /></el-icon>
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteFriendLinkSubmit(scope.row)">
              <el-icon class="mr-1"><Delete /></el-icon>
              删除
            </el-button>
            <el-button v-if="scope.row.status === 0" size="small" type="success" @click="showAuditDialog(scope.row)">
              <el-icon class="mr-1"><Check /></el-icon>
              审核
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

    <el-dialog v-model="addDialogVisible" title="添加友链" width="600px" @closed="resetAddForm">
      <el-form ref="addFormRef" :rules="formRules" :model="addForm" label-position="top" size="large">
        <el-form-item label="站点名称" prop="name"><el-input v-model="addForm.name" maxlength="50" show-word-limit clearable /></el-form-item>
        <el-form-item label="站点链接" prop="url"><el-input v-model="addForm.url" clearable /></el-form-item>
        <el-form-item label="站点Logo" prop="logo"><el-input v-model="addForm.logo" clearable /></el-form-item>
        <el-form-item label="站点描述" prop="description"><el-input v-model="addForm.description" type="textarea" :rows="3" maxlength="200" show-word-limit clearable /></el-form-item>
        <el-form-item label="站长邮箱" prop="email"><el-input v-model="addForm.email" clearable /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="addLoading" @click="onAddSubmit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="updateDialogVisible" title="编辑友链" width="600px" @closed="resetUpdateForm">
      <el-form ref="updateFormRef" :rules="formRules" :model="updateForm" label-position="top" size="large">
        <el-form-item label="站点名称" prop="name"><el-input v-model="updateForm.name" maxlength="50" show-word-limit clearable /></el-form-item>
        <el-form-item label="站点链接" prop="url"><el-input v-model="updateForm.url" clearable /></el-form-item>
        <el-form-item label="站点Logo" prop="logo"><el-input v-model="updateForm.logo" clearable /></el-form-item>
        <el-form-item label="站点描述" prop="description"><el-input v-model="updateForm.description" type="textarea" :rows="3" maxlength="200" show-word-limit clearable /></el-form-item>
        <el-form-item label="站长邮箱" prop="email"><el-input v-model="updateForm.email" clearable /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="updateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="updateLoading" @click="onUpdateSubmit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="auditDialogVisible" title="审核友链" width="500px" @closed="resetAuditForm">
      <el-form :model="auditForm" label-position="top" size="large">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.status">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="auditForm.status === 2" label="拒绝原因">
          <el-input v-model="auditForm.reason" type="textarea" :rows="3" placeholder="请输入拒绝原因" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditLoading" @click="onAuditSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { Check, Delete, Edit, Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import {
  addAdminFriendLink,
  auditFriendLink,
  deleteFriendLink,
  getFriendLinkPageList,
  updateFriendLink
} from '~/composables/useAdminFriendLink'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({
  layout: 'admin',
  middleware: 'auth'
})

useSeoMeta({ title: '友链管理', robots: 'noindex, nofollow' })

const searchName = ref('')
const searchUrl = ref('')
const searchStatus = ref<number | string>('')

const tableData = ref<any[]>([])
const tableLoading = ref(false)
const current = ref(1)
const total = ref(0)
const size = ref(10)

const addDialogVisible = ref(false)
const updateDialogVisible = ref(false)
const auditDialogVisible = ref(false)
const addLoading = ref(false)
const updateLoading = ref(false)
const auditLoading = ref(false)

const addFormRef = ref<any>(null)
const updateFormRef = ref<any>(null)

const addForm = reactive({
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const updateForm = reactive({
  id: null as number | null,
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const auditForm = reactive({
  id: null as number | null,
  status: 1,
  reason: ''
})

const formRules = {
  name: [{ required: true, message: '站点名称不能为空', trigger: 'blur' }],
  url: [{ required: true, message: '站点链接不能为空', trigger: 'blur' }],
  logo: [{ required: true, message: '站点Logo不能为空', trigger: 'blur' }]
}

const getTableData = () => {
  tableLoading.value = true
  getFriendLinkPageList({
    current: current.value,
    size: size.value,
    name: searchName.value,
    url: searchUrl.value,
    status: searchStatus.value
  }).then((res: any) => {
    if (res.success) {
      const pageData = res.data?.records ? res.data : null
      tableData.value = pageData ? pageData.records || [] : res.data || []
      current.value = pageData ? pageData.current : res.current
      size.value = pageData ? pageData.size : res.size
      total.value = pageData ? pageData.total : res.total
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
  searchName.value = ''
  searchUrl.value = ''
  searchStatus.value = ''
  current.value = 1
  getTableData()
}

const addFriendLinkBtnClick = () => {
  addDialogVisible.value = true
}

const showUpdateDialog = (row: any) => {
  updateForm.id = row.id
  updateForm.name = row.name
  updateForm.url = row.url
  updateForm.logo = row.logo
  updateForm.description = row.description
  updateForm.email = row.email
  updateDialogVisible.value = true
}

const showAuditDialog = (row: any) => {
  auditForm.id = row.id
  auditForm.status = 1
  auditForm.reason = ''
  auditDialogVisible.value = true
}

const onAddSubmit = async () => {
  const valid = await addFormRef.value?.validate().catch(() => false)
  if (!valid) return

  addLoading.value = true
  addAdminFriendLink(addForm).then((res: any) => {
    if (res.success) {
      showMessage('添加成功')
      addDialogVisible.value = false
      resetAddForm()
      getTableData()
    } else {
      showMessage(res.message, 'error')
    }
  }).finally(() => {
    addLoading.value = false
  })
}

const onUpdateSubmit = async () => {
  const valid = await updateFormRef.value?.validate().catch(() => false)
  if (!valid) return

  updateLoading.value = true
  updateFriendLink(updateForm).then((res: any) => {
    if (res.success) {
      showMessage('更新成功')
      updateDialogVisible.value = false
      resetUpdateForm()
      getTableData()
    } else {
      showMessage(res.message, 'error')
    }
  }).finally(() => {
    updateLoading.value = false
  })
}

const onAuditSubmit = () => {
  if (auditForm.status === 2 && !auditForm.reason) {
    showMessage('请填写拒绝原因', 'error')
    return
  }

  auditLoading.value = true
  auditFriendLink(auditForm).then((res: any) => {
    if (res.success) {
      showMessage('审核成功')
      auditDialogVisible.value = false
      resetAuditForm()
      getTableData()
    } else {
      showMessage(res.message, 'error')
    }
  }).finally(() => {
    auditLoading.value = false
  })
}

const deleteFriendLinkSubmit = async (row: any) => {
  try {
    await showModel('是否确定要删除该友链？')
    const res: any = await deleteFriendLink({ id: row.id })
    if (res.success) {
      showMessage('删除成功')
      getTableData()
    } else {
      showMessage(res.message, 'error')
    }
  } catch {
    // ignore
  }
}

const resetAddForm = () => {
  addForm.name = ''
  addForm.url = ''
  addForm.logo = ''
  addForm.description = ''
  addForm.email = ''
  addFormRef.value?.clearValidate?.()
}

const resetUpdateForm = () => {
  updateForm.id = null
  updateForm.name = ''
  updateForm.url = ''
  updateForm.logo = ''
  updateForm.description = ''
  updateForm.email = ''
  updateFormRef.value?.clearValidate?.()
}

const resetAuditForm = () => {
  auditForm.id = null
  auditForm.status = 1
  auditForm.reason = ''
}

getTableData()
</script>
