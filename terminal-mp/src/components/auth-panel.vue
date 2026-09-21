<template>
  <view class="page-shell auth-page">
    <AppHeader :variant="authOrigin === 'article' ? 'page' : 'tab'" :title="mode === 'login' ? '登录' : '注册'" />

    <view class="auth-content">
      <view class="auth-brand-mark"><text decode>></text><text>_</text></view>
      <text class="auth-kicker">TERMINAL NOTES / ACCOUNT</text>
      <text class="auth-title">{{ mode === 'login' ? '欢迎回来。' : '创建一个账号。' }}</text>
      <text class="auth-subtitle">{{ mode === 'login' ? '登录后参与评论、回复、点赞与收藏。' : '用邮箱注册，保存你的阅读与互动记录。' }}</text>

      <view class="mode-switch" :class="{ 'is-register': mode === 'register' }">
        <view class="mode-indicator"></view>
        <button class="mode-button" :class="{ active: mode === 'login' }" type="button" @click="switchMode('login')">登录</button>
        <button class="mode-button" :class="{ active: mode === 'register' }" type="button" @click="switchMode('register')">注册</button>
      </view>

      <view v-if="mode === 'login'" class="form-section login-panel">
        <label class="field">
          <text class="field-label">邮箱</text>
          <input v-model.trim="loginForm.email" class="text-input" type="text" placeholder="输入邮箱地址" confirm-type="next" />
        </label>

        <label class="field">
          <text class="field-label">密码</text>
          <view class="password-wrap">
            <input v-model="loginForm.password" class="text-input password-input" :password="!showLoginPassword" placeholder="输入登录密码" confirm-type="done" @confirm="submitLogin" />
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
          <input v-model.trim="registerForm.email" class="text-input" type="text" placeholder="输入邮箱地址" confirm-type="next" />
        </label>

        <label class="field">
          <text class="field-label">邮箱验证码</text>
          <view class="code-row">
            <input v-model.trim="registerForm.code" class="text-input code-input" type="number" maxlength="6" placeholder="输入 6 位验证码" />
            <button class="secondary-button code-button" type="button" :disabled="codeCountdown > 0 || codeLoading" :loading="codeLoading" @click="sendCode">
              {{ codeCountdown > 0 ? `${codeCountdown}s 后重发` : '获取验证码' }}
            </button>
          </view>
        </label>

        <label class="field">
          <text class="field-label">密码</text>
          <view class="password-wrap">
            <input v-model="registerForm.password" class="text-input password-input" :password="!showRegisterPassword" placeholder="设置 6-32 位密码" confirm-type="done" />
            <button class="password-toggle" type="button" :aria-label="showRegisterPassword ? '隐藏密码' : '显示密码'"
              @click.stop="showRegisterPassword = !showRegisterPassword">
              <view class="password-eye"></view>
              <view v-if="!showRegisterPassword" class="password-eye-slash"></view>
            </button>
          </view>
        </label>

        <checkbox-group class="agreement-row" @change="onAgreementChange">
          <label class="agreement-label">
            <checkbox value="agree" :checked="agreed" color="#0b9b6d" />
            <text>我已阅读并同意</text>
            <text class="legal-link" @click.stop="openLegal('agreement')">用户协议</text>
            <text>与</text>
            <text class="legal-link" @click.stop="openLegal('privacy')">隐私政策</text>
          </label>
        </checkbox-group>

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

const authStore = useAuthStore()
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

function isValidEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
}

function switchMode(nextMode) {
  mode.value = nextMode
  agreed.value = false
  showLoginPassword.value = false
  showRegisterPassword.value = false
}

function onAgreementChange(event) {
  agreed.value = event.detail.value.includes('agree')
}

function openLegal(tab) {
  legalTab.value = tab
  legalVisible.value = true
}

function showMessage(title) {
  uni.showToast({ title, icon: 'none', duration: 2000 })
}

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

function startCountdown() {
  clearCountdown()
  codeCountdown.value = 60
  countdownTimer = setInterval(() => {
    codeCountdown.value -= 1
    if (codeCountdown.value <= 0) clearCountdown()
  }, 1000)
}

function clearCountdown() {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
  codeCountdown.value = 0
}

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

<style scoped>
.auth-content {
  padding: 64rpx 40rpx 72rpx;
}

.auth-brand-mark {
  width: 76rpx;
  height: 76rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rpx;
  border-radius: 14rpx;
  background: #17201c;
  color: #74e0b7;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 30rpx;
  font-weight: 700;
}

.auth-kicker {
  display: block;
  margin-top: 34rpx;
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
}

.auth-title {
  display: block;
  margin-top: 18rpx;
  color: #17201c;
  font-size: 48rpx;
  font-weight: 750;
  line-height: 1.3;
}

.auth-subtitle {
  display: block;
  margin-top: 14rpx;
  color: #4f5b55;
  font-size: 24rpx;
  line-height: 1.7;
}

.mode-switch {
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0;
  margin-top: 42rpx;
  padding: 6rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 12rpx;
  background: #eef2ee;
  box-sizing: border-box;
}

.mode-indicator {
  position: absolute;
  z-index: 0;
  top: 6rpx;
  left: 6rpx;
  width: calc(50% - 6rpx);
  height: 70rpx;
  border-radius: 8rpx;
  background: #ffffff;
  box-shadow: 0 4rpx 14rpx rgba(23, 32, 28, 0.06);
  pointer-events: none;
  transform: translateX(0);
  transition: transform 0.28s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.mode-switch.is-register .mode-indicator {
  transform: translateX(100%);
}

.mode-button {
  width: 100%;
  min-width: 0;
  height: 70rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0;
  padding: 0;
  border: none;
  border-radius: 8rpx;
  background: transparent;
  color: #7f8984;
  font-size: 25rpx;
  line-height: 1;
  box-sizing: border-box;
  position: relative;
  z-index: 1;
  transition: color 0.2s ease;
}

.mode-button.active {
  background: transparent;
  color: #087451;
  font-weight: 700;
}

.login-panel {
  animation: auth-panel-in-left 0.22s ease both;
}

.register-panel {
  animation: auth-panel-in-right 0.22s ease both;
}

@keyframes auth-panel-in-left {
  from {
    opacity: 0;
    transform: translateX(-48rpx);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes auth-panel-in-right {
  from {
    opacity: 0;
    transform: translateX(48rpx);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.form-section {
  margin-top: 40rpx;
}

.field {
  display: block;
  margin-bottom: 28rpx;
}

.field-label {
  display: block;
  margin-bottom: 12rpx;
  color: #17201c;
  font-size: 23rpx;
  font-weight: 650;
}

.text-input {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 10rpx;
  background: #ffffff;
  color: #17201c;
  font-size: 26rpx;
}

.text-input:focus {
  border-color: #0b9b6d;
}

.password-wrap,
.code-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.password-wrap .text-input {
  flex: 1;
  min-width: 0;
}

.password-input {
  padding-right: 20rpx;
}

.password-toggle {
  position: relative;
  width: 88rpx;
  height: 88rpx;
  min-width: 44px;
  min-height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 88rpx;
  margin: 0;
  padding: 0;
  border: 0;
  border-radius: 8rpx;
  background: transparent;
  color: #087451;
}

.password-toggle:active {
  background: #e6f6ef;
}

.password-eye {
  position: relative;
  width: 40rpx;
  height: 26rpx;
  border: 3rpx solid currentColor;
  border-radius: 50% / 70%;
}

.password-eye::after {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: currentColor;
  content: '';
  transform: translate(-50%, -50%);
}

.password-eye-slash {
  position: absolute;
  width: 52rpx;
  height: 4rpx;
  border-top: 4rpx solid #ffffff;
  background: currentColor;
  transform: rotate(-45deg);
}

.code-input {
  flex: 1;
  min-width: 0;
}

.primary-button,
.secondary-button {
  height: 88rpx;
  padding: 0 26rpx;
  border-radius: 10rpx;
  font-size: 26rpx;
  line-height: 88rpx;
}

.primary-button {
  margin-top: 8rpx;
  background: #0b9b6d;
  color: #ffffff;
  font-weight: 700;
}

.primary-button:active {
  background: #087451;
}

.secondary-button {
  border: 1rpx solid #dfe4e0;
  background: #ffffff;
  color: #087451;
}

.secondary-button[disabled] {
  color: #a5ada8;
  background: #eef2ee;
}

.code-button {
  width: 220rpx;
  flex: 0 0 auto;
  padding: 0 8rpx;
  font-size: 21rpx;
  white-space: nowrap;
}

.agreement-row {
  margin: 4rpx 0 28rpx;
}

.agreement-label {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5rpx;
  color: #7f8984;
  font-size: 21rpx;
  line-height: 1.6;
}

.agreement-label checkbox {
  transform: scale(0.78);
  margin-right: -4rpx;
}

.legal-link,
.action-link {
  color: #087451;
  font-weight: 650;
}

.mode-hint {
  display: flex;
  justify-content: center;
  gap: 8rpx;
  margin-top: 28rpx;
  color: #7f8984;
  font-size: 22rpx;
}

.auth-note {
  margin-top: 48rpx;
  padding-top: 26rpx;
  border-top: 1rpx solid #dfe4e0;
  color: #9ba49f;
  font-size: 20rpx;
  line-height: 1.7;
  text-align: center;
}
</style>
