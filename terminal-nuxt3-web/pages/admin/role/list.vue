<template>
  <div class="space-y-4">
    <el-card shadow="never"><div class="flex flex-wrap items-center gap-3"><el-input v-model="filters.roleKey" class="!w-52" clearable placeholder="搜索角色标识" @keyup.enter="loadTable"><template #prefix><el-icon><Search /></el-icon></template></el-input><el-input v-model="filters.roleName" class="!w-52" clearable placeholder="搜索角色名称" @keyup.enter="loadTable"><template #prefix><el-icon><Search /></el-icon></template></el-input><el-button type="primary" :icon="Search" @click="loadTable">查询</el-button><el-button :icon="RefreshLeft" @click="resetSearch">重置</el-button></div></el-card>
    <el-card shadow="never"><div class="mb-4 flex items-center justify-between gap-3"><div><h1 class="text-lg font-semibold text-gray-900 dark:text-white">角色管理</h1><p class="mt-1 text-xs text-gray-400">配置系统角色和权限标识。</p></div><el-button type="primary" :icon="Plus" @click="openAdd">新增角色</el-button></div><el-table :data="tableData" stripe v-loading="loading" style="width: 100%"><el-table-column prop="id" label="ID" width="80" /><el-table-column prop="roleKey" label="角色标识" width="160" /><el-table-column prop="roleName" label="角色名称" width="160" /><el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip /><el-table-column prop="sortOrder" label="排序" width="90" /><el-table-column prop="createTime" label="创建时间" width="170" /><el-table-column label="操作" width="130" fixed="right"><template #default="scope"><el-button type="primary" link size="small" @click="openEdit(scope.row)">编辑</el-button><el-button type="danger" link size="small" @click="remove(scope.row)">删除</el-button></template></el-table-column></el-table><div class="mt-4 flex justify-end"><el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadTable" @current-change="loadTable" /></div></el-card>
    <FormDialog ref="dialogRef" :title="editing ? '编辑角色' : '新增角色'" width="500px" @submit="submit"><el-form ref="formRef" :model="form" :rules="rules" label-width="90px"><el-form-item label="角色标识" prop="roleKey"><el-input v-model="form.roleKey" :disabled="editing" /></el-form-item><el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" /></el-form-item><el-form-item label="描述" prop="description"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item><el-form-item label="排序" prop="sortOrder"><el-input-number v-model="form.sortOrder" :min="0" :max="999" /></el-form-item></el-form></FormDialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import FormDialog from '~/components/FormDialog.vue'
import { addAdminRole, deleteAdminRole, getAdminRolePageList, updateAdminRole } from '~/composables/useAdminRole'
import { showMessage, showModel } from '~/composables/useUtil'

definePageMeta({ layout: 'admin', middleware: 'auth' })
useSeoMeta({ title: '角色管理', robots: 'noindex, nofollow' })

const filters = reactive({ roleKey: '', roleName: '' })
const tableData = ref<any[]>([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const dialogRef = ref<any>(null)
const formRef = ref<any>(null)
const editing = ref(false)
const defaultForm = () => ({ id: null as number | null, roleKey: '', roleName: '', description: '', sortOrder: 0 })
const form = reactive(defaultForm())
const rules = { roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }], roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }] }
const loadTable = async () => { loading.value = true; try { const res: any = await getAdminRolePageList({ current: current.value, size: size.value, ...filters }); const page = res?.data?.records ? res.data : res; tableData.value = page?.data || page?.records || []; current.value = Number(page?.current || current.value); size.value = Number(page?.size || size.value); total.value = Number(page?.total || 0) } catch { tableData.value = []; total.value = 0 } finally { loading.value = false } }
const resetSearch = () => { filters.roleKey = ''; filters.roleName = ''; current.value = 1; loadTable() }
const openAdd = () => { editing.value = false; Object.assign(form, defaultForm()); dialogRef.value?.open() }
const openEdit = (row: any) => { editing.value = true; Object.assign(form, { id: row.id, roleKey: row.roleKey, roleName: row.roleName, description: row.description || '', sortOrder: row.sortOrder || 0 }); dialogRef.value?.open() }
const submit = async () => { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; dialogRef.value?.showBtnLoading(); try { const res: any = await (editing.value ? updateAdminRole(form) : addAdminRole(form)); if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return } showMessage(editing.value ? '修改成功' : '新增成功'); dialogRef.value?.close(); loadTable() } finally { dialogRef.value?.closeBtnLoading() } }
const remove = async (row: any) => { try { await showModel('是否确定要删除该角色？'); const res: any = await deleteAdminRole(row.id); if (!res?.success) { showMessage(res?.message || '删除失败', 'error'); return } showMessage('删除成功'); loadTable() } catch { /* 用户取消操作。 */ } }
onMounted(loadTable)
</script>
