<template>
  <div class="space-y-6">
    <section class="creator-panel">
      <p class="font-mono text-xs font-semibold tracking-[0.22em] text-accent">CREATOR SPACE</p>
      <h1 class="mt-2 text-2xl font-bold text-gray-900 dark:text-white">欢迎回来，{{ creatorStore.creatorInfo.nickName || '创作者' }}</h1>
      <p class="mt-2 text-sm text-gray-500 dark:text-gray-400">{{ isCreator ? '在这里管理你的文章、知识库和碎记。' : '在这里查看个人资料和互动记录。' }}</p>
    </section>

    <section class="creator-panel">
      <div class="mb-5 flex flex-wrap items-center justify-between gap-3">
        <h2 class="text-lg font-semibold text-gray-900 dark:text-white">个人信息</h2>
        <div class="flex flex-wrap gap-2">
          <el-button type="primary" link :icon="Lock" @click="passwordVisible = true">修改密码</el-button>
          <el-button type="primary" link :icon="Edit" @click="openProfile">编辑资料</el-button>
        </div>
      </div>
      <div class="flex flex-col items-start gap-6 sm:flex-row sm:items-center">
        <img :src="creatorStore.creatorInfo.avatar || '/favicon.svg'" alt="用户头像" width="80" height="80" class="h-20 w-20 shrink-0 rounded-full border-2 border-gray-200 object-cover dark:border-gray-700">
        <div class="min-w-0">
          <h3 class="text-xl font-bold text-gray-900 dark:text-white">{{ creatorStore.creatorInfo.nickName || '未设置昵称' }}</h3>
          <dl class="mt-3 grid grid-cols-1 gap-3 text-sm text-gray-600 dark:text-gray-400 sm:grid-cols-2">
            <div class="profile-detail"><el-icon><Message /></el-icon><dt class="sr-only">邮箱</dt><dd class="break-all">{{ creatorStore.creatorInfo.email || '未设置邮箱' }}</dd></div>
            <div class="profile-detail"><el-icon><User /></el-icon><dt class="sr-only">性别</dt><dd>{{ creatorStore.creatorInfo.gender || '未知' }}</dd></div>
            <div v-if="creatorStore.creatorInfo.occupation" class="profile-detail"><el-icon><Briefcase /></el-icon><dt class="sr-only">职业</dt><dd>{{ creatorStore.creatorInfo.occupation }}</dd></div>
            <div v-if="creatorStore.creatorInfo.remark" class="profile-detail"><el-icon><ChatDotRound /></el-icon><dt class="sr-only">签名</dt><dd class="truncate">{{ creatorStore.creatorInfo.remark }}</dd></div>
          </dl>
        </div>
      </div>
    </section>

    <section v-if="isCreator" class="grid grid-cols-1 gap-4 md:grid-cols-3">
      <button v-for="item in statCards" :key="item.path" type="button" class="stat-panel text-left" @click="go(item.path)">
        <div class="flex items-center justify-between">
          <div class="stat-icon" :class="item.iconBg"><el-icon class="text-2xl" :class="item.color"><component :is="item.icon" /></el-icon></div>
          <span class="text-xs text-gray-400">{{ item.label }}</span>
        </div>
        <strong class="mt-4 block text-3xl font-bold text-gray-900 dark:text-white">{{ stats[item.key] }}</strong>
        <span class="mt-1 block text-sm text-gray-500 dark:text-gray-400">{{ item.unit }}</span>
      </button>
    </section>

    <section v-if="isCreator" class="creator-panel">
      <h2 class="text-lg font-semibold text-gray-900 dark:text-white">快捷操作</h2>
      <div class="mt-4 grid grid-cols-2 gap-4 md:grid-cols-4">
        <button v-for="item in quickActions" :key="item.path" type="button" class="quick-action" @click="go(item.path)"><el-icon class="action-icon"><component :is="item.icon" /></el-icon><span>{{ item.label }}</span></button>
      </div>
    </section>

    <el-dialog v-model="profileVisible" title="编辑资料" width="560px" :close-on-click-modal="false" @closed="resetProfile">
      <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-position="top">
        <el-form-item label="头像"><div class="flex items-center gap-4"><img :src="profileForm.avatar || '/favicon.svg'" alt="头像预览" class="h-16 w-16 rounded-full object-cover"><el-upload action="#" :auto-upload="false" :show-file-list="false" :on-change="handleAvatarChange"><el-button :loading="avatarUploading">上传头像</el-button></el-upload></div></el-form-item>
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-2"><el-form-item label="昵称" prop="nickName"><el-input v-model="profileForm.nickName" maxlength="20" clearable /></el-form-item><el-form-item label="性别"><el-select v-model="profileForm.gender" class="w-full"><el-option label="未知" value="未知" /><el-option label="男" value="男" /><el-option label="女" value="女" /></el-select></el-form-item></div>
        <el-form-item label="邮箱" prop="email"><el-input v-model="profileForm.email" clearable /></el-form-item>
        <el-form-item v-if="emailChanged" label="邮箱验证码" prop="emailCode"><div class="flex w-full gap-2"><el-input v-model="profileForm.emailCode" maxlength="6" /><el-button :disabled="emailCodeCountdown > 0" :loading="emailCodeSending" @click="sendEmailCode">{{ emailCodeCountdown > 0 ? `${emailCodeCountdown}s 后重试` : '发送验证码' }}</el-button></div></el-form-item>
        <el-form-item label="职业"><el-input v-model="profileForm.occupation" maxlength="50" clearable /></el-form-item>
        <el-form-item label="签名"><el-input v-model="profileForm.remark" type="textarea" :rows="3" maxlength="200" show-word-limit /></el-form-item>
      </el-form>
      <template #footer><el-button @click="profileVisible = false">取消</el-button><el-button type="primary" :loading="profileSubmitting" @click="submitProfile">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="passwordVisible" title="修改密码" width="460px" :close-on-click-modal="false" @closed="resetPassword">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top"><el-form-item label="当前密码" prop="oldPassword"><el-input v-model="passwordForm.oldPassword" type="password" show-password /></el-form-item><el-form-item label="新密码" prop="newPassword"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item><el-form-item label="确认新密码" prop="confirmPassword"><el-input v-model="passwordForm.confirmPassword" type="password" show-password /></el-form-item></el-form>
      <template #footer><el-button @click="passwordVisible = false">取消</el-button><el-button type="primary" :loading="passwordSubmitting" @click="submitPassword">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Briefcase, ChatDotRound, Collection, Document, Edit, Lock, Message, User, View } from '@element-plus/icons-vue'
import { getCreatorArticlePageList } from '~/composables/useCreatorArticle'
import { getCreatorMemoryPageList } from '~/composables/useCreatorMemory'
import { getCreatorWikiPageList } from '~/composables/useCreatorWiki'
import { sendCreatorEmailChangeCode, updateCreatorInfo, updateCreatorPassword, uploadCreatorAvatar } from '~/composables/useCreatorAuth'
import { useCreatorStore } from '~/stores/creator'
import { useFrontendUserStore } from '~/stores/frontend-user'
import { showMessage } from '~/composables/useUtil'

definePageMeta({ layout: 'creator', middleware: 'creator-auth' })
useSeoMeta({ title: '创作者中心', robots: 'noindex, nofollow' })

const creatorStore = useCreatorStore()
const frontendUserStore = useFrontendUserStore()
const isCreator = computed(() => frontendUserStore.isCreator)
const stats = reactive({ articleCount: 0, wikiCount: 0, memoryCount: 0 })
const statCards = [
  { key: 'articleCount', label: '文章', unit: '篇文章', path: '/creator/article/list', icon: Document, color: 'text-blue-500', iconBg: 'bg-blue-50 dark:bg-blue-900/20' },
  { key: 'wikiCount', label: '知识库', unit: '个知识库', path: '/creator/wiki/list', icon: Collection, color: 'text-emerald-500', iconBg: 'bg-emerald-50 dark:bg-emerald-900/20' },
  { key: 'memoryCount', label: '碎记', unit: '条碎记', path: '/creator/memory/list', icon: Edit, color: 'text-violet-500', iconBg: 'bg-violet-50 dark:bg-violet-900/20' }
] as const
const quickActions = [
  { label: '写文章', path: '/creator/article/list?action=write', icon: Document },
  { label: '新建知识库', path: '/creator/wiki/list?action=write', icon: Collection },
  { label: '写碎记', path: '/creator/memory/list?action=write', icon: Edit },
  { label: '预览博客', path: '/', icon: View }
]
const go = (path: string) => navigateTo(path)

const profileVisible = ref(false)
const profileSubmitting = ref(false)
const avatarUploading = ref(false)
const profileFormRef = ref<any>(null)
const originalEmail = ref('')
const profileForm = reactive({ nickName: '', email: '', emailCode: '', avatar: '', gender: '未知', occupation: '', remark: '' })
const emailChanged = computed(() => profileForm.email !== originalEmail.value)
const emailCodeSending = ref(false)
const emailCodeCountdown = ref(0)
let emailCodeTimer: ReturnType<typeof setInterval> | null = null
const profileRules = { nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }], email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }, { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }], emailCode: [{ validator: (_rule: any, value: string, callback: (error?: Error) => void) => { if (emailChanged.value && !/^\d{6}$/.test(value || '')) callback(new Error('请输入 6 位验证码')); else callback() }, trigger: 'blur' }] }

const passwordVisible = ref(false)
const passwordSubmitting = ref(false)
const passwordFormRef = ref<any>(null)
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const passwordRules = { oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }], newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }], confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, { validator: (_rule: any, value: string, callback: (error?: Error) => void) => value !== passwordForm.newPassword ? callback(new Error('两次输入的新密码不一致')) : callback(), trigger: 'blur' }] }

const loadStats = async () => {
  if (!isCreator.value) return
  const [articles, wikis, memories] = await Promise.allSettled([
    getCreatorArticlePageList({ current: 1, size: 1 }),
    getCreatorWikiPageList({ current: 1, size: 1 }),
    getCreatorMemoryPageList({ current: 1, size: 1, type: 1 })
  ])
  if (articles.status === 'fulfilled' && (articles.value as any)?.success) stats.articleCount = Number((articles.value as any).total || 0)
  if (wikis.status === 'fulfilled' && (wikis.value as any)?.success) stats.wikiCount = Number((wikis.value as any).total || 0)
  if (memories.status === 'fulfilled' && (memories.value as any)?.success) stats.memoryCount = Number((memories.value as any).total || 0)
}

const openProfile = () => { const info = creatorStore.creatorInfo || {}; originalEmail.value = info.email || ''; Object.assign(profileForm, { nickName: info.nickName || '', email: info.email || '', emailCode: '', avatar: info.avatar || '', gender: info.gender || '未知', occupation: info.occupation || '', remark: info.remark || '' }); profileVisible.value = true }
const resetProfile = () => { profileFormRef.value?.clearValidate?.(); profileForm.emailCode = ''; emailCodeCountdown.value = 0 }
const sendEmailCode = async () => { if (!emailChanged.value || emailCodeSending.value) return; try { await profileFormRef.value?.validateField('email'); emailCodeSending.value = true; const res: any = await sendCreatorEmailChangeCode(profileForm.email); if (!res?.success) { showMessage(res?.message || '验证码发送失败', 'error'); return } showMessage('验证码已发送'); emailCodeCountdown.value = 60; emailCodeTimer && clearInterval(emailCodeTimer); emailCodeTimer = setInterval(() => { emailCodeCountdown.value -= 1; if (emailCodeCountdown.value <= 0 && emailCodeTimer) { clearInterval(emailCodeTimer); emailCodeTimer = null } }, 1000) } catch { /* 表单校验失败。 */ } finally { emailCodeSending.value = false } }
const handleAvatarChange = async (file: any) => { if (!file.raw) return; avatarUploading.value = true; try { const body = new FormData(); body.append('file', file.raw); const res: any = await uploadCreatorAvatar(body); if (!res?.success) { showMessage(res?.message || '头像上传失败', 'error'); return } profileForm.avatar = res.data?.url || ''; showMessage('头像上传成功') } finally { avatarUploading.value = false } }
const submitProfile = async () => { const valid = await profileFormRef.value?.validate().catch(() => false); if (!valid) return; profileSubmitting.value = true; try { const res: any = await updateCreatorInfo({ ...profileForm, emailCode: emailChanged.value ? profileForm.emailCode : null }); if (!res?.success) { showMessage(res?.message || '保存失败', 'error'); return } await Promise.all([creatorStore.setCreatorInfo(), frontendUserStore.fetchUserInfo()]); showMessage('个人资料更新成功'); profileVisible.value = false } finally { profileSubmitting.value = false } }
const resetPassword = () => { passwordFormRef.value?.clearValidate?.(); Object.assign(passwordForm, { oldPassword: '', newPassword: '', confirmPassword: '' }) }
const submitPassword = async () => { const valid = await passwordFormRef.value?.validate().catch(() => false); if (!valid) return; passwordSubmitting.value = true; try { const res: any = await updateCreatorPassword(passwordForm); if (!res?.success) { showMessage(res?.message || '密码修改失败', 'error'); return } showMessage('密码修改成功，请重新登录'); await creatorStore.logout(); frontendUserStore.clearSession(); passwordVisible.value = false; await navigateTo('/login') } finally { passwordSubmitting.value = false } }

onMounted(loadStats)
onBeforeUnmount(() => { if (emailCodeTimer) clearInterval(emailCodeTimer) })
</script>

<style scoped>
.creator-panel, .stat-panel { border: 1px solid #f3f4f6; border-radius: 12px; background: #fff; padding: 24px; }
.stat-panel { cursor: pointer; transition: border-color .2s, box-shadow .2s, transform .2s; }
.stat-panel:hover { border-color: #10b981; box-shadow: 0 8px 24px rgba(15, 23, 42, .06); transform: translateY(-2px); }
.stat-icon { display: flex; width: 48px; height: 48px; align-items: center; justify-content: center; border-radius: 8px; }
.profile-detail { display: flex; min-width: 0; align-items: center; gap: 8px; }
.profile-detail .el-icon { flex: 0 0 auto; color: #9ca3af; }
.quick-action { display: flex; min-height: 88px; flex-direction: column; align-items: center; justify-content: center; gap: 8px; border: 1px solid #e5e7eb; border-radius: 8px; color: #4b5563; font-size: 13px; transition: border-color .2s, background-color .2s; }
.quick-action:hover { border-color: #10b981; background: #ecfdf5; color: #047857; }
.action-icon { color: #9ca3af; font-size: 30px; }
.quick-action:hover .action-icon { color: #10b981; }
:global(.dark) .creator-panel, :global(.dark) .stat-panel { border-color: #374151; background: #1f2937; }
:global(.dark) .stat-panel:hover { border-color: #10b981; }
:global(.dark) .profile-detail .el-icon { color: #6b7280; }
:global(.dark) .quick-action { border-color: #4b5563; color: #d1d5db; }
:global(.dark) .quick-action:hover { background: rgba(16, 185, 129, .12); }
</style>
