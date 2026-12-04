<template>
    <div class="wiki-page">
        <main class="wiki-layout">
            <aside class="wiki-sidebar wiki-sidebar-left" aria-label="知识库目录">
                <Card size="compact">
                    <CardHeader><CardTitle as="h2">知识库目录</CardTitle></CardHeader>
                    <CardContent>
                        <Loader v-if="catalogLoading" variant="comet" :size="22" label="正在加载目录" />
                        <ButtonBase v-else-if="catalogFailed" variant="outline" size="sm"
                                    @click="loadCatalogs(wikiId)">重试</ButtonBase>
                        <FileTree
                            v-else-if="catalogTree.length"
                            :items="catalogTree"
                            :model-value="articleId"
                            v-model:expanded-ids="expandedFolders"
                            label="章节"
                            @update:model-value="openWikiArticle"
                        />
                        <p v-else class="wiki-secondary">暂无目录</p>
                    </CardContent>
                </Card>
            </aside>

            <section class="wiki-reading" :aria-busy="articleLoading">
                <div class="wiki-reading-toolbar">
                    <Breadcrumb label="面包屑导航" :items="breadcrumbs" @navigate="navigateBreadcrumb" />
                    <ButtonBase
                        v-if="catalogTree.length || catalogFailed"
                        class="wiki-catalog-trigger"
                        variant="outline"
                        size="sm"
                        aria-haspopup="dialog"
                        :aria-expanded="catalogOpen"
                        @click="catalogOpen = true"
                    >
                        <AgentIcon name="ListTodo" :size="15" aria-hidden="true" />
                        目录
                    </ButtonBase>
                </div>

                <div v-if="articleLoading" class="wiki-state">
                    <Loader variant="comet" :size="24" label="正在加载文章" />
                </div>
                <div v-else-if="articleFailed" class="wiki-state" role="status">
                    <span>文章加载失败</span>
                    <ButtonBase variant="outline" size="sm" @click="loadArticle(wikiId, articleId)">重试</ButtonBase>
                </div>
                <article v-else-if="article">
                    <TextReveal as="h1" class="wiki-article-title" :text="article.title || ''" split="char" />
                    <div class="wiki-article-meta">
                        <ArticleSourceInfo :source-type="article.sourceType" />
                        <span v-if="article.totalWords != null">
                            <AgentIcon name="FileText" :size="15" aria-hidden="true" />
                            {{ article.totalWords }} 字
                        </span>
                        <span v-if="article.readTime">
                            <AgentIcon name="Clock3" :size="15" aria-hidden="true" />
                            {{ article.readTime }}
                        </span>
                        <time v-if="article.createTime" :datetime="article.createTime.replace(' ', 'T')">
                            {{ article.createTime }}
                        </time>
                        <RouterLink v-if="article.categoryId != null && article.categoryName" :to="categoryRoute">
                            <AgentIcon name="Folder" :size="15" aria-hidden="true" />
                            {{ article.categoryName }}
                        </RouterLink>
                        <span v-if="article.readNum != null">{{ article.readNum }} 次阅读</span>
                    </div>
                    <ArticleSourceInfo :source-type="article.sourceType" :source-url="article.sourceUrl" details />
                    <div ref="contentRef" class="wiki-content article-content" v-viewer v-html="article.content"></div>
                    <Teleport v-for="block in codeBlocks" :key="block.key" :to="block.target">
                        <CopyButton
                            class="wiki-code-copy"
                            :value="block.text"
                            :labels="{ copy: '复制代码', copied: '已复制' }"
                        />
                    </Teleport>

                    <nav v-if="articleLinks.length" class="wiki-article-links" aria-label="上下篇">
                        <Card v-for="link in articleLinks" :key="link.label" interactive size="compact">
                            <CardContent>
                                <RouterLink :to="wikiArticleRoute(link.article.articleId)"
                                            :class="[CARD_TARGET_CLASS, 'wiki-page-link']">
                                    <span class="wiki-page-link-label">
                                        <AgentIcon :name="link.icon" :size="15" aria-hidden="true" />
                                        {{ link.label }}
                                    </span>
                                    <span>{{ catalogTitle(link.article.articleTitle) }}</span>
                                </RouterLink>
                            </CardContent>
                        </Card>
                    </nav>
                </article>
                <div v-else-if="!catalogLoading && !catalogFailed" class="wiki-state">
                    <AgentIcon name="BookOpenText" :size="28" aria-hidden="true" />
                    <span>{{ catalogTree.some(folder => folder.children?.length || !folder.disabled)
                        ? '从目录选择文章' : '该知识库暂无文章' }}</span>
                </div>
            </section>

            <aside v-if="headings.length" class="wiki-sidebar wiki-sidebar-right" aria-label="文章目录">
                <Card size="compact">
                    <CardHeader><CardTitle as="h2">文章目录</CardTitle></CardHeader>
                    <CardContent>
                        <SharedLayoutBg as="ul" :inset="0">
                            <li v-for="heading in headings" :key="heading.id">
                                <a
                                    :href="'#' + encodeURIComponent(heading.id)"
                                    :aria-current="heading === activeHeading ? 'location' : undefined"
                                    :class="['wiki-heading-link', { 'wiki-heading-child': heading.child }]"
                                    @click.prevent="scrollToHeading(heading)"
                                >{{ heading.title }}</a>
                            </li>
                        </SharedLayoutBg>
                    </CardContent>
                </Card>
            </aside>
        </main>
        <Footer />
    </div>

    <Drawer v-model:open="catalogOpen" side="left" aria-label="知识库目录" :labels="{ close: '关闭目录' }">
        <div class="wiki-drawer">
            <div class="wiki-drawer-title">
                <h2>知识库目录</h2>
                <ButtonBase size="icon" variant="ghost" aria-label="关闭目录" @click="catalogOpen = false">
                    <AgentIcon name="X" :size="18" aria-hidden="true" />
                </ButtonBase>
            </div>
            <ButtonBase v-if="catalogFailed" size="sm" variant="outline" @click="loadCatalogs(wikiId)">重试</ButtonBase>
            <Loader v-else-if="catalogLoading" variant="comet" :size="22" label="正在加载目录" />
            <FileTree
                v-else
                :items="catalogTree"
                :model-value="articleId"
                v-model:expanded-ids="expandedFolders"
                label="章节"
                @update:model-value="openWikiArticle"
            />
        </div>
    </Drawer>
    <ScrollToTopButton />
</template>

<script setup>
import { computed, inject, nextTick, onBeforeUnmount, ref, shallowRef, watch } from 'vue'
import { useEventListener } from '@vueuse/core'
import { useRoute, useRouter } from 'vue-router'
import {
    AgentIcon, Breadcrumb, ButtonBase, Card, CARD_TARGET_CLASS, CardContent, CardHeader, CardTitle,
    CopyButton, Drawer, FileTree, Loader, SharedLayoutBg, TextReveal, useReducedMotion
} from 'beui-vue'
import hljs from 'highlight.js/lib/common'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import ScrollToTopButton from '@/layouts/frontend/components/ScrollToTopButton.vue'
import { getArticleDetail } from '@/api/frontend/article'
import { getWikiArticlePreNext, getWikiCatalogs } from '@/api/frontend/wiki'

const route = useRoute()
const router = useRouter()
const reduceMotion = useReducedMotion()
const notifyError = inject('showFrontendToast')
const requestOptions = { notifyError }
const wikiId = computed(() => route.params.wikiId)
const articleId = computed(() => typeof route.query.articleId === 'string' ? route.query.articleId : null)
const article = ref(null)
const preNext = ref(null)
const catalogs = ref([])
const contentRef = ref(null)
const catalogOpen = ref(false)
const expandedFolders = ref([])
const catalogLoading = ref(false)
const articleLoading = ref(false)
const catalogFailed = ref(false)
const articleFailed = ref(false)
const codeBlocks = shallowRef([])
const headings = shallowRef([])
const activeHeading = shallowRef(null)
let articleSequence = 0
let catalogSequence = 0

const catalogTree = computed(() => catalogs.value.map(folder => {
    const children = (folder.children || []).filter(child => child.articleId != null).map(child => ({
        id: String(child.articleId),
        name: catalogTitle(child.title)
    }))
    if (children.length) return { id: 'folder-' + folder.id, name: catalogTitle(folder.title), children }
    return {
        id: folder.articleId == null ? 'folder-' + folder.id : String(folder.articleId),
        name: catalogTitle(folder.title),
        disabled: folder.articleId == null
    }
}))

const breadcrumbs = computed(() => [
    { label: '知识库', href: router.resolve('/wiki/list').href },
    { label: article.value?.title || '目录' }
])
const categoryRoute = computed(() => ({
    path: '/category/article/list',
    query: { id: article.value.categoryId, name: article.value.categoryName }
}))
const articleLinks = computed(() => [
    { label: '上一篇', icon: 'ArrowLeft', article: preNext.value?.preArticle },
    { label: '下一篇', icon: 'ArrowRight', article: preNext.value?.nextArticle }
].filter(link => link.article))

watch(wikiId, (id) => {
    if (!id) return
    catalogOpen.value = false
    expandedFolders.value = []
    catalogs.value = []
    loadCatalogs(id)
}, { immediate: true })

watch([wikiId, articleId], ([id, currentArticleId]) => {
    if (id) loadArticle(id, currentArticleId)
}, { immediate: true })

watch([catalogTree, articleId], ([tree, id]) => {
    const parent = tree.find(folder => folder.children?.some(child => child.id === id))
    if (parent && !expandedFolders.value.includes(parent.id)) {
        expandedFolders.value = [...expandedFolders.value, parent.id]
    }
})

useEventListener(window, 'scroll', updateActiveHeading, { passive: true })

onBeforeUnmount(() => {
    articleSequence++
    catalogSequence++
})

/**
 * 将历史目录标题里的格式标记转为适用于目录树的文本。
 */
function catalogTitle(html) {
    return new DOMParser().parseFromString(html || '', 'text/html').body.textContent?.trim() || ''
}

/**
 * 保留知识库路径，切换当前阅读的章节。
 */
function wikiArticleRoute(id) {
    return { path: '/wiki/' + wikiId.value, query: { articleId: id } }
}

/**
 * 目录树选中文章后更新路由，手机端同时收起抽屉。
 */
function openWikiArticle(id) {
    if (!id || id.startsWith('folder-')) return
    catalogOpen.value = false
    if (id !== articleId.value) router.push(wikiArticleRoute(id))
}

/**
 * 面包屑使用站内导航，保留组合键打开新标签页的行为。
 */
function navigateBreadcrumb(item, _, event) {
    if (!item.href || event.defaultPrevented || event.button !== 0 || event.metaKey
        || event.ctrlKey || event.shiftKey || event.altKey) return
    event.preventDefault()
    router.push('/wiki/list')
}

/**
 * 更新当前知识库的章节树，忽略已离开的知识库请求。
 */
async function loadCatalogs(id) {
    const sequence = ++catalogSequence
    catalogLoading.value = true
    catalogFailed.value = false
    try {
        const res = await getWikiCatalogs(id, requestOptions)
        if (sequence !== catalogSequence) return
        if (!res?.success) throw new Error('目录加载失败')
        catalogs.value = res.data || []
    } catch {
        if (sequence === catalogSequence) catalogFailed.value = true
    } finally {
        if (sequence === catalogSequence) catalogLoading.value = false
    }
}

/**
 * 并行读取正文和上下篇，确保旧章节响应无法覆盖新章节。
 */
async function loadArticle(id, currentArticleId) {
    const sequence = ++articleSequence
    articleFailed.value = false
    articleLoading.value = Boolean(currentArticleId)
    article.value = null
    preNext.value = null
    codeBlocks.value = []
    headings.value = []
    activeHeading.value = null
    if (!currentArticleId) return

    getWikiArticlePreNext({ id, articleId: currentArticleId }, requestOptions).then(res => {
        if (sequence === articleSequence && res?.success) preNext.value = res.data
    }).catch(() => {
        // 上下篇加载失败由拦截器提示。
    })

    try {
        const res = await getArticleDetail(currentArticleId, false, false, requestOptions)
        if (sequence !== articleSequence) return
        if (!res?.success || !res.data) throw res
        article.value = res.data
        articleLoading.value = false
        await nextTick()
        if (sequence === articleSequence && contentRef.value) prepareArticleContent(sequence)
    } catch (error) {
        if (sequence !== articleSequence) return
        if (String(error?.errorCode) === '20010') {
            router.replace({ name: 'NotFound' })
            return
        }
        articleFailed.value = true
    } finally {
        if (sequence === articleSequence) articleLoading.value = false
    }
}

/**
 * 扫描正文标题与代码块，为文章目录和复制按钮关联当前正文节点。
 */
function prepareArticleContent(sequence) {
    const content = contentRef.value
    headings.value = Array.from(content.querySelectorAll('h2, h3'), (element, index) => {
        if (!element.id) element.id = 'wiki-heading-' + (index + 1)
        return { id: element.id, title: element.textContent.trim(), child: element.tagName === 'H3', element }
    }).filter(heading => heading.title)
    codeBlocks.value = Array.from(content.querySelectorAll('pre > code'), (code, index) => {
        const text = code.textContent
        if (!code.dataset.highlighted) hljs.highlightElement(code)
        return { key: sequence + '-' + index, text, target: code.parentElement }
    })
    updateActiveHeading()
}

/**
 * 侧栏高亮滚动位置之前最近的文章标题。
 */
function updateActiveHeading() {
    if (!headings.value.length) return
    const scrollLimit = document.documentElement.scrollHeight - window.innerHeight
    if (scrollLimit > 0 && window.scrollY >= scrollLimit - 2) {
        activeHeading.value = headings.value.at(-1)
        return
    }
    activeHeading.value = headings.value.findLast(heading => heading.element.getBoundingClientRect().top <= 104)
        || headings.value[0]
}

/**
 * 对齐目录标题，同时遵循系统的减少动画偏好。
 */
function scrollToHeading(heading) {
    heading.element.scrollIntoView({ block: 'start', behavior: reduceMotion.value ? 'instant' : 'smooth' })
    activeHeading.value = heading
}
</script>

<style scoped>
.wiki-page {
    display: flex;
    min-height: calc(100vh - 60px);
    flex-direction: column;
    color: var(--beui-foreground);
    background: var(--beui-background);
}

.wiki-layout {
    display: grid;
    width: min(100% - 40px, 1360px);
    flex: 1;
    grid-template-columns: 230px minmax(0, 1fr) 205px;
    align-items: start;
    gap: clamp(20px, 3.5vw, 52px);
    margin-inline: auto;
    padding-block: 32px 64px;
}

.wiki-reading { min-width: 0; }

.wiki-sidebar {
    position: sticky;
    top: 88px;
    max-height: calc(100dvh - 112px);
    overflow-y: auto;
}

.wiki-reading-toolbar {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 24px;
}

.wiki-reading-toolbar .wiki-catalog-trigger { display: none; }

.wiki-article-title {
    margin-bottom: 16px;
    font-size: clamp(27px, 4vw, 40px);
    font-weight: 700;
    line-height: 1.2;
    overflow-wrap: anywhere;
}

.wiki-article-meta {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px 16px;
    padding-bottom: 16px;
    margin-bottom: 24px;
    border-bottom: 1px solid var(--beui-border-strong);
    color: var(--beui-muted-foreground);
    font-size: 13px;
}

.wiki-article-meta > :is(span, a),
.wiki-page-link-label {
    display: inline-flex;
    align-items: center;
    gap: 5px;
}

.wiki-article-meta a:hover { color: var(--beui-foreground); }
.wiki-secondary { color: var(--beui-muted-foreground); }

.wiki-state {
    display: grid;
    justify-items: center;
    gap: 12px;
    padding: 56px 12px;
    color: var(--beui-muted-foreground);
}

.wiki-heading-link {
    display: block;
    padding: 6px 8px;
    border-radius: 7px;
    color: var(--beui-muted-foreground);
    font-size: 13px;
    overflow-wrap: anywhere;
}

.wiki-heading-link[aria-current] {
    color: var(--beui-foreground);
    background: var(--beui-card);
}

.wiki-heading-child { padding-inline-start: 18px; }

.wiki-drawer {
    height: 100%;
    overflow-y: auto;
    padding: 18px;
}

.wiki-drawer-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
    font-weight: 600;
}

.wiki-article-links {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
    margin-top: 30px;
}

.wiki-page-link {
    display: flex;
    flex-direction: column;
    gap: 6px;
    overflow-wrap: anywhere;
}

.wiki-page-link-label {
    color: var(--beui-muted-foreground);
    font-size: 12px;
}

.wiki-content {
    font-size: 15px;
    line-height: 1.85;
    overflow-wrap: anywhere;
}

.wiki-content :deep(:is(h2, h3, h4, h5, h6)) {
    margin: 28px 0 12px;
    scroll-margin-top: 96px;
    font-weight: 650;
    line-height: 1.4;
}

.wiki-content :deep(h2) {
    padding-bottom: 8px;
    border-bottom: 1px solid var(--beui-border);
    font-size: 22px;
}

.wiki-content :deep(h3) { font-size: 18px; }
.wiki-content :deep(:is(p, ul, ol, pre, blockquote, table)) { margin-bottom: 16px; }
.wiki-content :deep(:is(ul, ol)) { padding-inline-start: 1.75rem; }
.wiki-content :deep(ul) { list-style-type: disc; }
.wiki-content :deep(ol) { list-style-type: decimal; }

.wiki-content :deep(a) {
    color: var(--beui-accent-text);
    text-decoration: underline;
    text-underline-offset: 3px;
}

.wiki-content :deep(img) {
    max-width: 100%;
    height: auto;
    margin-block: 12px;
    border-radius: 8px;
}

.wiki-content :deep(blockquote) {
    padding: 12px 16px;
    border-inline-start: 3px solid var(--beui-border-strong);
    border-radius: 0 8px 8px 0;
    color: var(--beui-muted-foreground);
    background: var(--beui-card);
}

.wiki-content :deep(blockquote > :last-child) { margin-bottom: 0; }

.wiki-content :deep(table) {
    width: 100%;
    border-collapse: collapse;
}

.wiki-content :deep(:is(th, td)) {
    padding: 8px 12px;
    border: 1px solid var(--beui-border-strong);
}

.wiki-content :deep(th) { background: var(--beui-card); }

.wiki-content :deep(code) {
    font-family: ui-monospace, Consolas, monospace;
    font-size: 13px;
}

.wiki-content :deep(code:not(pre code)) {
    padding: 2px 5px;
    border-radius: 4px;
    color: var(--beui-accent-text);
    background: var(--beui-card);
}

.wiki-content :deep(pre) {
    position: relative;
    border: 1px solid var(--beui-border);
    border-radius: 10px;
    background: var(--beui-card);
}

.wiki-content :deep(pre code) {
    display: block;
    overflow-x: auto;
    padding: 12px 48px 12px 14px;
    line-height: 1.65;
    overflow-wrap: normal;
}

.wiki-content :deep(:is(.hljs-keyword, .hljs-string, .hljs-number)) { color: var(--beui-accent-text); }
.wiki-content :deep(.hljs-comment) { color: var(--beui-muted-foreground); }

.wiki-code-copy {
    position: absolute;
    inset: 6px 6px auto auto;
    background: var(--beui-background);
}

:deep(.article-source-notice) {
    border-color: var(--beui-border-strong);
    color: var(--beui-muted-foreground);
    background: var(--beui-card);
}

:deep(.article-source-notice a) { color: var(--beui-accent-text); }

@media (max-width: 1199px) {
    .wiki-layout { grid-template-columns: 215px minmax(0, 1fr); }
    .wiki-sidebar-right { display: none; }
}

@media (max-width: 1023px) {
    .wiki-layout {
        width: min(100% - 32px, 760px);
        grid-template-columns: minmax(0, 1fr);
        padding-top: 22px;
    }

    .wiki-sidebar-left { display: none; }
    .wiki-reading-toolbar .wiki-catalog-trigger { display: inline-flex; min-height: 40px; }
}

@media (max-width: 480px) {
    .wiki-article-links { grid-template-columns: minmax(0, 1fr); }
}
</style>
