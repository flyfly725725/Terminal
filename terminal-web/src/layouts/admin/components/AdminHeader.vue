<template>
    <div class="admin-header">
        <AnimatedSidebarTrigger class="admin-tool-button admin-sidebar-trigger"
                                :aria-label="sidebarToggleLabel"
                                :title="sidebarToggleTitle">
            <Menu v-if="sidebar.isMobile.value" :size="18" aria-hidden="true" />
            <PanelLeftClose v-else-if="sidebar.open.value" :size="18" aria-hidden="true" />
            <PanelLeftOpen v-else :size="18" aria-hidden="true" />
        </AnimatedSidebarTrigger>

        <TooltipProvider :delay="240" :skip-delay="300">
            <div class="admin-header-actions">
                <span class="admin-header-date">{{ currentDate }}</span>

                <ThemeToggle class="admin-theme-toggle" variant="circle" start="top-right"
                             :labels="themeToggleLabels"
                             :title="isDark ? themeToggleLabels.switchToLight : themeToggleLabels.switchToDark" />

                <Tooltip side="bottom" :side-offset="8">
                    <TooltipTrigger as-child>
                        <button class="admin-tool-button" type="button" aria-label="刷新当前页面"
                                @click="emit('refresh')">
                            <RotateCw :size="17" aria-hidden="true" />
                        </button>
                    </TooltipTrigger>
                    <TooltipContent>刷新</TooltipContent>
                </Tooltip>

                <Tooltip side="bottom" :side-offset="8">
                    <TooltipTrigger as-child>
                        <button class="admin-tool-button is-desktop-only" type="button"
                                :aria-label="isFullscreen ? '退出全屏' : '进入全屏'" @click="toggle">
                            <Minimize2 v-if="isFullscreen" :size="17" aria-hidden="true" />
                            <Maximize2 v-else :size="17" aria-hidden="true" />
                        </button>
                    </TooltipTrigger>
                    <TooltipContent>{{ isFullscreen ? '退出全屏' : '全屏' }}</TooltipContent>
                </Tooltip>

                <Tooltip side="bottom" :side-offset="8">
                    <TooltipTrigger as-child>
                        <button class="admin-tool-button" type="button" aria-label="返回前台"
                                @click="router.push('/')">
                            <House :size="17" aria-hidden="true" />
                        </button>
                    </TooltipTrigger>
                    <TooltipContent>返回前台</TooltipContent>
                </Tooltip>
            </div>
        </TooltipProvider>
    </div>

    <CreatorDialog v-model="dialogVisible" title="修改密码" width="min(420px, calc(100vw - 32px))"
                   @closed="resetPasswordForm">
        <form class="admin-password-form" novalidate @submit.prevent="onSubmit">
            <label class="admin-password-field">
                <span class="admin-password-label">邮箱</span>
                <Input :model-value="form.email" disabled />
            </label>

            <label class="admin-password-field">
                <span class="admin-password-label">新密码</span>
                <div class="admin-password-input-wrap">
                    <Input v-model="form.password" :type="showPassword ? 'text' : 'password'"
                           placeholder="请输入新密码" autocomplete="new-password"
                           @update:model-value="errors.password = ''" />
                    <button type="button" class="admin-password-eye"
                            :aria-label="showPassword ? '隐藏新密码' : '显示新密码'"
                            @click="showPassword = !showPassword">
                        <EyeOff v-if="showPassword" :size="16" aria-hidden="true" />
                        <Eye v-else :size="16" aria-hidden="true" />
                    </button>
                </div>
                <p v-if="errors.password" class="admin-password-error">{{ errors.password }}</p>
            </label>

            <label class="admin-password-field">
                <span class="admin-password-label">确认新密码</span>
                <div class="admin-password-input-wrap">
                    <Input v-model="form.rePassword" :type="showRePassword ? 'text' : 'password'"
                           placeholder="请确认新密码" autocomplete="new-password"
                           @update:model-value="errors.rePassword = ''" />
                    <button type="button" class="admin-password-eye"
                            :aria-label="showRePassword ? '隐藏确认密码' : '显示确认密码'"
                            @click="showRePassword = !showRePassword">
                        <EyeOff v-if="showRePassword" :size="16" aria-hidden="true" />
                        <Eye v-else :size="16" aria-hidden="true" />
                    </button>
                </div>
                <p v-if="errors.rePassword" class="admin-password-error">{{ errors.rePassword }}</p>
            </label>

            <div class="admin-password-actions">
                <ButtonBase type="button" variant="outline" :disabled="submitting"
                            @click="dialogVisible = false">
                    取消
                </ButtonBase>
                <ButtonBase type="submit" :disabled="submitting">
                    {{ submitting ? '提交中...' : '确定' }}
                </ButtonBase>
            </div>
        </form>
    </CreatorDialog>

    <CreatorConfirm ref="confirmDialogRef" />
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useDark, useFullscreen, useMutationObserver, useNow } from '@vueuse/core'
import {
    AnimatedSidebarTrigger, ButtonBase, Input, ThemeToggle, Tooltip, TooltipContent,
    TooltipProvider, TooltipTrigger, useAnimatedSidebar
} from 'beui-vue'
import {
    Eye, EyeOff, House, Maximize2, Menu, Minimize2, PanelLeftClose, PanelLeftOpen, RotateCw
} from 'lucide-vue-next'
import CreatorConfirm from '@/layouts/creator/components/CreatorConfirm.vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import { useUserStore } from '@/stores/user'
import { updateAdminPassword } from '@/api/admin/user'
import { showMessage } from '@/composables/util'

const emit = defineEmits(['refresh'])
const router = useRouter()
const sidebar = useAnimatedSidebar()
const userStore = useUserStore()
const confirmDialogRef = ref(null)
const dialogVisible = ref(false)
const isLoggingOut = ref(false)
const submitting = ref(false)
const showPassword = ref(false)
const showRePassword = ref(false)

const now = useNow({ interval: 60000 })
const currentDate = computed(() => now.value.toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'long', day: 'numeric'
}))
const sidebarToggleLabel = computed(() => {
    if (sidebar.isMobile.value) return sidebar.openMobile.value ? '关闭导航菜单' : '打开导航菜单'
    return sidebar.open.value ? '收起侧栏' : '展开侧栏'
})
const sidebarToggleTitle = computed(() => {
    if (sidebar.isMobile.value) return sidebarToggleLabel.value
    return sidebar.open.value ? '收起侧栏 (Ctrl+B)' : '展开侧栏 (Ctrl+B)'
})

const { isFullscreen, toggle } = useFullscreen()
const isDark = useDark()
const themeToggleLabels = { switchToLight: '切换到浅色模式', switchToDark: '切换到深色模式' }

useMutationObserver(document.documentElement, () => {
    const dark = document.documentElement.classList.contains('dark')
    if (dark !== isDark.value) isDark.value = dark
}, { attributes: true, attributeFilter: ['class'] })

const form = reactive({
    email: userStore.userInfo.email || '',
    password: '',
    rePassword: ''
})
const errors = reactive({
    password: '',
    rePassword: ''
})

watch(() => userStore.userInfo.email, (newValue) => {
    form.email = newValue || ''
})

/**
 * 统一处理侧栏左下角账号入口触发的修改密码与退出登录操作。
 */
function handleCommand(command) {
    if (command === 'updatePassword') {
        dialogVisible.value = true
    } else if (command === 'logout') {
        logout()
    }
}

defineExpose({ handleCommand })

/**
 * 退出当前管理员会话并在确认后返回前台首页。
 */
async function logout() {
    if (isLoggingOut.value) return
    try {
        await confirmDialogRef.value?.open('确定要退出登录吗？', '退出登录')
    } catch {
        return
    }
    isLoggingOut.value = true
    try {
        await userStore.logout()
        showMessage('已退出登录')
        await router.replace('/')
    } finally {
        isLoggingOut.value = false
    }
}

/**
 * 关闭修改密码弹窗时清理输入与校验提示，避免下次打开残留旧状态。
 */
function resetPasswordForm() {
    form.password = ''
    form.rePassword = ''
    errors.password = ''
    errors.rePassword = ''
    showPassword.value = false
    showRePassword.value = false
}

/**
 * 校验修改密码表单的新密码必填项与两次输入一致性。
 */
function validatePasswordForm() {
    errors.password = form.password.trim() ? '' : '请输入密码'
    if (!form.rePassword.trim()) {
        errors.rePassword = '请确认密码'
    } else if (form.password !== form.rePassword) {
        errors.rePassword = '两次密码输入不一致'
    } else {
        errors.rePassword = ''
    }
    return !errors.password && !errors.rePassword
}

/**
 * 提交管理员新密码，修改成功后注销当前会话并返回前台首页。
 */
async function onSubmit() {
    if (submitting.value || !validatePasswordForm()) return
    submitting.value = true
    try {
        const res = await updateAdminPassword(form)
        if (res.success) {
            showMessage('密码修改成功，请重新登录')
            await userStore.logout()
            dialogVisible.value = false
            await router.replace('/')
        }
    } finally {
        submitting.value = false
    }
}
</script>

<style scoped>
.admin-header {
    display: flex;
    height: var(--admin-header-height);
    align-items: center;
    padding: 0 24px;
    background: var(--beui-background);
}

.admin-header-actions {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-left: auto;
}

.admin-header-date {
    margin-right: 12px;
    font-size: 12px;
    color: var(--admin-secondary);
    white-space: nowrap;
}

.admin-tool-button {
    display: inline-grid;
    width: 36px;
    height: 36px;
    flex: none;
    place-items: center;
    border: 0;
    border-radius: 8px;
    background: transparent;
    color: var(--admin-secondary);
    cursor: pointer;
    transition: background-color 140ms ease, color 140ms ease;
}

.admin-sidebar-trigger {
    border: 1px solid var(--beui-border-strong);
    background: var(--beui-background);
}

.admin-theme-toggle.be-theme-toggle {
    width: 36px;
    height: 36px;
    border-radius: 8px;
    border-color: transparent;
    background: transparent;
    color: var(--beui-muted-foreground);
}

@media (hover: hover) and (pointer: fine) {
    .admin-tool-button:hover,
    .admin-theme-toggle.be-theme-toggle:hover {
        background: var(--admin-hover);
        color: var(--beui-foreground);
    }
}

.admin-tool-button:focus-visible {
    outline: 2px solid var(--admin-accent);
    outline-offset: 2px;
}

.admin-password-form {
    display: grid;
    gap: 14px;
}

.admin-password-field {
    display: grid;
    gap: 6px;
}

.admin-password-label {
    font-size: 13px;
    font-weight: 600;
    color: var(--beui-foreground);
}

.admin-password-input-wrap {
    position: relative;
}

.admin-password-input-wrap :deep(input) {
    padding-right: 38px;
}

.admin-password-eye {
    position: absolute;
    top: 50%;
    right: 6px;
    display: inline-grid;
    width: 28px;
    height: 28px;
    place-items: center;
    border: 0;
    border-radius: 6px;
    background: transparent;
    color: var(--beui-muted-foreground);
    cursor: pointer;
    transform: translateY(-50%);
}

.admin-password-eye:hover {
    color: var(--beui-foreground);
}

.admin-password-error {
    margin: 0;
    font-size: 12px;
    line-height: 1.4;
    color: var(--beui-destructive);
}

.admin-password-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 6px;
}

@media (max-width: 767px) {
    .admin-header {
        padding: 0 10px;
    }

    .admin-tool-button.is-desktop-only,
    .admin-header-date {
        display: none;
    }

    .admin-header-actions {
        gap: 2px;
    }
}

@media (min-width: 768px) and (max-width: 1199px) {
    .admin-header-date {
        display: none;
    }
}
</style>
