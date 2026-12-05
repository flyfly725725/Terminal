<template>
    <div class="admin-login-page">
        <!-- 左侧面板：终端主题品牌区 -->
        <div class="admin-login-brand hidden md:flex">
            <div class="particles" ref="particlesRef"></div>
            <div class="admin-login-grid"></div>

            <div class="admin-login-showcase">
                <div class="admin-terminal-window">
                    <div class="admin-terminal-bar">
                        <span class="dot dot-red"></span>
                        <span class="dot dot-yellow"></span>
                        <span class="dot dot-green"></span>
                        <span class="admin-terminal-title">terminal — bash</span>
                    </div>
                    <div class="admin-terminal-body">
                        <div class="code-line text-emerald-400">
                            <span class="text-emerald-500">❯</span> ssh blog@terminal
                        </div>
                        <div class="code-line text-gray-300">
                            <span class="text-emerald-500">❯</span> cat /etc/motd
                        </div>
                        <div class="code-line text-gray-400 pl-4">
                            欢迎来到 <span class="text-emerald-400">终端旁的碎语</span>
                        </div>
                        <div class="code-line text-gray-500 pl-4">
                            terminal_blog v2.0
                        </div>
                        <div class="code-line text-gray-300 mt-2">
                            <span class="text-emerald-500">❯</span> ./login.sh
                        </div>
                        <div class="code-line text-gray-400 pl-4 typing-cursor">
                            请输入开机密码
                        </div>
                    </div>
                </div>

                <h1 class="admin-login-site-title">终端旁的碎语</h1>
                <p class="admin-login-site-author">By-fly</p>
                <p class="admin-login-site-slogan">终端敲出逻辑，碎语写下心得</p>
                <p class="admin-login-site-slogan">这里是技术人的自留地</p>
            </div>
        </div>

        <!-- 右侧面板：BeUI 登录表单区 -->
        <div class="admin-login-panel">
            <div class="admin-login-topbar">
                <ThemeToggle class="admin-login-theme-toggle" variant="circle" start="top-right"
                             :labels="themeToggleLabels"
                             :title="isDark ? themeToggleLabels.switchToLight : themeToggleLabels.switchToDark" />
            </div>

            <div class="admin-login-form-wrap">
                <div class="admin-login-card">
                    <div class="md:hidden text-center mb-8">
                        <BrandMark size="large" class="inline-flex mb-3 shadow-lg" />
                        <h2 class="text-2xl font-bold text-gray-800 dark:text-white">终端旁的碎语</h2>
                        <p class="text-gray-400 text-sm mt-1">fly-blog</p>
                    </div>

                    <div class="admin-login-heading">
                        <h2>欢迎回来</h2>
                        <p>登录以继续管理您的博客</p>
                    </div>

                    <form class="admin-login-form" novalidate @submit.prevent="onSubmit">
                        <div class="admin-login-field">
                            <label class="admin-login-label" for="admin-login-email">邮箱</label>
                            <Input id="admin-login-email" v-model="form.username" type="email"
                                   placeholder="请输入邮箱" autocomplete="username"
                                   @update:model-value="errors.username = ''">
                                <template #leftIcon>
                                    <Mail :size="16" aria-hidden="true" />
                                </template>
                            </Input>
                            <p v-if="errors.username" class="admin-login-error">{{ errors.username }}</p>
                        </div>

                        <div class="admin-login-field">
                            <label class="admin-login-label" for="admin-login-password">密码</label>
                            <div class="admin-login-password-wrap">
                                <Input id="admin-login-password" v-model="form.password"
                                       :type="showPassword ? 'text' : 'password'"
                                       placeholder="请输入密码" autocomplete="current-password"
                                       @update:model-value="errors.password = ''">
                                    <template #leftIcon>
                                        <Lock :size="16" aria-hidden="true" />
                                    </template>
                                </Input>
                                <button type="button" class="admin-login-eye"
                                        :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                                        @click="showPassword = !showPassword">
                                    <EyeOff v-if="showPassword" :size="16" aria-hidden="true" />
                                    <Eye v-else :size="16" aria-hidden="true" />
                                </button>
                            </div>
                            <p v-if="errors.password" class="admin-login-error">{{ errors.password }}</p>
                        </div>

                        <ButtonBase type="submit" class="admin-login-submit" ripple :disabled="loading">
                            <LogIn :size="16" aria-hidden="true" />
                            {{ loading ? '登录中...' : '登 录' }}
                        </ButtonBase>
                    </form>

                    <p class="admin-login-footer">
                        终端旁的碎语 · 记录每一个瞬间
                    </p>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useDark, useMutationObserver } from '@vueuse/core'
import { ButtonBase, Input, ThemeToggle } from 'beui-vue'
import { Eye, EyeOff, Lock, LogIn, Mail } from 'lucide-vue-next'
import BrandMark from '@/components/BrandMark.vue'
import { login } from '@/api/admin/user'
import { showMessage } from '@/composables/util'
import { setToken } from '@/composables/cookie'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const showPassword = ref(false)
const particlesRef = ref(null)

const form = reactive({
    username: '',
    password: ''
})

const errors = reactive({
    username: '',
    password: ''
})

const isDark = useDark()
const themeToggleLabels = { switchToLight: '切换到浅色模式', switchToDark: '切换到深色模式' }

useMutationObserver(document.documentElement, () => {
    const dark = document.documentElement.classList.contains('dark')
    if (dark !== isDark.value) isDark.value = dark
}, { attributes: true, attributeFilter: ['class'] })

/**
 * 校验后台登录账号和密码是否填写完整。
 */
function validateForm() {
    errors.username = form.username.trim() ? '' : '用户名不能为空'
    errors.password = form.password.trim() ? '' : '密码不能为空'
    return !errors.username && !errors.password
}

/**
 * 提交管理员登录凭证，登录成功后保存会话并跳转后台仪表盘。
 */
async function onSubmit() {
    if (loading.value || !validateForm()) return
    loading.value = true
    try {
        const res = await login(form.username.trim(), form.password)
        if (res.success === true) {
            showMessage('登录成功')
            setToken(res.data.token)
            userStore.setUserInfo()
            router.replace('/admin/index')
        }
    } catch {
        // 错误已由 axios 响应拦截器统一提示
    } finally {
        loading.value = false
    }
}

/**
 * 生成左侧终端主题区的漂浮微粒装饰元素。
 */
function createParticles() {
    const container = particlesRef.value
    if (!container) return
    const colors = [
        'rgba(16, 185, 129, 0.12)',
        'rgba(5, 150, 105, 0.1)',
        'rgba(52, 211, 153, 0.08)'
    ]
    for (let i = 0; i < 30; i++) {
        const particle = document.createElement('div')
        particle.classList.add('particle')
        const size = Math.random() * 6 + 2
        particle.style.width = `${size}px`
        particle.style.height = `${size}px`
        particle.style.left = `${Math.random() * 100}%`
        particle.style.background = colors[Math.floor(Math.random() * colors.length)]
        particle.style.animationDuration = `${Math.random() * 15 + 10}s`
        particle.style.animationDelay = `${Math.random() * 10}s`
        container.appendChild(particle)
    }
}

onMounted(() => {
    createParticles()
})
</script>

<style scoped>
.admin-login-page {
    display: flex;
    min-height: 100dvh;
    background: #151515;
}

.admin-login-brand {
    position: relative;
    flex: 1;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    background: #151515;
}

.particles {
    position: absolute;
    inset: 0;
    pointer-events: none;
    overflow: hidden;
}

.admin-login-grid {
    position: absolute;
    inset: 0;
    opacity: 0.04;
    background-image: linear-gradient(rgba(16, 185, 129, 0.3) 1px, transparent 1px),
        linear-gradient(90deg, rgba(16, 185, 129, 0.3) 1px, transparent 1px);
    background-size: 60px 60px;
}

.admin-login-showcase {
    position: relative;
    z-index: 2;
    max-width: 480px;
    padding: 0 40px;
    text-align: center;
}

.admin-terminal-window {
    display: inline-block;
    margin-bottom: 36px;
    overflow: hidden;
    border: 1px solid rgb(255 255 255 / 0.08);
    border-radius: 12px;
    background: #1c1c1c;
    box-shadow: 0 24px 48px rgba(0, 0, 0, 0.45);
}

.admin-terminal-bar {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 16px;
    background: #151515;
    border-bottom: 1px solid rgb(255 255 255 / 0.06);
}

.dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
}

.dot-red { background: #ef4444; box-shadow: 0 0 8px #ef4444; }
.dot-yellow { background: #f59e0b; box-shadow: 0 0 8px #f59e0b; }
.dot-green { background: #10b981; box-shadow: 0 0 8px #10b981; }

.admin-terminal-title {
    margin-left: 10px;
    color: #6b7280;
    font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
    font-size: 12px;
}

.admin-terminal-body {
    min-width: 320px;
    padding: 16px 20px;
    text-align: left;
    font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
    font-size: 13px;
    line-height: 1.75;
}

.admin-login-site-title {
    margin: 0 0 10px;
    color: #fff;
    font-size: 32px;
    font-weight: 700;
    letter-spacing: 0.04em;
}

.admin-login-site-author {
    margin: 0 0 12px;
    color: #9ca3af;
    font-size: 16px;
}

.admin-login-site-slogan {
    margin: 8px 0 0;
    color: #6b7280;
    font-size: 14px;
}

.admin-login-panel {
    display: flex;
    flex: 1;
    width: 100%;
    flex-direction: column;
    background: var(--beui-background);
    color: var(--beui-foreground);
}

.admin-login-topbar {
    display: flex;
    justify-content: flex-end;
    padding: 20px 24px;
}

.admin-login-theme-toggle.be-theme-toggle {
    width: 38px;
    height: 38px;
}

.admin-login-form-wrap {
    display: flex;
    flex: 1;
    align-items: center;
    justify-content: center;
    padding: 0 28px 40px;
}

.admin-login-card {
    width: 100%;
    max-width: 400px;
}

.admin-login-heading {
    margin-bottom: 28px;
}

.admin-login-heading h2 {
    margin: 0;
    font-size: 28px;
    font-weight: 700;
    color: var(--beui-foreground);
}

.admin-login-heading p {
    margin: 8px 0 0;
    font-size: 14px;
    color: var(--beui-muted-foreground);
}

.admin-login-form {
    display: grid;
    gap: 16px;
}

.admin-login-field {
    display: grid;
    gap: 6px;
}

.admin-login-label {
    font-size: 13px;
    font-weight: 600;
    color: var(--beui-foreground);
}

.admin-login-password-wrap {
    position: relative;
}

.admin-login-password-wrap :deep(input) {
    padding-right: 38px;
}

.admin-login-eye {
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

.admin-login-eye:hover {
    color: var(--beui-foreground);
}

.admin-login-error {
    margin: 0;
    font-size: 12px;
    color: var(--beui-destructive);
}

.admin-login-submit {
    width: 100%;
    height: 42px;
    margin-top: 6px;
}

.admin-login-footer {
    margin-top: 28px;
    text-align: center;
    font-size: 13px;
    color: var(--beui-muted-foreground);
}

.typing-cursor::after {
    content: '_';
    color: #10b981;
    animation: blink 1s step-end infinite;
}

@keyframes blink {
    0%, 100% { opacity: 1; }
    50% { opacity: 0; }
}

.code-line {
    opacity: 0;
    animation: fadeInCode 0.6s ease forwards;
}

.code-line:nth-child(1) { animation-delay: 0.25s; }
.code-line:nth-child(2) { animation-delay: 0.5s; }
.code-line:nth-child(3) { animation-delay: 0.75s; }
.code-line:nth-child(4) { animation-delay: 1s; }
.code-line:nth-child(5) { animation-delay: 1.25s; }
.code-line:nth-child(6) { animation-delay: 1.5s; }

@keyframes fadeInCode {
    from { opacity: 0; transform: translateX(-10px); }
    to { opacity: 1; transform: translateX(0); }
}

:deep(.particle) {
    position: absolute;
    border-radius: 50%;
    animation: floatUp linear infinite;
}

@keyframes floatUp {
    0% { transform: translateY(100vh) scale(0); opacity: 0; }
    10% { opacity: 1; }
    90% { opacity: 1; }
    100% { transform: translateY(-10vh) scale(1); opacity: 0; }
}

@media (max-width: 767px) {
    .admin-login-heading {
        text-align: center;
    }
}
</style>
