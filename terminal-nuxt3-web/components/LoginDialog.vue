<template>
  <el-dialog
    v-model="visible"
    :width="dialogWidth"
    class="login-dialog"
    :close-on-click-modal="true"
    :close-on-press-escape="true"
    @closed="resetDialog"
  >
    <template #header>
      <div class="text-center">
        <h2 class="text-xl font-bold text-gray-900 dark:text-white">
          {{ loginMode ? '登录' : '注册' }}
        </h2>
        <p class="mt-1 text-sm text-gray-500 dark:text-gray-400">
          {{ loginMode ? '登录后参与评论与互动' : '创建一个读者账号' }}
        </p>
      </div>
    </template>

    <el-form v-if="loginMode" ref="loginFormRef" :model="loginForm" :rules="loginRules" label-position="top" @submit.prevent>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="loginForm.email" size="large" type="email" clearable placeholder="请输入邮箱" @keyup.enter="handleLogin" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="loginForm.password" size="large" type="password" clearable show-password placeholder="请输入密码" @keyup.enter="handleLogin" />
      </el-form-item>
      <el-button class="w-full" size="large" type="primary" :loading="loginLoading" @click="handleLogin">
        登录
      </el-button>
      <p class="mt-4 text-center text-sm text-gray-500 dark:text-gray-400">
        还没有账号？
        <button type="button" class="text-accent hover:underline" @click="loginMode = false">立即注册</button>
      </p>
    </el-form>

    <el-form v-else ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top" @submit.prevent>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="registerForm.email" size="large" type="email" clearable placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="验证码" prop="code">
        <div class="flex w-full gap-2">
          <el-input v-model="registerForm.code" size="large" clearable placeholder="请输入验证码" />
          <el-button
            class="shrink-0"
            size="large"
            :loading="codeLoading"
            :disabled="codeCountdown > 0"
            @click="sendCode"
          >
            {{ codeCountdown > 0 ? codeCountdown + 's 后重发' : '获取验证码' }}
          </el-button>
        </div>
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="registerForm.password" size="large" type="password" clearable show-password placeholder="请输入密码（6-20位）" />
      </el-form-item>
      <el-button class="w-full" size="large" type="primary" :loading="registerLoading" @click="handleRegister">
        注册
      </el-button>
      <p class="mt-4 text-center text-sm text-gray-500 dark:text-gray-400">
        已有账号？
        <button type="button" class="text-accent hover:underline" @click="loginMode = true">立即登录</button>
      </p>
    </el-form>
  </el-dialog>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { sendWebVerificationCode, webRegister } from '~/composables/useFrontendAuth'
import { useFrontendUserStore } from '~/stores/frontend-user'
import { showMessage } from '~/composables/useUtil'

const visible = ref(false)
const loginMode = ref(true)
const dialogWidth = ref('420px')
const loginLoading = ref(false)
const registerLoading = ref(false)
const codeLoading = ref(false)
const codeCountdown = ref(0)
const loginFormRef = ref<any>(null)
const registerFormRef = ref<any>(null)
let countdownTimer: ReturnType<typeof setInterval> | null = null

const loginForm = reactive({
  email: '',
  password: ''
})

const registerForm = reactive({
  email: '',
  code: '',
  password: ''
})

const loginRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 位', trigger: 'blur' }
  ]
}

const validate = (formRef: any) => new Promise<boolean>((resolve) => {
  formRef.value?.validate((valid: boolean) => resolve(Boolean(valid)))
})

const validateField = (formRef: any, field: string) => new Promise<boolean>((resolve) => {
  formRef.value?.validateField(field, (errorMessage: string) => resolve(!errorMessage))
})

const open = () => {
  visible.value = true
  loginMode.value = true
}

const resetDialog = () => {
  loginFormRef.value?.resetFields?.()
  registerFormRef.value?.resetFields?.()
  codeCountdown.value = 0
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

const handleLogin = async () => {
  if (loginLoading.value || !(await validate(loginFormRef))) return
  loginLoading.value = true
  try {
    const userStore = useFrontendUserStore()
    const res: any = await userStore.login(loginForm.email, loginForm.password)
    if (!res?.success) {
      showMessage(res?.message || '登录失败', 'error')
      return
    }
    showMessage('登录成功')
    visible.value = false
    window.dispatchEvent(new CustomEvent('frontend-auth-changed'))
  } catch {
    showMessage('登录失败，请稍后重试', 'error')
  } finally {
    loginLoading.value = false
  }
}

const sendCode = async () => {
  if (codeLoading.value || !(await validateField(registerFormRef, 'email'))) return
  codeLoading.value = true
  try {
    const res: any = await sendWebVerificationCode(registerForm.email)
    if (!res?.success) {
      showMessage(res?.message || '验证码发送失败', 'error')
      return
    }
    showMessage('验证码已发送')
    codeCountdown.value = 60
    countdownTimer = setInterval(() => {
      codeCountdown.value -= 1
      if (codeCountdown.value <= 0 && countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
    }, 1000)
  } catch {
    showMessage('验证码发送失败，请稍后重试', 'error')
  } finally {
    codeLoading.value = false
  }
}

const handleRegister = async () => {
  if (registerLoading.value || !(await validate(registerFormRef))) return
  registerLoading.value = true
  try {
    const res: any = await webRegister(registerForm.email, registerForm.code, registerForm.password)
    if (!res?.success) {
      showMessage(res?.message || '注册失败', 'error')
      return
    }
    showMessage('注册成功，请登录')
    loginForm.email = registerForm.email
    loginMode.value = true
  } catch {
    showMessage('注册失败，请稍后重试', 'error')
  } finally {
    registerLoading.value = false
  }
}

const updateDialogWidth = () => {
  dialogWidth.value = window.innerWidth < 640 ? 'calc(100% - 32px)' : '420px'
}

onMounted(() => {
  updateDialogWidth()
  window.addEventListener('resize', updateDialogWidth)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updateDialogWidth)
  if (countdownTimer) clearInterval(countdownTimer)
})

defineExpose({ open })
</script>

<style scoped>
:deep(.el-dialog) {
  border-radius: 12px;
}

:deep(.el-dialog__header) {
  padding-bottom: 8px;
  margin-right: 0;
}

:deep(.el-button--primary) {
  border: 0;
  background: #10b981;
}

:deep(.el-button--primary:hover) {
  background: #059669;
}
</style>
