<template>
    <page-meta :page-style="themeStore.pageStyle" />
    <view class="page-shell profile-page" :class="themeStore.themeClass">
        <AppHeader variant="tab" title="我的" />

        <view class="tab-page-content" :class="contentEntryClass">
            <view v-if="isProfileVisible" class="profile-content">
                <view v-if="profileError" class="profile-retry" role="status">
                    <text>{{ profileError }}</text>
                    <button class="secondary-button" :disabled="loading" @click="loadUserInfo">重试</button>
                </view>

                <view class="profile-card compact-card">
                    <view class="avatar-section">
                        <view class="avatar-wrap" role="button" aria-label="更换头像" @click="chooseAvatar">
                            <image :src="displayAvatar" class="avatar" mode="aspectFill" />
                            <view v-if="avatarUploading" class="avatar-loading">上传中</view>
                            <view v-else class="avatar-edit">更换</view>
                        </view>
                        <view class="avatar-copy">
                            <text class="avatar-name">{{ form.nickName || '我的账户' }}</text>
                            <text class="avatar-email">{{ form.email || '账户已登录' }}</text>
                        </view>
                    </view>

                </view>
                <view v-if="loading && !profileReady" class="loading-state">
                    <view class="loading-spinner" /><text class="loading-label">正在读取个人资料</text>
                </view>
                <view v-if="profileReady" class="compact-card">
                    <view class="form-section">
                        <text class="card-title">编辑资料</text>
                        <label class="field">
                            <text class="field-label">昵称</text>
                            <input v-model.trim="form.nickName" class="text-input" type="text" maxlength="20"
                                    placeholder="请输入 2-20 个字符的昵称" />
                        </label>

                        <label class="field">
                            <text class="field-label">邮箱</text>
                            <input v-model.trim="form.email" class="text-input" type="text" placeholder="请输入邮箱地址" />
                        </label>

                        <view v-if="emailChanged" class="field">
                            <text class="field-label">新邮箱验证码</text>
                            <view class="code-row">
                                <input v-model.trim="form.emailCode" class="text-input code-input" type="number"
                                        maxlength="6" placeholder="输入 6 位验证码" />
                                <button class="secondary-button code-button" type="button"
                                        :disabled="emailCodeCountdown > 0 || emailCodeLoading"
                                        :loading="emailCodeLoading" @click="sendEmailCode">
                                    {{ emailCodeCountdown > 0 ? `${emailCodeCountdown}s 后重发` : '获取验证码' }}
                                </button>
                            </view>
                        </view>

                        <view class="field">
                            <text class="field-label">性别</text>
                            <picker mode="selector" :range="genderOptions" :value="genderIndex"
                                    @change="onGenderChange">
                                <view class="picker-input">
                                    <text>{{ form.gender || '请选择性别' }}</text>
                                    <text class="picker-arrow">⌄</text>
                                </view>
                            </picker>
                        </view>

                        <label class="field">
                            <text class="field-label">职业</text>
                            <input v-model.trim="form.occupation" class="text-input" type="text" maxlength="40"
                                    placeholder="例如：后端开发工程师" />
                        </label>

                        <label class="field">
                            <text class="field-label">个人简介</text>
                            <textarea v-model.trim="form.remark" class="textarea-input" maxlength="160"
                                    placeholder="写一句介绍自己的话" />
                            <text class="word-count">{{ form.remark.length }}/160</text>
                        </label>

                        <button class="primary-button" type="button" :loading="saving"
                                :disabled="saving || avatarUploading" @click="saveProfile">保存资料</button>
                    </view>
                </view>

                <view class="action-list compact-card">
                    <text class="card-title">账户与安全</text>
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
                    <view class="action-item" role="button" @click="openLegal('agreement')">
                        <text class="action-title">用户协议</text><text class="action-arrow">→</text>
                    </view>
                    <button class="logout-button" type="button" @click="confirmLogout">退出登录</button>
                </view>
            </view>

            <view v-else class="embedded-auth">
                <AuthPanel :embedded="true" :back-url="getPreviousTab()" @success="handleAuthSuccess" />
            </view>
        </view>

        <view v-if="isProfileVisible && passwordVisible" class="dialog-mask"
                @click.self="passwordVisible = false" @touchmove.stop.prevent>
            <scroll-view class="password-dialog" scroll-y @click.stop>
                <view class="dialog-header">
                    <view>
                        <text class="dialog-title">修改密码</text>
                        <text class="dialog-subtitle">设置后请使用新密码登录</text>
                    </view>
                    <button class="dialog-close" type="button" aria-label="关闭修改密码"
                            @click="passwordVisible = false">×</button>
                </view>

                <label class="field">
                    <text class="field-label">原密码</text>
                    <view class="password-wrap">
                        <input v-model="passwordForm.oldPassword" class="text-input password-input"
                                :password="!passwordVisibility.old" placeholder="输入原密码" />
                        <button class="password-toggle" @click="passwordVisibility.old = !passwordVisibility.old">
                            {{ passwordVisibility.old ? '隐藏' : '显示' }}
                        </button>
                    </view>
                </label>
                <label class="field">
                    <text class="field-label">新密码</text>
                    <view class="password-wrap">
                        <input v-model="passwordForm.newPassword" class="text-input password-input"
                                :password="!passwordVisibility.next" placeholder="设置 6-20 位新密码" />
                        <button class="password-toggle" @click="passwordVisibility.next = !passwordVisibility.next">
                            {{ passwordVisibility.next ? '隐藏' : '显示' }}
                        </button>
                    </view>
                </label>
                <label class="field">
                    <text class="field-label">确认新密码</text>
                    <view class="password-wrap">
                        <input v-model="passwordForm.confirmPassword" class="text-input password-input"
                                :password="!passwordVisibility.confirm" placeholder="再次输入新密码" />
                        <button class="password-toggle"
                                @click="passwordVisibility.confirm = !passwordVisibility.confirm">
                            {{ passwordVisibility.confirm ? '隐藏' : '显示' }}
                        </button>
                    </view>
                </label>

                <button class="primary-button" type="button" :loading="passwordSaving" :disabled="passwordSaving"
                        @click="savePassword">确认修改</button>
            </scroll-view>
        </view>

        <LegalModal
            :visible="legalVisible"
            :initial-tab="legalTab"
            @update:visible="legalVisible = $event"
        />
        <CustomTabBar current="/pages/profile/index" />
    </view>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { onShow, onUnload } from '@dcloudio/uni-app'
import AppHeader from '@/components/AppHeader.vue'
import CustomTabBar from '@/components/CustomTabBar.vue'
import { useThemeStore } from '@/stores/theme'
import { useTabPageTransition } from '@/composables/useTabPageTransition'
import LegalModal from '@/components/LegalModal.vue'
import AuthPanel from '@/components/auth-panel.vue'
import {
    getProfileInfo,
    sendEmailChangeCode,
    updatePassword,
    uploadAvatar
} from '@/api/auth'
import { useAuthStore } from '@/stores/auth'
import { getPreviousTab, trackTab } from '@/utils/tab'

const themeStore = useThemeStore()
const { contentEntryClass } = useTabPageTransition('/pages/profile/index')
const authStore = useAuthStore()
const profileError = ref('')
const profileReady = ref(false)
const avatarChoosing = ref(false)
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
const loading = ref(false)
const isProfileVisible = computed(() => authStore.isLoggedIn)

/**
 * 返回个人页时收起安全设置与法律说明弹窗。
 */
function resetTransientPanels() {
    passwordVisible.value = false
    legalVisible.value = false
}

onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
    trackTab('/pages/profile/index')
    authStore.syncSession()
    if (avatarChoosing.value || avatarUploading.value) return
    resetTransientPanels()
    if (authStore.isLoggedIn) loadUserInfo()
})

watch(() => authStore.isLoggedIn, (loggedIn) => {
    if (!loggedIn) {
        resetTransientPanels()
        clearEmailCodeCountdown()
        profileReady.value = false
        profileError.value = ''
    }
})

/**
 * 在有效 Token 会话内读取资料，网络失败保留个人页并提供重试，拒绝旧会话响应回填。
 */
async function loadUserInfo() {
    if (!authStore.isLoggedIn || loading.value) return
    const activeToken = uni.getStorageSync('token')
    loading.value = true
    profileError.value = ''
    try {
        const basicInfo = await authStore.fetchUserInfo()
        if (!authStore.isLoggedIn || uni.getStorageSync('token') !== activeToken) return
        const res = await getProfileInfo()
        if (!authStore.isLoggedIn || uni.getStorageSync('token') !== activeToken) return
        if (!res.success || !res.data) throw new Error('个人资料加载失败')
        authStore.setUserInfo(res.data)
        fillForm(authStore.userInfo)
        profileReady.value = true
        if (!basicInfo) profileError.value = '部分账户信息读取失败，可重试刷新'
    } catch (error) {
        if (authStore.isLoggedIn && uni.getStorageSync('token') === activeToken) {
            profileError.value = '资料暂时无法读取，请重试'
        }
    } finally {
        loading.value = false
    }
}

/**
 * 内嵌登录成功后同步 Token 会话并读取资料，资料失败时保留已登录界面。
 */
function handleAuthSuccess() {
    authStore.syncSession()
    if (authStore.isLoggedIn) {
        fillForm(authStore.userInfo)
        loadUserInfo()
    }
}

/**
 * 将当前账户资料回填表单，并记录邮箱换绑的比较基准。
 */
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

fillForm(authStore.userInfo)

/**
 * 以轻量提示反馈资料编辑和安全操作的结果。
 */
function showMessage(title) {
    uni.showToast({ title, icon: 'none', duration: 2000 })
}

/**
 * 将选择器索引映射为后端约定的性别文本。
 */
function onGenderChange(event) {
    form.gender = genderOptions[Number(event.detail.value)] || '未知'
}

/**
 * 取得微信隐私授权后选择并上传个人头像。
 */
function chooseAvatar() {
    if (avatarChoosing.value || avatarUploading.value) return

    /**
     * 选择本地头像并上传，上传失败时恢复之前的头像。
     */
    const chooseImage = () => {
        avatarChoosing.value = true
        uni.chooseImage({
            count: 1,
            sizeType: ['compressed'],
            sourceType: ['album'],
            complete: () => { avatarChoosing.value = false },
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

/**
 * 向新邮箱发送换绑验证码，并启动六十秒重发倒计时。
 */
async function sendEmailCode() {
    if (emailCodeLoading.value || emailCodeCountdown.value > 0) return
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

/**
 * 校验昵称与换绑凭证，将资料提交至现有账户接口。
 */
async function saveProfile() {
    if (saving.value || avatarUploading.value || !profileReady.value) return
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

/**
 * 校验原密码和两次新密码后提交改密请求。
 */
async function savePassword() {
    if (passwordSaving.value) return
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

/**
 * 清空密码和可见性状态，避免再次打开时显示上次输入。
 */
function resetPasswordForm() {
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordVisibility.old = false
    passwordVisibility.next = false
    passwordVisibility.confirm = false
}

/**
 * 在当前页面打开指定的隐私政策或用户协议。
 */
function openLegal(tab) {
    legalTab.value = tab
    legalVisible.value = true
}

/**
 * 确认后清理服务端及本地会话，并返回首页。
 */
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

/**
 * 限制邮箱验证码重发频率，结束后释放定时器。
 */
function startEmailCodeCountdown() {
    clearEmailCodeCountdown()
    emailCodeCountdown.value = 60
    emailCodeTimer = setInterval(() => {
        emailCodeCountdown.value -= 1
        if (emailCodeCountdown.value <= 0) clearEmailCodeCountdown()
    }, 1000)
}

/**
 * 离页或操作完成时清理验证码定时器，避免残留更新。
 */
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

<style lang="scss" scoped>
.profile-content { display: flex; flex-direction: column; gap: 20rpx; padding: 28rpx; }
.compact-card {
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.card-title, .dialog-title { display: block; color: var(--beui-foreground); font-size: 30rpx; font-weight: 600; }
.card-title { margin-bottom: 24rpx; }
.avatar-section { display: flex; align-items: center; gap: 24rpx; }
.avatar-wrap {
    position: relative;
    flex: 0 0 auto;
    min-width: max(128rpx, 44px);
    min-height: max(128rpx, 44px);
}
.avatar { display: block; width: 128rpx; height: 128rpx; border-radius: 50%; border: 1rpx solid var(--beui-border); }
.avatar-edit, .avatar-loading {
    position: absolute;
    right: 0;
    bottom: 0;
    padding: 4rpx 12rpx;
    border-radius: 9999rpx;
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
    font-size: 20rpx;
}
.avatar-copy { display: flex; flex-direction: column; min-width: 0; gap: 8rpx; overflow-wrap: anywhere; }
.avatar-name { color: var(--beui-foreground); font-size: 32rpx; font-weight: 600; }
.avatar-email { color: var(--beui-muted-foreground); font-size: 24rpx; }
.field { display: block; margin-bottom: 24rpx; }
.field-label { display: block; margin-bottom: 12rpx; color: var(--beui-foreground); font-size: 26rpx; }
.text-input, .picker-input, .textarea-input {
    box-sizing: border-box;
    width: 100%;
    padding: 20rpx 24rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 20rpx;
    background: var(--beui-card);
    color: var(--beui-foreground);
    font-size: 26rpx;
}
.text-input, .picker-input { height: max(88rpx, 44px); }
.text-input:focus, .textarea-input:focus { border-color: var(--beui-input-focus); }
.picker-input { display: flex; align-items: center; justify-content: space-between; }
.textarea-input { min-height: 180rpx; line-height: 1.6; }
.word-count {
    display: block;
    margin-top: 8rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    text-align: right;
}
.code-row, .password-wrap { display: flex; align-items: center; gap: 12rpx; }
.code-input, .password-wrap .text-input { flex: 1; min-width: 0; }
.primary-button, .secondary-button, .logout-button, .password-toggle, .dialog-close {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0 24rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-background);
    color: var(--beui-foreground);
    font-size: 26rpx;
    line-height: 1.4;
}
.primary-button {
    min-height: max(92rpx, 44px);
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
    font-weight: 600;
}
.primary-button[disabled], .secondary-button[disabled] { opacity: 0.5; }
.code-button { flex: 0 0 auto; padding: 0 18rpx; font-size: 22rpx; }
.password-toggle { flex: 0 0 auto; padding: 0 12rpx; font-size: 24rpx; }
.action-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: max(88rpx, 44px);
    padding: 16rpx 0;
    border-bottom: 1rpx solid var(--beui-border);
    color: var(--beui-foreground);
    font-size: 26rpx;
}
.action-item:active { background: var(--beui-card); }
.action-title, .action-desc { display: block; }
.action-desc, .action-arrow { color: var(--beui-muted-foreground); font-size: 22rpx; }
.logout-button { margin-top: 28rpx; border-color: var(--beui-destructive-ring); color: var(--beui-destructive); }
.profile-retry {
    display: flex;
    align-items: center;
    gap: 16rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.profile-retry text { flex: 1; }
.loading-state { padding: 60rpx 0; }
.loading-label { color: var(--beui-muted-foreground); }
.embedded-auth :deep(.auth-page) { min-height: 0; }
.embedded-auth :deep(.app-header) { display: none; }
.dialog-mask {
    position: fixed;
    z-index: 90;
    inset: 0;
    display: flex;
    align-items: flex-end;
    background: var(--beui-modal-backdrop);
}
.password-dialog {
    box-sizing: border-box;
    width: 100%;
    height: min(85vh, 1040rpx);
    max-height: 85vh;
    padding: 32rpx 28rpx calc(32rpx + env(safe-area-inset-bottom));
    border-radius: 32rpx 32rpx 0 0;
    background: var(--beui-background);
    box-shadow: var(--beui-overlay-shadow);
}
.dialog-header { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; margin-bottom: 28rpx; }
.dialog-subtitle { display: block; color: var(--beui-muted-foreground); font-size: 24rpx; }
.dialog-close { width: max(88rpx, 44px); padding: 0; flex: 0 0 auto; font-size: 40rpx; }
</style>
