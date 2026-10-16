<template>
  <div class="space-y-6">
    <!-- 欢迎区域 -->
    <div class="creator-welcome">
      <h1 class="text-2xl font-bold text-gray-900 dark:text-white mb-2">
        欢迎回来，{{ creatorStore.creatorInfo.nickName || '创作者' }}
      </h1>
      <p class="text-gray-500 dark:text-gray-400">
        {{ isCreatorUser ? '在这里管理您的文章、知识库和碎记' : '在这里管理您的个人资料和互动' }}
      </p>
    </div>

    <!-- 个人信息卡片 -->
    <div class="creator-profile">
      <div class="flex items-center justify-between gap-3 flex-wrap mb-4">
        <h2 class="text-lg font-semibold text-gray-900 dark:text-white">个人信息</h2>
        <div class="flex items-center gap-2 flex-wrap">
          <el-button type="primary" link @click="openPasswordDialog">
            <el-icon class="mr-1"><Lock /></el-icon>
            修改密码
          </el-button>
          <el-button type="primary" link @click="openEditDialog">
            <el-icon class="mr-1"><Edit /></el-icon>
            编辑资料
          </el-button>
        </div>
      </div>
      <div class="flex items-center gap-6">
        <!-- 头像 -->
        <div class="flex-shrink-0">
          <img
            :src="creatorStore.creatorInfo.avatar || '/default-avatar.png'"
            alt="头像"
            class="w-20 h-20 rounded-full object-cover border-2 border-gray-200 dark:border-gray-600"
          />
        </div>
        <!-- 信息区域 -->
        <div class="flex-1 min-w-0">
          <h3 class="text-xl font-bold text-gray-900 dark:text-white mb-3">
            {{ creatorStore.creatorInfo.nickName || '未设置昵称' }}
          </h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm">
            <div class="flex items-center gap-2 text-gray-600 dark:text-gray-400">
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/>
              </svg>
              <span>{{ creatorStore.creatorInfo.email || '未设置邮箱' }}</span>
            </div>
            <div class="flex items-center gap-2 text-gray-600 dark:text-gray-400">
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
              </svg>
              <span>{{ creatorStore.creatorInfo.gender || '未知' }}</span>
            </div>
            <div class="flex items-center gap-2 text-gray-600 dark:text-gray-400" v-if="creatorStore.creatorInfo.occupation">
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 13.255A23.931 23.931 0 0112 15c-3.183 0-6.22-.62-9-1.745M16 6V4a2 2 0 00-2-2h-4a2 2 0 00-2 2v2m4 6h.01M5 20h14a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/>
              </svg>
              <span>{{ creatorStore.creatorInfo.occupation }}</span>
            </div>
            <div class="flex items-center gap-2 text-gray-600 dark:text-gray-400" v-if="creatorStore.creatorInfo.remark">
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 8h10M7 12h4m1 8l-4-4H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-3l-4 4z"/>
              </svg>
              <span class="truncate">{{ creatorStore.creatorInfo.remark }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div v-if="isCreatorUser" class="creator-stats grid grid-cols-1 md:grid-cols-3 gap-4">
      <!-- 文章统计 -->
      <div class="creator-stat cursor-pointer" @click="router.push('/creator/article/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="w-12 h-12 bg-blue-50 dark:bg-blue-900/20 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
            </svg>
          </div>
          <span class="text-xs text-gray-400">文章</span>
        </div>
        <div class="text-3xl font-bold text-gray-900 dark:text-white mb-1">{{ stats.articleCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">篇文章</div>
      </div>

      <!-- 知识库统计 -->
      <div class="creator-stat cursor-pointer" @click="router.push('/creator/wiki/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="w-12 h-12 bg-emerald-50 dark:bg-emerald-900/20 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
            </svg>
          </div>
          <span class="text-xs text-gray-400">知识库</span>
        </div>
        <div class="text-3xl font-bold text-gray-900 dark:text-white mb-1">{{ stats.wikiCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">个知识库</div>
      </div>

      <!-- 碎记统计 -->
      <div class="creator-stat cursor-pointer" @click="router.push('/creator/memory/list')">
        <div class="flex items-center justify-between mb-4">
          <div class="w-12 h-12 bg-purple-50 dark:bg-purple-900/20 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-purple-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
            </svg>
          </div>
          <span class="text-xs text-gray-400">碎记</span>
        </div>
        <div class="text-3xl font-bold text-gray-900 dark:text-white mb-1">{{ stats.memoryCount }}</div>
        <div class="text-sm text-gray-500 dark:text-gray-400">条碎记</div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div v-if="isCreatorUser" class="creator-quick-actions">
      <h2 class="text-lg font-semibold text-gray-900 dark:text-white mb-4">快捷操作</h2>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <button
          @click="articleEditorRef?.openCreate()"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400 group-hover:text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">写文章</span>
        </button>
        <button
          @click="router.push('/creator/wiki/list')"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">新建知识库</span>
        </button>
        <button
          @click="router.push('/creator/memory/list?action=write')"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">写碎记</span>
        </button>
        <button
          @click="router.push('/')"
          class="flex flex-col items-center gap-2 p-4 rounded-lg border border-gray-200 dark:border-gray-600 hover:border-emerald-500 dark:hover:border-emerald-500 hover:bg-emerald-50 dark:hover:bg-emerald-900/20 transition-all"
        >
          <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/>
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/>
          </svg>
          <span class="text-sm text-gray-600 dark:text-gray-400">预览博客</span>
        </button>
      </div>
    </div>
  </div>

  <ArticleEditorDialog ref="articleEditorRef" scope="creator" @saved="refreshArticleCount" />

  <!-- 编辑个人信息对话框 -->
  <el-dialog
    v-model="dialogVisible"
    class="creator-account-dialog"
    title="编辑个人信息"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      label-position="right"
    >
      <el-form-item label="昵称" prop="nickName">
        <el-input v-model="form.nickName" placeholder="请输入昵称" maxlength="20" show-word-limit />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model.trim="form.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item v-if="emailChanged" label="验证码" prop="emailCode">
        <div class="flex gap-2 w-full">
          <el-input v-model.trim="form.emailCode" placeholder="请输入验证码" maxlength="6" />
          <el-button
            :disabled="emailCodeCountingDown"
            :loading="emailCodeSending"
            class="whitespace-nowrap"
            @click="handleSendEmailCode"
          >
            {{ emailCodeCountingDown ? `${emailCodeCountdown}s 后重发` : '发送验证码' }}
          </el-button>
        </div>
      </el-form-item>
      <el-form-item label="头像" prop="avatar">
        <div class="flex items-start gap-4">
          <!-- 头像预览 -->
          <div
            class="relative w-24 h-24 rounded-full overflow-hidden border-2 border-dashed border-gray-300 dark:border-gray-600 hover:border-emerald-500 transition-colors cursor-pointer"
            @click="triggerUpload"
          >
            <img
              v-if="form.avatar"
              :src="form.avatar"
              alt="头像预览"
              class="w-full h-full object-cover"
            />
            <div v-else class="w-full h-full flex flex-col items-center justify-center text-gray-400">
              <svg class="w-8 h-8 mb-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6"/>
              </svg>
              <span class="text-xs">上传头像</span>
            </div>
            <!-- 上传中遮罩 -->
            <div v-if="uploading" class="absolute inset-0 bg-black/50 flex items-center justify-center">
              <svg class="animate-spin w-8 h-8 text-white" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
              </svg>
            </div>
          </div>
          <!-- 隐藏的文件输入 -->
          <input
            ref="fileInputRef"
            type="file"
            accept="image/*"
            class="hidden"
            @change="handleFileChange"
          />
          <!-- 提示文字 -->
          <div class="text-xs text-gray-400 dark:text-gray-500 mt-2">
            <p>支持 JPG、PNG、GIF 格式</p>
            <p>建议尺寸 200x200 像素</p>
            <p>文件大小不超过 2MB</p>
          </div>
        </div>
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
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入个人简介"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          保存
        </el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 修改密码对话框 -->
  <el-dialog
    v-model="passwordDialogVisible"
    class="creator-account-dialog"
    title="修改密码"
    width="min(420px, 90vw)"
    :close-on-click-modal="false"
    @closed="resetPasswordForm"
  >
    <el-form
      ref="passwordFormRef"
      :model="passwordForm"
      :rules="passwordRules"
      label-width="100px"
      label-position="right"
    >
      <el-form-item label="原密码" prop="oldPassword">
        <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
      </el-form-item>
      <el-form-item label="确认新密码" prop="confirmPassword">
        <el-input
          v-model="passwordForm.confirmPassword"
          type="password"
          placeholder="请再次输入新密码"
          show-password
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordSubmitLoading" @click="handlePasswordSubmit">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { getCreatorArticlePageList } from '@/api/creator/article'
import { getCreatorWikiPageList } from '@/api/creator/wiki'
import { getCreatorMemoryPageList } from '@/api/creator/memory'
import { sendCreatorEmailChangeCode, updateCreatorInfo, updateCreatorPassword, uploadCreatorAvatar } from '@/api/creator/auth'
import { showMessage } from '@/composables/util'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'

const router = useRouter()
const creatorStore = useCreatorStore()
const frontendUserStore = useFrontendUserStore()
const isCreatorUser = computed(() => frontendUserStore.isCreator)
const articleEditorRef = ref(null)

// 统计数据
const stats = ref({
  articleCount: 0,
  wikiCount: 0,
  memoryCount: 0
})

// 编辑对话框相关
const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const originalEmail = ref('')
const emailCodeSending = ref(false)
const emailCodeCountdown = ref(0)
const verificationEmail = ref('')
let emailCodeTimer = null

// 修改密码对话框相关
const passwordDialogVisible = ref(false)
const passwordSubmitLoading = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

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
  email: '',
  emailCode: '',
  avatar: '',
  gender: '未知',
  occupation: '',
  remark: ''
})

const emailChanged = computed(() => form.email !== originalEmail.value)
const emailCodeCountingDown = computed(() => {
  return verificationEmail.value === form.email && emailCodeCountdown.value > 0
})

const validateEmailCode = (rule, value, callback) => {
  if (!emailChanged.value) {
    callback()
    return
  }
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
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  emailCode: [
    { validator: validateEmailCode, trigger: 'blur' }
  ]
}

async function handleSendEmailCode() {
  if (!formRef.value || !emailChanged.value) return

  try {
    await formRef.value.validateField('email')
    emailCodeSending.value = true
    const res = await sendCreatorEmailChangeCode(form.email)
    if (res.success) {
      showMessage('验证码已发送到新邮箱')
      verificationEmail.value = form.email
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
    emailCodeSending.value = false
  }
}

function openPasswordDialog() {
  passwordDialogVisible.value = true
}

function resetPasswordForm() {
  passwordFormRef.value?.resetFields()
  Object.assign(passwordForm, {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
}

async function handlePasswordSubmit() {
  if (!passwordFormRef.value) return

  try {
    await passwordFormRef.value.validate()
    passwordSubmitLoading.value = true
    const res = await updateCreatorPassword(passwordForm)
    if (res.success) {
      creatorStore.clearSession()
      frontendUserStore.clearSession()
      passwordDialogVisible.value = false
      showMessage('密码修改成功，请重新登录')
      await router.replace('/')
    }
  } catch (error) {
    console.error('密码修改失败:', error)
  } finally {
    passwordSubmitLoading.value = false
  }
}

// 触发文件选择
function triggerUpload() {
  fileInputRef.value?.click()
}

// 处理文件选择
async function handleFileChange(event) {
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

// 打开编辑对话框
function openEditDialog() {
  // 用当前用户信息填充表单
  originalEmail.value = creatorStore.creatorInfo.email || ''
  form.nickName = creatorStore.creatorInfo.nickName || ''
  form.email = originalEmail.value
  form.emailCode = ''
  form.avatar = creatorStore.creatorInfo.avatar || ''
  form.gender = creatorStore.creatorInfo.gender || '未知'
  form.occupation = creatorStore.creatorInfo.occupation || ''
  form.remark = creatorStore.creatorInfo.remark || ''
  dialogVisible.value = true
}

// 提交表单
async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitLoading.value = true

    const res = await updateCreatorInfo({
      nickName: form.nickName,
      email: form.email,
      emailCode: emailChanged.value ? form.emailCode : null,
      avatar: form.avatar,
      gender: form.gender,
      occupation: form.occupation,
      remark: form.remark
    })

    if (res.success) {
      showMessage('个人信息更新成功')
      dialogVisible.value = false
      // 刷新用户信息
      await Promise.all([
        creatorStore.setCreatorInfo(),
        frontendUserStore.fetchUserInfo({ skipAuthRedirect: true })
      ])
    }
  } catch (error) {
    // 验证失败或请求失败
    console.error('更新失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/**
 * 新文章保存后刷新创作者首页的文章总数。
 */
function refreshArticleCount() {
  getCreatorArticlePageList({ current: 1, size: 1 }).then(res => {
    if (res.success) {
      stats.value.articleCount = res.total || 0
    }
  })
}

// 获取统计数据
onMounted(() => {
  if (!isCreatorUser.value) return

  refreshArticleCount()

  // 获取知识库数量
  getCreatorWikiPageList({ current: 1, size: 1 }).then(res => {
    if (res.success) {
      stats.value.wikiCount = res.total || 0
    }
  })

  // 获取碎记数量
  getCreatorMemoryPageList({ current: 1, size: 1, type: 1 }).then(res => {
    if (res.success) {
      stats.value.memoryCount = res.total || 0
    }
  })
})

onBeforeUnmount(() => {
  if (emailCodeTimer) clearInterval(emailCodeTimer)
})
</script>

<style scoped>
.creator-welcome {
  padding: 0 0 24px;
  border-bottom: 1px solid #eaeaea;
}

.creator-welcome h1 {
  margin-bottom: 6px;
  font-size: 25px;
  font-weight: 650;
}

.creator-welcome p {
  font-size: 14px;
}

.creator-profile,
.creator-quick-actions {
  border: 0;
  border-bottom: 1px solid #eaeaea;
  border-radius: 0;
  padding: 0 0 28px;
  background: transparent;
}

.creator-stats > div {
  border: 0;
  border-right: 1px solid #eaeaea;
  border-radius: 0;
  box-shadow: none;
  padding: 8px 20px 8px 0;
  background: transparent;
}

.creator-stats > div:last-child {
  border-right: 0;
}

.creator-stats > div .text-3xl {
  font-size: 27px;
}

:global(.dark .creator-welcome),
:global(.dark .creator-profile),
:global(.dark .creator-quick-actions),
:global(.dark .creator-stats > div) {
  border-color: #252525;
}

@media (max-width: 639px) {
  .creator-profile {
    padding-bottom: 24px;
  }

  .creator-stats > div {
    border-right: 0;
    border-bottom: 1px solid #eaeaea;
    padding: 12px 0;
  }

  .creator-stats > div:last-child {
    border-bottom: 0;
  }

  .creator-welcome h1 {
    font-size: 22px;
  }
}

.creator-account-dialog :deep(.el-input__wrapper),
.creator-account-dialog :deep(.el-textarea__inner) {
  padding-left: 0;
}
</style>
