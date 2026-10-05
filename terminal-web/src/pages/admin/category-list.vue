<template>
  <div class="space-y-4">
    <el-card shadow="never" class="!border-gray-200">
      <div class="flex items-center gap-4 flex-wrap">
        <el-input v-model="searchCategoryName" placeholder="搜索分类名称" clearable class="!w-52"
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
import FormDialog from '@/components/FormDialog.vue'
import { addCategory, deleteCategory, getCategoryList } from '@/api/admin/category'
import { showMessage, showModel } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'
import { dateShortcuts } from '@/constants/dateShortcuts'

// 搜索参数
const searchCategoryName = ref('')
const pickDate = ref('')
const startDate = ref(null)
const endDate = ref(null)

// 使用通用 CRUD 表格 composable
const {
  tableData, tableLoading, current, size, total,
  getTableData, searchTableData, handleSizeChange
} = useCrudTable({
  fetchApi: getCategoryList,
  searchParams: () => ({
    name: searchCategoryName.value,
    startDate: startDate.value,
    endDate: endDate.value
  })
})

// 表单相关
const form = reactive({ name: '' })
const formDialogRef = ref(null)
const formRef = ref(null)

const rules = {
  name: [
    { required: true, message: '分类名称不能为空', trigger: 'blur' },
    { min: 1, max: 20, message: '分类名称字数要求大于 1 个字符，小于 20 个字符', trigger: 'blur' }
  ]
}

// 日期选择变化
const datepickerChange = (e) => {
  startDate.value = e ? e[0].toISOString().slice(0, 10) : null
  endDate.value = e ? e[1].toISOString().slice(0, 10) : null
}

// 新增按钮点击
const addCategoryBtnClick = () => {
  formDialogRef.value.open()
}

// 提交表单
const onSubmit = () => {
  formRef.value?.validate((valid) => {
    if (!valid) return
    formDialogRef.value.showBtnLoading()
    addCategory(form).then((res) => {
      if (res.success) {
        showMessage('添加成功')
        Object.assign(form, { name: '' })
        formDialogRef.value.close()
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    }).finally(() => formDialogRef.value.closeBtnLoading())
  })
}

// 删除分类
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

// 重置搜索
const reset = () => {
  searchCategoryName.value = ''
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  searchTableData()
}

// 关闭弹窗
const closeDialog = () => {
  Object.assign(form, { name: '' })
}

// 初始加载
getTableData()
</script>
