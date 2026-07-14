<template>
    <div class="space-y-4">
        <!-- 搜索栏 -->
        <el-card shadow="never" class="!border-gray-200">
            <div class="flex items-center gap-4 flex-wrap">
                <el-input v-model="searchRoleKey" placeholder="搜索角色标识" clearable class="!w-52" @clear="getTableData" @keyup.enter="getTableData">
                    <template #prefix>
                        <el-icon><Search /></el-icon>
                    </template>
                </el-input>
                <el-input v-model="searchRoleName" placeholder="搜索角色名称" clearable class="!w-52" @clear="getTableData" @keyup.enter="getTableData">
                    <template #prefix>
                        <el-icon><Search /></el-icon>
                    </template>
                </el-input>
                <el-button type="primary" @click="getTableData">查询</el-button>
                <el-button @click="reset">重置</el-button>
            </div>
        </el-card>

        <!-- 角色列表 -->
        <el-card shadow="never" class="!border-gray-200">
            <div class="mb-4">
                <el-button type="primary" @click="showAddDialog">
                    <el-icon class="mr-1"><Plus/></el-icon>
                    新增角色
                </el-button>
            </div>

            <el-table :data="tableData" stripe v-loading="tableLoading">
                <el-table-column prop="id" label="ID" width="80"/>
                <el-table-column prop="roleKey" label="角色标识" width="150"/>
                <el-table-column prop="roleName" label="角色名称" width="150"/>
                <el-table-column prop="description" label="描述" min-width="200"/>
                <el-table-column prop="sortOrder" label="排序" width="80" align="center"/>
                <el-table-column prop="createTime" label="创建时间" width="180"/>
                <el-table-column label="操作" width="200" fixed="right">
                    <template #default="scope">
                        <el-button type="primary" link size="small" @click="showEditDialog(scope.row)">编辑</el-button>
                        <el-button type="danger" link size="small" @click="handleDelete(scope.row)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <div class="mt-4 flex justify-end">
                <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
            </div>
        </el-card>

        <!-- 新增/编辑角色弹窗 -->
        <FormDialog ref="formDialogRef" :title="isEditing ? '编辑角色' : '新增角色'" width="500px" @submit="handleSubmit">
            <el-form :model="form" ref="formRef" label-width="100px" :rules="rules">
                <el-form-item label="角色标识" prop="roleKey">
                    <el-input v-model="form.roleKey" placeholder="请输入角色标识" :disabled="isEditing"/>
                </el-form-item>
                <el-form-item label="角色名称" prop="roleName">
                    <el-input v-model="form.roleName" placeholder="请输入角色名称"/>
                </el-form-item>
                <el-form-item label="描述" prop="description">
                    <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入角色描述"/>
                </el-form-item>
                <el-form-item label="排序" prop="sortOrder">
                    <el-input-number v-model="form.sortOrder" :min="0" :max="999"/>
                </el-form-item>
            </el-form>
        </FormDialog>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { showMessage, showModel } from '@/composables/util'
import { getRolePageList, addRole, updateRole, deleteRole } from '@/api/admin/role'

// 搜索相关
const searchRoleKey = ref('')
const searchRoleName = ref('')

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const current = ref(1)
const total = ref(0)
const size = ref(10)

// 表单相关
const formDialogRef = ref(null)
const formRef = ref(null)
const isEditing = ref(false)
const form = reactive({
    id: null,
    roleKey: '',
    roleName: '',
    description: '',
    sortOrder: 0
})

const rules = {
    roleKey: [
        { required: true, message: '请输入角色标识', trigger: 'blur' },
        { min: 2, max: 20, message: '角色标识长度在 2 到 20 个字符', trigger: 'blur' }
    ],
    roleName: [
        { required: true, message: '请输入角色名称', trigger: 'blur' },
        { min: 2, max: 20, message: '角色名称长度在 2 到 20 个字符', trigger: 'blur' }
    ]
}

// 加载表格数据
function getTableData() {
    tableLoading.value = true
    getRolePageList({
        current: current.value,
        size: size.value,
        roleKey: searchRoleKey.value,
        roleName: searchRoleName.value
    }).then((res) => {
        if (res.success) {
            tableData.value = res.data
            current.value = res.current
            size.value = res.size
            total.value = res.total
        }
    }).finally(() => {
        tableLoading.value = false
    })
}

// 重置搜索
const reset = () => {
    searchRoleKey.value = ''
    searchRoleName.value = ''
    getTableData()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
    size.value = chooseSize
    getTableData()
}

// 显示新增弹窗
const showAddDialog = () => {
    isEditing.value = false
    Object.assign(form, { id: null, roleKey: '', roleName: '', description: '', sortOrder: 0 })
    formDialogRef.value.open()
}

// 显示编辑弹窗
const showEditDialog = (row) => {
    isEditing.value = true
    Object.assign(form, {
        id: row.id,
        roleKey: row.roleKey,
        roleName: row.roleName,
        description: row.description,
        sortOrder: row.sortOrder
    })
    formDialogRef.value.open()
}

// 提交表单
const handleSubmit = () => {
    formRef.value?.validate((valid) => {
        if (!valid) return

        formDialogRef.value.showBtnLoading()
        const submitFn = isEditing.value ? updateRole : addRole
        submitFn(form).then((res) => {
            if (res.success) {
                showMessage(isEditing.value ? '修改成功' : '新增成功')
                formDialogRef.value.close()
                getTableData()
            }
        }).finally(() => {
            formDialogRef.value.closeBtnLoading()
        })
    })
}

// 删除角色
const handleDelete = (row) => {
    showModel('是否确定要删除该角色？').then(() => {
        deleteRole(row.id).then((res) => {
            if (res.success) {
                showMessage('删除成功')
                getTableData()
            }
        })
    })
}

// 初始加载
getTableData()
</script>
