<template>
    <div class="notfound-page flex flex-col min-h-[calc(100vh-60px)]">
        <main class="flex-1 flex items-center justify-center px-5 py-12" @click="handleLinkClick">
            <NotFoundTerminal
                code="404"
                title="页面未找到"
                description="你似乎来到了一个没有知识的荒原…"
                home-href="/"
                home-label="返回首页"
                browse-href="/archive/list"
                browse-label="浏览归档"
            />
        </main>
        <Footer />
    </div>
</template>

<script setup>
import { NotFoundTerminal } from 'beui-vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import { useRouter } from 'vue-router'

const router = useRouter()

/**
 * 拦截站内链接点击以走 SPA 路由跳转，避免 404 返回首页时整页刷新。
 */
function handleLinkClick(event) {
    if (event.metaKey || event.ctrlKey || event.shiftKey || event.altKey || event.button !== 0) return
    const link = event.target?.closest?.('a[href^="/"]')
    if (!link) return
    const href = link.getAttribute('href')
    if (!href || href.startsWith('//')) return
    event.preventDefault()
    router.push(href)
}
</script>

<style scoped>
.notfound-page {
    background: var(--beui-background);
    color: var(--beui-foreground);
}
</style>
