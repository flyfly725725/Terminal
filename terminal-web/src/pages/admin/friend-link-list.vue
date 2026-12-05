<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="友链筛选">
            <form class="admin-toolbar" @submit.prevent="searchTableData">
                <Input v-model="searchName" class="admin-toolbar-input"
                       placeholder="搜索友链名称" aria-label="友链名称">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <Input v-model="searchUrl" class="admin-toolbar-input"
                       placeholder="搜索友链地址" aria-label="友链地址">
                    <template #leftIcon>
                        <Link2 :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <CreatorSelect class="admin-toolbar-select" :model-value="searchStatus"
                               :options="statusFilterOptions" label="友链状态"
                               @update:model-value="handleStatusChange" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="友链列表">
            <div class="admin-section-bar">
                <ButtonBase type="button" @click="addFriendLinkBtnClick">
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
                            <th style="width: 60px;">ID</th>
                            <th style="min-width: 120px;">友链名称</th>
                            <th style="min-width: 180px;">友链地址</th>
                            <th class="is-center" style="width: 76px;">Logo</th>
                            <th style="min-width: 150px;">描述</th>
                            <th style="min-width: 140px;">站长邮箱</th>
                            <th class="is-center" style="width: 100px;">状态</th>
                            <th style="min-width: 110px;">拒绝理由</th>
                            <th style="width: 170px;">创建时间</th>
                            <th class="is-right" style="width: 196px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in tableData" :key="row.id">
                            <td class="admin-cell-num">{{ row.id }}</td>
                            <td class="friend-name-cell">{{ row.name }}</td>
                            <td>
                                <a :href="row.url" target="_blank" rel="noopener noreferrer" class="friend-url-link"
                                   :title="row.url">
                                    {{ row.url }}
                                </a>
                            </td>
                            <td class="is-center">
                                <button v-if="row.logo" type="button"
                                        class="admin-thumb admin-thumb--square admin-thumb-button"
                                        :aria-label="'预览 Logo：' + row.name"
                                        @click="previewImage = row.logo">
                                    <img :src="row.logo" :alt="row.name + ' Logo'" loading="lazy" />
                                </button>
                                <span v-else class="friend-empty-dash">—</span>
                            </td>
                            <td>
                                <span class="admin-cell-truncate friend-desc-cell" :title="row.description || ''">
                                    {{ row.description || '—' }}
                                </span>
                            </td>
                            <td>
                                <span class="admin-cell-truncate" :title="row.email || ''">
                                    {{ row.email || '—' }}
                                </span>
                            </td>
                            <td class="is-center">
                                <span v-if="row.status === 0" class="admin-badge admin-badge--warning">待审核</span>
                                <span v-else-if="row.status === 1" class="admin-badge admin-badge--success">审核通过</span>
                                <span v-else-if="row.status === 2" class="admin-badge admin-badge--danger">审核未通过</span>
                            </td>
                            <td>
                                <span class="admin-cell-truncate friend-reason-cell" :title="row.reason || ''">
                                    {{ row.reason || '—' }}
                                </span>
                            </td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="编辑友链" title="编辑友链"
                                                    @click="showUpdateDialog(row)">
                                            <Pencil :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <ClickBurst v-if="row.status === 0" origin="center" :count="6" :spread="14"
                                                :colors="['var(--beui-success)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="审核友链" title="审核友链"
                                                    @click="showAuditDialog(row)">
                                            <ShieldCheck :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => deleteFriendLinkSubmit(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="10" class="admin-table-empty">暂无友链数据</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="条"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <!-- 新增 / 编辑友链弹窗 -->
        <FormDialog ref="linkDialogRef" :title="isEditMode ? '编辑友链' : '添加友链'" width="500px"
                    destroy-on-close @submit="onLinkSubmit" @closed="resetLinkForm">
            <form class="admin-form-grid" novalidate @submit.prevent="onLinkSubmit">
                <label class="admin-form-field">
                    <span class="admin-form-label">站点名称 <span class="admin-form-required">*</span></span>
                    <Input v-model="linkForm.name" placeholder="请输入站点名称（最长50字）" maxlength="50"
                           @update:model-value="linkErrors.name = ''" />
                    <p v-if="linkErrors.name" class="admin-form-error">{{ linkErrors.name }}</p>
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">站点链接 <span class="admin-form-required">*</span></span>
                    <Input v-model="linkForm.url" placeholder="请输入站点链接"
                           @update:model-value="linkErrors.url = ''" />
                    <p v-if="linkErrors.url" class="admin-form-error">{{ linkErrors.url }}</p>
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">站点 Logo <span class="admin-form-required">*</span></span>
                    <Input v-model="linkForm.logo" placeholder="请输入站点 Logo 地址"
                           @update:model-value="linkErrors.logo = ''" />
                    <p v-if="linkErrors.logo" class="admin-form-error">{{ linkErrors.logo }}</p>
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">站点描述</span>
                    <textarea v-model="linkForm.description" class="admin-textarea" rows="3" maxlength="200"
                              placeholder="请输入站点描述（最长200字）" />
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">站长邮箱</span>
                    <Input v-model="linkForm.email" type="email" placeholder="请输入站长邮箱" />
                </label>
            </form>
        </FormDialog>

        <!-- 审核友链弹窗 -->
        <FormDialog ref="auditDialogRef" title="审核友链" width="440px" destroy-on-close
                    @submit="onAuditSubmit" @closed="resetAuditForm">
            <form class="admin-form-grid" novalidate @submit.prevent="onAuditSubmit">
                <div class="admin-form-field">
                    <span class="admin-form-label">审核结果</span>
                    <RadioGroup :model-value="String(auditForm.status)" orientation="horizontal"
                                :options="auditOptions" label="审核结果"
                                @update:model-value="handleAuditChoice" />
                </div>

                <label v-if="auditForm.status === 2" class="admin-form-field">
                    <span class="admin-form-label">拒绝原因 <span class="admin-form-required">*</span></span>
                    <textarea v-model="auditForm.reason" class="admin-textarea" rows="3"
                              placeholder="请输入拒绝原因" @input="auditReasonError = ''" />
                    <p v-if="auditReasonError" class="admin-form-error">{{ auditReasonError }}</p>
                </label>
            </form>
        </FormDialog>

        <Teleport to="body">
            <div v-if="previewImage" class="admin-lightbox-backdrop" @click="previewImage = ''">
                <button type="button" class="admin-lightbox-close" aria-label="关闭预览"
                        @click.stop="previewImage = ''">
                    <X :size="20" aria-hidden="true" />
                </button>
                <img :src="previewImage" alt="Logo 预览" class="admin-lightbox-img" @click.stop />
            </div>
        </Teleport>
    </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ButtonBase, ClickBurst, DeleteButton, Input, Loader, RadioGroup } from 'beui-vue'
import { Link2, Pencil, Plus, Search, ShieldCheck, X } from 'lucide-vue-next'
import FormDialog from '@/components/FormDialog.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import {
    addFriendLink, auditFriendLink, deleteFriendLink, getFriendLinkPageList, updateFriendLink
} from '@/api/admin/friend-link'
import { showMessage } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'

const deleteLabels = { delete: '删除友链', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const searchName = ref('')
const searchUrl = ref('')
const searchStatus = ref(null)
const previewImage = ref('')
const linkDialogRef = ref(null)
const auditDialogRef = ref(null)
const isEditMode = ref(false)
const auditReasonError = ref('')

const statusFilterOptions = [
    { label: '全部状态', value: null },
    { label: '待审核', value: 0 },
    { label: '审核通过', value: 1 },
    { label: '审核未通过', value: 2 }
]

const auditOptions = [
    { label: '通过', value: '1' },
    { label: '拒绝', value: '2' }
]

const {
    tableData, tableLoading, current, size, total,
    getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getFriendLinkPageList,
    searchParams: () => ({
        name: searchName.value,
        url: searchUrl.value,
        status: searchStatus.value ?? ''
    }),
    paginationFieldMap: { records: 'records' }
})

const linkForm = reactive({ id: null, name: '', url: '', logo: '', description: '', email: '' })
const linkErrors = reactive({ name: '', url: '', logo: '' })
const auditForm = reactive({ id: null, status: 1, reason: '' })

/**
 * 切换友链分页页码并加载对应页数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 切换友链状态筛选并立即查询第一页。
 */
function handleStatusChange(value) {
    searchStatus.value = value
    searchTableData()
}

/**
 * 重置所有友链筛选条件并刷新列表。
 */
function reset() {
    searchName.value = ''
    searchUrl.value = ''
    searchStatus.value = null
    searchTableData()
}

/**
 * 清理新增/编辑友链表单内容与错误提示。
 */
function resetLinkForm() {
    Object.assign(linkForm, { id: null, name: '', url: '', logo: '', description: '', email: '' })
    Object.assign(linkErrors, { name: '', url: '', logo: '' })
}

/**
 * 清理审核表单内容与错误提示。
 */
function resetAuditForm() {
    Object.assign(auditForm, { id: null, status: 1, reason: '' })
    auditReasonError.value = ''
}

/**
 * 打开新增友链弹窗。
 */
function addFriendLinkBtnClick() {
    isEditMode.value = false
    resetLinkForm()
    linkDialogRef.value?.open()
}

/**
 * 打开编辑友链弹窗并填充当前行数据。
 */
function showUpdateDialog(row) {
    isEditMode.value = true
    Object.assign(linkForm, {
        id: row.id,
        name: row.name || '',
        url: row.url || '',
        logo: row.logo || '',
        description: row.description || '',
        email: row.email || ''
    })
    Object.assign(linkErrors, { name: '', url: '', logo: '' })
    linkDialogRef.value?.open()
}

/**
 * 打开友链审核弹窗。
 */
function showAuditDialog(row) {
    Object.assign(auditForm, { id: row.id, status: 1, reason: '' })
    auditReasonError.value = ''
    auditDialogRef.value?.open()
}

/**
 * 切换审核单选项并清除拒绝原因校验提示。
 */
function handleAuditChoice(value) {
    auditForm.status = Number(value)
    auditReasonError.value = ''
}

/**
 * 校验友链名称、链接与 Logo 必填项。
 */
function validateLinkForm() {
    linkErrors.name = linkForm.name.trim() ? '' : '站点名称不能为空'
    linkErrors.url = linkForm.url.trim() ? '' : '站点链接不能为空'
    linkErrors.logo = linkForm.logo.trim() ? '' : '站点 Logo 不能为空'
    return !linkErrors.name && !linkErrors.url && !linkErrors.logo
}

/**
 * 提交新增或编辑友链请求并刷新列表。
 */
async function onLinkSubmit() {
    if (!validateLinkForm()) return
    linkDialogRef.value?.showBtnLoading()
    try {
        const res = isEditMode.value ? await updateFriendLink(linkForm) : await addFriendLink(linkForm)
        if (res.success) {
            showMessage(isEditMode.value ? '更新成功' : '添加成功')
            linkDialogRef.value?.close()
            getTableData()
        } else {
            showMessage(res.message, 'error')
        }
    } finally {
        linkDialogRef.value?.closeBtnLoading()
    }
}

/**
 * 提交友链审核结果并刷新列表。
 */
async function onAuditSubmit() {
    if (auditForm.status === 2 && !auditForm.reason.trim()) {
        auditReasonError.value = '请填写拒绝原因'
        return
    }
    auditDialogRef.value?.showBtnLoading()
    try {
        const res = await auditFriendLink(auditForm)
        if (res.success) {
            showMessage('审核成功')
            auditDialogRef.value?.close()
            getTableData()
        } else {
            showMessage(res.message, 'error')
        }
    } finally {
        auditDialogRef.value?.closeBtnLoading()
    }
}

/**
 * 行内二次确认后删除目标友链并刷新列表。
 */
async function deleteFriendLinkSubmit(row) {
    const res = await deleteFriendLink(row.id)
    if (!res.success) {
        showMessage(res.message, 'error')
        throw new Error(res.message || '删除友链失败')
    }
    showMessage('删除成功')
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await getTableData()
}

getTableData()
</script>

<style scoped>
.friend-name-cell {
    font-weight: 500;
    color: var(--admin-text);
}

.friend-url-link {
    display: block;
    max-width: 210px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    color: var(--admin-accent);
    text-decoration: none;
}

.friend-url-link:hover {
    text-decoration: underline;
}

.friend-desc-cell {
    max-width: 200px;
}

.friend-reason-cell {
    max-width: 150px;
}

.friend-empty-dash {
    color: var(--admin-muted);
}
</style>
