<template>
  <div class="wiki-page flex min-h-screen flex-col">
    <Header />

    <main class="wiki-main container mx-auto w-full flex-1 px-4 py-4 sm:px-6 md:px-8">
      <div v-if="pending" class="wiki-state">正在加载知识库...</div>
      <div v-else-if="!wiki" class="wiki-state wiki-state-error">
        <h1>知识库不存在</h1>
        <NuxtLink to="/wiki/list">返回知识库</NuxtLink>
      </div>

      <template v-else>
        <div class="wiki-layout">
          <aside class="wiki-left-sidebar" aria-label="知识库目录">
            <WikiToc :catalogs="catalogs" :wiki-id="wikiId" :current-article-id="activeArticleId" />
          </aside>

          <div class="wiki-center-column">
            <div class="wiki-center-inner">
              <article v-if="article" class="wiki-article">
                <header class="wiki-article-header">
                  <h1>{{ article.title }}</h1>
                  <div class="wiki-article-meta">
                    <span v-if="article.totalWords !== undefined && article.totalWords !== null" class="meta-item" title="总字数">
                      <el-icon><Document /></el-icon>
                      {{ article.totalWords }}
                    </span>
                    <span v-if="article.readTime" class="meta-item" title="阅读时长">
                      <el-icon><Timer /></el-icon>
                      {{ article.readTime }}
                    </span>
                    <span v-if="article.createTime" class="meta-item" title="发布时间">
                      <el-icon><Calendar /></el-icon>
                      <time :datetime="String(article.createTime)">{{ formatDate(article.createTime) }}</time>
                    </span>
                    <span v-if="article.categoryName" class="meta-item" title="分类">
                      <el-icon><FolderOpened /></el-icon>
                      <NuxtLink :to="categoryLink">{{ article.categoryName }}</NuxtLink>
                    </span>
                    <span v-if="article.readNum !== undefined && article.readNum !== null" class="meta-item" title="阅读量">
                      <el-icon><View /></el-icon>
                      {{ article.readNum }}
                    </span>
                  </div>
                </header>

                <div ref="contentRef" class="article-content" v-html="article.content"></div>

                <nav
                  v-if="preNext?.preArticle || preNext?.nextArticle"
                  class="wiki-article-navigation"
                  aria-label="知识库文章导航"
                >
                  <div class="basis-1/2">
                    <NuxtLink
                      v-if="preNext.preArticle"
                      :to="wikiArticleLink(preNext.preArticle.articleId)"
                      class="nav-article"
                    >
                      <div>
                        <el-icon><ArrowLeft /></el-icon>
                        上一篇
                      </div>
                      <div>{{ preNext.preArticle.articleTitle }}</div>
                    </NuxtLink>
                  </div>
                  <div class="basis-1/2">
                    <NuxtLink
                      v-if="preNext.nextArticle"
                      :to="wikiArticleLink(preNext.nextArticle.articleId)"
                      class="nav-article text-right"
                    >
                      <div>
                        下一篇
                        <el-icon><ArrowRight /></el-icon>
                      </div>
                      <div>{{ preNext.nextArticle.articleTitle }}</div>
                    </NuxtLink>
                  </div>
                </nav>
              </article>

              <div v-else class="wiki-state wiki-state-empty">该知识库暂时没有文章</div>
            </div>
          </div>

          <aside v-if="article" class="wiki-right-sidebar" aria-label="文章目录">
            <Toc />
          </aside>
        </div>
      </template>
    </main>

    <ScrollToTopButton />
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ArrowLeft, ArrowRight, Calendar, Document, FolderOpened, Timer, View } from '@element-plus/icons-vue'
import hljs from 'highlight.js/lib/common'
import 'highlight.js/styles/tokyo-night-dark.css'
import Footer from '~/components/Footer.vue'
import Header from '~/components/Header.vue'
import ScrollToTopButton from '~/components/ScrollToTopButton.vue'
import Toc from '~/components/Toc.vue'
import WikiToc from '~/components/WikiToc.vue'
import { getArticleDetail } from '~/composables/useArticle'
import { getWikiArticlePreNext, getWikiCatalogs, getWikiList } from '~/composables/useWiki'
import { usePageSeo } from '~/composables/usePageSeo'

definePageMeta({ layout: 'default' })

type WikiState = { wiki: any; article: any; catalogs: any[]; preNext: any }
const route = useRoute()
const wikiId = computed(() => Number(route.params.id) || 0)
const queryArticleId = computed(() => Number(route.query.articleId) || 0)
const contentRef = ref<HTMLElement | null>(null)
const copyTimers = new Set<ReturnType<typeof setTimeout>>()

const findFirstArticleId = (nodes: any[]): number => {
  for (const node of nodes || []) {
    if (node.articleId) return Number(node.articleId)
    const child = findFirstArticleId(node.children || [])
    if (child) return child
  }
  return 0
}

const { data: state, pending } = await useAsyncData<WikiState>(
  'wiki-detail',
  async () => {
    if (!wikiId.value) return { wiki: null, article: null, catalogs: [], preNext: null }
    try {
      const [wikiRes, catalogRes] = await Promise.all([getWikiList({}), getWikiCatalogs(wikiId.value)])
      const wikis = wikiRes?.success ? (wikiRes.data || []) : []
      const wiki = wikis.find((item: any) => String(item.id) === String(wikiId.value))
      const catalogs = catalogRes?.success ? (catalogRes.data || []) : []
      const firstCatalogArticleId = findFirstArticleId(catalogs)
      const targetArticleId = queryArticleId.value || Number(wiki?.firstArticleId || firstCatalogArticleId || 0)

      if (!wiki || !targetArticleId) return { wiki, article: null, catalogs, preNext: null }

      const [articleRes, preNextRes] = await Promise.all([
        getArticleDetail(targetArticleId),
        getWikiArticlePreNext({ id: wikiId.value, articleId: targetArticleId })
      ])

      return {
        wiki,
        article: articleRes?.success ? { id: targetArticleId, ...(articleRes.data || {}) } : null,
        catalogs,
        preNext: preNextRes?.success ? preNextRes.data : null
      }
    } catch {
      return { wiki: null, article: null, catalogs: [], preNext: null }
    }
  },
  {
    default: () => ({ wiki: null, article: null, catalogs: [], preNext: null }),
    watch: [wikiId, queryArticleId]
  }
)

const wiki = computed(() => state.value?.wiki)
const article = computed(() => state.value?.article)
const catalogs = computed(() => state.value?.catalogs || [])
const preNext = computed(() => state.value?.preNext)
const activeArticleId = computed(() => article.value?.id || queryArticleId.value)
const categoryLink = computed(() => ({
  path: '/category/article/list',
  query: { id: String(article.value?.categoryId || ''), name: article.value?.categoryName || '' }
}))

const wikiArticleLink = (articleId: string | number) => ({
  path: `/wiki/${wikiId.value}`,
  query: { articleId: String(articleId) }
})

const formatDate = (value: string) => value ? String(value).replace('T', ' ').slice(0, 16) : ''

usePageSeo({
  title: computed(() => article.value?.title ? `${article.value.title} - ${wiki.value?.title || '知识库'}` : (wiki.value?.title || '知识库')),
  description: computed(() => article.value?.summary || wiki.value?.summary || '终端旁的碎语知识库文章。'),
  canonicalPath: computed(() => route.fullPath),
  type: 'article',
  noindex: computed(() => !wiki.value || !article.value)
})

useHead(() => {
  if (!article.value || !wiki.value) return { script: [] }
  const url = new URL(route.fullPath, useRequestURL().origin).toString()
  return {
    script: [{
      key: 'wiki-article-structured-data',
      type: 'application/ld+json',
      children: JSON.stringify({
        '@context': 'https://schema.org',
        '@type': 'TechArticle',
        headline: article.value.title,
        description: article.value.summary || wiki.value.summary,
        url,
        datePublished: article.value.createTime,
        author: { '@type': 'Person', name: article.value.author || '作者' },
        isPartOf: { '@type': 'CreativeWork', name: wiki.value.title }
      })
    }]
  }
})

const copyToClipboard = async (value: string) => {
  if (navigator.clipboard && window.isSecureContext) {
    await navigator.clipboard.writeText(value)
    return
  }
  const textarea = document.createElement('textarea')
  textarea.value = value
  textarea.style.position = 'fixed'
  textarea.style.opacity = '0'
  document.body.append(textarea)
  textarea.select()
  const copied = document.execCommand('copy')
  textarea.remove()
  if (!copied) throw new Error('复制失败')
}

const enhanceContent = async () => {
  await nextTick()
  const container = contentRef.value
  if (!container) return

  container.querySelectorAll<HTMLElement>('h2, h3, h4').forEach((heading, index) => {
    if (!heading.id) heading.id = `wiki-section-${index + 1}`
  })

  container.querySelectorAll<HTMLElement>('pre').forEach((pre) => {
    const code = pre.querySelector<HTMLElement>('code')
    if (!code) return
    if (!code.classList.contains('hljs')) hljs.highlightElement(code)
    if (pre.dataset.enhanced === 'true') return

    const button = document.createElement('button')
    button.type = 'button'
    button.className = 'copy-code-btn'
    button.textContent = '复制'
    button.title = '复制代码'
    button.setAttribute('aria-label', '复制代码')
    button.addEventListener('click', async () => {
      try {
        await copyToClipboard(code.textContent || '')
        button.textContent = '已复制'
      } catch {
        button.textContent = '复制失败'
      }
      const timer = setTimeout(() => {
        button.textContent = '复制'
        copyTimers.delete(timer)
      }, 1500)
      copyTimers.add(timer)
    })
    pre.append(button)
    pre.dataset.enhanced = 'true'
  })
}

watch(article, enhanceContent)
onMounted(enhanceContent)

onBeforeUnmount(() => {
  copyTimers.forEach(timer => clearTimeout(timer))
  copyTimers.clear()
})
</script>

<style scoped>
.wiki-page {
  background: #fafafa;
  color: #1a1a1a;
}

.dark .wiki-page {
  background: #0a0a0a;
  color: #e5e5e5;
}

.wiki-main {
  max-width: 1536px;
}

.wiki-layout {
  position: relative;
  min-height: calc(100vh - 150px);
}

.wiki-left-sidebar {
  position: fixed;
  z-index: 20;
  top: 5.5rem;
  bottom: 0;
  left: max(0px, calc(50% - 45rem));
  width: 19rem;
  padding: 0 1.5rem 2.5rem 2rem;
  overflow-y: auto;
}

.wiki-center-column {
  padding-left: 22.5rem;
}

.wiki-center-inner {
  max-width: 48rem;
  margin: 0 auto;
}

.wiki-right-sidebar {
  position: fixed;
  z-index: 20;
  top: 3.8125rem;
  right: max(0px, calc(50% - 50rem));
  bottom: 0;
  display: none;
  width: 19.5rem;
  padding: 2.5rem 0;
  overflow-y: auto;
}

.wiki-state {
  display: flex;
  min-height: 55vh;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 14px;
}

.wiki-state-error {
  flex-direction: column;
  gap: 16px;
}

.wiki-state-error h1 {
  margin: 0;
  color: #1a1a1a;
  font-size: 24px;
  font-weight: 700;
}

.wiki-state-error a {
  color: #10b981;
}

.wiki-state-empty {
  min-height: 40vh;
}

.wiki-article-header {
  margin-top: 1.25rem;
}

.wiki-article-header h1 {
  margin: 0 0 1.25rem;
  color: #1a1a1a;
  overflow-wrap: anywhere;
  font-size: 30px;
  font-weight: 700;
  line-height: 1.3;
}

.wiki-article-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px 24px;
  padding-bottom: .75rem;
  color: #9ca3af;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.meta-item a {
  color: #10b981;
}

.article-content {
  overflow-wrap: anywhere;
}

.article-content :deep(h2) {
  margin: 36px 0 16px;
  padding-bottom: 10px;
  color: #1a1a1a;
  border-bottom: 1px solid #f0f0f0;
  font-size: 22px;
  font-weight: 700;
  line-height: 1.35;
  scroll-margin-top: 95px;
}

.article-content :deep(h3) {
  margin: 28px 0 12px;
  color: #1a1a1a;
  font-size: 18px;
  font-weight: 600;
  line-height: 1.5;
  scroll-margin-top: 95px;
}

.article-content :deep(h4) {
  margin: 24px 0 10px;
  color: #1a1a1a;
  font-size: 16px;
  font-weight: 600;
  line-height: 1.5;
  scroll-margin-top: 95px;
}

.article-content :deep(p) {
  margin: 0 0 16px;
  color: #555;
  font-size: 15px;
  line-height: 1.85;
}

.article-content :deep(a) {
  color: #10b981;
  text-decoration: none;
  transition: border-color .2s;
}

.article-content :deep(a:hover) {
  border-bottom: 1px solid #10b981;
}

.article-content :deep(code:not(pre code)) {
  padding: 2px 6px;
  color: #10b981;
  background: #f5f5f5;
  border-radius: 4px;
  font: 13px 'SF Mono', 'Fira Code', Consolas, monospace;
}

.article-content :deep(blockquote) {
  margin: 16px 0;
  padding: 12px 16px;
  color: #555;
  background: #f0fdf4;
  border-left: 3px solid #10b981;
  border-radius: 0 8px 8px 0;
  font-style: italic;
}

.article-content :deep(ul),
.article-content :deep(ol) {
  margin: 0 0 16px;
  padding-left: 2rem;
  color: #555;
  font-size: 15px;
  line-height: 1.85;
}

.article-content :deep(ul) { list-style-type: disc; }
.article-content :deep(ol) { list-style-type: decimal; }
.article-content :deep(li) { padding: 4px 0; }

.article-content :deep(img) {
  max-width: 100%;
  height: auto;
  margin: 16px 0;
  border-radius: 8px;
}

.article-content :deep(table) {
  display: block;
  width: 100%;
  margin-bottom: 16px;
  overflow-x: auto;
  border-collapse: collapse;
}

.article-content :deep(table th),
.article-content :deep(table td) {
  min-width: 100px;
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
  text-align: left;
}

.article-content :deep(table th) {
  background: #f9fafb;
  font-weight: 600;
}

.article-content :deep(pre) {
  position: relative;
  margin: 16px 0;
  overflow: hidden;
  background: #1e1e1e;
  border-radius: 10px;
}

.article-content :deep(pre::before) {
  position: absolute;
  top: 12px;
  left: 14px;
  width: 10px;
  height: 10px;
  background: #fc625d;
  border-radius: 50%;
  box-shadow: 20px 0 #fdbc40, 40px 0 #35cd4b;
  content: '';
}

.article-content :deep(pre code),
.article-content :deep(pre code.hljs) {
  display: block;
  padding: 36px 14px 14px;
  overflow-x: auto;
  color: #d4d4d4;
  background: transparent;
  font: 13px/1.6 'SF Mono', 'Fira Code', Consolas, monospace;
}

.article-content :deep(.copy-code-btn) {
  position: absolute;
  top: 6px;
  right: 8px;
  z-index: 5;
  min-width: 44px;
  height: 28px;
  padding: 0 8px;
  color: #9e9e9e;
  background: transparent;
  border: 0;
  border-radius: 6px;
  cursor: pointer;
  opacity: 0;
  font-size: 12px;
  transition: opacity .2s, background-color .2s, color .2s;
}

.article-content :deep(pre:hover .copy-code-btn),
.article-content :deep(.copy-code-btn:focus-visible) {
  opacity: 1;
}

.article-content :deep(.copy-code-btn:hover) {
  color: #fff;
  background: #2f3542;
}

.wiki-article-navigation {
  display: flex;
  flex-direction: row;
  gap: 0;
  margin-top: 1.75rem;
}

.wiki-article-navigation > div {
  min-width: 0;
  flex: 1 1 50%;
}

.nav-article {
  display: block;
  min-height: 100%;
  padding: 1rem;
  color: #6b7280;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  text-decoration: none;
  transition: border-color .2s, color .2s, background-color .2s;
}

.nav-article:hover {
  color: #10b981;
  border-color: #10b981;
  background: #f0fdf4;
}

.nav-article > div:first-child {
  margin-bottom: 4px;
  font-size: 13px;
}

.nav-article > div:last-child {
  overflow-wrap: anywhere;
  font-size: 14px;
  line-height: 1.5;
}

.dark .wiki-article-header h1,
.dark .wiki-state-error h1,
.dark .article-content :deep(h2),
.dark .article-content :deep(h3),
.dark .article-content :deep(h4) {
  color: #e5e5e5;
}

.dark .wiki-article-meta,
.dark .article-content :deep(h2),
.dark .article-content :deep(table th),
.dark .article-content :deep(table td),
.dark .nav-article {
  border-color: #222;
}

.dark .article-content :deep(p),
.dark .article-content :deep(ul),
.dark .article-content :deep(ol),
.dark .article-content :deep(blockquote) {
  color: #aaa;
}

.dark .article-content :deep(code:not(pre code)) {
  background: #1a1a1a;
}

.dark .article-content :deep(blockquote) {
  background: rgba(16, 185, 129, .05);
}

.dark .article-content :deep(table th) {
  background: #1a1a1a;
}

.dark .nav-article:hover {
  background: rgba(16, 185, 129, .08);
}

@media (min-width: 1280px) {
  .wiki-center-inner {
    max-width: none;
    margin-left: 0;
    margin-right: 15.5rem;
    padding-right: 4rem;
  }

  .wiki-right-sidebar {
    display: block;
  }
}

@media (max-width: 1023px) {
  .wiki-left-sidebar {
    display: none;
  }

  .wiki-center-column {
    padding-left: 0;
  }
}

@media (max-width: 767px) {
  .wiki-main {
    padding-top: .5rem;
  }

  .wiki-article-header h1 {
    font-size: 28px;
  }

  .wiki-article-meta {
    gap: 8px 14px;
    font-size: 13px;
  }

  .wiki-article-navigation {
    display: grid;
    grid-template-columns: 1fr;
    gap: 12px;
  }
}
</style>
