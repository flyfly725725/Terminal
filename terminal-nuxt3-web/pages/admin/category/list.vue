<template>
  <div class="p-4">
    <el-card shadow="never" class="mb-5">
      <div class="flex items-center gap-3 flex-wrap">
        <el-text>分类名称</el-text>
        <div class="w-52">
          <el-input v-model="searchCategoryName" placeholder="请输入（模糊查询）" clearable />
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
        <el-button type="primary" @click="addCategoryBtnClick">
          <el-icon class="mr-1"><Plus /></el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="tableLoading" style="width: 100%">
        <el-table-column prop="name" label="分类名称" min-width="180" />
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
        <el-table-column label="操作" min-width="120">
          <template #default="scope">
            <el-button type="danger" size="small" @click="deleteCategorySubmit(scope.row)">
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

    <el-dialog v-model="dialogVisible" title="添加文章分类" width="500px" @closed="closeDialog">
      <el-form ref="formRef" :rules="rules" :model="form">
        <el-form-item label="分类名称" prop="name" label-width="80px" size="large">
          <el-input v-model="form.name" placeholder="请输入分类名称" maxlength="20" show-word-limit clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="onSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { Delete, Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { addCategory, deleteCategory, getCategoryPageList } from '~/composables/useAdminCategory'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({
  layout: 'admin',
  middleware: 'auth'
})

useSeoMeta({ title: '分类管理', robots: 'noindex, nofollow' })

const searchCategoryName = ref('')
const pickDate = ref<any>('')
const startDate = ref<string | null>(null)
const endDate = ref<string | null>(null)

const tableData = ref<any[]>([])
const tableLoading = ref(false)
const current = ref(1)
const total = ref(0)
const size = ref(10)

const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref<any>(null)
const form = reactive({
  name: ''
})

const rules = {
  name: [
    { required: true, message: '分类名称不能为空', trigger: 'blur' },
    { min: 1, max: 20, message: '分类名称字数要求大于 1 个字符，小于 20 个字符', trigger: 'blur' }
  ]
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
  getCategoryPageList({
    current: current.value,
    size: size.value,
    startDate: startDate.value,
    endDate: endDate.value,
    name: searchCategoryName.value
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
  searchCategoryName.value = ''
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  current.value = 1
  getTableData()
}

const addCategoryBtnClick = () => {
  dialogVisible.value = true
}

const onSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  addCategory(form).then((res: any) => {
    if (res.success) {
      showMessage('添加成功')
      dialogVisible.value = false
      form.name = ''
      getTableData()
    } else {
      showMessage(res.message, 'error')
    }
  }).finally(() => {
    submitLoading.value = false
  })
}

const deleteCategorySubmit = async (row: any) => {
  try {
    await showModel('是否确定要删除该分类？')
    const res: any = await deleteCategory({ id: row.id })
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

const closeDialog = () => {
  form.name = ''
  formRef.value?.clearValidate?.()
}

getTableData()
</script>
