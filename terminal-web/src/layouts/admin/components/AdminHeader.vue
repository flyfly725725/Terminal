<template>
  <el-affix :offset="0">
    <div class="admin-header">
      <button
          type="button"
          :aria-label="isMobile ? (mobileOpen ? '关闭导航菜单' : '打开导航菜单') : (menuStore.isCollapsed ? '展开侧栏' : '收起侧栏')"
          class="admin-tool-button"
          @click="emit('toggle-menu')"
      >
        <el-icon>
          <Fold v-if="isMobile ? mobileOpen : !menuStore.isCollapsed"/>
          <Expand v-else/>
        </el-icon>
      </button>

      <div class="admin-header-actions">
        <span class="admin-header-date">{{ currentDate }}</span>
        <el-tooltip :content="isDark ? '切换到白天模式' : '切换到黑夜模式'" placement="bottom">
          <button class="admin-tool-button" type="button" :aria-pressed="isDark"
                  :aria-label="isDark ? '切换到白天模式' : '切换到黑夜模式'" @click="toggleDark()">
            <el-icon>
              <Moon v-if="!isDark" />
              <Sunny v-else />
            </el-icon>
          </button>
        </el-tooltip>

        <el-tooltip content="刷新" placement="bottom">
          <button class="admin-tool-button" type="button" aria-label="刷新当前页面" @click="emit('refresh')">
            <el-icon>
              <Refresh/>
            </el-icon>
          </button>
        </el-tooltip>

        <el-tooltip content="全屏" placement="bottom">
          <button class="admin-tool-button is-desktop-only" type="button"
                  :aria-label="isFullscreen ? '退出全屏' : '进入全屏'" @click="toggle">
            <el-icon>
              <FullScreen v-if="!isFullscreen"/>
              <Crop v-else/>
            </el-icon>
          </button>
        </el-tooltip>

        <el-tooltip content="返回前台" placement="bottom">
          <button class="admin-tool-button" type="button" aria-label="返回前台" @click="router.push('/')">
            <el-icon>
              <Monitor/>
            </el-icon>
          </button>
        </el-tooltip>

        <el-dropdown @command="handleCommand" trigger="click">
          <button class="admin-user-menu" type="button" aria-label="账户菜单">
            <el-avatar :size="30" :src="userStore.userInfo.avatar">
              {{ accountName.slice(0, 1).toUpperCase() }}
            </el-avatar>
            <span class="admin-user-name hidden sm:inline">
              {{ accountName }}
            </span>
            <el-icon><ArrowDown/></el-icon>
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

    <el-dialog v-model="dialogVisible" title="修改密码" width="400px" :close-on-click-modal="false">
      <el-form ref="formRef" :rules="rules" :model="form" label-position="top">
        <el-form-item label="邮箱">
          <el-input v-model="form.email" disabled/>
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入新密码" show-password/>
        </el-form-item>
        <el-form-item label="确认新密码" prop="rePassword">
          <el-input v-model="form.rePassword" type="password" placeholder="请确认新密码" show-password/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">确定</el-button>
      </template>
    </el-dialog>
  </el-affix>
</template>

<script setup>
import {computed, reactive, ref, watch} from 'vue'
import {useMenuStore} from '@/stores/menu'
import {useUserStore} from '@/stores/user'
import {useDark, useToggle, useFullscreen, useNow} from '@vueuse/core'
import {updateAdminPassword} from '@/api/admin/user'
import {showMessage, showModel} from '@/composables/util'
import {useRouter} from 'vue-router'

defineProps({ isMobile: Boolean, mobileOpen: Boolean })
const emit = defineEmits(['toggle-menu', 'refresh'])
const router = useRouter()
const now = useNow({ interval: 60000 })
const currentDate = computed(() => now.value.toLocaleDateString('zh-CN', {
  year: 'numeric', month: 'long', day: 'numeric'
}))
const menuStore = useMenuStore()
const userStore = useUserStore()
const accountName = computed(() => userStore.userInfo.nickName || userStore.userInfo.username || '管理员')

const {isFullscreen, toggle} = useFullscreen()

// 暗色模式，使用 useDark 与 login.vue 保持一致
const isDark = useDark({
  onChanged(dark) {
    document.documentElement.classList.toggle('dark', dark)
  }
})
const toggleDark = useToggle(isDark)

const dialogVisible = ref(false)
const isLoggingOut = ref(false)

/**
 * 统一处理后台各账号入口的修改密码与退出登录操作。
 */
const handleCommand = (command) => {
  if (command === 'updatePassword') {
    dialogVisible.value = true
  } else if (command === 'logout') {
    logout()
  }
}

defineExpose({ handleCommand })

const logout = () => {
  showModel('确定要退出登录吗？').then(async () => {
    if (isLoggingOut.value) return
    isLoggingOut.value = true
    try {
      await userStore.logout()
      showMessage('已退出登录')
      await router.replace('/login')
    } finally {
      isLoggingOut.value = false
    }
  })
}

const formRef = ref(null)
const form = reactive({
  email: userStore.userInfo.email || '',
  password: '',
  rePassword: ''
})

watch(() => userStore.userInfo.email, (newValue) => {
  form.email = newValue
})

const rules = {
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  rePassword: [{ required: true, message: '请确认密码', trigger: 'blur' }]
}

const onSubmit = () => {
  formRef.value?.validate((valid) => {
    if (!valid) return

    if (form.password !== form.rePassword) {
      showMessage('两次密码输入不一致', 'warning')
      return
    }

    updateAdminPassword(form).then(async (res) => {
      if (res.success) {
        showMessage('密码修改成功，请重新登录')
        await userStore.logout()
        dialogVisible.value = false
        await router.replace('/login')
      }
    })
  })
}
</script>

<style scoped>
.admin-header {
  display: flex;
  height: var(--admin-header-height);
  align-items: center;
  padding: 0 28px;
  background: var(--admin-surface);
}

.admin-header-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-left: auto;
}

.admin-header-date { margin-right: 14px; font-size: 12px; color: var(--admin-secondary); white-space: nowrap; }

.admin-tool-button {
  display: grid;
  width: 36px;
  height: 36px;
  flex: none;
  place-items: center;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: var(--admin-secondary);
  cursor: pointer;
  font-size: 18px;
}

.admin-tool-button:hover,
.admin-tool-button:focus-visible,
.admin-user-menu:hover,
.admin-user-menu:focus-visible {
  background: var(--admin-background);
  color: var(--admin-text);
}

.admin-tool-button:focus-visible,
.admin-user-menu:focus-visible {
  outline: 2px solid var(--admin-accent);
  outline-offset: 2px;
}

.admin-user-menu {
  display: flex;
  min-height: 36px;
  align-items: center;
  gap: 8px;
  padding: 4px 8px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: var(--admin-muted);
  cursor: pointer;
}

.admin-user-name {
  max-width: 130px;
  overflow: hidden;
  color: var(--admin-text);
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 767px) {
  .admin-header {
    padding: 0 10px;
  }

  .admin-tool-button.is-desktop-only {
    display: none;
  }
  .admin-header-date { display: none; }
  .admin-user-name { display: none; }
  .admin-header-actions { gap: 0; }
  .admin-user-menu { padding-left: 4px; padding-right: 4px; }
}

@media (min-width: 768px) and (max-width: 1199px) {
  .admin-header-date { display: none; }
}
</style>
