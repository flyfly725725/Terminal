<template>
  <div class="space-y-4">
    <el-card shadow="never" class="!border-gray-200">
      <div class="flex items-center gap-4 flex-wrap">
        <el-input v-model="searchArticleTitle" placeholder="搜索文章标题" clearable class="!w-52"
                  @clear="searchTableData" @keyup.enter="searchTableData">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="articleStatus" placeholder="文章状态" clearable class="!w-32" @change="searchTableData">
          <el-option label="已发布" :value="1"/>
          <el-option label="草稿" :value="0"/>
        </el-select>
        <el-date-picker v-model="pickDate" type="daterange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" size="default" :shortcuts="shortcuts" @change="datepickerChange" class="!w-80"/>
        <el-button type="primary" @click="searchTableData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="!border-gray-200">
      <div class="mb-4">
        <el-button type="primary" @click="articleEditorRef?.openCreate()">
          <el-icon class="mr-1"><EditPen/></el-icon>
          写文章
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="tableLoading">
        <el-table-column prop="id" label="ID" width="80"/>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip/>
        <el-table-column label="封面" width="80">
          <template #default="scope">
            <el-image v-if="scope.row.cover" :src="scope.row.cover" class="w-10 h-10 rounded object-cover" :preview-src-list="[scope.row.cover]" fit="cover"/>
            <span v-else class="text-gray-400">无</span>
          </template>
        </el-table-column>
        <el-table-column label="置顶" width="80" align="center">
          <template #default="scope">
            <el-switch v-model="scope.row.isTop" @change="handleIsTopChange(scope.row)" active-color="#409eff"/>
          </template>
        </el-table-column>
        <el-table-column label="是否发布" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.isPublish" type="success" size="small">已发布</el-tag>
            <el-tag v-else type="warning" size="small">草稿</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160"/>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="showArticleUpdateEditor(scope.row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="goArticleDetailPage(scope.row.id)">预览</el-button>
            <el-button type="danger" link size="small" @click="deleteArticleSubmit(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
      </div>
    </el-card>
    <ArticleEditorDialog ref="articleEditorRef" scope="admin" @saved="getTableData" />
  </div>
</template>

<script setup>
import { EditPen, Search } from '@element-plus/icons-vue'
import { ref } from 'vue'
import { format } from 'date-fns'
import { deleteArticle, getArticlePageList, updateArticleIsTop } from "@/api/admin/article"
import {showMessage, showModel} from '@/composables/util'
import {useRouter} from 'vue-router'
import { useCrudTable } from '@/composables/useCrudTable'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'

const router = useRouter()

const searchArticleTitle = ref('')
const articleStatus = ref(null)
const pickDate = ref('')
const articleEditorRef = ref(null)
const startDate = ref(null)
const endDate = ref(null)

const datepickerChange = (e) => {
  startDate.value = e ? format(e[0], 'yyyy-MM-dd') : null
  endDate.value = e ? format(e[1], 'yyyy-MM-dd') : null
}

const shortcuts = [
  { text: '最近一周', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 7); return [start, end] } },
  { text: '最近一个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 30); return [start, end] } },
  { text: '最近三个月', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 90); return [start, end] } },
]

const reset = () => {
  pickDate.value = ''
  startDate.value = null
  endDate.value = null
  searchArticleTitle.value = ''
  articleStatus.value = null
  searchTableData()
}

const {
  tableData, tableLoading, current, size, total,
  getTableData, searchTableData, handleSizeChange
} = useCrudTable({
  fetchApi: getArticlePageList,
  searchParams: () => ({
    startDate: startDate.value,
    endDate: endDate.value,
    title: searchArticleTitle.value,
    status: articleStatus.value
  })
})

const deleteArticleSubmit = (row) => {
  showModel('是否确定要删除该文章？').then(() => {
    deleteArticle(row.id).then((res) => {
      if (res.success) {
        showMessage('删除成功')
        getTableData()
      }
    })
  })
}

getTableData()

/**
 * 使用共享文章编辑器加载管理员选中的文章。
 */
const showArticleUpdateEditor = (row) => {
  articleEditorRef.value?.openEdit(row.id)
}

const goArticleDetailPage = (articleId) => {
  router.push({ path: '/article/' + articleId, query: { preview: '1' } })
}

const handleIsTopChange = (row) => {
  updateArticleIsTop({id: row.id, isTop: row.isTop}).then((res) => {
    if (res.success) showMessage(row.isTop ? '置顶成功' : '已取消置顶')
    getTableData()
  })
}
</script>
