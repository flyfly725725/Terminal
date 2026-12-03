<template>
  <!-- 登录/注册弹窗 -->
  <el-dialog
    v-model="dialogVisible"
    :width="dialogWidth"
    :show-close="true"
    :close-on-click-modal="true"
    :close-on-press-escape="true"
    @close="handleClose"
    class="login-dialog"
  >
    <template #header>
      <div class="text-center">
        <h3 class="text-xl font-bold text-gray-800 dark:text-white">
          {{ isLoginMode ? '登录' : '注册' }}
        </h3>
        <p class="text-sm text-gray-500 mt-1">
          {{ isLoginMode ? (loginHint || '登录后参与评论与互动') : '注册读者账号' }}
        </p>
      </div>
    </template>

    <!-- 登录表单 -->
    <div v-if="isLoginMode">
      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-position="top">
        <el-form-item label="邮箱" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入邮箱"
            clearable
            size="large"
          >
            <template #prefix>
              <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/>
              </svg>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            clearable
            size="large"
            @keyup.enter="handleLogin"
          >
            <template #prefix>
              <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"/>
              </svg>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="w-full"
            size="large"
            :loading="loginLoading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 切换到注册 -->
      <div class="text-center text-sm text-gray-500">
        还没有账号？
        <a @click="switchToRegister" class="text-emerald-500 hover:text-emerald-600 cursor-pointer font-medium">
          立即注册
        </a>
      </div>
    </div>

    <!-- 注册表单 -->
    <div v-else>
      <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top">
        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱"
            clearable
            size="large"
          >
            <template #prefix>
              <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/>
              </svg>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="验证码" prop="code">
          <div class="flex min-w-0 gap-3 w-full">
            <el-input
              v-model="registerForm.code"
              placeholder="请输入验证码"
              clearable
              size="large"
              class="flex-1 min-w-0"
            >
              <template #prefix>
                <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"/>
                </svg>
              </template>
            </el-input>
            <el-button
              size="large"
              :disabled="codeCountdown > 0"
              @click="handleSendCode"
              :loading="sendCodeLoading"
              class="whitespace-nowrap"
            >
              {{ codeCountdown > 0 ? `${codeCountdown}s 后重发` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（6-20位）"
            show-password
            clearable
            size="large"
          >
            <template #prefix>
              <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"/>
              </svg>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="w-full"
            size="large"
            :loading="registerLoading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 切换到登录 -->
      <div class="text-center text-sm text-gray-500">
        已有账号？
        <a @click="switchToLogin" class="text-emerald-500 hover:text-emerald-600 cursor-pointer font-medium">
          立即登录
        </a>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onBeforeUnmount, onMounted, inject } from 'vue'
import { showMessage } from '@/composables/util'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useCreatorStore } from '@/stores/creator'
import { webRegister, sendWebVerificationCode } from '@/api/frontend/auth'

const frontendUserStore = useFrontendUserStore()
const creatorStore = useCreatorStore()
const showFrontendAuthToast = inject('showFrontendAuthToast')

// 弹窗控制
const dialogVisible = ref(false)
const dialogWidth = ref('420px')
const loginHint = ref('')

// 模式切换
const isLoginMode = ref(true)

// 登录相关
const loginFormRef = ref(null)
const loginLoading = ref(false)
const loginForm = reactive({
  username: '',
  password: ''
})
const loginRules = {
  username: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

// 注册相关
const registerFormRef = ref(null)
const registerLoading = ref(false)
const sendCodeLoading = ref(false)
const codeCountdown = ref(0)
let countdownTimer = null
const registerForm = reactive({
  email: '',
  code: '',
  password: ''
})
const registerRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

// 打开弹窗
const open = (action = '') => {
  dialogVisible.value = true
  isLoginMode.value = true
  loginHint.value = action ? `${action}需登录` : ''
}

// 关闭弹窗
const handleClose = () => {
  // 重置表单
  loginFormRef.value?.resetFields()
  registerFormRef.value?.resetFields()
  // 清除倒计时
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
  codeCountdown.value = 0
}

// 切换到注册
const switchToRegister = () => {
  isLoginMode.value = false
  loginFormRef.value?.resetFields()
}

// 切换到登录
const switchToLogin = () => {
  isLoginMode.value = true
  registerFormRef.value?.resetFields()
}

// 处理登录
const handleLogin = () => {
  loginFormRef.value?.validate((valid) => {
    if (!valid) return

    loginLoading.value = true
    frontendUserStore.login(loginForm.username, loginForm.password).then(async (res) => {
      if (res.success) {
        if (frontendUserStore.canEnterCreator) await creatorStore.setCreatorInfo()
        dialogVisible.value = false
        showFrontendAuthToast('登录成功')
        window.dispatchEvent(new CustomEvent('frontend-auth-changed'))
      }
    }).catch(() => {
      // 错误已经在 axios 拦截器中处理，这里只需恢复 loading 状态
    }).finally(() => {
      loginLoading.value = false
    })
  })
}

// 发送验证码
const handleSendCode = () => {
  // 先验证邮箱
  registerFormRef.value?.validateField('email', (valid) => {
    if (!valid) return

    sendCodeLoading.value = true
    sendWebVerificationCode(registerForm.email).then((res) => {
      if (res.success) {
        showMessage('验证码已发送到您的邮箱')
        // 开始倒计时
        codeCountdown.value = 60
        countdownTimer = setInterval(() => {
          codeCountdown.value--
          if (codeCountdown.value <= 0) {
            clearInterval(countdownTimer)
            countdownTimer = null
          }
        }, 1000)
      }
    }).catch(() => {
      // 错误已经在 axios 拦截器中处理
    }).finally(() => {
      sendCodeLoading.value = false
    })
  })
}

// 处理注册
const handleRegister = () => {
  registerFormRef.value?.validate((valid) => {
    if (!valid) return

    registerLoading.value = true
    webRegister(registerForm.email, registerForm.code, registerForm.password).then((res) => {
      if (res.success) {
        showMessage('注册成功，请登录')
        // 切换到登录模式
        isLoginMode.value = true
        // 自动填充邮箱
        loginForm.username = registerForm.email
        // 清空注册表单
        registerFormRef.value?.resetFields()
      }
    }).catch(() => {
      // 错误已经在 axios 拦截器中处理
    }).finally(() => {
      registerLoading.value = false
    })
  })
}

const updateDialogWidth = () => {
  dialogWidth.value = window.innerWidth < 640 ? '90%' : '420px'
}

onMounted(() => {
  updateDialogWidth()
  window.addEventListener('resize', updateDialogWidth)
})

// 清理定时器和事件监听
onBeforeUnmount(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
  window.removeEventListener('resize', updateDialogWidth)
})

// 暴露方法
defineExpose({ open })
</script>

<style scoped>
/* 登录按钮样式 */
:deep(.el-button--primary) {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%) !important;
  border: none !important;
  border-radius: 8px !important;
  font-weight: 600 !important;
  letter-spacing: 0.05em !important;
  transition: all 0.3s ease !important;
}

:deep(.el-button--primary:hover) {
  transform: translateY(-1px) !important;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35) !important;
}

:deep(.el-button--primary:active) {
  transform: translateY(0) !important;
}

/* 输入框样式 */
:deep(.el-input__wrapper) {
  border-radius: 8px !important;
  transition: all 0.3s ease !important;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.15) !important;
}

/* 暗色模式适配 */
:deep(.el-dialog) {
  border-radius: 12px !important;
}

:deep(.el-dialog__header) {
  padding-bottom: 10px !important;
  margin-right: 0 !important;
}

:deep(.el-dialog__body) {
  padding-top: 10px !important;
}

@media (max-width: 640px) {
  :deep(.login-dialog) {
    max-height: calc(100dvh - 24px);
    overflow-y: auto;
    border-radius: 8px !important;
  }

  :deep(.login-dialog .el-dialog__body) {
    padding: 10px 16px 20px !important;
  }

  :deep(.login-dialog .el-input__inner) {
    font-size: 16px;
  }
}
</style>
