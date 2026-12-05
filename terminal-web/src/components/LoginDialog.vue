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
                        <h2>{{ view === 'login' ? '登录' : view === 'register' ? '注册' : '忘记密码' }}</h2>
                        <ButtonBase size="icon" variant="ghost" aria-label="关闭登录与注册" @click="close">
                            <X :size="18" aria-hidden="true" />
                        </ButtonBase>
                    </header>
                    <p v-if="view === 'login' && loginHint" class="auth-hint">{{ loginHint }}</p>

                    <form
                        v-if="view === 'login'"
                        class="auth-form"
                        novalidate
                        @submit.prevent="handleLogin"
                    >
                        <Input
                            v-model="loginForm.username"
                            label="Email"
                            type="email"
                            placeholder="you@example.com"
                            name="username"
                            autocomplete="username"
                            :error="loginErrors.username"
                            reserve-error-line
                            @update:model-value="loginErrors.username = ''"
                            @blur="validateLoginField('username')"
                        >
                            <template #leftIcon>
                                <Mail aria-hidden="true" />
                            </template>
                        </Input>
                        <Input
                            v-model="loginForm.password"
                            label="密码"
                            :type="showPassword ? 'text' : 'password'"
                            name="password"
                            autocomplete="current-password"
                            :error="loginErrors.password"
                            reserve-error-line
                            @update:model-value="loginErrors.password = ''"
                            @blur="validateLoginField('password')"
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
                        <div class="auth-links">
                            <ButtonBase variant="ghost" @click="switchView('register')">
                                立即注册
                            </ButtonBase>
                            <ButtonBase variant="ghost" @click="switchView('forgot')">
                                忘记密码
                            </ButtonBase>
                        </div>
                    </form>

                    <form
                        v-else-if="view === 'register'"
                        class="auth-form"
                        novalidate
                        @submit.prevent="handleRegister"
                    >
                        <Input
                            v-model="registerForm.email"
                            label="Email"
                            type="email"
                            placeholder="you@example.com"
                            name="email"
                            autocomplete="email"
                            :error="registerErrors.email"
                            reserve-error-line
                            @update:model-value="registerErrors.email = ''"
                            @blur="validateRegisterField('email')"
                        >
                            <template #leftIcon>
                                <Mail aria-hidden="true" />
                            </template>
                        </Input>
                        <div class="auth-code">
                            <OTPInput
                                v-model="registerForm.code"
                                :length="6"
                                label="验证码"
                                :status="registerErrors.code ? 'error' : 'idle'"
                                :error-message="registerErrors.code"
                                @update:model-value="registerErrors.code = ''"
                                @focusout="validateRegisterField('code')"
                                @complete="validateRegisterField('code')"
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
                        <Input
                            v-model="registerForm.password"
                            label="密码"
                            :type="showPassword ? 'text' : 'password'"
                            name="password"
                            autocomplete="new-password"
                            :error="registerErrors.password"
                            reserve-error-line
                            @update:model-value="registerErrors.password = ''"
                            @blur="validateRegisterField('password')"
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
                        <ButtonBase
                            ref="registerButtonRef"
                            type="submit"
                            size="lg"
                            class="w-full"
                            :disabled="registerLoading"
                        >
                            {{ registerLoading ? '注册中…' : '注册' }}
                        </ButtonBase>
                        <ButtonBase variant="ghost" class="auth-switch" @click="switchView('login')">
                            已有账号？立即登录
                        </ButtonBase>
                    </form>

                    <form
                        v-else
                        class="auth-form"
                        novalidate
                        @submit.prevent="handleResetPassword"
                    >
                        <Input
                            v-model="forgotForm.email"
                            label="Email"
                            type="email"
                            placeholder="you@example.com"
                            name="resetEmail"
                            autocomplete="email"
                            :error="forgotErrors.email"
                            reserve-error-line
                            @update:model-value="forgotErrors.email = ''"
                            @blur="validateForgotField('email')"
                        >
                            <template #leftIcon>
                                <Mail aria-hidden="true" />
                            </template>
                        </Input>
                        <div class="auth-code">
                            <OTPInput
                                v-model="forgotForm.code"
                                :length="6"
                                label="验证码"
                                :status="forgotErrors.code ? 'error' : 'idle'"
                                :error-message="forgotErrors.code"
                                @update:model-value="forgotErrors.code = ''"
                                @focusout="validateForgotField('code')"
                                @complete="validateForgotField('code')"
                            />
                            <ButtonBase
                                variant="outline"
                                class="auth-code-button"
                                :disabled="sendResetCodeLoading || resetCodeCountdown > 0"
                                @click="handleSendResetCode"
                            >
                                {{ resetCodeCountdown > 0 ? `${resetCodeCountdown} 秒后重发` : '获取验证码' }}
                            </ButtonBase>
                        </div>
                        <Input
                            v-model="forgotForm.password"
                            label="新密码"
                            :type="showPassword ? 'text' : 'password'"
                            name="newPassword"
                            autocomplete="new-password"
                            :error="forgotErrors.password"
                            reserve-error-line
                            @update:model-value="forgotErrors.password = ''"
                            @blur="validateForgotField('password')"
                        >
                            <template #leftIcon>
                                <Lock aria-hidden="true" />
                            </template>
                            <template #rightIcon>
                                <button
                                    type="button"
                                    :aria-label="showPassword ? '隐藏新密码' : '显示新密码'"
                                    @mousedown.prevent
                                    @click="showPassword = !showPassword"
                                >
                                    <EyeOff v-if="showPassword" aria-hidden="true" />
                                    <Eye v-else aria-hidden="true" />
                                </button>
                            </template>
                        </Input>
                        <ButtonBase type="submit" size="lg" class="w-full" :disabled="resetLoading">
                            {{ resetLoading ? '重置中…' : '重置密码' }}
                        </ButtonBase>
                        <ButtonBase variant="ghost" class="auth-switch" @click="switchView('login')">
                            已有账号？立即登录
                        </ButtonBase>
                    </form>
                </template>
            </MorphingModal>
        </div>
    </Teleport>
</template>

<script setup>
import { inject, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { ButtonBase, confetti, Input, MorphingModal, OTPInput } from 'beui-vue'
import { Eye, EyeOff, Lock, LogIn, Mail, X } from 'lucide-vue-next'
import {
    sendWebResetPasswordCode, sendWebVerificationCode, webRegister, webResetPassword
} from '@/api/frontend/auth'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'

const frontendUserStore = useFrontendUserStore()
const creatorStore = useCreatorStore()
const showFrontendAuthToast = inject('showFrontendAuthToast')

const viewId = ref(null)
const registerButtonRef = ref(null)
const loginHint = ref('')
const showPassword = ref(false)
const loginLoading = ref(false)
const registerLoading = ref(false)
const resetLoading = ref(false)
const sendCodeLoading = ref(false)
const sendResetCodeLoading = ref(false)
const codeCountdown = ref(0)
const resetCodeCountdown = ref(0)
let countdownTimer
let resetCountdownTimer
let dialogSession = 0

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ email: '', code: '', password: '' })
const forgotForm = reactive({ email: '', code: '', password: '' })
const loginErrors = reactive({ username: '', password: '' })
const registerErrors = reactive({ email: '', code: '', password: '' })
const forgotErrors = reactive({ email: '', code: '', password: '' })

/**
 * 校验邮箱字段非空与格式，供登录和注册表单复用。
 */
function getEmailError(value) {
    const trimmed = String(value || '').trim()
    if (!trimmed) return '请输入邮箱'
    return emailPattern.test(trimmed) ? '' : '请输入正确的邮箱格式'
}

/**
 * 校验登录表单中的单个字段并同步错误提示。
 */
function validateLoginField(field) {
    if (field === 'username') {
        loginErrors.username = getEmailError(loginForm.username)
        return !loginErrors.username
    }
    loginErrors.password = loginForm.password ? '' : '请输入密码'
    return !loginErrors.password
}

/**
 * 校验注册表单中的单个字段并同步错误提示。
 */
function validateRegisterField(field) {
    if (field === 'email') {
        registerErrors.email = getEmailError(registerForm.email)
        return !registerErrors.email
    }
    if (field === 'code') {
        if (!registerForm.code) registerErrors.code = '请输入验证码'
        else if (!/^[0-9]{6}$/.test(registerForm.code)) registerErrors.code = '请输入 6 位数字验证码'
        else registerErrors.code = ''
        return !registerErrors.code
    }
    if (!registerForm.password) {
        registerErrors.password = '请输入密码'
    } else if (registerForm.password.length < 6 || registerForm.password.length > 20) {
        registerErrors.password = '密码长度在 6 到 20 个字符'
    } else {
        registerErrors.password = ''
    }
    return !registerErrors.password
}

/**
 * 校验忘记密码表单中的邮箱、验证码和新密码字段。
 */
function validateForgotField(field) {
    if (field === 'email') {
        forgotErrors.email = getEmailError(forgotForm.email)
        return !forgotErrors.email
    }
    if (field === 'code') {
        if (!forgotForm.code) forgotErrors.code = '请输入验证码'
        else if (!/^[0-9]{6}$/.test(forgotForm.code)) forgotErrors.code = '请输入 6 位数字验证码'
        else forgotErrors.code = ''
        return !forgotErrors.code
    }
    if (!forgotForm.password) {
        forgotErrors.password = '请输入新密码'
    } else if (forgotForm.password.length < 6 || forgotForm.password.length > 20) {
        forgotErrors.password = '密码长度在 6 到 20 个字符'
    } else {
        forgotErrors.password = ''
    }
    return !forgotErrors.password
}

watch(viewId, (view) => {
    if (view !== null) return

    dialogSession++
    clearInterval(countdownTimer)
    clearInterval(resetCountdownTimer)
    codeCountdown.value = 0
    resetCodeCountdown.value = 0
    showPassword.value = false
    Object.assign(loginForm, { username: '', password: '' })
    Object.assign(registerForm, { email: '', code: '', password: '' })
    Object.assign(forgotForm, { email: '', code: '', password: '' })
    Object.assign(loginErrors, { username: '', password: '' })
    Object.assign(registerErrors, { email: '', code: '', password: '' })
    Object.assign(forgotErrors, { email: '', code: '', password: '' })
})

onBeforeUnmount(() => {
    dialogSession++
    clearInterval(countdownTimer)
    clearInterval(resetCountdownTimer)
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

    const carriedEmail = view === 'forgot' && viewId.value === 'login' ? loginForm.username.trim() : ''
    if (viewId.value === 'login') {
        Object.assign(loginForm, { username: '', password: '' })
        Object.assign(loginErrors, { username: '', password: '' })
    }
    if (viewId.value === 'register') {
        Object.assign(registerForm, { email: '', code: '', password: '' })
        Object.assign(registerErrors, { email: '', code: '', password: '' })
    }
    if (viewId.value === 'forgot') {
        Object.assign(forgotForm, { email: '', code: '', password: '' })
        Object.assign(forgotErrors, { email: '', code: '', password: '' })
    }
    if (carriedEmail) {
        forgotForm.email = carriedEmail
    }
    showPassword.value = false
    viewId.value = view
}

/**
 * 验证并建立读者会话，成功后通知当前页面刷新登录相关状态。
 */
async function handleLogin() {
    if (loginLoading.value) return
    const valid = validateLoginField('username') & validateLoginField('password')
    if (!valid || viewId.value !== 'login') return
    const session = dialogSession
    loginLoading.value = true
    try {
        const res = await frontendUserStore.login(loginForm.username.trim(), loginForm.password)
        if (res.success && session === dialogSession) {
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
    if (!validateRegisterField('email') || viewId.value !== 'register') return
    const session = dialogSession
    sendCodeLoading.value = true
    try {
        const res = await sendWebVerificationCode(registerForm.email.trim())
        if (res.success && session === dialogSession) {
            showFrontendAuthToast('验证码已发送到您的邮箱')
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
 * 解析注册按钮中心点坐标，供注册成功时彩带动画作为发射起点。
 */
function getRegisterConfettiOrigin() {
    const el = registerButtonRef.value?.$el
    if (!(el instanceof Element)) return undefined
    const rect = el.getBoundingClientRect()
    if (!rect.width && !rect.height) return undefined
    return { x: rect.left + rect.width / 2, y: rect.top + rect.height / 2 }
}

/**
 * 提交注册信息，成功后触发彩带庆祝并返回登录视图填入已注册邮箱。
 */
async function handleRegister() {
    if (registerLoading.value) return
    const valid = validateRegisterField('email')
        & validateRegisterField('code')
        & validateRegisterField('password')
    if (!valid || viewId.value !== 'register') return
    const session = dialogSession
    registerLoading.value = true
    try {
        const email = registerForm.email.trim()
        const { code, password } = registerForm
        const res = await webRegister(email, code, password)
        if (res.success && session === dialogSession) {
            confetti({ origin: getRegisterConfettiOrigin() })
            showFrontendAuthToast('注册成功，请登录')
            switchView('login')
            loginForm.username = email
        }
    } catch {
        // 请求错误由 axios 统一展示。
    } finally {
        registerLoading.value = false
    }
}

/**
 * 向已注册邮箱发送忘记密码验证码，发送成功后在当前会话内限制重复点击频率。
 */
async function handleSendResetCode() {
    if (sendResetCodeLoading.value || resetCodeCountdown.value > 0) return
    if (!validateForgotField('email') || viewId.value !== 'forgot') return
    const session = dialogSession
    sendResetCodeLoading.value = true
    try {
        const res = await sendWebResetPasswordCode(forgotForm.email.trim())
        if (res.success && session === dialogSession) {
            showFrontendAuthToast('验证码已发送到您的邮箱')
            resetCodeCountdown.value = 60
            clearInterval(resetCountdownTimer)
            resetCountdownTimer = setInterval(() => {
                resetCodeCountdown.value--
                if (!resetCodeCountdown.value) clearInterval(resetCountdownTimer)
            }, 1000)
        }
    } catch {
        // 请求错误由 axios 统一展示。
    } finally {
        sendResetCodeLoading.value = false
    }
}

/**
 * 校验邮箱、验证码与新密码并重置登录密码，成功后返回登录视图并回填邮箱。
 */
async function handleResetPassword() {
    if (resetLoading.value) return
    const valid = validateForgotField('email')
        & validateForgotField('code')
        & validateForgotField('password')
    if (!valid || viewId.value !== 'forgot') return
    const session = dialogSession
    resetLoading.value = true
    try {
        const email = forgotForm.email.trim()
        const { code, password } = forgotForm
        const res = await webResetPassword(email, code, password)
        if (res.success && session === dialogSession) {
            showFrontendAuthToast('密码重置成功，请登录')
            switchView('login')
            loginForm.username = email
        }
    } catch {
        // 请求错误由 axios 统一展示。
    } finally {
        resetLoading.value = false
    }
}

defineExpose({ open })
</script>

<style scoped>
.frontend-auth-overlay :deep(.be-mm-backdrop) {
    background: var(--beui-modal-backdrop);
    -webkit-backdrop-filter: none;
    backdrop-filter: none;
}

.frontend-auth-overlay :deep(.be-mm-bottom) {
    padding-bottom: clamp(0px, calc(35dvh - 8rem), 10rem);
}

.frontend-auth-overlay :deep(.frontend-auth-panel) {
    max-width: 26rem;
    max-height: 100%;
    overflow-x: hidden;
    overflow-y: auto;
    overscroll-behavior: contain;
    scrollbar-width: none;
    -ms-overflow-style: none;
    background: var(--beui-auth-panel);
    border-color: var(--beui-border-strong);
}

.frontend-auth-overlay :deep(.frontend-auth-panel::-webkit-scrollbar) {
    display: none;
}

:global(.dark .frontend-auth-overlay .frontend-auth-panel) {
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

.auth-links {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
}

.auth-switch {
    justify-self: center;
}
</style>
