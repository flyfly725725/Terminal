<template>
  <div class="space-y-4">
    <el-card shadow="never" class="!border-gray-200">
      <div class="flex items-center gap-4 flex-wrap">
        <el-input v-model="searchTitle" placeholder="搜索标题关键词" clearable class="!w-52" @keyup.enter="searchTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchType" placeholder="选择类型" class="!w-40">
          <el-option label="人间碎记" :value="1"/>
          <el-option label="厨神记" :value="2"/>
        </el-select>
        <el-button type="primary" @click="searchTableData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200">
      <div class="mb-4">
        <el-button type="primary" @click="addMemoryBtnClick">
          <el-icon class="mr-1"><Plus/></el-icon>
          新增
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="tableLoading">
        <el-table-column prop="title" label="标题" min-width="180"/>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === 1 ? 'info' : 'success'" size="small">
              {{ scope.row.type === 1 ? '人间碎记' : '厨神记' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="260">
          <template #default="scope">
            <div class="truncate">{{ scope.row.content || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="recordTime" label="记录时间" width="140"/>
        <el-table-column prop="createTime" label="创建时间" width="180"/>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showUpdateDialog(scope.row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="deleteMemorySubmit(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>

    <MemoryEditorDialog ref="memoryEditorRef" scope="admin" @saved="getTableData" />
  </div>
</template>

<script setup>
import { Search, Plus } from '@element-plus/icons-vue'
import { ref } from 'vue'
import { deleteMemory, getMemoryPageList } from '@/api/admin/memory'
import { showMessage, showModel } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'
import MemoryEditorDialog from '@/components/MemoryEditorDialog.vue'

const memoryEditorRef = ref(null)

// 搜索参数
const searchTitle = ref('')
const searchType = ref(1)

// 使用通用 CRUD 表格 composable（碎记接口使用 pageNum/pageSize 字段名）
const {
  tableData, tableLoading, current, size, total,
  getTableData, searchTableData, handleSizeChange
} = useCrudTable({
  fetchApi: getMemoryPageList,
  searchParams: () => ({
    title: searchTitle.value,
    type: searchType.value
  }),
  paginationFieldMap: { current: 'pageNum', size: 'pageSize' }
})

// 重置搜索
const reset = () => {
  searchTitle.value = ''
  searchType.value = 1
  searchTableData()
}

/**
 * 按当前筛选类型打开管理员碎记写作区。
 */
const addMemoryBtnClick = () => memoryEditorRef.value?.openCreate(searchType.value)

/**
 * 打开所选碎记的编辑区。
 */
const showUpdateDialog = row => memoryEditorRef.value?.openEdit(row.id)

// 删除碎记
const deleteMemorySubmit = (row) => {
  showModel('是否确定要删除该碎记？').then(() => {
    deleteMemory(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        getTableData()
      } else {
        showMessage(res.message, 'error')
      }
    })
  })
}

// 初始加载
getTableData()
</script>
