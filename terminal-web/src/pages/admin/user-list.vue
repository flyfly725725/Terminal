<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="用户筛选">
            <form class="admin-toolbar" @submit.prevent="searchTableData">
                <Input v-model="searchUsername" class="admin-toolbar-input"
                       placeholder="搜索用户名" aria-label="用户名">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <Input v-model="searchEmail" class="admin-toolbar-input"
                       placeholder="搜索邮箱" aria-label="邮箱">
                    <template #leftIcon>
                        <Mail :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="用户列表">
            <div class="admin-section-bar">
                <ButtonBase type="button" @click="showAddDialog">
                    <Plus :size="15" aria-hidden="true" />
                    新增用户
                </ButtonBase>
            </div>

            <div class="admin-table-shell">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th class="is-center" style="width: 68px;">头像</th>
                            <th style="width: 140px;">用户名</th>
                            <th style="width: 120px;">昵称</th>
                            <th style="min-width: 180px;">邮箱</th>
                            <th style="width: 72px;">性别</th>
                            <th style="width: 84px;">来源</th>
                            <th style="width: 134px;">登录 IP</th>
                            <th style="min-width: 160px;">角色</th>
                            <th class="is-center" style="width: 88px;">状态</th>
                            <th style="width: 170px;">创建时间</th>
                            <th class="is-right" style="width: 264px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in tableData" :key="row.uuid">
                            <td class="is-center">
                                <button v-if="row.avatar" type="button"
                                        class="admin-thumb admin-thumb--avatar admin-thumb-button"
                                        :aria-label="'预览头像：' + (row.nickname || row.username)"
                                        @click="previewImage = row.avatar">
                                    <img :src="row.avatar" :alt="row.nickname || row.username" loading="lazy" />
                                </button>
                                <span v-else class="user-empty-text">无</span>
                            </td>
                            <td class="user-name-cell">{{ row.username }}</td>
                            <td>{{ row.nickname || '—' }}</td>
                            <td>
                                <span class="admin-cell-truncate" :title="row.email || ''">
                                    {{ row.email || '—' }}
                                </span>
                            </td>
                            <td>{{ row.gender || '—' }}</td>
                            <td>{{ row.source || '—' }}</td>
                            <td class="admin-cell-num">{{ row.loginIp || '—' }}</td>
                            <td>
                                <div v-if="row.roles?.length" class="admin-badge-list">
                                    <span v-for="role in row.roles" :key="role" class="admin-badge"
                                          :class="getRoleBadgeClass(role)">
                                        {{ getRoleLabel(role) }}
                                    </span>
                                </div>
                                <span v-else class="user-empty-text">无角色</span>
                            </td>
                            <td class="is-center">
                                <span v-if="row.state === 0" class="admin-badge admin-badge--success">正常</span>
                                <span v-else-if="row.state === 1" class="admin-badge admin-badge--danger">冻结</span>
                                <span v-else class="admin-badge">已删除</span>
                            </td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="编辑用户" title="编辑用户"
                                                    @click="showEditDialog(row)">
                                            <Pencil :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-accent)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="分配角色" title="分配角色"
                                                    @click="showAssignRoleDialog(row)">
                                            <UserCog :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['#d97706']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="重置密码" title="重置密码"
                                                    :disabled="resettingPassword"
                                                    @click="handleResetPassword(row)">
                                            <KeyRound :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <LockToggle :locked="row.state === 1" :show-label="false"
                                                :labels="getLockLabels(row)"
                                                :title="row.state === 0 ? '冻结用户' : '解冻用户'"
                                                @update:locked="handleToggleState(row)" />
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => handleDelete(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="11" class="admin-table-empty">暂无用户数据</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="位"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <!-- 新增 / 编辑用户弹窗 -->
        <FormDialog ref="formDialogRef" :title="isEditing ? '编辑用户' : '新增用户'" width="480px"
                    destroy-on-close @submit="handleSubmit" @closed="resetFormErrors">
            <form class="admin-form-grid" novalidate @submit.prevent="handleSubmit">
                <label class="admin-form-field">
                    <span class="admin-form-label">用户名 <span class="admin-form-required">*</span></span>
                    <Input v-model="form.username" placeholder="请输入用户名（3-20个字符）" :disabled="isEditing"
                           @update:model-value="formErrors.username = ''" />
                    <p v-if="formErrors.username" class="admin-form-error">{{ formErrors.username }}</p>
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">邮箱 <span class="admin-form-required">*</span></span>
                    <Input v-model="form.email" type="email" placeholder="请输入邮箱"
                           @update:model-value="formErrors.email = ''" />
                    <p v-if="formErrors.email" class="admin-form-error">{{ formErrors.email }}</p>
                </label>

                <label class="admin-form-field">
                    <span class="admin-form-label">昵称 <span class="admin-form-required">*</span></span>
                    <Input v-model="form.nickname" placeholder="请输入昵称"
                           @update:model-value="formErrors.nickname = ''" />
                    <p v-if="formErrors.nickname" class="admin-form-error">{{ formErrors.nickname }}</p>
                </label>

                <label v-if="!isEditing" class="admin-form-field">
                    <span class="admin-form-label">密码 <span class="admin-form-required">*</span></span>
                    <div class="user-password-wrap">
                        <Input v-model="form.password" :type="showPassword ? 'text' : 'password'"
                               placeholder="请输入密码（6-20个字符）" autocomplete="new-password"
                               @update:model-value="formErrors.password = ''" />
                        <button type="button" class="user-password-eye"
                                :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                                @click="showPassword = !showPassword">
                            <EyeOff v-if="showPassword" :size="16" aria-hidden="true" />
                            <Eye v-else :size="16" aria-hidden="true" />
                        </button>
                    </div>
                    <p v-if="formErrors.password" class="admin-form-error">{{ formErrors.password }}</p>
                </label>

                <div class="admin-form-field">
                    <span class="admin-form-label">状态</span>
                    <RadioGroup :model-value="String(form.state)" orientation="horizontal"
                                :options="stateOptions" label="用户状态"
                                @update:model-value="val => form.state = Number(val)" />
                </div>
            </form>
        </FormDialog>

        <!-- 分配角色弹窗 -->
        <FormDialog ref="assignRoleDialogRef" title="分配角色" width="420px" destroy-on-close
                    @submit="handleAssignRole">
            <div class="admin-form-grid">
                <label class="admin-form-field">
                    <span class="admin-form-label">用户名</span>
                    <Input :model-value="assignRoleForm.username" disabled />
                </label>

                <div class="admin-form-field">
                    <span class="admin-form-label">角色 <span class="admin-form-required">*</span></span>
                    <div v-if="roleOptions.length" class="role-checkbox-list">
                        <Checkbox v-for="item in roleOptions" :key="item.value"
                                  :model-value="assignRoleForm.roleKeys.includes(item.value)"
                                  :label="item.label"
                                  @update:model-value="checked => toggleRoleKey(item.value, checked)" />
                    </div>
                    <p v-else class="admin-form-hint">正在加载角色列表...</p>
                </div>
            </div>
        </FormDialog>

        <!-- 重置密码结果弹窗 -->
        <CreatorDialog v-model="resetResultVisible" title="临时密码已生成" width="min(440px, calc(100vw - 32px))"
                       :close-on-click-modal="false" @closed="clearResetResult">
            <div class="reset-pwd-result">
                <p class="reset-pwd-user">
                    已为用户 <strong>{{ resetResult.username }}</strong> 重置登录密码：
                </p>
                <div class="reset-pwd-box">
                    <code class="reset-pwd-code">{{ resetResult.temporaryPassword }}</code>
                    <CopyButton :value="resetResult.temporaryPassword" :show-label="true"
                                :labels="copyPasswordLabels" @copy="handleCopyPassword" />
                </div>
                <p class="admin-form-hint">
                    临时密码仅本次展示，请及时复制并发送给用户；该用户当前登录会话已强制下线，需使用新密码重新登录。
                </p>
            </div>
            <template #footer>
                <div class="reset-pwd-footer">
                    <ButtonBase type="button" @click="resetResultVisible = false">我知道了</ButtonBase>
                </div>
            </template>
        </CreatorDialog>

        <Teleport to="body">
            <div v-if="previewImage" class="admin-lightbox-backdrop" @click="previewImage = ''">
                <button type="button" class="admin-lightbox-close" aria-label="关闭预览"
                        @click.stop="previewImage = ''">
                    <X :size="20" aria-hidden="true" />
                </button>
                <img :src="previewImage" alt="头像预览" class="admin-lightbox-img" @click.stop />
            </div>
        </Teleport>
    </div>
</template>

<script setup>
import { inject, reactive, ref } from 'vue'
import { ButtonBase, Checkbox, ClickBurst, CopyButton, DeleteButton, Input, Loader, LockToggle, RadioGroup } from 'beui-vue'
import { Eye, EyeOff, KeyRound, Mail, Pencil, Plus, Search, UserCog, X } from 'lucide-vue-next'
import FormDialog from '@/components/FormDialog.vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import { showMessage } from '@/composables/util'
import {
    addUser, assignUserRole, deleteUser, getUserPageList, resetUserPassword, updateUser, updateUserState
} from '@/api/admin/user'
import { getRolePageList } from '@/api/admin/role'
import { useCrudTable } from '@/composables/useCrudTable'

const confirmAction = inject('confirmCreatorAction')
const deleteLabels = { delete: '删除用户', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const copyPasswordLabels = { copy: '复制密码', copied: '已复制' }
const searchUsername = ref('')
const searchEmail = ref('')
const previewImage = ref('')
const showPassword = ref(false)
const resettingPassword = ref(false)
const resetResultVisible = ref(false)
const resetResult = reactive({ username: '', temporaryPassword: '' })

const stateOptions = [
    { label: '正常', value: '0' },
    { label: '冻结', value: '1' }
]

const {
    tableData, tableLoading, current, size, total,
    getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getUserPageList,
    searchParams: () => ({
        username: searchUsername.value,
        email: searchEmail.value
    })
})

const formDialogRef = ref(null)
const isEditing = ref(false)
const formDefaultValues = { uuid: null, username: '', email: '', nickname: '', password: '', state: 0 }
const form = reactive({ ...formDefaultValues })
const formErrors = reactive({ username: '', email: '', nickname: '', password: '' })

const assignRoleDialogRef = ref(null)
const assignRoleForm = reactive({
    userUuid: null,
    username: '',
    roleKeys: []
})
const roleOptions = ref([])

/**
 * 切换用户分页页码并加载对应页数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 将角色标识映射为对应的徽标样式类。
 */
function getRoleBadgeClass(role) {
    const classMap = { ADMIN: 'admin-badge--danger', CREATOR: 'admin-badge--warning', READER: '' }
    return classMap[role] || ''
}

/**
 * 将角色标识转换为中文展示名称。
 */
function getRoleLabel(role) {
    const labelMap = { ADMIN: '管理员', CREATOR: '创作者', READER: '阅读者' }
    return labelMap[role] || role
}

/**
 * 重置用户筛选条件并回到第一页。
 */
function reset() {
    searchUsername.value = ''
    searchEmail.value = ''
    searchTableData()
}

/**
 * 清理用户表单错误提示与密码可见状态。
 */
function resetFormErrors() {
    Object.assign(formErrors, { username: '', email: '', nickname: '', password: '' })
    showPassword.value = false
}

/**
 * 打开新增用户弹窗。
 */
function showAddDialog() {
    isEditing.value = false
    Object.assign(form, formDefaultValues)
    resetFormErrors()
    formDialogRef.value?.open()
}

/**
 * 打开编辑用户弹窗并填充当前行信息。
 */
function showEditDialog(row) {
    isEditing.value = true
    Object.assign(form, {
        uuid: row.uuid,
        username: row.username || '',
        email: row.email || '',
        nickname: row.nickname || '',
        password: '',
        state: row.state ?? 0
    })
    resetFormErrors()
    formDialogRef.value?.open()
}

/**
 * 校验用户新增或编辑表单的字段格式。
 */
function validateForm() {
    const username = form.username.trim()
    const email = form.email.trim()
    const nickname = form.nickname.trim()
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

    if (!isEditing.value) {
        if (!username) formErrors.username = '请输入用户名'
        else if (username.length < 3 || username.length > 20) formErrors.username = '用户名长度在 3 到 20 个字符'
        else formErrors.username = ''
    } else {
        formErrors.username = ''
    }

    if (!email) formErrors.email = '请输入邮箱'
    else if (!emailRegex.test(email)) formErrors.email = '请输入正确的邮箱格式'
    else formErrors.email = ''

    formErrors.nickname = nickname ? '' : '请输入昵称'

    if (!isEditing.value) {
        if (!form.password) formErrors.password = '请输入密码'
        else if (form.password.length < 6 || form.password.length > 20) formErrors.password = '密码长度在 6 到 20 个字符'
        else formErrors.password = ''
    } else {
        formErrors.password = ''
    }

    return !formErrors.username && !formErrors.email && !formErrors.nickname && !formErrors.password
}

/**
 * 提交新增或编辑用户请求并刷新列表。
 */
async function handleSubmit() {
    if (!validateForm()) return
    formDialogRef.value?.showBtnLoading()
    try {
        const submitFn = isEditing.value ? updateUser : addUser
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
 * 为用户冻结/解冻锁切换组件提供中文无障碍提示文案。
 */
function getLockLabels(row) {
    return {
        lock: row.state === 0 ? '冻结用户' : '解冻用户',
        locked: '已冻结',
        unlocked: '正常'
    }
}

/**
 * 行内二次确认后删除目标用户并刷新列表。
 */
async function handleDelete(row) {
    const res = await deleteUser(row.uuid)
    if (!res.success) throw new Error(res.message || '删除用户失败')
    showMessage('删除成功')
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await getTableData()
}

/**
 * 确认并重置目标用户密码为随机临时密码，成功后弹窗展示供管理员复制。
 */
async function handleResetPassword(row) {
    if (resettingPassword.value) return
    try {
        await confirmAction(
            `确定将用户「${row.username}」的密码重置为随机临时密码吗？重置后该用户当前登录会话将立即失效。`,
            '重置用户密码'
        )
    } catch {
        return
    }
    resettingPassword.value = true
    try {
        const res = await resetUserPassword(row.uuid)
        if (res.success && res.data?.temporaryPassword) {
            resetResult.username = res.data.username || row.username
            resetResult.temporaryPassword = res.data.temporaryPassword
            resetResultVisible.value = true
            showMessage('密码已重置')
        }
    } finally {
        resettingPassword.value = false
    }
}

/**
 * 复制临时密码成功后向管理员弹出反馈提示。
 */
function handleCopyPassword() {
    showMessage('临时密码已复制到剪贴板')
}

/**
 * 关闭重置结果弹窗后清空内存中的明文临时密码。
 */
function clearResetResult() {
    resetResult.username = ''
    resetResult.temporaryPassword = ''
}

/**
 * 确认冻结或解冻目标用户并更新列表。
 */
async function handleToggleState(row) {
    const newState = row.state === 0 ? 1 : 0
    const actionText = newState === 1 ? '冻结' : '解冻'
    try {
        await confirmAction(`是否确定要${actionText}该用户？`, `${actionText}用户`)
        const res = await updateUserState(row.uuid, newState)
        if (res.success) {
            showMessage(`${actionText}成功`)
            getTableData()
        }
    } catch {
        // 用户取消
    }
}

/**
 * 加载可用角色列表供角色分配弹窗勾选。
 */
async function loadRoleList() {
    const res = await getRolePageList({ current: 1, size: 100 })
    if (res.success) {
        roleOptions.value = (res.data || []).map(item => ({
            value: item.roleKey,
            label: item.roleName
        }))
    }
}

/**
 * 勾选或取消角色复选框时更新待分配的角色集合。
 */
function toggleRoleKey(roleKey, checked) {
    if (checked) {
        if (!assignRoleForm.roleKeys.includes(roleKey)) {
            assignRoleForm.roleKeys.push(roleKey)
        }
    } else {
        assignRoleForm.roleKeys = assignRoleForm.roleKeys.filter(key => key !== roleKey)
    }
}

/**
 * 打开用户角色分配弹窗并回填已有角色。
 */
function showAssignRoleDialog(row) {
    Object.assign(assignRoleForm, {
        userUuid: row.uuid,
        username: row.username || '',
        roleKeys: [...(row.roles || [])]
    })
    loadRoleList()
    assignRoleDialogRef.value?.open()
}

/**
 * 提交用户角色分配请求并刷新列表。
 */
async function handleAssignRole() {
    if (assignRoleForm.roleKeys.length === 0) {
        showMessage('请选择角色', 'warning')
        return
    }
    assignRoleDialogRef.value?.showBtnLoading()
    try {
        const res = await assignUserRole(assignRoleForm.userUuid, assignRoleForm.roleKeys)
        if (res.success) {
            showMessage('分配角色成功')
            assignRoleDialogRef.value?.close()
            getTableData()
        }
    } finally {
        assignRoleDialogRef.value?.closeBtnLoading()
    }
}

getTableData()
</script>

<style scoped>
.user-name-cell {
    font-weight: 500;
    color: var(--admin-text);
}

.user-empty-text {
    color: var(--admin-muted);
    font-size: 12px;
}

.user-password-wrap {
    position: relative;
}

.user-password-wrap :deep(input) {
    padding-right: 38px;
}

.user-password-eye {
    position: absolute;
    top: 50%;
    right: 6px;
    display: inline-grid;
    width: 28px;
    height: 28px;
    place-items: center;
    border: 0;
    border-radius: 6px;
    background: transparent;
    color: var(--beui-muted-foreground);
    cursor: pointer;
    transform: translateY(-50%);
}

.user-password-eye:hover {
    color: var(--beui-foreground);
}

.role-checkbox-list {
    display: grid;
    gap: 10px;
    padding: 12px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-soft);
}

.reset-pwd-result {
    display: grid;
    gap: 14px;
}

.reset-pwd-user {
    margin: 0;
    font-size: 14px;
    color: var(--admin-text);
}

.reset-pwd-box {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 12px 14px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-soft);
}

.reset-pwd-code {
    font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
    font-size: 16px;
    font-weight: 600;
    letter-spacing: 0.06em;
    color: var(--admin-text);
    word-break: break-all;
}

.reset-pwd-footer {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
}
</style>
