<template>
    <div class="flex flex-col min-h-screen">
    <Header></Header>

    <!-- 主内容区域 -->
    <main class="flex-1 flex items-center justify-center flex-col text-center px-5 py-10">
        <!-- 终端窗口装饰 -->
        <div class="terminal-404">
            <!-- 终端标题栏 -->
            <div class="terminal-404-header">
                <span style="background: #ef4444; box-shadow: 0 0 6px #ef4444;"></span>
                <span style="background: #f59e0b; box-shadow: 0 0 6px #f59e0b;"></span>
                <span style="background: #10b981; box-shadow: 0 0 6px #10b981;"></span>
            </div>
            <!-- 终端内容 -->
            <div class="terminal-404-body">
                <div>
                    <span class="prompt">❯</span>
                    <span class="cmd">curl https://blog.terminal/this-page</span>
                </div>
                <div class="output">Error 404: Page Not Found</div>
                <div style="margin-top: 12px;">
                    <span class="prompt">❯</span>
                    <span class="cmd">echo $?</span>
                </div>
                <div class="output exit-code">404</div>
                <div style="margin-top: 12px;">
                    <span class="prompt">❯</span>
                    <span class="cursor"></span>
                </div>
            </div>
        </div>

        <!-- 404 大字 -->
        <div class="notfound-code">404</div>
        <div class="notfound-divider"></div>
        <h2 class="text-2xl font-bold text-gray-800 dark:text-white mb-2"></h2>
        <p class="text-gray-400 dark:text-gray-500 mb-8">你似乎来到了一个没有知识的荒原...</p>
        <button
            @click="router.push('/')"
            class="notfound-btn"
        >
            ← 返回首页
        </button>
    </main>

    <Footer></Footer>
    </div>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style scoped>
/* ========== 404 大字渐变 ========== */
.notfound-code {
    font-size: 140px;
    font-weight: 900;
    background: linear-gradient(135deg, #10b981, #059669, #047857);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    line-height: 1;
    margin-bottom: 8px;
    font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
}

.notfound-divider {
    width: 60px;
    height: 4px;
    background: #10b981;
    border-radius: 2px;
    margin-bottom: 20px;
}

/* ========== 返回按钮 ========== */
.notfound-btn {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 12px 32px;
    background: linear-gradient(135deg, #10b981, #059669);
    color: #fff;
    border: none;
    border-radius: 10px;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    letter-spacing: 0.05em;
}
.notfound-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(16, 185, 129, 0.35);
}
.notfound-btn:active {
    transform: translateY(0);
}

/* ========== 终端窗口 ========== */
.terminal-404 {
    display: inline-block;
    margin-bottom: 30px;
    background: #1e1e1e;
    border: 1px solid #374151;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
    max-width: 400px;
    width: 100%;
}
:global(.dark .terminal-404) {
    background: #1e1e1e;
    border-color: #374151;
}

.terminal-404-header {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 14px;
    background: #1a1a1a;
}
.terminal-404-header span {
    display: inline-block;
    width: 10px;
    height: 10px;
    border-radius: 50%;
}

.terminal-404-body {
    padding: 16px 20px;
    font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
    font-size: 13px;
    text-align: left;
}
.terminal-404-body .prompt {
    color: #10b981;
}
.terminal-404-body .cmd {
    color: #e5e7eb;
}
.terminal-404-body .output {
    color: #ef4444;
    margin-top: 8px;
}
.terminal-404-body .exit-code {
    color: #6b7280;
}

/* ========== 打字光标闪烁 ========== */
.cursor::after {
    content: '_';
    color: #10b981;
    animation: blink 1s step-end infinite;
}
@keyframes blink {
    0%, 100% { opacity: 1; }
    50% { opacity: 0; }
}

/* ========== 亮色模式终端适配 ========== */
.terminal-404 {
    background: #ffffff;
    border-color: #f0f0f0;
}
:global(.dark .terminal-404) {
    background: #1e1e1e;
    border-color: #222;
}
.terminal-404-body .cmd {
    color: #4c4e4d;
}
:global(.dark .terminal-404-body .cmd) {
    color: #e5e7eb;
}
</style>
