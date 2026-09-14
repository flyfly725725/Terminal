<template>
  <div class="admin-header">
    <div class="flex items-center">
      <button type="button" class="admin-header-action" aria-label="收起或展开菜单" title="收起或展开菜单" @click="menuStore.handleMenuWidth()">
        <el-icon>
          <Fold v-if="menuStore.menuWidth === '250px'" />
          <Expand v-else />
        </el-icon>
      </button>
    </div>

    <div class="flex items-center gap-1">
      <el-tooltip content="切换主题" placement="bottom">
        <button type="button" class="admin-header-action" aria-label="切换主题" @click="toggleDark">
          <el-icon><Moon v-if="!isDark" /><Sunny v-else /></el-icon>
        </button>
      </el-tooltip>
      <el-tooltip content="刷新" placement="bottom">
        <button type="button" class="admin-header-action" aria-label="刷新页面" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
        </button>
      </el-tooltip>
      <el-tooltip content="全屏" placement="bottom">
        <button type="button" class="admin-header-action" aria-label="切换全屏" @click="toggle()">
          <el-icon><FullScreen v-if="!isFullscreen" /><Crop v-else /></el-icon>
        </button>
      </el-tooltip>
      <el-tooltip content="返回前台" placement="bottom">
        <button type="button" class="admin-header-action" aria-label="返回前台" @click="router.push('/')">
          <el-icon><Monitor /></el-icon>
        </button>
      </el-tooltip>

      <el-dropdown trigger="click" @command="handleCommand">
        <button type="button" class="admin-user-button" aria-label="打开用户菜单">
          <el-avatar :size="28" :src="blogSettingsStore.blogSettings.avatar || '/favicon.ico'" />
          <span class="max-w-32 truncate text-sm text-gray-700 dark:text-gray-200">{{ userStore.userInfo.username || '管理员' }}</span>
          <el-icon class="text-gray-400"><ArrowDown /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="updatePassword">修改密码</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>

  <el-dialog v-model="dialogVisible" title="修改密码" width="400px" :close-on-click-modal="false" @closed="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <el-form-item label="邮箱">
        <el-input v-model="form.email" disabled />
      </el-form-item>
      <el-form-item label="新密码" prop="password">
        <el-input v-model="form.password" type="password" placeholder="请输入新密码" show-password />
      </el-form-item>
      <el-form-item label="确认新密码" prop="rePassword">
        <el-input v-model="form.rePassword" type="password" placeholder="请确认新密码" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="passwordLoading" @click="onSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { ArrowDown, Crop, Expand, Fold, FullScreen, Monitor, Moon, Refresh, Sunny } from '@element-plus/icons-vue'
import { useFullscreen } from '@vueuse/core'
import { showMessage, showModel } from '~/composables/useUtil'
import { updateAdminPassword } from '~/composables/useAdminAuth'
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useMenuStore } from '~/stores/menu'
import { useUserStore } from '~/stores/user'
import { useDarkMode } from '~/composables/useDarkMode'

const menuStore = useMenuStore()
const blogSettingsStore = useBlogSettingsStore()
const userStore = useUserStore()
const router = useRouter()
const { isDark, toggle: toggleDark } = useDarkMode()
const { isFullscreen, toggle } = useFullscreen()

const handleRefresh = () => location.reload()
const dialogVisible = ref(false)
const passwordLoading = ref(false)
const formRef = ref<any>(null)
const form = reactive({
  email: userStore.userInfo.email || '',
  password: '',
  rePassword: ''
})
const rules = {
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  rePassword: [{ required: true, message: '请确认密码', trigger: 'blur' }]
}

watch(() => userStore.userInfo.email, (email) => { form.email = email || '' })

const resetForm = () => {
  formRef.value?.clearValidate?.()
  form.password = ''
  form.rePassword = ''
}

const handleCommand = async (command: string) => {
  if (command === 'updatePassword') {
    dialogVisible.value = true
    return
  }

  if (command !== 'logout') return
  try {
    await showModel('确定要退出登录吗？')
    await userStore.logout()
    showMessage('已退出登录')
    await router.replace('/login')
  } catch {
    // 用户取消退出。
  }
}

const onSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid || passwordLoading.value) return
  if (form.password !== form.rePassword) {
    showMessage('两次密码输入不一致', 'warning')
    return
  }

  passwordLoading.value = true
  try {
    const res: any = await updateAdminPassword(form)
    if (!res?.success) {
      showMessage(res?.message || '密码修改失败', 'error')
      return
    }
    await userStore.logout()
    dialogVisible.value = false
    showMessage('密码修改成功，请重新登录')
    await router.replace('/login')
  } finally {
    passwordLoading.value = false
  }
}
</script>

<style scoped>
.admin-header {
  display: flex;
  height: 60px;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  background: #fff;
}

.admin-header-action {
  display: inline-flex;
  width: 40px;
  height: 40px;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: 8px;
  color: #4b5563;
  background: transparent;
  cursor: pointer;
  font-size: 18px;
  transition: background-color .2s, color .2s;
}

.admin-header-action:hover {
  color: #2563eb;
  background: #f3f4f6;
}

.admin-user-button {
  display: flex;
  min-height: 40px;
  align-items: center;
  gap: 8px;
  margin-left: 4px;
  padding: 6px 10px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
}

.admin-user-button:hover {
  background: #f3f4f6;
}

:global(.dark) .admin-header {
  background: #1f2937;
}

:global(.dark) .admin-header-action {
  color: #d1d5db;
}

:global(.dark) .admin-header-action:hover,
:global(.dark) .admin-user-button:hover {
  color: #93c5fd;
  background: #374151;
}
</style>
