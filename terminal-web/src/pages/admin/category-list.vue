<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="分类筛选">
            <form class="admin-toolbar" @submit.prevent="searchTableData">
                <Input v-model="searchCategoryName" class="admin-toolbar-input"
                       placeholder="搜索分类名称" aria-label="分类名称">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <CreatorDatePicker v-model="pickDate" class="admin-toolbar-date" label="选择创建日期" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="分类列表">
            <div class="admin-section-bar">
                <ButtonBase type="button" @click="addCategoryBtnClick">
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
                            <th style="width: 64px;">序号</th>
                            <th>分类名称</th>
                            <th style="width: 190px;">创建时间</th>
                            <th class="is-right" style="width: 150px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="(row, index) in tableData" :key="row.id">
                            <td class="admin-cell-num">{{ index + 1 }}</td>
                            <td>{{ row.name }}</td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => deleteCategorySubmit(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="4" class="admin-table-empty">暂无分类数据</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="条"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <FormDialog ref="formDialogRef" title="添加文章分类" width="420px" destroy-on-close
                    @submit="onSubmit" @closed="closeDialog">
            <form class="admin-form-grid" novalidate @submit.prevent="onSubmit">
                <label class="admin-form-field">
                    <span class="admin-form-label">
                        分类名称 <span class="admin-form-required">*</span>
                    </span>
                    <Input v-model="form.name" placeholder="请输入分类名称（1-20字）" maxlength="20"
                           @update:model-value="nameError = ''" />
                    <div class="category-field-meta">
                        <p v-if="nameError" class="admin-form-error">{{ nameError }}</p>
                        <span class="category-char-count">{{ form.name.length }} / 20</span>
                    </div>
                </label>
            </form>
        </FormDialog>
    </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ButtonBase, DeleteButton, Input, Loader } from 'beui-vue'
import { Plus, Search } from 'lucide-vue-next'
import FormDialog from '@/components/FormDialog.vue'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import { addCategory, deleteCategory, getCategoryList } from '@/api/admin/category'
import { showMessage } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'

const deleteLabels = { delete: '删除分类', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const searchCategoryName = ref('')
const pickDate = ref([])
const form = reactive({ name: '' })
const nameError = ref('')
const formDialogRef = ref(null)

const {
    tableData, tableLoading, current, size, total,
    getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getCategoryList,
    searchParams: () => ({
        name: searchCategoryName.value,
        startDate: pickDate.value?.[0] || null,
        endDate: pickDate.value?.[1] || null
    })
})

/**
 * 切换分类分页页码并重新加载数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 打开新增文章分类弹窗。
 */
function addCategoryBtnClick() {
    nameError.value = ''
    formDialogRef.value?.open()
}

/**
 * 校验并提交新增文章分类。
 */
async function onSubmit() {
    const trimmed = form.name.trim()
    if (!trimmed) {
        nameError.value = '分类名称不能为空'
        return
    }
    if (trimmed.length > 20) {
        nameError.value = '分类名称字数要求不超过 20 个字符'
        return
    }
    formDialogRef.value?.showBtnLoading()
    try {
        const res = await addCategory({ name: trimmed })
        if (res.success) {
            showMessage('添加成功')
            form.name = ''
            formDialogRef.value?.close()
            getTableData()
        } else {
            showMessage(res.message, 'error')
        }
    } finally {
        formDialogRef.value?.closeBtnLoading()
    }
}

/**
 * 行内二次确认后删除目标分类并刷新列表。
 */
async function deleteCategorySubmit(row) {
    const res = await deleteCategory(row.id)
    if (!res.success) {
        showMessage(res.message, 'error')
        throw new Error(res.message || '删除分类失败')
    }
    showMessage('删除成功')
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await getTableData()
}

/**
 * 清空搜索条件并回到第一页。
 */
function reset() {
    searchCategoryName.value = ''
    pickDate.value = []
    searchTableData()
}

/**
 * 关闭新增弹窗时重置表单状态与错误提示。
 */
function closeDialog() {
    form.name = ''
    nameError.value = ''
}

getTableData()
</script>

<style scoped>
.category-field-meta {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
}

.category-char-count {
    margin-left: auto;
    font-size: 12px;
    color: var(--admin-muted);
    font-variant-numeric: tabular-nums;
}
</style>
