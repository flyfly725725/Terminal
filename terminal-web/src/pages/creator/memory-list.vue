<template>
    <div class="creator-data-table-page">
        <div class="creator-page-filters">
            <form class="creator-list-filters" @submit.prevent="searchMemories">
                <Input v-model="searchTitle" class="creator-filter-search" aria-label="搜索碎记标题"
                       placeholder="搜索碎记标题">
                    <template #leftIcon><Search :size="16" aria-hidden="true" /></template>
                </Input>
                <div class="creator-list-actions">
                    <ButtonBase type="submit" variant="outline" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase variant="ghost" @click="resetSearch">重置</ButtonBase>
                    <ButtonBase @click="showAddDialog"><Plus :size="16" />写碎记</ButtonBase>
                </div>
            </form>
            <Tabs :model-value="String(memoryType ?? 'all')" class="creator-panel-tabs" variant="underline"
                  @update:model-value="selectType(Number($event))">
                <TabsList aria-label="碎记类型">
                    <TabsTrigger v-for="option in memoryTypeOptions" :key="option.label" :value="String(option.value ?? 'all')">
                        {{ option.label }}
                    </TabsTrigger>
                </TabsList>
            </Tabs>
        </div>

        <div ref="memoryListRef" class="creator-data-table-area">
            <Table :data="tableData" :columns="columns" :get-row-id="row => String(row.id)"
                   :height="Math.max(48, tableHeight - 2)" :row-height="56"
                   :min-column-width="168" :loading="tableLoading" label="碎记列表">
                <template #empty>暂无符合条件的碎记</template>
                <template #cell-number="{ index }">
                    <span class="beui-table-number">{{ (current - 1) * size + index + 1 }}</span>
                </template>
                <template #cell-title="{ row }">
                    <button type="button" class="creator-table-title" :title="row.title" @click="showUpdateDialog(row)">
                        {{ row.title }}
                    </button>
                </template>
                <template #cell-type="{ row }">{{ getMemoryTypeText(row.type) }}</template>
                <template #cell-recordTime="{ row }">{{ formatRecordDate(row.recordTime) }}</template>
                <template #cell-actions="{ row }">
                    <div class="creator-table-actions">
                        <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                            <ButtonBase variant="ghost" size="icon" aria-label="编辑碎记" title="编辑碎记"
                                        @click="showUpdateDialog(row)">
                                <Pencil :size="16" aria-hidden="true" />
                            </ButtonBase>
                        </ClickBurst>
                        <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                      :on-delete="() => handleDelete(row)" />
                    </div>
                </template>
            </Table>
        </div>

        <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading"
                           @page-change="goToPage" @size-change="handleSizeChange" />

        <MemoryEditorDialog ref="memoryEditorRef" scope="creator" @saved="loadMemories" />
    </div>
</template>

<script setup>
import { ButtonBase, ClickBurst, DeleteButton, Input, Table, Tabs, TabsList, TabsTrigger } from 'beui-vue'
import { useElementSize } from '@vueuse/core'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import { inject, computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Pencil, Plus, Search } from 'lucide-vue-next'
import MemoryEditorDialog from '@/components/MemoryEditorDialog.vue'
import {
  getCreatorMemoryPageList,
  deleteCreatorMemory
} from '@/api/creator/memory'

const showMessage = inject('showFrontendToast')

const route = useRoute()
const memoryEditorRef = ref(null)

// 搜索相关
const searchTitle = ref('')
const memoryType = ref(0)
const memoryTypeOptions = [
  { label: '全部', value: 0 },
  { label: '人间碎记', value: 1 },
  { label: '厨神记', value: 2 }
]

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const deleteLabels = {
    delete: '删除碎记',
    confirm: '确认删除',
    cancel: '取消删除',
    deleting: '删除中',
    deleted: '已删除'
}
const columns = [
    { key: 'number', header: 'ID', width: '48px', align: 'center' },
    { key: 'title', header: '标题' },
    { key: 'type', header: '类型', width: '112px' },
    { key: 'recordTime', header: '记录日期', width: '120px' },
    { key: 'actions', header: '操作', width: '148px', align: 'right' }
]
const memoryListRef = ref(null)
const { height: tableHeight } = useElementSize(memoryListRef)
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
let listRequestId = 0

// 加载碎记列表
function loadMemories() {
  const requestId = ++listRequestId
  memoryListRef.value?.querySelector('.table-scroll')?.scrollTo({ top: 0 })
  tableLoading.value = true
  getCreatorMemoryPageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
    type: memoryType.value || null
  }).then((res) => {
    if (requestId !== listRequestId) return
    if (res.success) {
      tableData.value = res.data || []
      current.value = res.current
      size.value = res.size
      total.value = res.total
      if (total.value > 0 && current.value > pageCount.value) {
        goToPage(pageCount.value)
      }
    }
  }).finally(() => {
    if (requestId === listRequestId) tableLoading.value = false
  })
}

// 查询碎记
const searchMemories = () => {
  current.value = 1
  loadMemories()
}

/**
 * 切换碎记类型时保留标题条件并重新查询。
 */
function selectType(type) {
  memoryType.value = type
  searchMemories()
}

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  memoryType.value = 0
  current.value = 1
  loadMemories()
}

/**
 * 切换到指定的碎记列表页。
 */
function goToPage(page) {
  if (page < 1 || page > pageCount.value || page === current.value) return
  current.value = page
  loadMemories()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  current.value = 1
  loadMemories()
}

// 获取碎记类型文案
const getMemoryTypeText = (type) => {
  if (type === 1) return '人间碎记'
  if (type === 2) return '厨神记'
  return '未知类型'
}

/**
 * 将碎记记录日期格式化为列表中的紧凑显示形式。
 */
function formatRecordDate(value) {
  return value ? String(value).slice(0, 10).replaceAll('-', '/') : '未记录日期'
}

/**
 * 使用列表当前类型打开共用碎记写作区。
 */
const showAddDialog = () => memoryEditorRef.value?.openCreate(memoryType.value || 1)

/**
 * 打开所选碎记的共用编辑区。
 */
const showUpdateDialog = row => memoryEditorRef.value?.openEdit(row.id)

/**
 * 行内确认后删除碎记并刷新分页列表。
 */
async function handleDelete(row) {
    const result = await deleteCreatorMemory(row.id)
    if (!result.success) throw new Error('删除碎记失败')
    showMessage('删除成功')
    loadMemories()
}

// 初始加载
loadMemories()

watch(() => route.query.action, action => {
  if (action === 'write') {
    showAddDialog()
  }
}, { immediate: true, flush: 'post' })
</script>
