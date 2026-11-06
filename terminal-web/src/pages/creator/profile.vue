<template>
  <div class="profile-page">
    <el-tabs v-model="activeTab" class="profile-tabs">
      <el-tab-pane label="个人信息" name="profile">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          :disabled="isSaving"
          label-position="top"
          class="creator-profile"
          @submit.prevent="handleSubmit"
        >
          <div class="profile-editor">
            <div class="profile-fields">
              <el-form-item label="昵称" prop="nickName">
                <el-input v-model="form.nickName" placeholder="请输入昵称" maxlength="20" show-word-limit />
              </el-form-item>
              <el-form-item label="性别" prop="gender">
                <el-select v-model="form.gender" placeholder="请选择性别" class="w-full">
                  <el-option label="男" value="男" />
                  <el-option label="女" value="女" />
                  <el-option label="未知" value="未知" />
                </el-select>
              </el-form-item>
              <el-form-item label="职业" prop="occupation">
                <el-input v-model="form.occupation" placeholder="请输入职业" />
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model="form.remark" type="textarea" :rows="4" placeholder="请输入个人简介"
                          maxlength="200" show-word-limit />
              </el-form-item>
            </div>
            <div class="profile-avatar-panel">
              <el-form-item label="头像" prop="avatar">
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
                      <el-icon :size="28"><Plus /></el-icon>
                      <span>上传头像</span>
                    </span>
                    <span v-if="uploading" class="profile-avatar-loading">
                      <el-icon class="is-loading" :size="28"><Loading /></el-icon>
                    </span>
                  </button>
                  <input ref="fileInputRef" type="file" accept="image/*" class="hidden"
                         :disabled="uploading || isSaving" @change="handleFileChange" />
                  <el-button :disabled="uploading" @click="triggerUpload">更换头像</el-button>
                  <div class="profile-avatar-hint">
                    <p>支持 JPG、PNG、GIF 格式</p>
                    <p>建议尺寸 200 × 200 像素</p>
                    <p>文件大小不超过 2MB</p>
                  </div>
                </div>
              </el-form-item>
            </div>
          </div>
          <div class="profile-footer">
            <el-button type="primary" native-type="submit" :loading="submitLoading"
                       :disabled="uploading || emailCodeSending">保存修改</el-button>
          </div>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="账号设置" name="account">
        <div class="account-email-row">
          <div class="account-email-info">
            <span class="account-email-label">邮箱</span>
            <span class="account-email-value">{{ creatorStore.creatorInfo.email || '未绑定邮箱' }}</span>
          </div>
          <el-button :disabled="isSaving || uploading" @click="openEmailDialog">换绑</el-button>
        </div>
        <el-form
          ref="passwordFormRef"
          :model="passwordForm"
          :rules="passwordRules"
          :disabled="isSaving"
          label-position="top"
          class="account-password-form"
          @submit.prevent="handlePasswordSubmit"
        >
          <h2 class="account-section-title">修改密码</h2>
          <div class="account-password-fields">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码"
                        autocomplete="current-password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码"
                        autocomplete="new-password" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码"
                        autocomplete="new-password" show-password />
            </el-form-item>
          </div>
          <div class="profile-footer">
            <el-button type="primary" native-type="submit" :loading="passwordSubmitLoading"
                       :disabled="uploading || emailCodeSending">保存修改</el-button>
          </div>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>

  <!-- 邮箱换绑对话框 -->
  <el-dialog
    v-model="emailDialogVisible"
    class="creator-account-dialog"
    title="换绑邮箱"
    width="min(460px, 90vw)"
    :close-on-click-modal="false"
    :close-on-press-escape="!emailSubmitLoading && !emailCodeSending"
    :show-close="!emailSubmitLoading && !emailCodeSending"
    @closed="resetEmailForm"
  >
    <el-form
      id="creator-email-form"
      ref="emailFormRef"
      :model="emailForm"
      :rules="emailRules"
      :disabled="emailSubmitLoading || emailCodeSending"
      label-position="top"
      @submit.prevent="handleEmailSubmit"
    >
      <el-form-item label="新邮箱" prop="email">
        <el-input v-model.trim="emailForm.email" placeholder="请输入新的邮箱" />
      </el-form-item>
      <el-form-item label="验证码" prop="emailCode">
        <div class="profile-email-code">
          <el-input v-model.trim="emailForm.emailCode" placeholder="请输入验证码" maxlength="6" />
          <el-button :disabled="emailCodeCountingDown" :loading="emailCodeSending" @click="handleSendEmailCode">
            {{ emailCodeCountingDown ? `${emailCodeCountdown}s 后重发` : '获取验证码' }}
          </el-button>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button :disabled="emailSubmitLoading || emailCodeSending" @click="emailDialogVisible = false">取消</el-button>
        <el-button type="primary" native-type="submit" form="creator-email-form"
                   :loading="emailSubmitLoading" :disabled="emailCodeSending">确认换绑</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Loading, Plus } from '@element-plus/icons-vue'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'
import {
  sendCreatorEmailChangeCode, updateCreatorInfo, updateCreatorPassword, uploadCreatorAvatar
} from '@/api/creator/auth'
import { showMessage } from '@/composables/util'

const router = useRouter()
const creatorStore = useCreatorStore()
const frontendUserStore = useFrontendUserStore()
const activeTab = ref('profile')
// 页面内资料编辑相关
const submitLoading = ref(false)
const formRef = ref(null)

// 邮箱换绑相关
const emailDialogVisible = ref(false)
const emailFormRef = ref(null)
const emailSubmitLoading = ref(false)
const emailForm = reactive({ email: '', emailCode: '' })
const emailCodeSending = ref(false)
const emailCodeCountdown = ref(0)
const verificationEmail = ref('')
let emailCodeTimer = null
let emailCodeRequest = 0

// 账号设置中的密码修改相关
const passwordSubmitLoading = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/**
 * 校验两次新密码输入一致，避免保存用户误输入的密码。
 */
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
    return
  }
  callback()
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '新密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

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
 * 阻止将账号邮箱换绑为当前已绑定的地址。
 */
const validateNewEmail = (rule, value, callback) => {
  if (value && value === creatorStore.creatorInfo.email) {
    callback(new Error('新邮箱不能与当前邮箱相同'))
    return
  }
  callback()
}

/**
 * 确认邮箱换绑时要求填写完整的六位数字验证码。
 */
const validateEmailCode = (rule, value, callback) => {
  if (!/^\d{6}$/.test(value || '')) {
    callback(new Error('请输入6位邮箱验证码'))
    return
  }
  callback()
}

// 表单验证规则
const rules = {
  nickName: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
  ]
}

const emailRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    { validator: validateNewEmail, trigger: 'blur' }
  ],
  emailCode: [
    { validator: validateEmailCode, trigger: 'blur' }
  ]
}

/**
 * 向弹窗内的新邮箱发送换绑验证码，倒计时仅针对当前收件地址。
 */
async function handleSendEmailCode() {
  if (!emailFormRef.value || !emailDialogVisible.value || emailCodeSending.value
      || emailCodeCountingDown.value || isSaving.value) return

  const request = ++emailCodeRequest
  emailCodeSending.value = true
  try {
    await emailFormRef.value.validateField('email')
    if (request !== emailCodeRequest) return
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
  verificationEmail.value = ''
  emailCodeCountdown.value = 0
  if (emailCodeTimer) {
    clearInterval(emailCodeTimer)
    emailCodeTimer = null
  }
  emailFormRef.value?.clearValidate()
}

/**
 * 校验新邮箱和验证码后仅提交换绑字段，保留未保存的个人资料。
 */
async function handleEmailSubmit() {
  if (!emailFormRef.value || !emailDialogVisible.value || isSaving.value
      || emailCodeSending.value || uploading.value) return

  emailSubmitLoading.value = true
  try {
    await emailFormRef.value.validate()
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
  passwordFormRef.value?.resetFields()
  Object.assign(passwordForm, {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
}

/**
 * 保存账号设置中的新密码，成功后清除当前会话并要求重新登录。
 */
async function handlePasswordSubmit() {
  if (!passwordFormRef.value || isSaving.value || uploading.value || emailCodeSending.value) return

  passwordSubmitLoading.value = true
  try {
    await passwordFormRef.value.validate()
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
  formRef.value?.clearValidate()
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
  if (!formRef.value || isSaving.value || uploading.value || emailCodeSending.value) return

  submitLoading.value = true
  try {
    await formRef.value.validate()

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
    // 验证失败或请求失败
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
.profile-tabs :deep(.el-tabs__header) { margin-bottom: 28px; }
.profile-tabs :deep(.el-tabs__nav-wrap::after),
.profile-tabs :deep(.el-tabs__active-bar) { display: none; }
.profile-tabs :deep(.el-tabs__nav) { gap: 32px; }
.profile-tabs :deep(.el-tabs__item) {
  height: 46px;
  padding: 0;
  border-bottom: 2px solid var(--el-border-color-light);
  font-size: 15px;
  transition: border-color 0.2s, color 0.2s;
}
.profile-tabs :deep(.el-tabs__item.is-active) { border-bottom-color: var(--el-color-primary); }
.account-email-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.account-email-info { display: flex; min-width: 0; flex-wrap: wrap; align-items: center; gap: 8px 20px; }
.account-email-label { color: var(--el-text-color-regular); font-size: 14px; }
.account-email-value { color: var(--el-text-color-primary); font-size: 14px; overflow-wrap: anywhere; }
.account-email-row > .el-button { flex-shrink: 0; }
.account-password-form { margin-top: 28px; }
.account-section-title { margin: 0 0 24px; color: var(--el-text-color-primary); font-size: 16px; font-weight: 600; }
.account-password-fields { max-width: 560px; }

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

.profile-fields { min-width: 0; }
.profile-fields :deep(.el-form-item:last-child) { margin-bottom: 0; }
.profile-email-code { display: flex; width: 100%; gap: 8px; }
.profile-email-code :deep(.el-input) { min-width: 0; flex: 1; }
.profile-email-code :deep(.el-button) { flex-shrink: 0; }
.profile-avatar-panel { min-width: 0; }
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
  border: 2px dashed var(--el-border-color);
  border-radius: 50%;
  background: var(--el-fill-color-light);
  color: var(--el-text-color-secondary);
  cursor: pointer;
  transition: border-color 0.2s;
}

.profile-avatar-upload:hover:not(:disabled) { border-color: #10b981; }
.profile-avatar-upload:focus-visible { outline: 2px solid #10b981; outline-offset: 3px; }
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

.profile-avatar-hint { color: var(--el-text-color-secondary); font-size: 12px; line-height: 1.8; text-align: center; }
.profile-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 28px;
  padding-top: 20px;
  border-top: 1px solid #eaeaea;
}

:global(.dark .profile-footer) {
  border-color: #252525;
}

@container (max-width: 600px) {
  .profile-editor {
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
  }
}

</style>
