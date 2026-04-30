<template>
  <el-affix :offset="0">
    <div class="flex h-16 border-b border-slate-100 bg-white pr-4 dark:border-gray-700 dark:bg-gray-900">
      <div
        class="flex h-16 w-[42px] cursor-pointer items-center justify-center text-gray-700 hover:bg-gray-200 dark:text-white dark:hover:bg-gray-800"
        @click="menuStore.handleMenuWidth()"
      >
        <el-icon>
          <Fold v-if="menuStore.menuWidth === '250px'" />
          <Expand v-else />
        </el-icon>
      </div>

      <div class="flex items-center pl-2 text-sm font-medium text-gray-700 dark:text-gray-200">
        {{ pageTitle }}
      </div>

      <div class="ml-auto flex items-center">
        <el-tooltip effect="dark" content="切换主题" placement="bottom">
          <label for="admin-theme-switch" class="switch mr-3">
            <input id="admin-theme-switch" v-model="isLight" type="checkbox" @click="toggleDark()">
            <span class="slider" />
            <span class="decoration" />
          </label>
        </el-tooltip>

        <el-tooltip effect="dark" content="刷新" placement="bottom">
          <div
            class="flex h-16 w-[42px] cursor-pointer items-center justify-center text-gray-700 hover:bg-gray-200 dark:text-white dark:hover:bg-gray-800"
            @click="handleRefresh"
          >
            <el-icon><Refresh /></el-icon>
          </div>
        </el-tooltip>

        <el-tooltip effect="dark" content="全屏" placement="bottom">
          <div
            class="mr-2 flex h-16 w-[42px] cursor-pointer items-center justify-center text-gray-700 hover:bg-gray-200 dark:text-white dark:hover:bg-gray-800"
            @click="toggle()"
          >
            <el-icon>
              <FullScreen v-if="!isFullscreen" />
              <Aim v-else />
            </el-icon>
          </div>
        </el-tooltip>

        <el-tooltip effect="dark" content="跳转前台" placement="bottom">
          <div
            class="flex h-16 w-[42px] cursor-pointer items-center justify-center text-gray-700 hover:bg-gray-200 dark:text-white dark:hover:bg-gray-800"
            @click="router.push('/')"
          >
            <el-icon><Monitor /></el-icon>
          </div>
        </el-tooltip>

        <el-dropdown class="flex items-center justify-center" @command="handleCommand">
          <span class="flex cursor-pointer items-center justify-center text-xs text-gray-700 dark:text-white">
            <el-avatar
              class="mr-2"
              :size="25"
              :src="blogSettingsStore.blogSettings.avatar || '/favicon.ico'"
            />
            <span>{{ userStore.userInfo.username || blogSettingsStore.blogSettings.author || '管理员' }}</span>
            <el-icon class="el-icon--right">
              <ArrowDown />
            </el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="home">返回首页</el-dropdown-item>
              <el-dropdown-item command="updatePassword">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      title="修改密码"
      width="40%"
      :draggable="true"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-form ref="formRef" :rules="rules" :model="form">
        <el-form-item label="用户名" prop="username" label-width="120px">
          <el-input v-model="form.username" size="large" placeholder="请输入用户名" clearable disabled />
        </el-form-item>
        <el-form-item label="新密码" prop="password" label-width="120px">
          <el-input v-model="form.password" size="large" type="password" placeholder="请输入新密码" clearable show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="rePassword" label-width="120px">
          <el-input v-model="form.rePassword" size="large" type="password" placeholder="请确认新密码" clearable show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="onSubmit">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </el-affix>
</template>

<script setup lang="ts">
import {
  Aim,
  ArrowDown,
  Expand,
  Fold,
  FullScreen,
  Monitor,
  Refresh
} from '@element-plus/icons-vue'
import { useDark, useFullscreen, useToggle } from '@vueuse/core'
import { updateAdminPassword } from '~/composables/useArticle'
import { showMessage, showModel } from '~/composables/useUtil'
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useMenuStore } from '~/stores/menu'
import { useUserStore } from '~/stores/user'

const menuStore = useMenuStore()
const blogSettingsStore = useBlogSettingsStore()
const userStore = useUserStore()
const router = useRouter()
const route = useRoute()
const { isFullscreen, toggle } = useFullscreen()

const pageTitle = computed(() => {
  const titles: Record<string, string> = {
    '/admin/index': '仪表盘',
    '/admin/article/list': '文章管理',
    '/admin/category/list': '分类管理',
    '/admin/tag/list': '标签管理',
    '/admin/wiki/list': '知识库管理',
    '/admin/friend-link/list': '友链管理',
    '/admin/blog-setting': '博客设置'
  }
  return titles[route.path] || '管理后台'
})

const handleRefresh = () => location.reload()
const dialogVisible = ref(false)
const formRef = ref<any>(null)
const form = reactive({
  username: userStore.userInfo.username || '',
  password: '',
  rePassword: ''
})

watch(
  () => userStore.userInfo.username,
  (value) => {
    form.username = value || ''
  },
  { immediate: true }
)

const rules = {
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能为空', trigger: 'blur' }],
  rePassword: [{ required: true, message: '确认密码不能为空', trigger: 'blur' }]
}

const logout = () => {
  showModel('是否确认要退出登录？').then(() => {
    userStore.logout()
    showMessage('退出登录成功')
    router.push('/login')
  })
}

const handleCommand = (command: string) => {
  if (command === 'home') {
    router.push('/')
    return
  }

  if (command === 'updatePassword') {
    dialogVisible.value = true
    return
  }

  if (command === 'logout') {
    logout()
  }
}

const onSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  if (form.password !== form.rePassword) {
    showMessage('两次密码输入不一致，请检查！', 'warning')
    return
  }

  const res: any = await updateAdminPassword(form)
  if (res.success) {
    showMessage('密码重置成功，请重新登录！')
    userStore.logout()
    dialogVisible.value = false
    form.password = ''
    form.rePassword = ''
    router.push('/login')
    return
  }

  showMessage(res.message || '密码修改失败', 'error')
}

const isLight = ref(true)
const isDark = useDark({
  onChanged(dark) {
    if (dark) {
      document.documentElement.classList.add('dark')
      isLight.value = false
    } else {
      document.documentElement.classList.remove('dark')
      isLight.value = true
    }
  }
})
const toggleDark = useToggle(isDark)
</script>

<style scoped>
.switch {
  font-size: 10px;
  position: relative;
  display: inline-block;
  width: 3.5em;
  height: 2em;
  cursor: pointer;
  margin-top: max(2.1em, 0.2vw);
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  --background: #20262c;
  position: absolute;
  inset: 0;
  cursor: pointer;
  background-color: var(--background);
  transition: 0.5s;
  border-radius: 30px;
}

.slider:before {
  position: absolute;
  content: '';
  height: 1.4em;
  width: 1.4em;
  border-radius: 50%;
  left: 10%;
  bottom: 15%;
  box-shadow: inset 8px -4px 0 0 #ececd9, -4px 1px 4px 0 #dadada;
  background: var(--background);
  transition: 0.5s;
}

.decoration {
  position: absolute;
  content: '';
  height: 2px;
  width: 2px;
  border-radius: 50%;
  right: 20%;
  top: 15%;
  background: rgb(229 240 65 / 0.9);
  backdrop-filter: blur(10px);
  transition: all 0.5s;
  box-shadow: -7px 10px 0 rgb(229 240 65 / 0.9), 8px 15px 0 rgb(229 240 65 / 0.9), -17px 1px 0 rgb(229 240 65 / 0.9),
    -20px 10px 0 rgb(229 240 65 / 0.9), -7px 23px 0 rgb(229 240 65 / 0.9), -15px 25px 0 rgb(229 240 65 / 0.9);
}

input:checked ~ .decoration {
  transform: translateX(-20px);
  width: 10px;
  height: 10px;
  background: white;
  box-shadow: -12px 0 0 white, -6px 0 0 1.6px white, 5px 15px 0 1px white, 1px 17px 0 white, 10px 17px 0 white;
}

input:checked + .slider {
  background-color: #5494de;
}

input:checked + .slider:before {
  transform: translateX(100%);
  box-shadow: inset 15px -4px 0 15px #efdf2b, 0 0 10px 0 #efdf2b;
}
</style>
