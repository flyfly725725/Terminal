<template>
    <Teleport to="body">
        <div class="frontend-auth-overlay">
            <MorphingModal
                v-model:view-id="viewId"
                placement="bottom"
                :labels="{ close: '关闭' }"
                class="frontend-auth-panel"
            >
                <template #default="{ view, close }">
                    <header class="auth-heading">
                        <h2>{{ view === 'login' ? '登录' : '注册' }}</h2>
                        <ButtonBase size="icon" variant="ghost" aria-label="关闭登录与注册" @click="close">
                            <X :size="18" aria-hidden="true" />
                        </ButtonBase>
                    </header>
                    <p v-if="view === 'login' && loginHint" class="auth-hint">{{ loginHint }}</p>

                    <el-form
                        v-if="view === 'login'"
                        ref="loginFormRef"
                        :model="loginForm"
                        :rules="loginRules"
                        :show-message="false"
                        class="auth-form"
                        novalidate
                        @validate="(field, valid, message) => loginErrors[field] = valid ? '' : message"
                        @submit.prevent="handleLogin"
                    >
                        <el-form-item prop="username">
                            <Input
                                v-model="loginForm.username"
                                label="Email"
                                type="email"
                                placeholder="you@example.com"
                                name="username"
                                autocomplete="username"
                                :error="loginErrors.username"
                                reserve-error-line
                                @blur="loginFormRef?.validateField('username', () => {})"
                            >
                                <template #leftIcon>
                                    <Mail aria-hidden="true" />
                                </template>
                            </Input>
                        </el-form-item>
                        <el-form-item prop="password">
                            <Input
                                v-model="loginForm.password"
                                label="密码"
                                :type="showPassword ? 'text' : 'password'"
                                name="password"
                                autocomplete="current-password"
                                :error="loginErrors.password"
                                reserve-error-line
                                @blur="loginFormRef?.validateField('password', () => {})"
                            >
                                <template #leftIcon>
                                    <Lock aria-hidden="true" />
                                </template>
                                <template #rightIcon>
                                    <button
                                        type="button"
                                        :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                                        @mousedown.prevent
                                        @click="showPassword = !showPassword"
                                    >
                                        <EyeOff v-if="showPassword" aria-hidden="true" />
                                        <Eye v-else aria-hidden="true" />
                                    </button>
                                </template>
                            </Input>
                        </el-form-item>
                        <ButtonBase
                            type="submit"
                            variant="outline"
                            size="md"
                            ripple
                            class="w-full"
                            :disabled="loginLoading"
                        >
                            <LogIn :size="16" aria-hidden="true" />
                            {{ loginLoading ? '登录中…' : '登录' }}
                        </ButtonBase>
                        <ButtonBase variant="ghost" class="auth-switch" @click="switchView('register')">
                            立即注册
                        </ButtonBase>
                    </el-form>

                    <el-form
                        v-else
                        ref="registerFormRef"
                        :model="registerForm"
                        :rules="registerRules"
                        :show-message="false"
                        class="auth-form"
                        novalidate
                        @validate="(field, valid, message) => registerErrors[field] = valid ? '' : message"
                        @submit.prevent="handleRegister"
                    >
                        <el-form-item prop="email">
                            <Input
                                v-model="registerForm.email"
                                label="Email"
                                type="email"
                                placeholder="you@example.com"
                                name="email"
                                autocomplete="email"
                                :error="registerErrors.email"
                                reserve-error-line
                                @blur="registerFormRef?.validateField('email', () => {})"
                            >
                                <template #leftIcon>
                                    <Mail aria-hidden="true" />
                                </template>
                            </Input>
                        </el-form-item>
                        <el-form-item prop="code">
                            <div class="auth-code">
                                <OTPInput
                                    v-model="registerForm.code"
                                    :length="6"
                                    label="验证码"
                                    :status="registerErrors.code ? 'error' : 'idle'"
                                    :error-message="registerErrors.code"
                                    @focusout="registerFormRef?.validateField('code', () => {})"
                                    @complete="registerFormRef?.validateField('code', () => {})"
                                />
                                <ButtonBase
                                    variant="outline"
                                    class="auth-code-button"
                                    :disabled="sendCodeLoading || codeCountdown > 0"
                                    @click="handleSendCode"
                                >
                                    {{ codeCountdown > 0 ? `${codeCountdown} 秒后重发` : '获取验证码' }}
                                </ButtonBase>
                            </div>
                        </el-form-item>
                        <el-form-item prop="password">
                            <Input
                                v-model="registerForm.password"
                                label="密码"
                                :type="showPassword ? 'text' : 'password'"
                                name="password"
                                autocomplete="new-password"
                                :error="registerErrors.password"
                                reserve-error-line
                                @blur="registerFormRef?.validateField('password', () => {})"
                            >
                                <template #leftIcon>
                                    <Lock aria-hidden="true" />
                                </template>
                                <template #rightIcon>
                                    <button
                                        type="button"
                                        :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                                        @mousedown.prevent
                                        @click="showPassword = !showPassword"
                                    >
                                        <EyeOff v-if="showPassword" aria-hidden="true" />
                                        <Eye v-else aria-hidden="true" />
                                    </button>
                                </template>
                            </Input>
                        </el-form-item>
                        <ButtonBase type="submit" size="lg" class="w-full" :disabled="registerLoading">
                            {{ registerLoading ? '注册中…' : '注册' }}
                        </ButtonBase>
                        <ButtonBase variant="ghost" class="auth-switch" @click="switchView('login')">
                            返回登录
                        </ButtonBase>
                    </el-form>
                </template>
            </MorphingModal>
        </div>
    </Teleport>
</template>

<script setup>
import { inject, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { ButtonBase, Input, MorphingModal, OTPInput } from 'beui-vue'
import { Eye, EyeOff, Lock, LogIn, Mail, X } from 'lucide-vue-next'
import { webRegister, sendWebVerificationCode } from '@/api/frontend/auth'
import { showMessage } from '@/composables/util'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'

const frontendUserStore = useFrontendUserStore()
const creatorStore = useCreatorStore()
const showFrontendAuthToast = inject('showFrontendAuthToast')

const viewId = ref(null)
const loginHint = ref('')
const showPassword = ref(false)
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const loginLoading = ref(false)
const registerLoading = ref(false)
const sendCodeLoading = ref(false)
const codeCountdown = ref(0)
let countdownTimer
let dialogSession = 0

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ email: '', code: '', password: '' })
const loginErrors = reactive({ username: '', password: '' })
const registerErrors = reactive({ email: '', code: '', password: '' })
const emailRules = [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
]
const passwordRule = { required: true, message: '请输入密码', trigger: 'blur' }
const loginRules = { username: emailRules, password: [passwordRule] }
const registerRules = {
    email: emailRules,
    code: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { pattern: /^[0-9]{6}$/, message: '请输入 6 位数字验证码', trigger: 'blur' }
    ],
    password: [passwordRule, { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }]
}

watch(viewId, (view) => {
    if (view !== null) return

    dialogSession++
    clearInterval(countdownTimer)
    codeCountdown.value = 0
    showPassword.value = false
    Object.assign(loginForm, { username: '', password: '' })
    Object.assign(registerForm, { email: '', code: '', password: '' })
    Object.assign(loginErrors, { username: '', password: '' })
    Object.assign(registerErrors, { email: '', code: '', password: '' })
})

onBeforeUnmount(() => {
    dialogSession++
    clearInterval(countdownTimer)
})

/**
 * 打开前台登录视图，保留从文章互动入口传来的登录原因。
 */
function open(action = '') {
    loginHint.value = action ? `${action}需登录` : ''
    switchView('login')
}

/**
 * 切换表单时清理即将离开的视图，重新隐藏密码。
 */
function switchView(view) {
    if (viewId.value === view) return

    if (viewId.value === 'login') {
        Object.assign(loginForm, { username: '', password: '' })
        Object.assign(loginErrors, { username: '', password: '' })
    }
    if (viewId.value === 'register') {
        Object.assign(registerForm, { email: '', code: '', password: '' })
        Object.assign(registerErrors, { email: '', code: '', password: '' })
    }
    showPassword.value = false
    viewId.value = view
}

/**
 * 验证并建立读者会话，成功后通知当前页面刷新登录相关状态。
 */
async function handleLogin() {
    if (loginLoading.value) return
    const session = dialogSession
    loginLoading.value = true
    try {
        const valid = await loginFormRef.value.validate().catch(() => false)
        if (!valid || session !== dialogSession || viewId.value !== 'login') return

        const res = await frontendUserStore.login(loginForm.username, loginForm.password)
        if (res.success) {
            if (frontendUserStore.canEnterCreator) await creatorStore.setCreatorInfo()
            viewId.value = null
            showFrontendAuthToast('登录成功')
            window.dispatchEvent(new CustomEvent('frontend-auth-changed'))
        }
    } catch {
        // 请求错误由 axios 统一展示。
    } finally {
        loginLoading.value = false
    }
}

/**
 * 向已通过校验的注册邮箱发送验证码，并在同一轮弹窗内限制重发频率。
 */
async function handleSendCode() {
    if (sendCodeLoading.value || codeCountdown.value > 0) return
    const session = dialogSession
    sendCodeLoading.value = true
    try {
        const valid = await registerFormRef.value.validateField('email').catch(() => false)
        if (!valid || session !== dialogSession || viewId.value !== 'register') return

        const res = await sendWebVerificationCode(registerForm.email)
        if (res.success && session === dialogSession) {
            showMessage('验证码已发送到您的邮箱')
            codeCountdown.value = 60
            countdownTimer = setInterval(() => {
                codeCountdown.value--
                if (!codeCountdown.value) clearInterval(countdownTimer)
            }, 1000)
        }
    } catch {
        // 请求错误由 axios 统一展示。
    } finally {
        sendCodeLoading.value = false
    }
}

/**
 * 提交注册信息，成功后返回登录视图并填入已注册邮箱。
 */
async function handleRegister() {
    if (registerLoading.value) return
    const session = dialogSession
    registerLoading.value = true
    try {
        const valid = await registerFormRef.value.validate().catch(() => false)
        if (!valid || session !== dialogSession || viewId.value !== 'register') return

        const { email, code, password } = registerForm
        const res = await webRegister(email, code, password)
        if (res.success && session === dialogSession) {
            showMessage('注册成功，请登录')
            switchView('login')
            loginForm.username = email
        }
    } catch {
        // 请求错误由 axios 统一展示。
    } finally {
        registerLoading.value = false
    }
}

defineExpose({ open })
</script>

<style scoped>
.frontend-auth-overlay {
    --beui-primary: #087f5b;
    --beui-primary-foreground: #fff;
}

.frontend-auth-overlay :deep(.be-mm-backdrop) {
    background: rgb(15 23 42 / 16%);
    -webkit-backdrop-filter: none;
    backdrop-filter: none;
}

.frontend-auth-overlay :deep(.be-mm-bottom) {
    padding-bottom: clamp(0px, calc(35dvh - 8rem), 10rem);
}

.frontend-auth-overlay :deep(.frontend-auth-panel) {
    max-width: 26rem;
    max-height: 100%;
    overflow-y: auto;
    overscroll-behavior: contain;
    background: #fff;
    border-color: var(--beui-border-strong);
}

:global(.dark .frontend-auth-overlay .frontend-auth-panel) {
    background: var(--beui-background);
    background: color-mix(in srgb, var(--beui-background) 84%, transparent);
    -webkit-backdrop-filter: blur(18px) saturate(120%);
    backdrop-filter: blur(18px) saturate(120%);
}

.frontend-auth-overlay :deep(.be-mm-body) {
    padding: clamp(16px, 4vw, 24px);
}

.auth-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 16px;
}

.auth-heading h2 {
    margin: 0;
    font-size: 1.375rem;
    font-weight: 650;
    line-height: 1.25;
}

.auth-hint {
    margin: -8px 0 16px;
    color: var(--beui-muted-foreground);
    font-size: 0.875rem;
}

.auth-form {
    display: grid;
    gap: 8px;
}

.auth-form :deep(.el-form-item) {
    margin: 0;
}

.auth-form :deep(.be-input) {
    width: 100%;
    min-width: 0;
}

.auth-form :deep(.be-input-field),
.auth-form :deep(.be-input-native) {
    background-color: transparent;
}

.auth-form :deep(.be-input-native:is(:autofill, :-webkit-autofill)) {
    background-clip: text;
    -webkit-text-fill-color: var(--beui-foreground);
}

.auth-form :deep(.be-input-native:focus) {
    border: 0;
    outline: none;
    box-shadow: none;
}

.auth-form :deep(.be-input-right button:focus-visible) {
    outline: 2px solid currentColor;
    outline-offset: -5px;
    border-radius: 50%;
}

.auth-code {
    position: relative;
    width: 100%;
}

.auth-code :deep(.be-otp) {
    display: grid;
    grid-template-rows: 44px 44px minmax(1rem, auto);
    gap: 6px;
    width: 100%;
}

.auth-code :deep(.be-otp-label) {
    align-self: center;
    padding-inline: 0.25rem 10rem;
}

.auth-code :deep(.be-otp-fieldset) {
    width: 100%;
}

.auth-code :deep(.be-otp-slots) {
    display: grid;
    grid-template-columns: repeat(6, minmax(0, 1fr));
    gap: 6px;
    width: 100%;
}

.auth-code :deep(.be-otp-slot) {
    width: 100%;
    height: 44px;
}

.auth-code :deep(.be-otp-message) {
    padding-inline: 0.25rem;
    font-size: 0.75rem;
    line-height: 1rem;
}

.auth-code-button {
    position: absolute;
    top: 0;
    right: 0;
    height: 44px;
    white-space: nowrap;
}

.auth-switch {
    justify-self: center;
}
</style>
