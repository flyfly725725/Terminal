<template>
    <div class="flex h-screen relative bg-gray-900">
        <!-- ==================== 左侧面板：终端主题品牌区 ==================== -->
        <div
            ref="leftPanelRef"
            class="hidden md:flex flex-1 bg-gray-900 relative overflow-hidden flex-col justify-center items-center"
        >
            <!-- 粒子背景 -->
            <div class="particles absolute inset-0 pointer-events-none overflow-hidden" ref="particlesRef"></div>

            <!-- 网格装饰线 -->
            <div
                class="absolute inset-0 opacity-[0.03]"
                style="background-image: linear-gradient(rgba(16,185,129,0.3) 1px, transparent 1px), linear-gradient(90deg, rgba(16,185,129,0.3) 1px, transparent 1px); background-size: 60px 60px;"
            ></div>

            <div class="relative z-10 max-w-lg px-12 text-center">
                <!-- 终端窗口装饰 -->
                <div
                    class="inline-block bg-gray-800 rounded-xl overflow-hidden shadow-2xl mb-10 animate__animated animate__fadeInDown"
                >
                    <!-- 终端标题栏 -->
                    <div class="flex items-center gap-1.5 px-4 py-2.5" style="background: #1a1a1a;">
                        <span class="inline-block w-2.5 h-2.5 rounded-full mr-1" style="background: #ef4444; box-shadow: 0 0 8px #ef4444;"></span>
                        <span class="inline-block w-2.5 h-2.5 rounded-full mr-1" style="background: #f59e0b; box-shadow: 0 0 8px #f59e0b;"></span>
                        <span class="inline-block w-2.5 h-2.5 rounded-full" style="background: #10b981; box-shadow: 0 0 8px #10b981;"></span>
                        <span class="text-gray-500 text-xs ml-3 font-mono">terminal — bash</span>
                    </div>
                    <!-- 终端内容 -->
                    <div class="px-5 py-4 text-left font-mono text-sm space-y-1.5" style="min-width: 320px;">
                        <div class="code-line text-green-400">
                            <span class="text-green-500">❯</span> ssh blog@terminal
                        </div>
                        <div class="code-line text-gray-300">
                            <span class="text-green-500">❯</span> cat /etc/motd
                        </div>
                        <div class="code-line text-gray-400 pl-4">
                            欢迎来到 <span class="text-emerald-400">终端旁的碎语</span>
                        </div>
                        <div class="code-line text-gray-500 pl-4">
                            terminal_blog v2.0
                        </div>
                        <div class="code-line text-gray-300 mt-2">
                            <span class="text-green-500">❯</span> ./login.sh
                        </div>
                        <div class="code-line text-gray-400 pl-4 typing-cursor">
                            请输入开机密码
                        </div>
                    </div>
                </div>

                <!-- 标题 -->
                <h1 class="text-4xl font-bold text-white mb-3 tracking-wide animate__animated animate__fadeInUp">
                    终端旁的碎语
                </h1>
                <p class="text-gray-400 text-lg animate__animated animate__fadeInUp animate__delay-1s">
                    By-fly
                </p>
                <p class="text-gray-500 text-sm mt-3 animate__animated animate__fadeInUp animate__delay-1s">
                    终端敲出逻辑，碎语写下心得
                </p>
                <p class="text-gray-500 text-sm mt-3 animate__animated animate__fadeInUp animate__delay-1s">
                    这里是技术人的自留地
                </p>
            </div>
        </div>

        <!-- ==================== 右侧面板：登录表单区 ==================== -->
        <div class="w-full md:flex-1 bg-white dark:bg-gray-800 flex flex-col transition-colors duration-500">

            <!-- 顶部：暗色模式切换 -->
            <div class="flex justify-end p-5">
                <label class="theme-switch">
                    <input type="checkbox" v-model="isLight" @click="toggleDark()" />
                    <span class="theme-slider"></span>
                </label>
            </div>

            <!-- 表单区域 -->
            <div class="flex-1 flex items-center justify-center px-8">
                <div class="w-full max-w-md animate__animated animate__fadeInRight">

                    <!-- 移动端才显示的 Logo -->
                    <div class="md:hidden text-center mb-10">
                        <div class="inline-flex items-center justify-center w-16 h-16 bg-gray-900 rounded-2xl mb-4 shadow-lg">
                            <span class="text-green-400 text-2xl font-mono font-bold">&gt;_</span>
                        </div>
                        <h2 class="text-2xl font-bold text-gray-800 dark:text-white">终端旁的碎语</h2>
                        <p class="text-gray-400 text-sm mt-1">fly-blog</p>
                    </div>

                    <!-- 欢迎文字 -->
                    <div class="mb-8 text-center md:text-left">
                        <h2 class="text-3xl font-bold text-gray-800 dark:text-white">欢迎回来</h2>
                        <p class="text-gray-400 mt-2">登录以继续管理您的博客</p>
                    </div>

                    <!-- 登录表单 -->
                    <el-form ref="formRef" :rules="rules" :model="form">
                        <!-- 用户名 -->
                        <el-form-item prop="username">
                            <el-input
                                v-model="form.username"
                                placeholder="请输入用户名"
                                clearable
                            >
                                <template #prefix>
                                    <!-- 用户图标 -->
                                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" class="input-icon-svg">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                              d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                                    </svg>
                                </template>
                            </el-input>
                        </el-form-item>

                        <!-- 密码 -->
                        <el-form-item prop="password">
                            <el-input
                                type="password"
                                v-model="form.password"
                                placeholder="请输入密码"
                                clearable
                                show-password
                            >
                                <template #prefix>
                                    <!-- 锁图标 -->
                                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" class="input-icon-svg">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                              d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                                    </svg>
                                </template>
                            </el-input>
                        </el-form-item>

                        <!-- 登录按钮 -->
                        <el-form-item>
                            <el-button
                                class="w-full mt-2 login-btn"
                                :loading="loading"
                                @click="onSubmit"
                            >
                                登 录
                            </el-button>
                        </el-form-item>
                    </el-form>

                    <!-- 底部提示 -->
                    <p class="text-center text-gray-400 text-sm mt-8">
                        终端旁的碎语 · 记录每一个瞬间
                    </p>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { login } from '@/api/admin/user'
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { showMessage } from '@/composables/util'
import { setToken } from '@/composables/cookie'
import { useUserStore } from '@/stores/user'
import { useDark, useToggle } from '@vueuse/core'

const userStore = useUserStore()

// 定义响应式的表单对象
const form = reactive({
    username: '',
    password: ''
})

const router = useRouter()
// 登录按钮加载
const loading = ref(false)

// 表单引用
const formRef = ref(null)
// 表单验证规则
const rules = {
    username: [
        {
            required: true,
            message: '用户名不能为空',
            trigger: 'blur'
        }
    ],
    password: [
        {
            required: true,
            message: '密码不能为空',
            trigger: 'blur',
        },
    ]
}

const onSubmit = () => {
    console.log('登录')
    // 先验证 form 表单字段
    formRef.value.validate((valid) => {
        if (!valid) {
            console.log('表单验证不通过')
            return false
        }
        // 开始加载
        loading.value = true

        // 调用登录接口
        login(form.username, form.password).then((res) => {
            console.log(res)
            // 判断是否成功
            if (res.success == true) {
                // 提示登录成功
                showMessage('登录成功')

                // 存储 Token 到 Cookie 中
                let token = res.data.token
                setToken(token)

                // 获取用户信息，并存储到全局状态中
                userStore.setUserInfo()

                // 跳转到后台首页
                router.push('/admin/index')
            } else {
                // 获取服务端返回的错误消息
                let message = res.message
                // 提示消息
                showMessage(message, 'error')
            }
        })
        .finally(() => {
            // 结束加载
            loading.value = false
        })
    })
}

// 按回车键后，执行登录事件
function onKeyUp(e) {
    console.log(e)
    if (e.key == 'Enter') {
        onSubmit()
    }
}

// 粒子容器引用
const particlesRef = ref(null)

// 创建粒子背景
function createParticles() {
    const container = particlesRef.value
    if (!container) return

    const colors = [
        'rgba(16, 185, 129, 0.12)',
        'rgba(5, 150, 105, 0.1)',
        'rgba(52, 211, 153, 0.08)',
    ]

    for (let i = 0; i < 30; i++) {
        const particle = document.createElement('div')
        particle.classList.add('particle')

        const size = Math.random() * 6 + 2
        particle.style.width = size + 'px'
        particle.style.height = size + 'px'
        particle.style.left = Math.random() * 100 + '%'
        particle.style.background = colors[Math.floor(Math.random() * colors.length)]
        particle.style.animationDuration = (Math.random() * 15 + 10) + 's'
        particle.style.animationDelay = (Math.random() * 10) + 's'

        container.appendChild(particle)
    }
}

// 添加键盘监听 + 创建粒子
onMounted(() => {
    console.log('添加键盘监听')
    document.addEventListener('keyup', onKeyUp)
    createParticles()
})

// 移除键盘监听
onBeforeUnmount(() => {
    document.removeEventListener('keyup', onKeyUp)
})

// 是否是白天
const isLight = ref(true)
const isDark = useDark({
    onChanged(dark) {
        console.log('onchange:' + dark)
        if (dark) {
            document.documentElement.classList.add('dark')
            isLight.value = false
        } else {
            document.documentElement.classList.remove('dark')
            isLight.value = true
        }
    },
})
const toggleDark = useToggle(isDark)
</script>

<style scoped>
/* ========== 打字机光标闪烁 ========== */
.typing-cursor::after {
    content: '_';
    color: #10b981;
    animation: blink 1s step-end infinite;
}
@keyframes blink {
    0%, 100% { opacity: 1; }
    50% { opacity: 0; }
}

/* ========== 终端代码行渐入动画 ========== */
.code-line {
    font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
    font-size: 13px;
    opacity: 0;
    animation: fadeInCode 0.6s ease forwards;
}
.code-line:nth-child(1) { animation-delay: 0.3s; }
.code-line:nth-child(2) { animation-delay: 0.6s; }
.code-line:nth-child(3) { animation-delay: 0.9s; }
.code-line:nth-child(4) { animation-delay: 1.2s; }
.code-line:nth-child(5) { animation-delay: 1.5s; }
.code-line:nth-child(6) { animation-delay: 1.8s; }

@keyframes fadeInCode {
    from {
        opacity: 0;
        transform: translateX(-10px);
    }
    to {
        opacity: 1;
        transform: translateX(0);
    }
}

/* ========== 粒子浮动动画 ========== */
.particle {
    position: absolute;
    border-radius: 50%;
    animation: floatUp linear infinite;
}
@keyframes floatUp {
    0% {
        transform: translateY(100vh) scale(0);
        opacity: 0;
    }
    10% {
        opacity: 1;
    }
    90% {
        opacity: 1;
    }
    100% {
        transform: translateY(-10vh) scale(1);
        opacity: 0;
    }
}

/* ========== Element Plus 输入框样式覆盖 ========== */
:deep(.el-input__wrapper) {
    border-radius: 10px !important;
    padding: 10px 14px 10px 38px !important;
    background: #f8f9fa !important;
    border: 1.5px solid #e5e7eb !important;
    box-shadow: none !important;
    transition: all 0.3s ease !important;
}
:deep(.el-input__wrapper:hover) {
    border-color: #d1d5db !important;
}
:deep(.el-input__wrapper.is-focus) {
    border-color: #10b981 !important;
    background: #fff !important;
    box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.1) !important;
}

/* 暗色模式输入框 */
.dark :deep(.el-input__wrapper) {
    background: #282828 !important;
    border-color: #374151 !important;
}
.dark :deep(.el-input__wrapper.is-focus) {
    border-color: #10b981 !important;
    background: #1e1e1e !important;
    box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.15) !important;
}
.dark :deep(.el-input__inner) {
    color: #e5e7eb !important;
}

/* 输入框内边距调整（prefix 图标用） */
:deep(.el-input--large .el-input__wrapper) {
    padding-left: 38px !important;
}

/* 前缀图标样式 */
.input-icon-svg {
    width: 18px;
    height: 18px;
    color: #9ca3af;
    transition: color 0.3s ease;
}
:deep(.el-input__wrapper.is-focus) .input-icon-svg,
:deep(.el-input__wrapper.is-focus) ~ .input-icon-svg {
    color: #10b981;
}

/* 使用 :has 实现 focus 时图标变色（如果浏览器支持） */
:deep(.el-form-item) :has(.el-input__wrapper.is-focus) .input-icon-svg {
    color: #10b981;
}

/* ========== 登录按钮样式覆盖 ========== */
:deep(.login-btn) {
    border-radius: 10px !important;
    font-size: 15px !important;
    font-weight: 600 !important;
    letter-spacing: 0.05em !important;
    background: linear-gradient(135deg, #10b981 0%, #059669 100%) !important;
    border: none !important;
    transition: all 0.3s ease !important;
    position: relative !important;
    overflow: hidden !important;
    height: 42px !important;
}
:deep(.login-btn:hover) {
    transform: translateY(-2px) !important;
    box-shadow: 0 8px 25px rgba(16, 185, 129, 0.35) !important;
    background: linear-gradient(135deg, #10b981 0%, #059669 100%) !important;
}
:deep(.login-btn:active) {
    transform: translateY(0) !important;
}

/* 按钮 loading 状态 */
:deep(.login-btn.is-loading) {
    pointer-events: none;
    opacity: 0.85;
}

/* ========== 暗色模式切换开关 ========== */
.theme-switch {
    position: relative;
    display: inline-block;
    width: 52px;
    height: 28px;
}
.theme-switch input {
    opacity: 0;
    width: 0;
    height: 0;
}
.theme-slider {
    position: absolute;
    cursor: pointer;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: #d1d5db;
    border-radius: 28px;
    transition: 0.4s;
}
.theme-slider::before {
    content: '';
    position: absolute;
    height: 22px;
    width: 22px;
    left: 3px;
    bottom: 3px;
    background: white;
    border-radius: 50%;
    transition: 0.4s;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
input:checked + .theme-slider {
    background: #10b981;
}
input:checked + .theme-slider::before {
    transform: translateX(24px);
}

/* ========== 表单项间距调整 ========== */
:deep(.el-form-item) {
    margin-bottom: 20px !important;
}

/* ========== 错误状态输入框 ========== */
:deep(.el-form-item.is-error .el-input__wrapper) {
    border-color: #ef4444 !important;
    box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.08) !important;
}
</style>
