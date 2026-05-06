<template>
  <div class="space-y-4">
    <el-card shadow="never" class="!border-gray-200">
      <div class="flex items-center gap-4 flex-wrap">
        <el-input v-model="searchCategoryName" placeholder="搜索分类名称" clearable class="!w-52" @keyup.enter="getTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-date-picker v-model="pickDate" type="daterange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" :shortcuts="shortcuts" @change="datepickerChange" class="!w-80"/>
        <el-button type="primary" @click="getTableData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200">
      <div class="mb-4">
        <el-button type="primary" @click="addCategoryBtnClick">
          <el-icon class="mr-1"><Plus/></el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="tableLoading">
        <el-table-column prop="name" label="分类名称" min-width="180"/>
        <el-table-column prop="createTime" label="创建时间" width="180"/>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button type="danger" link size="small" @click="deleteCategorySubmit(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>

    <FormDialog ref="formDialogRef" title="添加文章分类" destroyOnClose @submit="onSubmit" @close="closeDialog">
      <el-form ref="formRef" :rules="rules" :model="form">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" maxlength="20" show-word-limit clearable/>
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup>
import { Search, Plus } from '@element-plus/icons-vue'
import { reactive, ref } from 'vue'
import moment from 'moment'
import FormDialog from '@/components/FormDialog.vue'
import { addCategory, deleteCategory, getCategoryList } from '@/api/admin/category'
import { showMessage, showModel } from '@/composables/util'

const searchCategoryName = ref('')
const pickDate = ref('')
const tableData = ref([])
const tableLoading = ref(false)
const form = reactive({ name: '' })
const formDialogRef = ref(null)
const formRef = ref(null)

const rules = {
  name: [
    { required: true, message: '分类名称不能为空', trigger: 'blur' },
    { min: 1, max: 20, message: '分类名称字数要求大于 1 个字符，小于 20 个字符', trigger: 'blur' }
  ]
}

const shortcuts = [
  { text: '最近一周', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 7); return [start, end] } },
  { text: '最近一个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 30); return [start, end] } },
  { text: '最近三个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 90); return [start, end] } },
]

const startDate = ref(null)
const endDate = ref(null)
const current = ref(1)
const total = ref(0)
const size = ref(10)

const datepickerChange = (e) => {
  startDate.value = e ? moment(e[0]).format('YYYY-MM-DD') : null
  endDate.value = e ? moment(e[1]).format('YYYY-MM-DD') : null
}

const addCategoryBtnClick = () => {
  formDialogRef.value.open()
}

const onSubmit = () => {
  formRef.value?.validate((valid) => {
    if (!valid) return
    formDialogRef.value.showBtnLoading()
    addCategory(form).then((res) => {
      if (res.success) {
        showMessage('添加成功')
        form.name = ''
        formDialogRef.value.close()
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    }).finally(() => formDialogRef.value.closeBtnLoading())
  })
}

const deleteCategorySubmit = (row) => {
  showModel('是否确定要删除该分类？').then(() => {
    deleteCategory(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  })
}

const getTableData = () => {
  tableLoading.value = true
  getCategoryList({
    current: current.value,
    size: size.value,
    startDate: startDate.value,
    endDate: endDate.value,
    name: searchCategoryName.value
  }).then((res) => {
    if (res.success) {
      tableData.value = res.data || []
      current.value = res.current
      size.value = res.size
      total.value = res.total
    }
  }).finally(() => tableLoading.value = false)
}

const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  getTableData()
}

const reset = () => {
  searchCategoryName.value = ''
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  getTableData()
}

const closeDialog = () => {
  form.name = ''
}

getTableData()
</script>
