<template>
  <view class="page-shell profile-page">
    <AppHeader v-if="isProfileVisible" variant="tab" title="我的" />

    <view v-if="loading" class="loading-state">
      <view class="loading-spinner"></view>
      <text class="loading-label">正在读取个人资料</text>
    </view>

    <view v-else-if="isProfileVisible" class="profile-content">
      <view class="profile-intro">
        <text class="eyebrow">ACCOUNT / PROFILE</text>
        <text class="profile-title">把资料整理成你喜欢的样子。</text>
        <text class="profile-subtitle">这些信息会用于评论、回复以及个人中心展示。</text>
      </view>

      <view class="profile-card">
        <view class="avatar-section">
          <view class="avatar-wrap" @click="chooseAvatar">
            <image :src="displayAvatar" class="avatar" mode="aspectFill" />
            <view v-if="avatarUploading" class="avatar-loading">上传中</view>
            <view v-else class="avatar-edit">更换</view>
          </view>
          <view class="avatar-copy">
            <text class="avatar-name">{{ form.nickName || '未设置昵称' }}</text>
            <text class="avatar-email">{{ form.email }}</text>
            <text class="avatar-tip"></text>
          </view>
        </view>

        <view class="form-section">
          <label class="field">
            <text class="field-label">昵称</text>
            <input v-model.trim="form.nickName" class="text-input" type="text" maxlength="20" placeholder="请输入 2-20 个字符的昵称" />
          </label>

          <label class="field">
            <text class="field-label">邮箱</text>
            <input v-model.trim="form.email" class="text-input" type="text" placeholder="请输入邮箱地址" />
          </label>

          <label v-if="emailChanged" class="field">
            <text class="field-label">新邮箱验证码</text>
            <view class="code-row">
              <input v-model.trim="form.emailCode" class="text-input code-input" type="number" maxlength="6" placeholder="输入 6 位验证码" />
              <button class="secondary-button code-button" type="button" :disabled="emailCodeCountdown > 0 || emailCodeLoading" :loading="emailCodeLoading" @click="sendEmailCode">
                {{ emailCodeCountdown > 0 ? `${emailCodeCountdown}s 后重发` : '获取验证码' }}
              </button>
            </view>
          </label>

          <view class="field">
            <text class="field-label">性别</text>
            <picker mode="selector" :range="genderOptions" :value="genderIndex" @change="onGenderChange">
              <view class="picker-input">
                <text>{{ form.gender || '请选择性别' }}</text>
                <text class="picker-arrow">⌄</text>
              </view>
            </picker>
          </view>

          <label class="field">
            <text class="field-label">职业</text>
            <input v-model.trim="form.occupation" class="text-input" type="text" maxlength="40" placeholder="例如：后端开发工程师" />
          </label>

          <label class="field">
            <text class="field-label">个人简介</text>
            <textarea v-model.trim="form.remark" class="textarea-input" maxlength="160" placeholder="写一句介绍自己的话" />
            <text class="word-count">{{ form.remark.length }}/160</text>
          </label>

          <button class="primary-button" type="button" :loading="saving" @click="saveProfile">保存资料</button>
        </view>
      </view>

      <view class="action-list">
        <view class="action-item" @click="passwordVisible = true">
          <view>
            <text class="action-title">修改密码</text>
            <text class="action-desc">使用原密码验证后设置新密码</text>
          </view>
          <text class="action-arrow">→</text>
        </view>
        <view class="action-item" @click="openLegal('privacy')">
          <view>
            <text class="action-title">隐私政策</text>
            <text class="action-desc">查看信息处理方式与用户权利</text>
          </view>
          <text class="action-arrow">→</text>
        </view>
      </view>

      <button class="logout-button" type="button" @click="confirmLogout">退出登录</button>
    </view>

    <AuthPanel
      v-else
      embedded
      origin="my"
      :back-url="getPreviousTab()"
      @success="handleEmbeddedAuthSuccess"
    />

    <view v-if="isProfileVisible && passwordVisible" class="dialog-mask" @click.self="passwordVisible = false">
      <view class="password-dialog" @click.stop>
        <view class="dialog-header">
          <view>
            <text class="dialog-title">修改密码</text>
            <text class="dialog-subtitle">设置后请使用新密码登录</text>
          </view>
          <button class="dialog-close" type="button" aria-label="关闭" @click="passwordVisible = false">×</button>
        </view>

        <label class="field">
          <text class="field-label">原密码</text>
          <view class="password-wrap">
            <input v-model="passwordForm.oldPassword" class="text-input password-input" :password="!passwordVisibility.old" placeholder="输入原密码" />
            <text class="password-toggle" @click="passwordVisibility.old = !passwordVisibility.old">{{ passwordVisibility.old ? '隐藏' : '显示' }}</text>
          </view>
        </label>
        <label class="field">
          <text class="field-label">新密码</text>
          <view class="password-wrap">
            <input v-model="passwordForm.newPassword" class="text-input password-input" :password="!passwordVisibility.next" placeholder="设置 6-20 位新密码" />
            <text class="password-toggle" @click="passwordVisibility.next = !passwordVisibility.next">{{ passwordVisibility.next ? '隐藏' : '显示' }}</text>
          </view>
        </label>
        <label class="field">
          <text class="field-label">确认新密码</text>
          <view class="password-wrap">
            <input v-model="passwordForm.confirmPassword" class="text-input password-input" :password="!passwordVisibility.confirm" placeholder="再次输入新密码" />
            <text class="password-toggle" @click="passwordVisibility.confirm = !passwordVisibility.confirm">{{ passwordVisibility.confirm ? '隐藏' : '显示' }}</text>
          </view>
        </label>

        <button class="primary-button" type="button" :loading="passwordSaving" @click="savePassword">确认修改</button>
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
import { computed, reactive, ref } from 'vue'
import { onShow, onUnload } from '@dcloudio/uni-app'
import AppHeader from '@/components/AppHeader.vue'
import LegalModal from '@/components/LegalModal.vue'
import AuthPanel from '@/components/auth-panel.vue'
import {
  sendEmailChangeCode,
  updatePassword,
  uploadAvatar
} from '@/api/auth'
import { useAuthStore } from '@/stores/auth'
import { getPreviousTab, trackTab } from '@/utils/tab'

const authStore = useAuthStore()
const saving = ref(false)
const avatarUploading = ref(false)
const emailCodeLoading = ref(false)
const emailCodeCountdown = ref(0)
const passwordVisible = ref(false)
const passwordSaving = ref(false)
const legalVisible = ref(false)
const legalTab = ref('privacy')
const originalEmail = ref('')
const genderOptions = ['未知', '男', '女', '其他']
const form = reactive({
  nickName: '',
  email: '',
  emailCode: '',
  avatar: '',
  gender: '未知',
  occupation: '',
  remark: ''
})
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const passwordVisibility = reactive({ old: false, next: false, confirm: false })
let emailCodeTimer = null

const displayAvatar = computed(() => form.avatar || '/static/images/default-avatar.png')
const emailChanged = computed(() => form.email !== originalEmail.value)
const genderIndex = computed(() => Math.max(genderOptions.indexOf(form.gender), 0))
const loading = ref(Boolean(uni.getStorageSync('token') && !authStore.userInfo.email))
const isProfileVisible = ref(Boolean(uni.getStorageSync('token') && authStore.userInfo.email))

function resetTransientPanels() {
  passwordVisible.value = false
  legalVisible.value = false
}

onShow(() => {
  resetTransientPanels()
  trackTab('/pages/profile/index')
  if (uni.getStorageSync('token')) {
    isProfileVisible.value = Boolean(authStore.userInfo.email)
    loadUserInfo()
  } else {
    isProfileVisible.value = false
    loading.value = false
  }
})

async function loadUserInfo() {
  if (!uni.getStorageSync('token')) {
    loading.value = false
    return
  }

  if (!authStore.userInfo.email) loading.value = true
  await authStore.fetchUserInfo()
  if (!authStore.userInfo.email) {
    isProfileVisible.value = false
    loading.value = false
    return
  }

  isProfileVisible.value = true
  await authStore.fetchProfileInfo()

  fillForm(authStore.userInfo)
  loading.value = false
}

function handleEmbeddedAuthSuccess(info = {}) {
  if (!uni.getStorageSync('token')) {
    isProfileVisible.value = false
    loading.value = false
    return
  }

  if (info.email && !authStore.userInfo.email) authStore.setUserInfo({ email: info.email })
  isProfileVisible.value = true
  loading.value = false
  fillForm(authStore.userInfo)
  authStore.fetchProfileInfo().then(() => {
    if (isProfileVisible.value) fillForm(authStore.userInfo)
  })
}

function fillForm(info) {
  form.nickName = info.nickName || ''
  form.email = info.email || ''
  form.emailCode = ''
  form.avatar = info.avatar || ''
  form.gender = info.gender || '未知'
  form.occupation = info.occupation || ''
  form.remark = info.remark || ''
  originalEmail.value = form.email
}

if (authStore.userInfo.email) fillForm(authStore.userInfo)

function showMessage(title) {
  uni.showToast({ title, icon: 'none', duration: 2000 })
}

function onGenderChange(event) {
  form.gender = genderOptions[Number(event.detail.value)] || '未知'
}

function chooseAvatar() {
  if (avatarUploading.value) return

  const chooseImage = () => {
    uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album'],
      success: async (result) => {
        const filePath = result.tempFilePaths?.[0]
        if (!filePath) return

        const previousAvatar = form.avatar
        form.avatar = filePath
        avatarUploading.value = true
        try {
          const res = await uploadAvatar(filePath)
          if (res.success && res.data?.url) {
            form.avatar = res.data.url
            showMessage('头像上传成功')
          } else {
            form.avatar = previousAvatar
          }
        } catch (error) {
          form.avatar = previousAvatar
          console.error('上传头像失败:', error)
        } finally {
          avatarUploading.value = false
        }
      }
    })
  }

  // #ifdef MP-WEIXIN
  if (typeof wx !== 'undefined' && typeof wx.requirePrivacyAuthorize === 'function') {
    wx.requirePrivacyAuthorize({
      success: chooseImage,
      fail: () => showMessage('请先同意隐私保护指引')
    })
    return
  }
  // #endif

  chooseImage()
}

async function sendEmailCode() {
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
    showMessage('请输入正确的新邮箱')
    return
  }

  emailCodeLoading.value = true
  try {
    const res = await sendEmailChangeCode(form.email)
    if (res.success) {
      showMessage('验证码已发送到新邮箱')
      startEmailCodeCountdown()
    }
  } catch (error) {
    console.error('发送换绑验证码失败:', error)
  } finally {
    emailCodeLoading.value = false
  }
}

async function saveProfile() {
  const nickname = form.nickName.trim()
  const email = form.email.trim()
  if (nickname.length < 2 || nickname.length > 20) {
    showMessage('昵称长度应为 2-20 个字符')
    return
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    showMessage('请输入正确的邮箱')
    return
  }
  if (emailChanged.value && !/^\d{6}$/.test(form.emailCode)) {
    showMessage('请输入新邮箱验证码')
    return
  }

  saving.value = true
  try {
    const res = await authStore.updateProfile({
      nickName: nickname,
      email,
      emailCode: emailChanged.value ? form.emailCode : null,
      avatar: form.avatar,
      gender: form.gender,
      occupation: form.occupation.trim(),
      remark: form.remark.trim()
    })
    if (res.success) {
      fillForm(authStore.userInfo)
      showMessage('资料已保存')
      clearEmailCodeCountdown()
    }
  } catch (error) {
    console.error('保存个人资料失败:', error)
  } finally {
    saving.value = false
  }
}

async function savePassword() {
  if (!passwordForm.oldPassword) {
    showMessage('请输入原密码')
    return
  }
  if (passwordForm.newPassword.length < 6 || passwordForm.newPassword.length > 20) {
    showMessage('新密码长度应为 6-20 位')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    showMessage('两次输入的新密码不一致')
    return
  }

  passwordSaving.value = true
  try {
    const res = await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
      confirmPassword: passwordForm.confirmPassword
    })
    if (res.success) {
      showMessage('密码修改成功')
      resetPasswordForm()
      passwordVisible.value = false
    }
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    passwordSaving.value = false
  }
}

function resetPasswordForm() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordVisibility.old = false
  passwordVisibility.next = false
  passwordVisibility.confirm = false
}

function openLegal(tab) {
  legalTab.value = tab
  legalVisible.value = true
}

function confirmLogout() {
  uni.showModal({
    title: '退出登录',
    content: '退出后仍可以浏览公开内容。',
    confirmText: '退出',
    success: async (result) => {
      if (!result.confirm) return
      await authStore.logoutAndClear()
      uni.switchTab({ url: '/pages/index/index' })
    }
  })
}

function startEmailCodeCountdown() {
  clearEmailCodeCountdown()
  emailCodeCountdown.value = 60
  emailCodeTimer = setInterval(() => {
    emailCodeCountdown.value -= 1
    if (emailCodeCountdown.value <= 0) clearEmailCodeCountdown()
  }, 1000)
}

function clearEmailCodeCountdown() {
  if (emailCodeTimer) {
    clearInterval(emailCodeTimer)
    emailCodeTimer = null
  }
  emailCodeCountdown.value = 0
}

onUnload(() => {
  clearEmailCodeCountdown()
})
</script>

<style scoped>
.profile-content {
  padding-bottom: 72rpx;
}

.profile-intro {
  padding: 54rpx 40rpx 38rpx;
}

.eyebrow {
  display: block;
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 19rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
}

.profile-title {
  display: block;
  margin-top: 16rpx;
  color: #17201c;
  font-size: 42rpx;
  font-weight: 750;
  line-height: 1.35;
}

.profile-subtitle {
  display: block;
  margin-top: 12rpx;
  color: #4f5b55;
  font-size: 23rpx;
  line-height: 1.7;
}

.profile-card {
  padding: 32rpx 40rpx 42rpx;
  border-top: 1rpx solid #dfe4e0;
  border-bottom: 1rpx solid #dfe4e0;
  background: #ffffff;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding-bottom: 32rpx;
  border-bottom: 1rpx solid #dfe4e0;
}

.avatar-wrap {
  position: relative;
  width: 148rpx;
  height: 148rpx;
  flex: 0 0 auto;
}

.avatar {
  width: 148rpx;
  height: 148rpx;
  border: 6rpx solid #ffffff;
  border-radius: 50%;
  box-shadow: 0 0 0 1rpx #dfe4e0;
}

.avatar-edit,
.avatar-loading {
  position: absolute;
  right: 0;
  bottom: 0;
  padding: 6rpx 12rpx;
  border-radius: 8rpx;
  background: #17201c;
  color: #ffffff;
  font-size: 18rpx;
  line-height: 1.3;
}

.avatar-loading {
  background: #0b9b6d;
}

.avatar-copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.avatar-name {
  overflow: hidden;
  color: #17201c;
  font-size: 30rpx;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.avatar-email {
  overflow: hidden;
  color: #4f5b55;
  font-size: 22rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.avatar-tip {
  color: #9ba49f;
  font-size: 19rpx;
  line-height: 1.5;
}

.form-section {
  padding-top: 32rpx;
}

.field {
  display: block;
  margin-bottom: 26rpx;
}

.field-label {
  display: block;
  margin-bottom: 12rpx;
  color: #17201c;
  font-size: 23rpx;
  font-weight: 650;
}

.text-input,
.picker-input,
.textarea-input {
  width: 100%;
  border: 1rpx solid #dfe4e0;
  border-radius: 10rpx;
  background: #f7f8f6;
  color: #17201c;
  font-size: 25rpx;
}

.text-input,
.picker-input {
  height: 84rpx;
  padding: 0 22rpx;
}

.text-input:focus {
  border-color: #0b9b6d;
}

.picker-input {
  display: flex;
  align-items: center;
  justify-content: space-between;
  line-height: 84rpx;
}

.picker-arrow {
  color: #7f8984;
  font-size: 30rpx;
}

.textarea-input {
  min-height: 176rpx;
  padding: 20rpx 22rpx;
  line-height: 1.6;
}

.word-count {
  display: block;
  margin-top: 8rpx;
  color: #9ba49f;
  font-size: 19rpx;
  text-align: right;
}

.code-row,
.password-wrap {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.code-input,
.password-wrap .text-input {
  flex: 1;
  min-width: 0;
}

.password-input {
  padding-right: 20rpx;
}

.password-toggle {
  flex: 0 0 auto;
  padding: 12rpx 0 12rpx 8rpx;
  color: #087451;
  font-size: 22rpx;
}

.primary-button,
.secondary-button,
.logout-button {
  height: 88rpx;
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

.secondary-button {
  border: 1rpx solid #dfe4e0;
  background: #ffffff;
  color: #087451;
}

.secondary-button[disabled] {
  background: #eef2ee;
  color: #a5ada8;
}

.code-button {
  width: 220rpx;
  flex: 0 0 auto;
  padding: 0 8rpx;
  font-size: 21rpx;
  white-space: nowrap;
}

.action-list {
  margin-top: 32rpx;
  padding: 0 40rpx;
}

.action-item {
  min-height: 112rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24rpx;
  border-bottom: 1rpx solid #dfe4e0;
}

.action-item:first-child {
  border-top: 2rpx solid #17201c;
}

.action-title,
.action-desc {
  display: block;
}

.action-title {
  color: #17201c;
  font-size: 26rpx;
  font-weight: 650;
}

.action-desc {
  margin-top: 6rpx;
  color: #7f8984;
  font-size: 20rpx;
}

.action-arrow {
  color: #7f8984;
  font-size: 30rpx;
}

.logout-button {
  margin: 34rpx 40rpx 0;
  border: 1rpx solid #f0c8bf;
  background: #f9e9e5;
  color: #9d4938;
}

.loading-state {
  padding-top: 240rpx;
}

.dialog-mask {
  position: fixed;
  z-index: 90;
  inset: 0;
  display: flex;
  align-items: flex-end;
  background: rgba(23, 32, 28, 0.48);
}

.password-dialog {
  width: 100%;
  padding: 34rpx 40rpx 52rpx;
  border-radius: 24rpx 24rpx 0 0;
  background: #ffffff;
  box-shadow: 0 -16rpx 48rpx rgba(23, 32, 28, 0.16);
}

.dialog-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24rpx;
  margin-bottom: 30rpx;
}

.dialog-title,
.dialog-subtitle {
  display: block;
}

.dialog-title {
  color: #17201c;
  font-size: 34rpx;
  font-weight: 700;
}

.dialog-subtitle {
  margin-top: 8rpx;
  color: #7f8984;
  font-size: 20rpx;
}

.dialog-close {
  width: 64rpx;
  height: 64rpx;
  margin: -8rpx -12rpx 0 0;
  padding: 0;
  border: 1rpx solid #dfe4e0;
  border-radius: 50%;
  background: #f7f8f6;
  color: #4f5b55;
  font-size: 42rpx;
  font-weight: 300;
  line-height: 60rpx;
}
</style>
