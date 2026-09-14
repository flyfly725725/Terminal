<template>
  <div class="space-y-4">
    <el-card shadow="never"><div class="flex flex-wrap items-center gap-3"><el-input v-model="filters.username" class="!w-56" clearable placeholder="搜索用户名" @keyup.enter="loadTable"><template #prefix><el-icon><Search /></el-icon></template></el-input><el-input v-model="filters.email" class="!w-56" clearable placeholder="搜索邮箱" @keyup.enter="loadTable"><template #prefix><el-icon><Search /></el-icon></template></el-input><el-button type="primary" :icon="Search" @click="loadTable">查询</el-button><el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button></div></el-card>
    <el-card shadow="never">
      <div class="mb-4 flex items-center justify-between gap-3"><div><h1 class="text-lg font-semibold text-gray-900 dark:text-white">用户管理</h1><p class="mt-1 text-xs text-gray-400">管理用户资料、状态和角色。</p></div><el-button type="primary" :icon="Plus" @click="openAdd">新增用户</el-button></div>
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column label="头像" width="76"><template #default="scope"><el-avatar :size="34" :src="scope.row.avatar">{{ initial(scope.row.nickname || scope.row.username) }}</el-avatar></template></el-table-column>
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="nickname" label="昵称" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="190" />
        <el-table-column label="角色" min-width="170"><template #default="scope"><div class="flex flex-wrap gap-1"><el-tag v-for="role in scope.row.roles || []" :key="role" size="small" :type="roleType(role)">{{ roleLabel(role) }}</el-tag><span v-if="!scope.row.roles?.length" class="text-xs text-gray-400">无角色</span></div></template></el-table-column>
        <el-table-column label="状态" width="90" align="center"><template #default="scope"><el-tag :type="scope.row.state === 0 ? 'success' : 'danger'" size="small">{{ scope.row.state === 0 ? '正常' : '冻结' }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="260" fixed="right"><template #default="scope"><el-button type="primary" link size="small" @click="openEdit(scope.row)">编辑</el-button><el-button type="primary" link size="small" @click="openRoles(scope.row)">分配角色</el-button><el-button :type="scope.row.state === 0 ? 'warning' : 'success'" link size="small" @click="toggleState(scope.row)">{{ scope.row.state === 0 ? '冻结' : '解冻' }}</el-button><el-button type="danger" link size="small" @click="remove(scope.row)">删除</el-button></template></el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end"><el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadTable" @current-change="loadTable" /></div>
    </el-card>

    <FormDialog ref="formDialogRef" :title="editing ? '编辑用户' : '新增用户'" width="500px" @submit="submitUser">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px"><el-form-item label="用户名" prop="username"><el-input v-model="form.username" :disabled="editing" /></el-form-item><el-form-item label="邮箱" prop="email"><el-input v-model="form.email" /></el-form-item><el-form-item label="昵称" prop="nickname"><el-input v-model="form.nickname" /></el-form-item><el-form-item v-if="!editing" label="密码" prop="password"><el-input v-model="form.password" type="password" show-password /></el-form-item><el-form-item label="状态" prop="state"><el-radio-group v-model="form.state"><el-radio :label="0">正常</el-radio><el-radio :label="1">冻结</el-radio></el-radio-group></el-form-item></el-form>
    </FormDialog>
    <FormDialog ref="roleDialogRef" title="分配角色" width="420px" @submit="submitRoles"><el-form label-width="70px"><el-form-item label="用户名"><el-input :model-value="roleForm.username" disabled /></el-form-item><el-form-item label="角色"><el-select v-model="roleForm.roleKeys" multiple class="w-full" placeholder="请选择角色"><el-option v-for="role in roleOptions" :key="role.value" :label="role.label" :value="role.value" /></el-select></el-form-item></el-form></FormDialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import FormDialog from '~/components/FormDialog.vue'
import { addAdminUser, assignAdminUserRole, deleteAdminUser, getAdminUserPageList, updateAdminUser, updateAdminUserState } from '~/composables/useAdminUser'
import { getAdminRolePageList } from '~/composables/useAdminRole'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({ layout: 'admin', middleware: 'auth' })
useSeoMeta({ title: '用户管理', robots: 'noindex, nofollow' })

const filters = reactive({ username: '', email: '' })
const tableData = ref<any[]>([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const formDialogRef = ref<any>(null)
const roleDialogRef = ref<any>(null)
const formRef = ref<any>(null)
const editing = ref(false)
const defaultForm = () => ({ uuid: null as string | null, username: '', email: '', nickname: '', password: '', state: 0 })
const form = reactive(defaultForm())
const roleForm = reactive({ userUuid: '', username: '', roleKeys: [] as string[] })
const roleOptions = ref<any[]>([])
const rules = { username: [{ required: true, message: '请输入用户名', trigger: 'blur' }], email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }, { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }], nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }], password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }] }

const loadTable = async () => { loading.value = true; try { const res: any = await getAdminUserPageList({ current: current.value, size: size.value, ...filters }); const page = res?.data?.records ? res.data : res; tableData.value = page?.data || page?.records || []; current.value = Number(page?.current || current.value); size.value = Number(page?.size || size.value); total.value = Number(page?.total || 0) } catch { tableData.value = []; total.value = 0 } finally { loading.value = false } }
const resetSearch = () => { filters.username = ''; filters.email = ''; current.value = 1; loadTable() }
const initial = (value: string) => String(value || '用').slice(0, 1).toUpperCase()
const roleLabel = (role: string) => ({ ADMIN: '管理员', CREATOR: '创作者', READER: '阅读者' } as Record<string, string>)[role] || role
const roleType = (role: string) => ({ ADMIN: 'danger', CREATOR: 'warning', READER: 'info' } as Record<string, string>)[role] || 'info'
const openAdd = () => { editing.value = false; Object.assign(form, defaultForm()); formDialogRef.value?.open() }
const openEdit = (row: any) => { editing.value = true; Object.assign(form, { uuid: row.uuid, username: row.username, email: row.email, nickname: row.nickname, password: '', state: row.state }); formDialogRef.value?.open() }
const submitUser = async () => { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; formDialogRef.value?.showBtnLoading(); try { const res: any = await (editing.value ? updateAdminUser(form) : addAdminUser(form)); if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return } showMessage(editing.value ? '修改成功' : '新增成功'); formDialogRef.value?.close(); loadTable() } finally { formDialogRef.value?.closeBtnLoading() } }
const remove = async (row: any) => { try { await showModel('是否确定要删除该用户？'); const res: any = await deleteAdminUser(row.uuid); if (!res?.success) { showMessage(res?.message || '删除失败', 'error'); return } showMessage('删除成功'); loadTable() } catch { /* 用户取消操作。 */ } }
const toggleState = async (row: any) => { const next = row.state === 0 ? 1 : 0; try { await showModel(`是否确定要${next === 1 ? '冻结' : '解冻'}该用户？`); const res: any = await updateAdminUserState(row.uuid, next); if (!res?.success) { showMessage(res?.message || '操作失败', 'error'); return } showMessage(next === 1 ? '冻结成功' : '解冻成功'); loadTable() } catch { /* 用户取消操作。 */ } }
const loadRoles = async () => { const res: any = await getAdminRolePageList({ current: 1, size: 100 }); roleOptions.value = res?.data?.records || res?.data || [] ; roleOptions.value = roleOptions.value.map(item => ({ value: item.roleKey, label: item.roleName })) }
const openRoles = async (row: any) => { Object.assign(roleForm, { userUuid: row.uuid, username: row.username, roleKeys: [...(row.roles || [])] }); await loadRoles(); roleDialogRef.value?.open() }
const submitRoles = async () => { if (!roleForm.roleKeys.length) { showMessage('请选择角色', 'warning'); return } roleDialogRef.value?.showBtnLoading(); try { const res: any = await assignAdminUserRole(roleForm.userUuid, roleForm.roleKeys); if (!res?.success) { showMessage(res?.message || '分配失败', 'error'); return } showMessage('分配角色成功'); roleDialogRef.value?.close(); loadTable() } finally { roleDialogRef.value?.closeBtnLoading() } }

onMounted(loadTable)
</script>
