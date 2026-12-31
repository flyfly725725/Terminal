<template>
  <div class="profile-page">
    <Tabs v-model="activeTab" variant="underline" class="profile-tabs">
      <TabsList aria-label="个人设置">
        <TabsTrigger value="profile">个人信息</TabsTrigger>
        <TabsTrigger value="account">账号设置</TabsTrigger>
        <TabsTrigger value="sessions">登录设备</TabsTrigger>
      </TabsList>
      <TabsContent value="profile">
        <form novalidate class="creator-profile" @submit.prevent="handleSubmit">
          <div class="profile-editor">
            <div class="profile-fields">
              <div class="profile-field">
                <Input v-model="form.nickName" label="昵称" placeholder="请输入昵称" maxlength="20"
                       :disabled="isSaving" :error="profileErrors.nickName" class="w-full"
                       @update:model-value="profileErrors.nickName = ''" />
              </div>
              <div class="profile-field">
                <span class="creator-field-label">性别</span>
                <Select v-model="form.gender" :options="genderOptions" label="性别" :disabled="isSaving" class="w-full" />
              </div>
              <div class="profile-field">
                <Input v-model="form.occupation" label="职业" placeholder="请输入职业" :disabled="isSaving" class="w-full" />
              </div>
              <label class="profile-field creator-editor-label">
                <span>备注</span>
                <textarea v-model="form.remark" class="creator-textarea" rows="4" maxlength="200"
                          placeholder="请输入个人简介" :disabled="isSaving" />
              </label>
            </div>
            <div class="profile-avatar-panel">
              <span class="creator-field-label profile-avatar-label">头像</span>
              <div class="profile-avatar-content">
                <button
                  type="button"
                  class="profile-avatar-upload"
                  aria-label="上传头像"
                  :disabled="uploading || isSaving"
                  :aria-busy="uploading"
                  @click="triggerUpload"
                >
                  <img v-if="form.avatar" :src="form.avatar" alt="头像预览" />
                  <span v-else class="profile-avatar-placeholder">
                    <Plus :size="28" aria-hidden="true" />
                    <span>上传头像</span>
                  </span>
                  <span v-if="uploading" class="profile-avatar-loading">
                    <Loader variant="comet" />
                  </span>
                </button>
                <input ref="fileInputRef" type="file" accept="image/*" class="hidden"
                       :disabled="uploading || isSaving" @change="handleFileChange" />
                <ButtonBase variant="outline" :disabled="uploading || isSaving" @click="triggerUpload">更换头像</ButtonBase>
                <p class="profile-avatar-hint">图片大小不超过 2MB</p>
              </div>
            </div>
          </div>
          <div class="profile-footer">
            <ButtonBase type="submit" :disabled="isSaving || uploading || emailCodeSending">{{ submitLoading ? '保存中' : '保存修改' }}</ButtonBase>
          </div>
        </form>
      </TabsContent>
      <TabsContent value="account">
        <div class="account-email-row">
          <div class="account-email-info">
            <span class="account-email-label">邮箱</span>
            <span class="account-email-value">{{ creatorStore.creatorInfo.email || '未绑定邮箱' }}</span>
          </div>
          <ButtonBase variant="outline" :disabled="isSaving || uploading" @click="openEmailDialog">换绑</ButtonBase>
        </div>
        <form novalidate class="account-password-form" @submit.prevent="handlePasswordSubmit">
          <h2 class="account-section-title">修改密码</h2>
          <div class="account-password-fields">
            <div v-for="field in passwordFields" :key="field.key" class="profile-field">
              <Input v-model="passwordForm[field.key]" :label="field.label"
                     :type="visiblePasswords[field.key] ? 'text' : 'password'"
                     :autocomplete="field.autocomplete" :placeholder="field.label"
                     :disabled="isSaving" :error="passwordErrors[field.key]" class="w-full"
                     @update:model-value="passwordErrors[field.key] = ''">
                <template #leftIcon><LockKeyhole :size="16" aria-hidden="true" /></template>
                <template #rightIcon>
                  <button type="button" :aria-label="visiblePasswords[field.key] ? '隐藏' + field.label : '显示' + field.label"
                          @click="visiblePasswords[field.key] = !visiblePasswords[field.key]">
                    <EyeOff v-if="visiblePasswords[field.key]" :size="16" aria-hidden="true" />
                    <Eye v-else :size="16" aria-hidden="true" />
                  </button>
                </template>
              </Input>
            </div>
          </div>
          <div class="profile-footer">
            <ButtonBase type="submit" :disabled="isSaving || uploading || emailCodeSending">{{ passwordSubmitLoading ? '保存中' : '保存修改' }}</ButtonBase>
          </div>
        </form>
      </TabsContent>
      <TabsContent value="sessions">
        <CreatorSessionDevices v-if="activeTab === 'sessions'" />
      </TabsContent>
    </Tabs>
  </div>

  <!-- 邮箱换绑对话框 -->
  <CreatorDialog
    v-model="emailDialogVisible"
    class="creator-account-dialog"
    title="换绑邮箱"
    width="min(460px, 90vw)"
    :close-on-click-modal="false"
    :close-on-press-escape="!emailSubmitLoading && !emailCodeSending"
    :show-close="!emailSubmitLoading && !emailCodeSending"
    @closed="resetEmailForm"
  >
    <form id="creator-email-form" novalidate class="profile-email-form" @submit.prevent="handleEmailSubmit">
      <div class="profile-field">
        <Input v-model="emailForm.email" label="新邮箱" type="email" placeholder="请输入新的邮箱" autocomplete="email"
               :disabled="emailSubmitLoading || emailCodeSending" :error="emailErrors.email" class="w-full"
               @update:model-value="value => { emailForm.email = value.trim(); emailErrors.email = '' }" />
      </div>
      <div class="profile-field">
        <span class="creator-field-label">验证码</span>
        <div class="profile-email-code">
          <VerificationCodeInput v-model="emailForm.emailCode"
                                 :disabled="emailSubmitLoading || emailCodeSending"
                                 @update:model-value="emailErrors.emailCode = ''" />
          <ButtonBase variant="outline" :disabled="emailCodeCountingDown || emailCodeSending || emailSubmitLoading" @click="handleSendEmailCode">
            {{ emailCodeCountingDown ? `${emailCodeCountdown}s 后重发` : emailCodeSending ? '发送中' : '获取验证码' }}
          </ButtonBase>
        </div>
        <p v-if="emailErrors.emailCode" class="profile-field-error" role="alert">{{ emailErrors.emailCode }}</p>
      </div>
    </form>
    <template #footer>
      <div class="creator-dialog-actions">
        <ButtonBase variant="outline" :disabled="emailSubmitLoading || emailCodeSending" @click="emailDialogVisible = false">取消</ButtonBase>
        <ButtonBase type="submit" form="creator-email-form"
                   :disabled="emailCodeSending || emailSubmitLoading">{{ emailSubmitLoading ? '换绑中' : '确认换绑' }}</ButtonBase>
      </div>
    </template>
  </CreatorDialog>
</template>

<script setup>
import { computed, inject, onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Eye, EyeOff, LockKeyhole, Plus } from 'lucide-vue-next'
import { ButtonBase, Input, Loader, Select, Tabs, TabsContent, TabsList, TabsTrigger } from 'beui-vue'
import VerificationCodeInput from '@/components/VerificationCodeInput.vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import CreatorSessionDevices from '@/layouts/creator/components/CreatorSessionDevices.vue'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'
import {
  sendCreatorEmailChangeCode, updateCreatorInfo, updateCreatorPassword, uploadCreatorAvatar
} from '@/api/creator/auth'

const showMessage = inject('showFrontendToast')
const router = useRouter()
const creatorStore = useCreatorStore()
const frontendUserStore = useFrontendUserStore()
const activeTab = ref('profile')
const genderOptions = ['男', '女', '未知'].map(value => ({ value, label: value }))
const passwordFields = [
    { key: 'oldPassword', label: '原密码', autocomplete: 'current-password' },
    { key: 'newPassword', label: '新密码', autocomplete: 'new-password' },
    { key: 'confirmPassword', label: '确认新密码', autocomplete: 'new-password' }
]
const visiblePasswords = reactive({})
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

// 页面内资料编辑相关
const submitLoading = ref(false)
const profileErrors = reactive({ nickName: '' })

// 邮箱换绑相关
const emailDialogVisible = ref(false)
const emailSubmitLoading = ref(false)
const emailForm = reactive({ email: '', emailCode: '' })
const emailErrors = reactive({ email: '', emailCode: '' })
const emailCodeSending = ref(false)
const emailCodeCountdown = ref(0)
const verificationEmail = ref('')
let emailCodeTimer = null
let emailCodeRequest = 0

// 账号设置中的密码修改相关
const passwordSubmitLoading = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const passwordErrors = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 头像上传相关
const fileInputRef = ref(null)
const uploading = ref(false)

// 表单数据
const form = reactive({
  nickName: '',
  avatar: '',
  gender: '未知',
  occupation: '',
  remark: ''
})

const isSaving = computed(() => submitLoading.value || passwordSubmitLoading.value || emailSubmitLoading.value)
const emailCodeCountingDown = computed(() => {
  return verificationEmail.value === emailForm.email && emailCodeCountdown.value > 0
})

/**
 * 校验个人资料表单中的必填昵称和长度限制。
 */
function validateProfileForm() {
  const nickName = form.nickName.trim()
  if (!nickName) {
    profileErrors.nickName = '请输入昵称'
    return false
  }
  if (nickName.length < 2 || nickName.length > 20) {
    profileErrors.nickName = '昵称长度在 2 到 20 个字符'
    return false
  }
  profileErrors.nickName = ''
  return true
}

/**
 * 校验密码修改表单的原密码、新密码长度以及两次输入一致性。
 */
function validatePasswordForm() {
  passwordErrors.oldPassword = passwordForm.oldPassword ? '' : '请输入原密码'
  if (!passwordForm.newPassword) {
    passwordErrors.newPassword = '请输入新密码'
  } else if (passwordForm.newPassword.length < 6 || passwordForm.newPassword.length > 20) {
    passwordErrors.newPassword = '新密码长度在 6 到 20 个字符'
  } else {
    passwordErrors.newPassword = ''
  }
  if (!passwordForm.confirmPassword) {
    passwordErrors.confirmPassword = '请再次输入新密码'
  } else if (passwordForm.confirmPassword !== passwordForm.newPassword) {
    passwordErrors.confirmPassword = '两次输入的新密码不一致'
  } else {
    passwordErrors.confirmPassword = ''
  }
  return !passwordErrors.oldPassword && !passwordErrors.newPassword && !passwordErrors.confirmPassword
}

/**
 * 校验待换绑的新邮箱格式，并阻止与当前绑定邮箱相同。
 */
function validateEmailField() {
  const email = emailForm.email.trim()
  if (!email) {
    emailErrors.email = '请输入邮箱'
    return false
  }
  if (!emailPattern.test(email)) {
    emailErrors.email = '请输入正确的邮箱格式'
    return false
  }
  if (email === creatorStore.creatorInfo.email) {
    emailErrors.email = '新邮箱不能与当前邮箱相同'
    return false
  }
  emailErrors.email = ''
  return true
}

/**
 * 校验新邮箱以及完整的六位数字验证码。
 */
function validateEmailForm() {
  const emailValid = validateEmailField()
  emailErrors.emailCode = /^\d{6}$/.test(emailForm.emailCode || '') ? '' : '请输入6位邮箱验证码'
  return emailValid && !emailErrors.emailCode
}

/**
 * 向弹窗内的新邮箱发送换绑验证码，倒计时仅针对当前收件地址。
 */
async function handleSendEmailCode() {
  if (!emailDialogVisible.value || emailCodeSending.value
      || emailCodeCountingDown.value || isSaving.value) return
  if (!validateEmailField()) return

  const request = ++emailCodeRequest
  emailCodeSending.value = true
  try {
    const email = emailForm.email
    const res = await sendCreatorEmailChangeCode(email)
    if (request !== emailCodeRequest) return
    if (res.success) {
      showMessage('验证码已发送到新邮箱')
      verificationEmail.value = email
      emailCodeCountdown.value = 60
      if (emailCodeTimer) clearInterval(emailCodeTimer)
      emailCodeTimer = setInterval(() => {
        emailCodeCountdown.value--
        if (emailCodeCountdown.value <= 0) {
          clearInterval(emailCodeTimer)
          emailCodeTimer = null
        }
      }, 1000)
    }
  } catch (error) {
    console.error('发送邮箱验证码失败:', error)
  } finally {
    if (request === emailCodeRequest) emailCodeSending.value = false
  }
}

/**
 * 打开独立的邮箱换绑弹窗，不提交个人资料中尚未保存的编辑。
 */
function openEmailDialog() {
  if (isSaving.value || uploading.value || emailCodeSending.value) return
  resetEmailForm()
  emailDialogVisible.value = true
}

/**
 * 清空邮箱换绑输入、验证码倒计时及表单错误，避免复用上次换绑状态。
 */
function resetEmailForm() {
  emailCodeRequest += 1
  Object.assign(emailForm, { email: '', emailCode: '' })
  Object.assign(emailErrors, { email: '', emailCode: '' })
  verificationEmail.value = ''
  emailCodeCountdown.value = 0
  if (emailCodeTimer) {
    clearInterval(emailCodeTimer)
    emailCodeTimer = null
  }
}

/**
 * 校验新邮箱和验证码后仅提交换绑字段，保留未保存的个人资料。
 */
async function handleEmailSubmit() {
  if (!emailDialogVisible.value || isSaving.value
      || emailCodeSending.value || uploading.value) return
  if (!validateEmailForm()) return

  emailSubmitLoading.value = true
  try {
    const email = emailForm.email
    const res = await updateCreatorInfo({ email, emailCode: emailForm.emailCode })
    if (res.success) {
      creatorStore.creatorInfo.email = email
      emailDialogVisible.value = false
      resetEmailForm()
      showMessage('邮箱换绑成功')
      await refreshUserInfo()
    }
  } catch (error) {
    console.error('邮箱换绑失败:', error)
  } finally {
    emailSubmitLoading.value = false
  }
}

/**
 * 清除已提交的密码输入及校验状态，避免在页面内继续保留密码。
 */
function resetPasswordForm() {
  for (const field of passwordFields) visiblePasswords[field.key] = false
  Object.assign(passwordForm, {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
  Object.assign(passwordErrors, {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
}

/**
 * 保存账号设置中的新密码，成功后清除当前会话并要求重新登录。
 */
async function handlePasswordSubmit() {
  if (isSaving.value || uploading.value || emailCodeSending.value) return
  if (!validatePasswordForm()) return

  passwordSubmitLoading.value = true
  try {
    const res = await updateCreatorPassword({ ...passwordForm })
    if (res.success) {
      creatorStore.clearSession()
      frontendUserStore.clearSession()
      resetPasswordForm()
      showMessage('密码修改成功，请重新登录')
      await router.replace('/')
    }
  } catch (error) {
    console.error('密码修改失败:', error)
  } finally {
    passwordSubmitLoading.value = false
  }
}

/**
 * 在资料可编辑且没有头像上传任务时打开文件选择器。
 */
function triggerUpload() {
  if (uploading.value || isSaving.value) return
  fileInputRef.value?.click()
}

/**
 * 校验并上传用户选择的头像，在保存资料前提供头像预览。
 */
async function handleFileChange(event) {
  if (uploading.value || isSaving.value) return
  const file = event.target.files[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    showMessage('请选择图片文件', 'warning')
    return
  }

  // 验证文件大小 (2MB)
  if (file.size > 2 * 1024 * 1024) {
    showMessage('图片大小不能超过 2MB', 'warning')
    return
  }

  // 上传文件
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await uploadCreatorAvatar(formData)
    if (res.success && res.data?.url) {
      form.avatar = res.data.url
      showMessage('头像上传成功')
    } else if (res.success) {
      showMessage('未获取到头像地址，请重试', 'error')
    }
  } catch (error) {
    console.error('上传失败:', error)
    showMessage('头像上传失败，请重试', 'error')
  } finally {
    uploading.value = false
    // 清空 input 以便重复选择同一文件
    if (fileInputRef.value) {
      fileInputRef.value.value = ''
    }
  }
}

/**
 * 将已保存的个人资料填入页面表单，不改变账号设置中的独立输入。
 */
function syncProfileForm() {
  form.nickName = creatorStore.creatorInfo.nickName || ''
  form.avatar = creatorStore.creatorInfo.avatar || ''
  form.gender = creatorStore.creatorInfo.gender || '未知'
  form.occupation = creatorStore.creatorInfo.occupation || ''
  form.remark = creatorStore.creatorInfo.remark || ''
  profileErrors.nickName = ''
}

/**
 * 同步创作者及前台用户资料，刷新失败不撤销已完成的保存操作。
 */
async function refreshUserInfo() {
  await Promise.allSettled([
    creatorStore.setCreatorInfo(),
    frontendUserStore.fetchUserInfo({ skipAuthRedirect: true })
  ])
}

/**
 * 保存页面内编辑的资料，成功后同步用户状态并保留可继续编辑的表单。
 */
async function handleSubmit() {
  if (isSaving.value || uploading.value || emailCodeSending.value) return
  if (!validateProfileForm()) return

  submitLoading.value = true
  try {
    const profileInfo = {
      nickName: form.nickName,
      avatar: form.avatar,
      gender: form.gender,
      occupation: form.occupation,
      remark: form.remark
    }
    const res = await updateCreatorInfo({
      ...profileInfo,
      email: creatorStore.creatorInfo.email
    })

    if (res.success) {
      Object.assign(creatorStore.creatorInfo, profileInfo)
      syncProfileForm()
      showMessage('个人信息更新成功')
      await refreshUserInfo()
    }
  } catch (error) {
    console.error('更新失败:', error)
  } finally {
    submitLoading.value = false
  }
}

syncProfileForm()

onBeforeUnmount(() => {
  emailCodeRequest += 1
  if (emailCodeTimer) clearInterval(emailCodeTimer)
})
</script>

<style scoped>
.profile-page { min-width: 0; }
.account-email-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--beui-border);
}

.account-email-info { display: flex; min-width: 0; flex-wrap: wrap; align-items: center; gap: 8px 20px; }
.account-email-label { color: var(--beui-muted-foreground); font-size: 14px; }
.account-email-value { color: var(--beui-foreground); font-size: 14px; overflow-wrap: anywhere; }
.account-email-row > .be-button { flex-shrink: 0; }
.account-password-form { margin-top: 28px; }
.account-section-title { margin: 0 0 24px; color: var(--beui-foreground); font-size: 16px; font-weight: 600; }
.account-password-fields { display: grid; gap: 18px; max-width: 560px; }

.creator-profile {
  min-width: 0;
  border: 0;
  border-radius: 0;
  padding: 0;
  background: transparent;
  container-type: inline-size;
}

.profile-editor {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 200px;
  align-items: start;
  gap: 40px;
}

.profile-fields { display: grid; gap: 18px; min-width: 0; }
.profile-field { min-width: 0; }
.profile-avatar-panel { min-width: 0; }
.profile-avatar-label { text-align: center; }
.profile-avatar-content {
  display: flex;
  width: 100%;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.profile-avatar-upload {
  position: relative;
  display: flex;
  width: 128px;
  height: 128px;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 0;
  border: 2px dashed var(--beui-border-strong);
  border-radius: 50%;
  background: var(--beui-card);
  color: var(--beui-muted-foreground);
  cursor: pointer;
  transition: border-color 0.2s;
}

.profile-avatar-upload:hover:not(:disabled) { border-color: var(--beui-accent-text); }
.profile-avatar-upload:focus-visible { outline: 2px solid var(--beui-accent-text); outline-offset: 3px; }
.profile-avatar-upload:disabled { cursor: not-allowed; }
.profile-avatar-upload img { width: 100%; height: 100%; object-fit: cover; }
.profile-avatar-placeholder { display: flex; flex-direction: column; align-items: center; gap: 8px; font-size: 12px; }
.profile-avatar-loading {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgb(0 0 0 / 50%);
  color: white;
}

.profile-avatar-hint { color: var(--beui-muted-foreground); font-size: 12px; line-height: 1.8; text-align: center; }
.profile-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 28px;
  padding-top: 20px;
  border-top: 1px solid var(--beui-border);
}

@container (max-width: 600px) {
  .profile-editor {
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
  }
}

.profile-tabs :deep([role="tablist"]) { margin-bottom: 20px; }
.profile-email-form { display: grid; gap: 18px; }
.profile-email-code { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.profile-email-code .verification-code { width: min(100%, 328px); }
.profile-field-error { margin: 6px 0 0; color: var(--beui-destructive); font-size: 12px; line-height: 1.5; }
</style>
