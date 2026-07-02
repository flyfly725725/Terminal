<template>
  <el-affix :offset="0">
    <div class="h-[60px] flex items-center px-4 bg-white dark:bg-gray-800">
      <div
          class="w-10 h-10 flex items-center justify-center cursor-pointer rounded-lg hover:bg-gray-100"
          @click="handleMenuWidth"
      >
        <el-icon class="text-lg text-gray-600 dark:text-gray-300">
          <Fold v-if="menuStore.menuWidth == '250px'"/>
          <Expand v-else/>
        </el-icon>
      </div>

      <div class="ml-auto flex items-center gap-2">
        <el-tooltip content="切换主题" placement="bottom">
          <div class="w-10 h-10 flex items-center justify-center cursor-pointer rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700" @click="toggleDark">
            <el-icon class="text-lg text-gray-600 dark:text-gray-300">
              <Moon v-if="!isDark" />
              <Sunny v-else />
            </el-icon>
          </div>
        </el-tooltip>

        <el-tooltip content="刷新" placement="bottom">
          <div
              class="w-10 h-10 flex items-center justify-center cursor-pointer rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700"
              @click="handleRefresh"
          >
            <el-icon class="text-lg text-gray-600 dark:text-gray-300">
              <Refresh/>
            </el-icon>
          </div>
        </el-tooltip>

        <el-tooltip content="全屏" placement="bottom">
          <div
              class="w-10 h-10 flex items-center justify-center cursor-pointer rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700"
              @click="toggle"
          >
            <el-icon class="text-lg text-gray-600 dark:text-gray-300">
              <FullScreen v-if="!isFullscreen"/>
              <Crop v-else/>
            </el-icon>
          </div>
        </el-tooltip>

        <el-tooltip content="返回前台" placement="bottom">
          <div
              class="w-10 h-10 flex items-center justify-center cursor-pointer rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700"
              @click="router.push('/')"
          >
            <el-icon class="text-lg text-gray-600 dark:text-gray-300">
              <Monitor/>
            </el-icon>
          </div>
        </el-tooltip>

        <el-dropdown @command="handleCommand" trigger="click">
          <div class="flex items-center gap-2 px-3 py-2 cursor-pointer rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700">
            <el-avatar :size="28" :src="blogSettingsStore.blogSettings.avatar"/>
            <span class="text-sm text-gray-700 dark:text-gray-200">{{ userStore.userInfo.username }}</span>
            <el-icon class="text-gray-500 dark:text-gray-400"><ArrowDown/></el-icon>
          </div>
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
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled/>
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
import {onMounted, reactive, ref, watch} from 'vue'
import {useMenuStore} from '@/stores/menu'
import {useUserStore} from '@/stores/user'
import {useBlogSettingsStore} from '@/stores/blogsettings'
import {useFullscreen} from '@vueuse/core'
import {updateAdminPassword} from '@/api/admin/user'
import {showMessage, showModel} from '@/composables/util'
import {useRouter} from 'vue-router'

const router = useRouter()
const menuStore = useMenuStore()
const userStore = useUserStore()
const blogSettingsStore = useBlogSettingsStore()

const {isFullscreen, toggle} = useFullscreen()

const handleMenuWidth = () => {
  menuStore.handleMenuWidth()
}

const handleRefresh = () => location.reload()

const dialogVisible = ref(false)

const handleCommand = (command) => {
  if (command === 'updatePassword') {
    dialogVisible.value = true
  } else if (command === 'logout') {
    logout()
  }
}

const logout = () => {
  showModel('确定要退出登录吗？').then(() => {
    userStore.logout().then(() => {
      showMessage('已退出登录')
      router.push('/login')
    })
  })
}

const formRef = ref(null)
const form = reactive({
  username: userStore.userInfo.username || '',
  password: '',
  rePassword: ''
})

watch(() => userStore.userInfo.username, (newValue) => {
  form.username = newValue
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

    updateAdminPassword(form).then((res) => {
      if (res.success) {
        showMessage('密码修改成功，请重新登录')
        userStore.logout().then(() => {
          dialogVisible.value = false
          router.push('/login')
        })
      }
    })
  })
}

const isDark = ref(false)

const initDarkMode = () => {
  const savedTheme = localStorage.getItem('isDark')
  if (savedTheme !== null) {
    isDark.value = savedTheme === 'true'
  } else {
    isDark.value = false
  }
  document.documentElement.classList.toggle('dark', isDark.value)
}

const toggleDark = () => {
  isDark.value = !isDark.value
  document.documentElement.classList.toggle('dark', isDark.value)
  localStorage.setItem('isDark', isDark.value.toString())
}

onMounted(() => {
  initDarkMode()
})
</script>
