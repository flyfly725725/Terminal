<template>
  <div class="friend-link-page space-y-4">
    <el-card shadow="never" class="!border-gray-200">
      <div class="admin-filter-bar">
        <el-input v-model="searchName" placeholder="搜索友链名称" clearable class="!w-52" @keyup.enter="searchTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-input v-model="searchUrl" placeholder="搜索友链地址" clearable class="!w-52" @keyup.enter="searchTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchStatus" clearable placeholder="选择状态" class="!w-40">
          <el-option label="待审核" :value="0"/>
          <el-option label="审核通过" :value="1"/>
          <el-option label="审核未通过" :value="2"/>
        </el-select>
        <el-button type="primary" @click="searchTableData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200">
      <div class="mb-4">
        <el-button type="primary" @click="addFriendLinkBtnClick">
          <el-icon class="mr-1"><Plus/></el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="tableLoading">
        <el-table-column prop="id" label="ID" width="60"/>
        <el-table-column prop="name" label="友链名称" min-width="120"/>
        <el-table-column prop="url" label="友链地址" min-width="200">
          <template #default="scope">
            <a :href="scope.row.url" target="_blank" class="text-blue-500 hover:text-blue-700">{{ scope.row.url }}</a>
          </template>
        </el-table-column>
        <el-table-column prop="logo" label="Logo" width="88" align="center" class-name="friend-link-logo-column">
          <template #default="scope">
            <el-image v-if="scope.row.logo" class="friend-link-logo" :src="scope.row.logo"
                      :alt="`${scope.row.name} Logo`" fit="cover" :preview-src-list="[scope.row.logo]"
                      preview-teleported/>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip/>
        <el-table-column prop="email" label="站长邮箱" min-width="150"/>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="warning" size="small">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="success" size="small">审核通过</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="danger" size="small">审核未通过</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="拒绝理由" min-width="120" show-overflow-tooltip/>
        <el-table-column prop="createTime" label="创建时间" width="180"/>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showUpdateDialog(scope.row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="deleteFriendLinkSubmit(scope.row)">删除</el-button>
            <el-button v-if="scope.row.status === 0" type="success" link size="small" @click="showAuditDialog(scope.row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>

    <!-- 新增友链弹窗 -->
    <FormDialog ref="addFormDialogRef" title="添加友链" destroyOnClose @submit="onAddSubmit" @close="resetAddForm">
      <el-form ref="addFormRef" :rules="addRules" :model="addForm" label-position="top">
        <el-form-item label="站点名称" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入站点名称" maxlength="50" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站点链接" prop="url">
          <el-input v-model="addForm.url" placeholder="请输入站点链接" clearable/>
        </el-form-item>
        <el-form-item label="站点Logo" prop="logo">
          <el-input v-model="addForm.logo" placeholder="请输入站点Logo地址" clearable/>
        </el-form-item>
        <el-form-item label="站点描述" prop="description">
          <el-input v-model="addForm.description" type="textarea" :rows="3" placeholder="请输入站点描述（最长200字）" maxlength="200" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站长邮箱" prop="email">
          <el-input v-model="addForm.email" placeholder="请输入站长邮箱" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>

    <!-- 编辑友链弹窗 -->
    <FormDialog ref="updateFormDialogRef" title="编辑友链" destroyOnClose @submit="onUpdateSubmit" @close="resetUpdateForm">
      <el-form ref="updateFormRef" :rules="addRules" :model="updateForm" label-position="top">
        <el-form-item label="站点名称" prop="name">
          <el-input v-model="updateForm.name" placeholder="请输入站点名称" maxlength="50" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站点链接" prop="url">
          <el-input v-model="updateForm.url" placeholder="请输入站点链接" clearable/>
        </el-form-item>
        <el-form-item label="站点Logo" prop="logo">
          <el-input v-model="updateForm.logo" placeholder="请输入站点Logo地址" clearable/>
        </el-form-item>
        <el-form-item label="站点描述" prop="description">
          <el-input v-model="updateForm.description" type="textarea" :rows="3" placeholder="请输入站点描述（最长200字）" maxlength="200" show-word-limit clearable/>
        </el-form-item>
        <el-form-item label="站长邮箱" prop="email">
          <el-input v-model="updateForm.email" placeholder="请输入站长邮箱" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>

    <!-- 审核友链弹窗 -->
    <FormDialog ref="auditFormDialogRef" title="审核友链" destroyOnClose @submit="onAuditSubmit" @close="resetAuditForm">
      <el-form ref="auditFormRef" :model="auditForm" label-position="top">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.status">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="auditForm.status === 2" label="拒绝原因" prop="reason">
          <el-input v-model="auditForm.reason" type="textarea" :rows="3" placeholder="请输入拒绝原因" clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup>
import { Search, Plus } from '@element-plus/icons-vue'
import { reactive, ref } from 'vue'
import FormDialog from '@/components/FormDialog.vue'
import { getFriendLinkPageList, addFriendLink, deleteFriendLink, updateFriendLink, auditFriendLink } from '@/api/admin/friend-link'
import { showMessage, showModel } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'

// 搜索参数
const searchName = ref('')
const searchUrl = ref('')
const searchStatus = ref('')

// 使用通用 CRUD 表格 composable（友链接口返回嵌套格式）
const {
  tableData, tableLoading, current, size, total,
  getTableData, searchTableData, handleSizeChange
} = useCrudTable({
  fetchApi: getFriendLinkPageList,
  searchParams: () => ({
    name: searchName.value,
    url: searchUrl.value,
    status: searchStatus.value
  }),
  paginationFieldMap: { records: 'records' }
})

// 表单默认值
const addFormDefault = { name: '', url: '', logo: '', description: '', email: '' }
const updateFormDefault = { id: null, name: '', url: '', logo: '', description: '', email: '' }
const auditFormDefault = { id: null, status: 1, reason: '' }

// 新增表单
const addFormDialogRef = ref(null)
const addFormRef = ref(null)
const addForm = reactive({ ...addFormDefault })

// 编辑表单
const updateFormDialogRef = ref(null)
const updateFormRef = ref(null)
const updateForm = reactive({ ...updateFormDefault })

// 审核表单
const auditFormDialogRef = ref(null)
const auditFormRef = ref(null)
const auditForm = reactive({ ...auditFormDefault })

// 表单验证规则
const addRules = {
  name: [{ required: true, message: '站点名称不能为空', trigger: 'blur' }],
  url: [{ required: true, message: '站点链接不能为空', trigger: 'blur' }],
  logo: [{ required: true, message: '站点Logo不能为空', trigger: 'blur' }]
}

// 重置搜索
const reset = () => {
  searchName.value = ''
  searchUrl.value = ''
  searchStatus.value = ''
  searchTableData()
}

// 新增按钮点击
const addFriendLinkBtnClick = () => {
  addFormDialogRef.value.open()
}

// 显示编辑弹窗
const showUpdateDialog = (row) => {
  Object.assign(updateForm, {
    id: row.id,
    name: row.name,
    url: row.url,
    logo: row.logo,
    description: row.description,
    email: row.email
  })
  updateFormDialogRef.value.open()
}

// 显示审核弹窗
const showAuditDialog = (row) => {
  Object.assign(auditForm, { id: row.id, status: 1, reason: '' })
  auditFormDialogRef.value.open()
}

// 新增提交
const onAddSubmit = () => {
  addFormRef.value.validate((valid) => {
    if (!valid) return
    addFormDialogRef.value.showBtnLoading()
    addFriendLink(addForm).then((res) => {
      if (res.success) {
        showMessage('添加成功')
        addFormDialogRef.value.close()
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    }).finally(() => addFormDialogRef.value.closeBtnLoading())
  })
}

// 编辑提交
const onUpdateSubmit = () => {
  updateFormRef.value.validate((valid) => {
    if (!valid) return
    updateFormDialogRef.value.showBtnLoading()
    updateFriendLink(updateForm).then((res) => {
      if (res.success) {
        showMessage('更新成功')
        updateFormDialogRef.value.close()
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    }).finally(() => updateFormDialogRef.value.closeBtnLoading())
  })
}

// 审核提交
const onAuditSubmit = () => {
  if (auditForm.status === 2 && !auditForm.reason) {
    showMessage('请填写拒绝原因', 'error')
    return
  }
  auditFormDialogRef.value.showBtnLoading()
  auditFriendLink(auditForm).then((res) => {
    if (res.success) {
      showMessage('审核成功')
      auditFormDialogRef.value.close()
      getTableData()
    } else {
      showMessage(res.message, 'error')
    }
  }).finally(() => auditFormDialogRef.value.closeBtnLoading())
}

// 删除友链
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
  })
}

// 表单重置
const resetAddForm = () => { Object.assign(addForm, addFormDefault) }
const resetUpdateForm = () => { Object.assign(updateForm, updateFormDefault) }
const resetAuditForm = () => { Object.assign(auditForm, auditFormDefault) }

// 初始加载
getTableData()
</script>

<style scoped>
.friend-link-page :deep(.friend-link-logo-column .cell) {
    display: flex;
    align-items: center;
    justify-content: center;
    text-overflow: clip;
}
.friend-link-logo { display: block; width: 50px; height: 50px; flex-shrink: 0; }
</style>
