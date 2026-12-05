<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="碎记筛选">
            <form class="admin-toolbar" @submit.prevent="searchTableData">
                <Input v-model="searchTitle" class="admin-toolbar-input"
                       placeholder="搜索标题关键词" aria-label="碎记标题">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <CreatorSelect class="admin-toolbar-select" :model-value="searchType"
                               :options="typeOptions" label="碎记类型"
                               @update:model-value="handleTypeChange" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="碎记列表">
            <div class="admin-section-bar">
                <ButtonBase type="button" @click="addMemoryBtnClick">
                    <Plus :size="15" aria-hidden="true" />
                    新增
                </ButtonBase>
            </div>

            <div class="admin-table-shell">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th style="min-width: 180px;">标题</th>
                            <th class="is-center" style="width: 110px;">类型</th>
                            <th style="min-width: 240px;">内容</th>
                            <th style="width: 136px;">记录时间</th>
                            <th style="width: 174px;">创建时间</th>
                            <th class="is-right" style="width: 168px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in tableData" :key="row.id">
                            <td class="memory-title-cell">{{ row.title }}</td>
                            <td class="is-center">
                                <span class="admin-badge"
                                      :class="row.type === 1 ? 'admin-badge--primary' : 'admin-badge--success'">
                                    {{ row.type === 1 ? '人间碎记' : '厨神记' }}
                                </span>
                            </td>
                            <td>
                                <span class="admin-cell-truncate memory-content-cell" :title="row.content || '-'">
                                    {{ row.content || '-' }}
                                </span>
                            </td>
                            <td class="admin-cell-num">{{ row.recordTime || '—' }}</td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="编辑碎记" title="编辑碎记"
                                                    @click="showUpdateDialog(row)">
                                            <Pencil :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => deleteMemorySubmit(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="6" class="admin-table-empty">暂无碎记数据</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="条"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <MemoryEditorDialog ref="memoryEditorRef" scope="admin" beui @saved="getTableData" />
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { ButtonBase, ClickBurst, DeleteButton, Input, Loader } from 'beui-vue'
import { Pencil, Plus, Search } from 'lucide-vue-next'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import MemoryEditorDialog from '@/components/MemoryEditorDialog.vue'
import { deleteMemory, getMemoryPageList } from '@/api/admin/memory'
import { showMessage } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'

const deleteLabels = { delete: '删除碎记', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const memoryEditorRef = ref(null)
const searchTitle = ref('')
const searchType = ref(1)

const typeOptions = [
    { label: '人间碎记', value: 1 },
    { label: '厨神记', value: 2 }
]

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

/**
 * 切换碎记分页页码并拉取目标页数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 切换碎记类型筛选后立即刷新第一页列表。
 */
function handleTypeChange(value) {
    searchType.value = value ?? 1
    searchTableData()
}

/**
 * 清空碎记筛选条件并恢复默认类型查询。
 */
function reset() {
    searchTitle.value = ''
    searchType.value = 1
    searchTableData()
}

/**
 * 按当前筛选类型打开管理员碎记写作弹窗。
 */
function addMemoryBtnClick() {
    memoryEditorRef.value?.openCreate(searchType.value)
}

/**
 * 打开所选碎记的编辑弹窗。
 */
function showUpdateDialog(row) {
    memoryEditorRef.value?.openEdit(row.id)
}

/**
 * 行内二次确认后删除目标碎记并刷新列表。
 */
async function deleteMemorySubmit(row) {
    const res = await deleteMemory(row.id)
    if (!res.success) {
        showMessage(res.message, 'error')
        throw new Error(res.message || '删除碎记失败')
    }
    showMessage('删除成功')
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await getTableData()
}

getTableData()
</script>

<style scoped>
.memory-title-cell {
    font-weight: 500;
    color: var(--admin-text);
}

.memory-content-cell {
    max-width: 340px;
}
</style>
