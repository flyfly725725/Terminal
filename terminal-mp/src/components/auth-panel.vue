<template>
    <view class="page-shell auth-page" :class="themeStore.themeClass">
        <AppHeader
                :back-url="backUrl"
                :variant="authOrigin === 'article' ? 'page' : 'tab'"
                :title="mode === 'login' ? '登录' : '注册'"
        />

        <view class="auth-content">
            <view class="auth-brand-mark"><text>{{ '>' }}</text><text class="brand-cursor">_</text></view>
            <text class="auth-kicker">TERMINAL NOTES / ACCOUNT</text>
            <text class="auth-title">{{ mode === 'login' ? '欢迎回来。' : '创建一个账号。' }}</text>
            <text class="auth-subtitle">{{ mode === 'login' ? '登录后参与评论、回复、点赞与收藏。' : '用邮箱注册，保存你的阅读与互动记录。' }}</text>

            <view class="mode-switch" :class="{ 'is-register': mode === 'register' }">
                <view class="mode-indicator"></view>
                <button
                        class="mode-button"
                        :class="{ active: mode === 'login' }"
                        type="button"
                        @click="switchMode('login')"
                >登录</button>
                <button
                        class="mode-button"
                        :class="{ active: mode === 'register' }"
                        type="button"
                        @click="switchMode('register')"
                >注册</button>
            </view>

            <view v-if="mode === 'login'" class="form-section login-panel">
                <label class="field">
                    <text class="field-label">邮箱</text>
                    <input
                            placeholder-style="color: var(--beui-muted-foreground)"
                            v-model.trim="loginForm.email"
                            class="text-input"
                            type="text"
                            placeholder="输入邮箱地址"
                            confirm-type="next"
                    />
                </label>

                <label class="field">
                    <text class="field-label">密码</text>
                    <view class="password-wrap">
                        <input
                                placeholder-style="color: var(--beui-muted-foreground)"
                                v-model="loginForm.password"
                                class="text-input password-input"
                                :password="!showLoginPassword"
                                placeholder="输入登录密码"
                                confirm-type="done"
                                @confirm="submitLogin"
                        />
                        <button class="password-toggle" type="button" :aria-label="showLoginPassword ? '隐藏密码' : '显示密码'"
                            @click.stop="showLoginPassword = !showLoginPassword">
                            <view class="password-eye"></view>
                            <view v-if="!showLoginPassword" class="password-eye-slash"></view>
                        </button>
                    </view>
                </label>

                <button class="primary-button" type="button" :loading="loginLoading" @click="submitLogin">登录</button>
                <view class="mode-hint">
                    <text>还没有账号？</text>
                    <text class="action-link" @click="switchMode('register')">立即注册</text>
                </view>
            </view>

            <view v-else class="form-section register-panel">
                <label class="field">
                    <text class="field-label">邮箱</text>
                    <input
                            placeholder-style="color: var(--beui-muted-foreground)"
                            v-model.trim="registerForm.email"
                            class="text-input"
                            type="text"
                            placeholder="输入邮箱地址"
                            confirm-type="next"
                    />
                </label>

                <label class="field">
                    <text class="field-label">邮箱验证码</text>
                    <view class="code-row">
                        <input
                                placeholder-style="color: var(--beui-muted-foreground)"
                                v-model.trim="registerForm.code"
                                class="text-input code-input"
                                type="number"
                                maxlength="6"
                                placeholder="输入 6 位验证码"
                        />
                        <button
                                class="secondary-button code-button"
                                type="button"
                                :disabled="codeCountdown > 0 || codeLoading"
                                :loading="codeLoading"
                                @click="sendCode"
                        >
                            {{ codeCountdown > 0 ? `${codeCountdown}s 后重发` : '获取验证码' }}
                        </button>
                    </view>
                </label>

                <label class="field">
                    <text class="field-label">密码</text>
                    <view class="password-wrap">
                        <input
                                placeholder-style="color: var(--beui-muted-foreground)"
                                v-model="registerForm.password"
                                class="text-input password-input"
                                :password="!showRegisterPassword"
                                placeholder="设置 6-32 位密码"
                                confirm-type="done"
                        />
                        <button class="password-toggle" type="button" :aria-label="showRegisterPassword ? '隐藏密码' : '显示密码'"
                            @click.stop="showRegisterPassword = !showRegisterPassword">
                            <view class="password-eye"></view>
                            <view v-if="!showRegisterPassword" class="password-eye-slash"></view>
                        </button>
                    </view>
                </label>

                <view class="agreement-row">
                    <button class="agreement-toggle" :class="{ checked: agreed }" role="checkbox"
                        :aria-checked="agreed" aria-label="同意用户协议与隐私政策"
                        @click="onAgreementChange({ detail: { value: agreed ? [] : ['agree'] } })">
                        <view class="agreement-box"><text v-if="agreed">✓</text></view>
                    </button>
                    <view class="agreement-copy">
                        <text>我已阅读并同意</text>
                        <text class="legal-link" @click.stop="openLegal('agreement')">用户协议</text>
                        <text>与</text>
                        <text class="legal-link" @click.stop="openLegal('privacy')">隐私政策</text>
                    </view>
                </view>

                <button class="primary-button" type="button" :loading="registerLoading" @click="submitRegister">同意并注册</button>
                <view class="mode-hint">
                    <text>已经有账号？</text>
                    <text class="action-link" @click="switchMode('login')">立即登录</text>
                </view>
            </view>

            <view class="auth-note">
                <text>公开文章可以直接阅读，账号功能只用于互动和管理个人资料。</text>
            </view>
        </view>

        <LegalModal
            :visible="legalVisible"
            :initial-tab="legalTab"
            @update:visible="legalVisible = $event"
        />
    </view>
</template>

<script setup>
import { computed, onUnmounted, reactive, ref, watch } from 'vue'
import AppHeader from '@/components/AppHeader.vue'
import LegalModal from '@/components/LegalModal.vue'
import { sendVerificationCode } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'

const authStore = useAuthStore()
const themeStore = useThemeStore()
const props = defineProps({
    embedded: { type: Boolean, default: false },
    origin: { type: String, default: '' },
    backUrl: { type: String, default: '' },
    initialMode: { type: String, default: 'login' }
})
const emit = defineEmits(['success'])
const mode = ref(props.initialMode === 'register' ? 'register' : 'login')
const authOrigin = ref(props.origin || (props.embedded ? 'my' : 'about'))
const returnTab = ref(props.backUrl || '/pages/index/index')
const loginLoading = ref(false)
const registerLoading = ref(false)
const codeLoading = ref(false)
const codeCountdown = ref(0)
const agreed = ref(false)
const showLoginPassword = ref(false)
const showRegisterPassword = ref(false)
const legalVisible = ref(false)
const legalTab = ref('agreement')
const loginForm = reactive({ email: '', password: '' })
const registerForm = reactive({ email: '', code: '', password: '' })
let countdownTimer = null
const backUrl = computed(() => authOrigin.value === 'my' ? returnTab.value : '/pages/about/index')
const successUrl = computed(() => authOrigin.value === 'my' ? '/pages/profile/index' : '/pages/about/index')

watch(() => props.initialMode, (value) => {
    if (value === 'login' || value === 'register') mode.value = value
})

watch(() => props.origin, (value) => {
    if (value) authOrigin.value = value
})

watch(() => props.backUrl, (value) => {
    if (value) returnTab.value = value
})

/**
 * 校验账号邮箱格式，供登录、注册和验证码发送共用。
 */
function isValidEmail(email) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
}

/**
 * 切换登录注册表单，并重置协议勾选和密码可见状态。
 */
function switchMode(nextMode) {
    mode.value = nextMode
    agreed.value = false
    showLoginPassword.value = false
    showRegisterPassword.value = false
}

/**
 * 同步用户对注册协议的勾选结果，供提交前校验使用。
 */
function onAgreementChange(event) {
    agreed.value = event.detail.value.includes('agree')
}

/**
 * 打开对应协议内容，供注册前阅读。
 */
function openLegal(tab) {
    legalTab.value = tab
    legalVisible.value = true
}

/**
 * 通过统一轻提示展示表单校验和认证操作结果。
 */
function showMessage(title) {
    uni.showToast({ title, icon: 'none', duration: 2000 })
}

/**
 * 校验邮箱密码后登录，并沿用当前来源的返回流程。
 */
async function submitLogin() {
    if (!isValidEmail(loginForm.email)) {
        showMessage('请输入正确的邮箱')
        return
    }
    if (!loginForm.password) {
        showMessage('请输入密码')
        return
    }

    loginLoading.value = true
    try {
        const res = await authStore.loginWithEmail(loginForm.email, loginForm.password)
        if (res.success) {
            showMessage('登录成功')
            if (props.embedded) {
                goBackAfterAuth()
            } else {
                setTimeout(goBackAfterAuth, 350)
            }
        }
    } catch (error) {
        console.error('登录失败:', error)
    } finally {
        loginLoading.value = false
    }
}

/**
 * 向注册邮箱发送验证码，成功后启动重发倒计时。
 */
async function sendCode() {
    if (!isValidEmail(registerForm.email)) {
        showMessage('请输入正确的邮箱')
        return
    }

    codeLoading.value = true
    try {
        const res = await sendVerificationCode(registerForm.email)
        if (res.success) {
            showMessage('验证码已发送到你的邮箱')
            startCountdown()
        }
    } catch (error) {
        console.error('发送验证码失败:', error)
    } finally {
        codeLoading.value = false
    }
}

/**
 * 校验邮箱、验证码、密码与协议同意状态，注册成功后回填登录邮箱。
 */
async function submitRegister() {
    if (!isValidEmail(registerForm.email)) {
        showMessage('请输入正确的邮箱')
        return
    }
    if (!/^\d{6}$/.test(registerForm.code)) {
        showMessage('请输入 6 位邮箱验证码')
        return
    }
    if (registerForm.password.length < 6 || registerForm.password.length > 32) {
        showMessage('密码长度应为 6-32 位')
        return
    }
    if (!agreed.value) {
        showMessage('请先阅读并同意用户协议与隐私政策')
        return
    }

    registerLoading.value = true
    try {
        const res = await authStore.registerWithEmail(registerForm.email, registerForm.code, registerForm.password)
        if (res.success) {
            showMessage('注册成功，请登录')
            loginForm.email = registerForm.email
            registerForm.code = ''
            registerForm.password = ''
            agreed.value = false
            switchMode('login')
            clearCountdown()
        }
    } catch (error) {
        console.error('注册失败:', error)
    } finally {
        registerLoading.value = false
    }
}

/**
 * 限制注册验证码重发频率，按秒更新剩余等待时间。
 */
function startCountdown() {
    clearCountdown()
    codeCountdown.value = 60
    countdownTimer = setInterval(() => {
        codeCountdown.value -= 1
        if (codeCountdown.value <= 0) clearCountdown()
    }, 1000)
}

/**
 * 清理验证码倒计时，避免切换或卸载后残留定时任务。
 */
function clearCountdown() {
    if (countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
    }
    codeCountdown.value = 0
}

/**
 * 根据嵌入方式和登录来源恢复原有页面或通知父页面。
 */
function goBackAfterAuth() {
    if (props.embedded) {
        emit('success', { email: loginForm.email })
        return
    }

    if (authOrigin.value === 'article') {
        uni.navigateBack()
        return
    }

    uni.switchTab({ url: successUrl.value })
}

onUnmounted(clearCountdown)
</script>

<style lang="scss" scoped>
.auth-content {
    max-width: 880rpx;
    margin: 0 auto;
    padding: 48rpx 32rpx 72rpx;
}
.auth-brand-mark {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 2rpx;
    width: 64rpx;
    height: 64rpx;
    border-radius: 12rpx;
    background: #17201c;
    color: #74e0b7;
    font-family: "SF Mono", Consolas, monospace;
    font-size: 29rpx;
    font-weight: 700;
}
.brand-cursor {
    animation: cursor-blink 1.2s steps(1) infinite;
}
.auth-kicker {
    display: block;
    margin-top: 28rpx;
    color: var(--beui-muted-foreground);
    font-size: 20rpx;
    letter-spacing: 1rpx;
}
.auth-title {
    display: block;
    margin-top: 16rpx;
    color: var(--beui-foreground);
    font-size: 48rpx;
    font-weight: 600;
    line-height: 1.3;
}
.auth-subtitle {
    display: block;
    margin-top: 14rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
    line-height: 1.7;
}
.mode-switch {
    position: relative;
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    margin-top: 36rpx;
    padding: 6rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
}
.mode-indicator {
    position: absolute;
    top: 6rpx;
    bottom: 6rpx;
    left: 6rpx;
    width: calc(50% - 6rpx);
    border-radius: 9999rpx;
    background: var(--beui-primary);
    pointer-events: none;
    transition: transform 0.22s ease;
}
.mode-switch.is-register .mode-indicator {
    transform: translateX(100%);
}
.mode-button {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    min-width: 44px;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 0;
    border-radius: 9999rpx;
    background: transparent;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
    line-height: 1.4;
}
.mode-button.active {
    color: var(--beui-primary-foreground);
    font-weight: 600;
}
.login-panel, .register-panel {
    animation: auth-panel-in 0.18s ease both;
}
.form-section {
    margin-top: 36rpx;
}
.field {
    display: block;
    margin-bottom: 28rpx;
}
.field-label {
    display: block;
    margin-bottom: 12rpx;
    color: var(--beui-foreground);
    font-size: 24rpx;
    font-weight: 600;
}
.text-input {
    width: 100%;
    height: 88rpx;
    min-height: 44px;
    padding: 0 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-foreground);
    font-size: 26rpx;
}
.text-input:focus {
    border-color: var(--beui-input-focus);
}
.password-wrap, .code-row {
    display: flex;
    align-items: center;
    gap: 12rpx;
}
.password-wrap {
    gap: 0;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
}
.password-wrap:focus-within {
    border-color: var(--beui-input-focus);
}
.password-wrap .text-input {
    flex: 1;
    min-width: 0;
    border: 0;
    background: transparent;
}
.password-input {
    padding-right: 12rpx;
}
.password-toggle {
    position: relative;
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 0;
    border-radius: 9999rpx;
    background: transparent;
    color: var(--beui-muted-foreground);
}
.password-toggle:active {
    color: var(--beui-foreground);
}
.password-eye {
    position: relative;
    width: 40rpx;
    height: 26rpx;
    border: 3rpx solid currentColor;
    border-radius: 50% / 70%;
}
.password-eye::after {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    width: 14rpx;
    height: 14rpx;
    border-radius: 50%;
    background: currentColor;
    transform: translate(-50%, -50%);
}
.password-eye-slash {
    position: absolute;
    width: 52rpx;
    height: 4rpx;
    border-top: 4rpx solid var(--beui-card);
    background: currentColor;
    transform: rotate(-45deg);
}
.code-input {
    flex: 1;
    min-width: 0;
}
.primary-button, .secondary-button {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 16rpx 26rpx;
    border-radius: 9999rpx;
    font-size: 26rpx;
    line-height: 1.4;
}
.primary-button {
    width: 100%;
    min-height: max(92rpx, 44px);
    margin-top: 8rpx;
    border: 1rpx solid var(--beui-primary-border);
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
    font-weight: 600;
}
.primary-button:active {
    opacity: 0.8;
}
.secondary-button {
    border: 1rpx solid var(--beui-border-strong);
    background: var(--beui-background);
    color: var(--beui-foreground);
}
.secondary-button[disabled] {
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
}
.code-button {
    width: 220rpx;
    flex: 0 0 auto;
    padding: 0 8rpx;
    font-size: 22rpx;
    white-space: nowrap;
    font-variant-numeric: tabular-nums;
}
.agreement-row {
    display: flex;
    align-items: flex-start;
    margin: 4rpx 0 28rpx;
}
.agreement-toggle {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 0;
    border-radius: 9999rpx;
    background: transparent;
    color: var(--beui-muted-foreground);
}
.agreement-box {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 36rpx;
    height: 36rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 10rpx;
    background: var(--beui-card);
    font-size: 26rpx;
}
.agreement-toggle.checked .agreement-box {
    border-color: var(--beui-primary);
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
}
.agreement-copy {
    display: flex;
    flex: 1;
    flex-wrap: wrap;
    align-items: center;
    gap: 0 6rpx;
    min-width: 0;
    min-height: 44px;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    line-height: 1.6;
}
.legal-link, .action-link {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 44px;
    min-height: 44px;
    color: var(--beui-accent-text);
    font-weight: 600;
}
.mode-hint {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8rpx;
    margin-top: 24rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.auth-note {
    margin-top: 36rpx;
    padding-top: 24rpx;
    border-top: 1rpx solid var(--beui-border);
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    line-height: 1.7;
    text-align: center;
}
@keyframes auth-panel-in {
    from {
        opacity: 0;
        transform: translateY(8rpx);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}
@keyframes cursor-blink {
    0%, 48% {
        opacity: 1;
    }
    49%, 100% {
        opacity: 0.16;
    }
}
@media (prefers-reduced-motion: reduce) {
    .brand-cursor, .login-panel, .register-panel {
        animation: none;
    }
    .mode-indicator {
        transition: none;
    }
}
</style>
