<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="角色筛选">
            <form class="admin-toolbar" @submit.prevent="searchTableData">
                <Input v-model="searchRoleKey" class="admin-toolbar-input"
                       placeholder="搜索角色标识" aria-label="角色标识">
                    <template #leftIcon>
                        <KeyRound :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <Input v-model="searchRoleName" class="admin-toolbar-input"
                       placeholder="搜索角色名称" aria-label="角色名称">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="角色列表">
            <div class="admin-section-bar">
                <ButtonBase type="button" @click="showAddDialog">
                    <Plus :size="15" aria-hidden="true" />
                    新增角色
                </ButtonBase>
            </div>

            <div class="admin-table-shell">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th style="width: 72px;">ID</th>
                            <th style="width: 150px;">角色标识</th>
                            <th style="width: 150px;">角色名称</th>
                            <th style="min-width: 200px;">描述</th>
                            <th class="is-center" style="width: 80px;">排序</th>
                            <th style="width: 176px;">创建时间</th>
                            <th class="is-right" style="width: 168px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in tableData" :key="row.id">
                            <td class="admin-cell-num">{{ row.id }}</td>
                            <td>
                                <span class="admin-badge admin-badge--primary">{{ row.roleKey }}</span>
                            </td>
                            <td class="role-name-cell">{{ row.roleName }}</td>
                            <td>{{ row.description || '—' }}</td>
                            <td class="is-center admin-cell-num">{{ row.sortOrder ?? 0 }}</td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="编辑角色" title="编辑角色"
                                                    @click="showEditDialog(row)">
                                            <Pencil :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => handleDelete(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="7" class="admin-table-empty">暂无角色数据</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="条"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <!-- 新增 / 编辑角色弹窗 -->
        <FormDialog ref="formDialogRef" :title="isEditing ? '编辑角色' : '新增角色'" width="480px"
                    destroy-on-close @submit="handleSubmit" @closed="resetFormErrors">
            <form class="admin-form-grid" novalidate @submit.prevent="handleSubmit">
                <label class="admin-form-field">
                    <span class="admin-form-label">角色标识 <span class="admin-form-required">*</span></span>
                    <Input v-model="form.roleKey" placeholder="请输入角色标识（2-20个字符）" :disabled="isEditing"
                           @update:model-value="formErrors.roleKey = ''" />
                    <p v-if="formErrors.roleKey" class="admin-form-error">{{ formErrors.roleKey }}</p>
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">角色名称 <span class="admin-form-required">*</span></span>
                    <Input v-model="form.roleName" placeholder="请输入角色名称（2-20个字符）"
                           @update:model-value="formErrors.roleName = ''" />
                    <p v-if="formErrors.roleName" class="admin-form-error">{{ formErrors.roleName }}</p>
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">描述</span>
                    <textarea v-model="form.description" class="admin-textarea" rows="3"
                              placeholder="请输入角色描述" />
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">排序</span>
                    <Input :model-value="String(form.sortOrder)" type="number" min="0" max="999"
                           placeholder="0 - 999" @update:model-value="handleSortOrderInput" />
                </label>
            </form>
        </FormDialog>
    </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ButtonBase, ClickBurst, DeleteButton, Input, Loader } from 'beui-vue'
import { KeyRound, Pencil, Plus, Search } from 'lucide-vue-next'
import FormDialog from '@/components/FormDialog.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import { showMessage } from '@/composables/util'
import { addRole, deleteRole, getRolePageList, updateRole } from '@/api/admin/role'
import { useCrudTable } from '@/composables/useCrudTable'

const deleteLabels = { delete: '删除角色', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const searchRoleKey = ref('')
const searchRoleName = ref('')

const {
    tableData, tableLoading, current, size, total,
    getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getRolePageList,
    searchParams: () => ({
        roleKey: searchRoleKey.value,
        roleName: searchRoleName.value
    })
})

const formDialogRef = ref(null)
const isEditing = ref(false)
const formDefaultValues = { id: null, roleKey: '', roleName: '', description: '', sortOrder: 0 }
const form = reactive({ ...formDefaultValues })
const formErrors = reactive({ roleKey: '', roleName: '' })

/**
 * 切换角色分页页码并加载对应页数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 限制角色排序值在 0 到 999 的整数范围内。
 */
function handleSortOrderInput(value) {
    const parsed = Number.parseInt(value, 10)
    if (Number.isNaN(parsed)) {
        form.sortOrder = 0
        return
    }
    form.sortOrder = Math.max(0, Math.min(999, parsed))
}

/**
 * 清空搜索条件并回到第一页。
 */
function reset() {
    searchRoleKey.value = ''
    searchRoleName.value = ''
    searchTableData()
}

/**
 * 清理表单校验错误提示。
 */
function resetFormErrors() {
    formErrors.roleKey = ''
    formErrors.roleName = ''
}

/**
 * 打开新增角色弹窗。
 */
function showAddDialog() {
    isEditing.value = false
    Object.assign(form, formDefaultValues)
    resetFormErrors()
    formDialogRef.value?.open()
}

/**
 * 打开编辑角色弹窗并填充当前行数据。
 */
function showEditDialog(row) {
    isEditing.value = true
    Object.assign(form, {
        id: row.id,
        roleKey: row.roleKey || '',
        roleName: row.roleName || '',
        description: row.description || '',
        sortOrder: row.sortOrder ?? 0
    })
    resetFormErrors()
    formDialogRef.value?.open()
}

/**
 * 校验角色标识和角色名称的长度与必填要求。
 */
function validateForm() {
    const key = form.roleKey.trim()
    const name = form.roleName.trim()

    if (!isEditing.value) {
        if (!key) formErrors.roleKey = '请输入角色标识'
        else if (key.length < 2 || key.length > 20) formErrors.roleKey = '角色标识长度在 2 到 20 个字符'
        else formErrors.roleKey = ''
    } else {
        formErrors.roleKey = ''
    }

    if (!name) formErrors.roleName = '请输入角色名称'
    else if (name.length < 2 || name.length > 20) formErrors.roleName = '角色名称长度在 2 到 20 个字符'
    else formErrors.roleName = ''

    return !formErrors.roleKey && !formErrors.roleName
}

/**
 * 提交新增或编辑角色请求并刷新列表。
 */
async function handleSubmit() {
    if (!validateForm()) return
    formDialogRef.value?.showBtnLoading()
    try {
        const submitFn = isEditing.value ? updateRole : addRole
        const res = await submitFn(form)
        if (res.success) {
            showMessage(isEditing.value ? '修改成功' : '新增成功')
            formDialogRef.value?.close()
            getTableData()
        }
    } finally {
        formDialogRef.value?.closeBtnLoading()
    }
}

/**
 * 行内二次确认后删除目标角色并刷新列表。
 */
async function handleDelete(row) {
    const res = await deleteRole(row.id)
    if (!res.success) throw new Error(res.message || '删除角色失败')
    showMessage('删除成功')
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await getTableData()
}

getTableData()
</script>

<style scoped>
.role-name-cell {
    font-weight: 500;
    color: var(--admin-text);
}
</style>
