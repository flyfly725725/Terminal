<template>
    <div class="space-y-4">
        <!-- 搜索栏 -->
        <el-card shadow="never" class="!border-gray-200">
            <div class="flex items-center gap-4 flex-wrap">
                <el-input v-model="searchUsername" placeholder="搜索用户名" clearable class="!w-52" @clear="getTableData" @keyup.enter="getTableData">
                    <template #prefix>
                        <el-icon><Search /></el-icon>
                    </template>
                </el-input>
                <el-input v-model="searchEmail" placeholder="搜索邮箱" clearable class="!w-52" @clear="getTableData" @keyup.enter="getTableData">
                    <template #prefix>
                        <el-icon><Search /></el-icon>
                    </template>
                </el-input>
                <el-button type="primary" @click="getTableData">查询</el-button>
                <el-button @click="reset">重置</el-button>
            </div>
        </el-card>

        <!-- 用户列表 -->
        <el-card shadow="never" class="!border-gray-200">
            <div class="mb-4">
                <el-button type="primary" @click="showAddDialog">
                    <el-icon class="mr-1"><Plus/></el-icon>
                    新增用户
                </el-button>
            </div>

            <el-table :data="tableData" stripe v-loading="tableLoading">
                <!-- <el-table-column prop="uuid" label="UUID" width="160" show-overflow-tooltip/> -->
                <el-table-column label="头像" width="80">
                    <template #default="scope">
                        <el-image v-if="scope.row.avatar" :src="scope.row.avatar" class="w-10 h-10 rounded-full object-cover" :preview-src-list="[scope.row.avatar]" fit="cover"/>
                        <span v-else class="text-gray-400">无</span>
                    </template>
                </el-table-column>
                <el-table-column prop="username" label="用户名" width="150"/>
                <el-table-column prop="nickname" label="昵称" width="120"/>
                <el-table-column prop="email" label="邮箱" min-width="180"/>
                <el-table-column prop="gender" label="性别" width="80"/>
                <el-table-column prop="source" label="用户来源" width="80"/>
                <el-table-column prop="loginIp" label="登录IP" width="140"/>
                <el-table-column label="角色" width="180">
                    <template #default="scope">
                        <div class="flex flex-wrap gap-1">
                            <el-tag
                                v-for="role in scope.row.roles"
                                :key="role"
                                :type="getRoleTagType(role)"
                                size="small"
                            >
                                {{ getRoleLabel(role) }}
                            </el-tag>
                            <span v-if="!scope.row.roles || scope.row.roles.length === 0" class="text-gray-400">无角色</span>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column label="状态" width="100" align="center">
                    <template #default="scope">
                        <el-tag v-if="scope.row.state === 0" type="success" size="small">正常</el-tag>
                        <el-tag v-else-if="scope.row.state === 1" type="danger" size="small">冻结</el-tag>
                        <el-tag v-else type="info" size="small">已删除</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="createTime" label="创建时间" width="180"/>
                <el-table-column label="操作" width="280" fixed="right">
                    <template #default="scope">
                        <el-button type="primary" link size="small" @click="showEditDialog(scope.row)">编辑</el-button>
                        <el-button type="primary" link size="small" @click="showAssignRoleDialog(scope.row)">分配角色</el-button>
                        <el-button :type="scope.row.state === 0 ? 'warning' : 'success'" link size="small" @click="handleToggleState(scope.row)">
                            {{ scope.row.state === 0 ? '冻结' : '解冻' }}
                        </el-button>
                        <el-button type="danger" link size="small" @click="handleDelete(scope.row)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <div class="mt-4 flex justify-end">
                <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="handleSizeChange" @current-change="getTableData"/>
            </div>
        </el-card>

        <!-- 新增/编辑用户弹窗 -->
        <FormDialog ref="formDialogRef" :title="isEditing ? '编辑用户' : '新增用户'" width="500px" @submit="handleSubmit">
            <el-form :model="form" ref="formRef" label-width="80px" :rules="rules">
                <el-form-item label="用户名" prop="username">
                    <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEditing"/>
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                    <el-input v-model="form.email" placeholder="请输入邮箱"/>
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                    <el-input v-model="form.nickname" placeholder="请输入昵称"/>
                </el-form-item>
                <el-form-item label="密码" prop="password" v-if="!isEditing">
                    <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password/>
                </el-form-item>
                <el-form-item label="状态" prop="state">
                    <el-radio-group v-model="form.state">
                        <el-radio :value="0">正常</el-radio>
                        <el-radio :value="1">冻结</el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-form>
        </FormDialog>

        <!-- 分配角色弹窗 -->
        <FormDialog ref="assignRoleDialogRef" title="分配角色" width="400px" @submit="handleAssignRole">
            <el-form :model="assignRoleForm" label-width="80px">
                <el-form-item label="用户名">
                    <el-input :value="assignRoleForm.username" disabled/>
                </el-form-item>
                <el-form-item label="角色">
                    <el-select v-model="assignRoleForm.roleKey" placeholder="请选择角色" class="w-full">
                        <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value"/>
                    </el-select>
                </el-form-item>
            </el-form>
        </FormDialog>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { showMessage, showModel } from '@/composables/util'
import { getUserPageList, addUser, updateUser, deleteUser, updateUserState, assignUserRole } from '@/api/admin/user'
import { getRolePageList } from '@/api/admin/role'

// 搜索相关
const searchUsername = ref('')
const searchEmail = ref('')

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
    uuid: null,
    username: '',
    email: '',
    nickname: '',
    password: '',
    state: 0
})

const rules = {
    username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
    ],
    email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
    ],
    nickname: [
        { required: true, message: '请输入昵称', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
    ]
}

// 角色标签类型映射
const getRoleTagType = (role) => {
    const typeMap = {
        'ADMIN': 'danger',
        'CREATOR': 'warning',
        'READER': 'info'
    }
    return typeMap[role] || 'info'
}

// 角色标签文本映射
const getRoleLabel = (role) => {
    const labelMap = {
        'ADMIN': '管理员',
        'CREATOR': '创作者',
        'READER': '阅读者'
    }
    return labelMap[role] || role
}

// 分配角色相关
const assignRoleDialogRef = ref(null)
const assignRoleForm = reactive({
    userUuid: null,
    username: '',
    roleKey: null
})
const roleOptions = ref([])

// 加载表格数据
function getTableData() {
    tableLoading.value = true
    getUserPageList({
        current: current.value,
        size: size.value,
        username: searchUsername.value,
        email: searchEmail.value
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
    searchUsername.value = ''
    searchEmail.value = ''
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
    Object.assign(form, { uuid: null, username: '', email: '', nickname: '', password: '', state: 0 })
    formDialogRef.value.open()
}

// 显示编辑弹窗
const showEditDialog = (row) => {
    isEditing.value = true
    Object.assign(form, {
        uuid: row.uuid,
        username: row.username,
        email: row.email,
        nickname: row.nickname,
        password: '',
        state: row.state
    })
    formDialogRef.value.open()
}

// 提交表单
const handleSubmit = () => {
    formRef.value?.validate((valid) => {
        if (!valid) return

        formDialogRef.value.showBtnLoading()
        const submitFn = isEditing.value ? updateUser : addUser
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

// 删除用户
const handleDelete = (row) => {
    showModel('是否确定要删除该用户？').then(() => {
        deleteUser(row.uuid).then((res) => {
            if (res.success) {
                showMessage('删除成功')
                getTableData()
            }
        })
    })
}

// 切换用户状态（冻结/解冻）
const handleToggleState = (row) => {
    const newState = row.state === 0 ? 1 : 0
    const actionText = newState === 1 ? '冻结' : '解冻'
    showModel(`是否确定要${actionText}该用户？`).then(() => {
        updateUserState(row.uuid, newState).then((res) => {
            if (res.success) {
                showMessage(`${actionText}成功`)
                getTableData()
            }
        })
    })
}

// 加载角色列表
function loadRoleList() {
    getRolePageList({ current: 1, size: 100 }).then((res) => {
        if (res.success) {
            roleOptions.value = res.data.map(item => ({
                value: item.roleKey,
                label: item.roleName
            }))
        }
    })
}

// 显示分配角色弹窗
const showAssignRoleDialog = (row) => {
    Object.assign(assignRoleForm, {
        userUuid: row.uuid,
        username: row.username,
        roleKey: row.roleKey || null
    })
    loadRoleList()
    assignRoleDialogRef.value.open()
}

// 提交分配角色
const handleAssignRole = () => {
    if (!assignRoleForm.roleKey) {
        showMessage('请选择角色', 'warning')
        return
    }

    assignRoleDialogRef.value.showBtnLoading()
    assignUserRole(assignRoleForm.userUuid, assignRoleForm.roleKey).then((res) => {
        if (res.success) {
            showMessage('分配角色成功')
            assignRoleDialogRef.value.close()
            getTableData()
        }
    }).finally(() => {
        assignRoleDialogRef.value.closeBtnLoading()
    })
}

// 初始加载
getTableData()
</script>
