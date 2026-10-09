<template>
  <div class="page-shell">
  <Header />

  <div class="article-reading-progress" aria-hidden="true">
    <span :style="{ width: `${readingProgress}%` }"></span>
  </div>

  <main class="article-page">
    <div v-if="pending" class="article-state" aria-busy="true">
      <span class="article-state-spinner"></span>
      <span>正在加载文章</span>
    </div>

    <div v-else-if="!articleExists" class="article-state article-state-error">
      <span>文章不存在</span>
      <NuxtLink to="/" class="article-state-link">返回首页</NuxtLink>
    </div>

    <template v-else>
      <nav class="breadcrumb fade-in" aria-label="面包屑导航">
        <NuxtLink to="/">首页</NuxtLink>
        <span class="breadcrumb-separator">/</span>
        <NuxtLink
          v-if="article.categoryName && article.categoryId"
          :to="{ path: '/category/article/list', query: { id: String(article.categoryId), name: article.categoryName } }"
        >
          {{ article.categoryName }}
        </NuxtLink>
        <span v-else>文章</span>
        <span v-if="article.categoryName" class="breadcrumb-separator">/</span>
        <span class="breadcrumb-current">{{ article.title }}</span>
      </nav>

      <div class="article-content-grid">
        <aside class="article-action-rail fade-in" aria-label="文章操作">
          <div class="article-action-rail-inner">
            <button
              class="rail-action"
              :class="{ active: liked }"
              type="button"
              :disabled="interactionLoading"
              :aria-label="liked ? '取消点赞' : '点赞'"
              :title="liked ? '取消点赞' : '点赞'"
              @click="toggleLike"
            >
              <span class="rail-action-icon"><el-icon><Pointer /></el-icon></span>
              <span class="rail-action-label">{{ formatNumber(article.likeNum || 0) }}</span>
            </button>
            <button
              class="rail-action"
              :class="{ active: saved }"
              type="button"
              :disabled="interactionLoading"
              :aria-label="saved ? '取消收藏' : '收藏'"
              :title="saved ? '取消收藏' : '收藏'"
              @click="toggleFavorite"
            >
              <span class="rail-action-icon"><el-icon><Star /></el-icon></span>
              <span class="rail-action-label">{{ formatNumber(article.favoriteNum || 0) }}</span>
            </button>
            <button class="rail-action" type="button" aria-label="分享文章" title="复制文章链接" @click="shareArticle">
              <span class="rail-action-icon"><el-icon><Share /></el-icon></span>
              <span class="rail-action-label">{{ shareLabel }}</span>
            </button>
          </div>
        </aside>

        <article ref="articleRef" class="article-main fade-in">
          <header class="article-hero">
            <div class="article-kicker">
              <NuxtLink
                v-if="article.categoryName && article.categoryId"
                :to="{ path: '/category/article/list', query: { id: String(article.categoryId), name: article.categoryName } }"
              >
                {{ article.categoryName }}
              </NuxtLink>
              <span v-else>文章</span>
            </div>

            <h1>{{ article.title }}</h1>

            <div class="article-meta">
              <span class="author-meta">
                <img
                  v-if="article.authorAvatar && !authorAvatarBroken"
                  :src="article.authorAvatar"
                  :alt="`${displayAuthor}的头像`"
                  class="author-avatar"
                  @error="authorAvatarBroken = true"
                >
                <span v-else class="author-avatar-fallback">{{ authorInitial }}</span>
                <span>{{ displayAuthor }}</span>
              </span>
              <span v-if="article.createTime" class="meta-divider" aria-hidden="true"></span>
              <span v-if="article.createTime" class="meta-item">
                <el-icon><Calendar /></el-icon>
                {{ formatArticleDate(article.createTime) }}
              </span>
              <span v-if="article.readTime" class="meta-divider" aria-hidden="true"></span>
              <span v-if="article.readTime" class="meta-item">
                <el-icon><Timer /></el-icon>
                {{ article.readTime }}阅读
              </span>
              <span v-if="article.readNum !== null && article.readNum !== undefined" class="meta-divider" aria-hidden="true"></span>
              <span v-if="article.readNum !== null && article.readNum !== undefined" class="meta-item">
                <el-icon><View /></el-icon>
                {{ formatNumber(article.readNum) }} 次阅读
              </span>
            </div>

            <ul v-if="article.tags?.length" class="article-tags" aria-label="文章标签">
              <li v-for="tag in article.tags" :key="tag.id">
                <NuxtLink :to="{ path: '/tag/article/list', query: { id: String(tag.id), name: tag.name } }"># {{ tag.name }}</NuxtLink>
              </li>
            </ul>
          </header>

          <section v-if="article.summary" class="ai-summary" aria-label="AI 总结">
            <button
              class="ai-summary-header"
              type="button"
              :aria-expanded="summaryExpanded"
              aria-controls="articleAiSummary"
              @click="summaryExpanded = !summaryExpanded"
            >
              <span class="ai-summary-title">
                <span class="ai-summary-icon"><el-icon><MagicStick /></el-icon></span>
                <span>AI 总结</span>
              </span>
              <span class="ai-summary-toggle">
                {{ summaryExpanded ? '收起' : '展开' }}
                <el-icon><ArrowUp v-if="summaryExpanded" /><ArrowDown v-else /></el-icon>
              </span>
            </button>
            <div id="articleAiSummary" class="ai-summary-content" :class="{ collapsed: !summaryExpanded }">
              <div><p>{{ article.summary }}</p></div>
            </div>
          </section>

          <div class="article-section-divider" aria-hidden="true"></div>

          <div
            ref="articleContentRef"
            class="article-body"
            :style="{ '--article-body-size': `${bodyFontSize}px` }"
            v-html="article.content"
          ></div>

          <footer class="article-footer">
            <div class="footer-tools">
              <div v-if="article.tags?.length" class="footer-tags">
                <span>继续探索：</span>
                <NuxtLink
                  v-for="tag in article.tags"
                  :key="tag.id"
                  :to="{ path: '/tag/article/list', query: { id: String(tag.id), name: tag.name } }"
                >
                  #{{ tag.name }}
                </NuxtLink>
              </div>

              <div class="article-actions">
                <button class="action-button" :class="{ active: liked }" type="button" :disabled="interactionLoading" @click="toggleLike">
                  <el-icon><Pointer /></el-icon>
                  <span>{{ liked ? '已点赞' : '点赞' }} {{ formatNumber(article.likeNum || 0) }}</span>
                </button>
                <button class="action-button" :class="{ active: saved }" type="button" :disabled="interactionLoading" @click="toggleFavorite">
                  <el-icon><Star /></el-icon>
                  <span>{{ saved ? '已收藏' : '收藏' }} {{ formatNumber(article.favoriteNum || 0) }}</span>
                </button>
                <button class="action-button" type="button" @click="shareArticle">
                  <el-icon><Share /></el-icon>
                  <span>{{ shareLabel }}</span>
                </button>
              </div>
            </div>

            <div v-if="!isAboutArticle && (article.preArticle || article.nextArticle)" class="article-navigation">
              <button v-if="article.preArticle" class="article-navigation-item" type="button" @click="goArticlePage(article.preArticle.articleId)">
                <small><el-icon><ArrowLeft /></el-icon>上一篇</small>
                <strong>{{ article.preArticle.articleTitle }}</strong>
              </button>
              <span v-else></span>
              <button v-if="article.nextArticle" class="article-navigation-item article-navigation-next" type="button" @click="goArticlePage(article.nextArticle.articleId)">
                <small>下一篇<el-icon><ArrowRight /></el-icon></small>
                <strong>{{ article.nextArticle.articleTitle }}</strong>
              </button>
            </div>
          </footer>

          <CommentSection :article-id="articleId" :comment-count="Number(article.commentNum || 0)" @count-change="changeCommentCount" />
        </article>

        <aside class="article-sidebar fade-in" aria-label="文章辅助信息">
          <div class="article-sidebar-inner">
            <section class="side-card">
              <h2>阅读进度</h2>
              <div class="reading-stat">
                <strong>{{ readingProgress }}%</strong>
                <span>{{ remainingReadTime }}</span>
              </div>
              <div class="local-progress" aria-hidden="true"><span :style="{ width: `${readingProgress}%` }"></span></div>
              <div class="type-tools">
                <span>文字大小</span>
                <div class="type-buttons">
                  <button type="button" aria-label="减小正文字号" title="减小正文字号" @click="decreaseFontSize">A-</button>
                  <button type="button" aria-label="增大正文字号" title="增大正文字号" @click="increaseFontSize">A+</button>
                </div>
              </div>
            </section>

            <section v-if="tocItems.length" class="side-card">
              <h2>文章目录</h2>
              <ol class="article-toc">
                <li v-for="item in tocItems" :key="item.id" :class="{ sub: item.level === 3 }">
                  <a :href="`#${item.id}`" :class="{ active: activeHeadingId === item.id }" @click.prevent="scrollToHeading(item.id)">{{ item.text }}</a>
                </li>
              </ol>
            </section>

            <section class="side-card author-card">
              <img v-if="article.authorAvatar && !authorAvatarBroken" :src="article.authorAvatar" :alt="`${displayAuthor}的头像`" class="author-card-avatar" @error="authorAvatarBroken = true">
              <span v-else class="author-card-avatar author-avatar-fallback">{{ authorInitial }}</span>
              <div>
                <strong>{{ displayAuthor }}</strong>
                <p>{{ article.authorRemark || '文章作者' }}</p>
              </div>
            </section>
          </div>
        </aside>
      </div>
    </template>
  </main>

  <button
    v-if="tocItems.length && !pending"
    class="mobile-toc-trigger"
    type="button"
    :aria-expanded="tocDrawerOpen"
    aria-controls="mobileArticleToc"
    @click="tocDrawerOpen = true"
  >
    <el-icon><List /></el-icon>
    文章目录
  </button>

  <div v-if="tocDrawerOpen" class="toc-drawer-backdrop" @click="tocDrawerOpen = false"></div>
  <section id="mobileArticleToc" class="toc-drawer" :class="{ open: tocDrawerOpen }" aria-label="移动端文章目录">
    <div class="toc-drawer-header">
      <h2>文章目录</h2>
      <button type="button" aria-label="关闭文章目录" title="关闭" @click="tocDrawerOpen = false"><el-icon><Close /></el-icon></button>
    </div>
    <ol class="article-toc">
      <li v-for="item in tocItems" :key="item.id" :class="{ sub: item.level === 3 }">
        <a :href="`#${item.id}`" :class="{ active: activeHeadingId === item.id }" @click.prevent="scrollToHeading(item.id)">{{ item.text }}</a>
      </li>
    </ol>
  </section>

  <button
    v-show="showBackToTop && !pending"
    class="back-to-top-button"
    :class="{ 'with-mobile-toc': tocItems.length }"
    type="button"
    aria-label="返回顶部"
    title="返回顶部"
    @click="scrollToTop"
  >
    <el-icon><ArrowUp /></el-icon>
  </button>

  <Footer />
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import {
  ArrowDown,
  ArrowLeft,
  ArrowRight,
  ArrowUp,
  Calendar,
  Close,
  List,
  MagicStick,
  Pointer,
  Share,
  Star,
  Timer,
  View
} from '@element-plus/icons-vue'
import hljs from 'highlight.js/lib/common'
import 'highlight.js/styles/atom-one-dark.css'
import CommentSection from '~/components/CommentSection.vue'
import Footer from '~/components/Footer.vue'
import Header from '~/components/Header.vue'
import { getArticleDetail } from '~/composables/useArticle'
import { updateArticleFavorite, updateArticleLike } from '~/composables/useFrontendInteraction'
import { usePageSeo } from '~/composables/usePageSeo'
import { showMessage } from '~/composables/useUtil'
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useFrontendUserStore } from '~/stores/frontend-user'

type ArticleDetail = Record<string, any>
const route = useRoute()
const router = useRouter()
const articleId = computed(() => Number(route.params.id) || 0)
const emptyArticle = (): ArticleDetail => ({ __notFound: true })

const { data: article, pending, refresh } = await useAsyncData<ArticleDetail>('article-detail', async () => {
  if (!articleId.value) return emptyArticle()
  try {
    const res: any = await getArticleDetail(articleId.value)
    return res?.success && res.data ? { id: articleId.value, ...res.data } : emptyArticle()
  } catch {
    return emptyArticle()
  }
}, {
  default: emptyArticle,
  watch: [articleId]
})

const blogSettingsStore = useBlogSettingsStore()
const settings = computed(() => blogSettingsStore.blogSettings || {})
const isAboutArticle = computed(() => settings.value.aboutId != null && articleId.value === settings.value.aboutId)
const articleExists = computed(() => Boolean(article.value && !article.value.__notFound))
const articleRef = ref<HTMLElement | null>(null)
const articleContentRef = ref<HTMLElement | null>(null)
const readingProgress = ref(0)
const bodyFontSize = ref(17)
const tocItems = ref<{ id: string; text: string; level: number }[]>([])
const activeHeadingId = ref('')
const tocDrawerOpen = ref(false)
const showBackToTop = ref(false)
const saved = ref(false)
const liked = ref(false)
const interactionLoading = ref(false)
const shareLabel = ref('分享')
const authorAvatarBroken = ref(false)
const summaryExpanded = ref(true)
const userStore = useFrontendUserStore()
let headingObserver: IntersectionObserver | null = null
let shareTimer: ReturnType<typeof setTimeout> | null = null

const displayAuthor = computed(() => article.value?.author || '匿名作者')
const authorInitial = computed(() => displayAuthor.value.slice(0, 1).toUpperCase())
const remainingReadTime = computed(() => {
  if (readingProgress.value >= 100) return '已读完'
  const readTime = article.value?.readTime || ''
  const minuteMatch = String(readTime).match(/(\d+)\s*分钟/)
  if (!minuteMatch) return readTime
  const minutes = Number(minuteMatch[1])
  return `约 ${Math.max(1, Math.ceil(minutes * (100 - readingProgress.value) / 100))} 分钟剩余`
})

const absoluteUrl = (value: string) => {
  if (!value) return ''
  try { return new URL(value, useRequestURL().origin).toString() } catch { return value }
}
const articleImage = computed(() => absoluteUrl(article.value?.cover || settings.value.avatar || '/favicon.svg'))
const pageTitle = computed(() => articleExists.value ? article.value.title : '文章详情')
const pageDescription = computed(() => articleExists.value && article.value.summary ? article.value.summary : '终端旁的碎语文章详情。')

usePageSeo({
  title: pageTitle,
  description: pageDescription,
  image: articleImage,
  type: 'article',
  canonicalPath: computed(() => '/article/' + articleId.value),
  noindex: computed(() => !articleExists.value)
})

useHead(() => {
  if (!articleExists.value) return { script: [] }
  const url = absoluteUrl('/article/' + articleId.value)
  return {
    script: [{
      key: 'article-structured-data',
      type: 'application/ld+json',
      children: JSON.stringify({
        '@context': 'https://schema.org',
        '@type': 'Article',
        headline: article.value.title,
        description: pageDescription.value,
        url,
        image: articleImage.value ? [articleImage.value] : undefined,
        datePublished: article.value.createTime,
        dateModified: article.value.createTime,
        author: { '@type': 'Person', name: article.value.author || settings.value.author || '作者' },
        publisher: {
          '@type': 'Organization',
          name: settings.value.name || '终端旁的碎语',
          logo: { '@type': 'ImageObject', url: absoluteUrl(settings.value.avatar || '/favicon.svg') }
        },
        mainEntityOfPage: { '@type': 'WebPage', '@id': url }
      })
    }]
  }
})

const resetContentState = () => {
  readingProgress.value = 0
  bodyFontSize.value = 17
  tocItems.value = []
  activeHeadingId.value = ''
  tocDrawerOpen.value = false
  showBackToTop.value = false
  saved.value = false
  liked.value = false
  shareLabel.value = '分享'
  authorAvatarBroken.value = false
  summaryExpanded.value = true
  headingObserver?.disconnect()
  headingObserver = null
}

const updateActiveHeading = () => {
  if (!tocItems.value.length) return
  let activeId = tocItems.value[0].id
  for (const item of tocItems.value) {
    const heading = document.getElementById(item.id)
    if (!heading || heading.getBoundingClientRect().top > 120) break
    activeId = item.id
  }
  activeHeadingId.value = activeId
}

const enhanceArticleContent = async () => {
  await nextTick()
  const container = articleContentRef.value
  if (!container) return
  const firstParagraph = container.querySelector('p')
  firstParagraph?.classList.add('article-lede')
  const headings = [...container.querySelectorAll('h2, h3')] as HTMLElement[]
  let sectionNumber = 0
  tocItems.value = headings.map((heading, index) => {
    const text = heading.textContent?.trim() || '未命名章节'
    const level = Number(heading.tagName.slice(1))
    const id = `article-section-${index + 1}`
    heading.id = id
    if (level === 2 && !heading.querySelector('.article-heading-number')) {
      sectionNumber += 1
      const number = document.createElement('span')
      number.className = 'article-heading-number'
      number.setAttribute('aria-hidden', 'true')
      number.textContent = String(sectionNumber).padStart(2, '0')
      heading.prepend(number)
    }
    return { id, text, level }
  })
  activeHeadingId.value = tocItems.value[0]?.id || ''
  headingObserver?.disconnect()
  headingObserver = null
  if ('IntersectionObserver' in window && headings.length) {
    headingObserver = new IntersectionObserver((entries) => {
      const visible = entries.filter(entry => entry.isIntersecting).sort((a, b) => a.boundingClientRect.top - b.boundingClientRect.top)
      if (visible.length) activeHeadingId.value = (visible[0].target as HTMLElement).id
    }, { rootMargin: '-16% 0px -68% 0px', threshold: 0 })
    headings.forEach(heading => headingObserver?.observe(heading))
  }

  container.querySelectorAll('pre').forEach((pre) => {
    const code = pre.querySelector('code')
    if (!code || pre.dataset.enhanced === 'true') return
    const languageClass = [...code.classList].find(name => name.startsWith('language-'))
    if (languageClass) {
      const language = document.createElement('span')
      language.className = 'code-language'
      language.textContent = languageClass.replace('language-', '')
      pre.append(language)
    }
    hljs.highlightElement(code as HTMLElement)
    const button = document.createElement('button')
    button.type = 'button'
    button.className = 'copy-code-button'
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
      window.setTimeout(() => { button.textContent = '复制' }, 1500)
    })
    pre.append(button)
    pre.dataset.enhanced = 'true'
  })
}

const updateReadingProgress = () => {
  const element = articleRef.value
  if (!element) return
  const articleTop = element.getBoundingClientRect().top + window.scrollY
  const articleHeight = element.offsetHeight
  if (!articleHeight) return
  showBackToTop.value = articleHeight > window.innerHeight * 1.5 && window.scrollY > 500
  readingProgress.value = Math.round(Math.min(100, Math.max(0, ((window.scrollY + window.innerHeight - articleTop) / articleHeight) * 100)))
  updateActiveHeading()
}

const scrollToHeading = (id: string) => {
  const heading = document.getElementById(id)
  if (!heading) return
  window.scrollTo({ top: heading.getBoundingClientRect().top + window.scrollY - 88, behavior: 'smooth' })
  tocDrawerOpen.value = false
}
const scrollToTop = () => window.scrollTo({ top: 0, behavior: 'smooth' })
const decreaseFontSize = () => { bodyFontSize.value = Math.max(15, bodyFontSize.value - 1) }
const increaseFontSize = () => { bodyFontSize.value = Math.min(20, bodyFontSize.value + 1) }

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

const shareArticle = async () => {
  if (shareTimer) clearTimeout(shareTimer)
  try {
    await copyToClipboard(window.location.href)
    shareLabel.value = '链接已复制'
  } catch {
    shareLabel.value = '复制失败'
  }
  shareTimer = setTimeout(() => { shareLabel.value = '分享' }, 1500)
}

const requireLogin = () => {
  if (userStore.isLoggedIn) return false
  if (import.meta.client) window.dispatchEvent(new CustomEvent('open-login-dialog'))
  return true
}

const toggleLike = async () => {
  if (requireLogin() || interactionLoading.value) return
  interactionLoading.value = true
  try {
    const nextState = !liked.value
    const res: any = await updateArticleLike(articleId.value, nextState)
    if (!res?.success) {
      showMessage(res?.message || '操作失败', 'error')
      return
    }
    liked.value = Boolean(res.data?.active ?? nextState)
    article.value.likeNum = res.data?.count ?? Number(article.value.likeNum || 0) + (nextState ? 1 : -1)
  } finally {
    interactionLoading.value = false
  }
}

const toggleFavorite = async () => {
  if (requireLogin() || interactionLoading.value) return
  interactionLoading.value = true
  try {
    const nextState = !saved.value
    const res: any = await updateArticleFavorite(articleId.value, nextState)
    if (!res?.success) {
      showMessage(res?.message || '操作失败', 'error')
      return
    }
    saved.value = Boolean(res.data?.active ?? nextState)
    article.value.favoriteNum = res.data?.count ?? Number(article.value.favoriteNum || 0) + (nextState ? 1 : -1)
  } finally {
    interactionLoading.value = false
  }
}

const changeCommentCount = (delta: number) => {
  if (articleExists.value) article.value.commentNum = Math.max(0, Number(article.value.commentNum || 0) + delta)
}
const formatArticleDate = (value: string) => {
  const match = String(value).match(/^(\d{4})[-/](\d{1,2})[-/](\d{1,2})/)
  return match ? `${match[1]} 年 ${match[2].padStart(2, '0')} 月 ${match[3].padStart(2, '0')} 日` : value
}
const formatNumber = (value: any) => {
  const number = Number(value)
  return Number.isFinite(number) ? number.toLocaleString('zh-CN') : value
}
const goArticlePage = (id: number | string) => router.push(`/article/${id}`)
const handleFrontendAuthChanged = () => refresh()

watch(articleId, () => {
  resetContentState()
})
watch(article, async (value) => {
  if (!value?.__notFound) {
    liked.value = Boolean(value?.isLiked)
    saved.value = Boolean(value?.isFavorited)
    await enhanceArticleContent()
    updateReadingProgress()
  }
})

onMounted(() => {
  window.addEventListener('scroll', updateReadingProgress, { passive: true })
  window.addEventListener('frontend-auth-changed', handleFrontendAuthChanged)
  enhanceArticleContent()
  updateReadingProgress()
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', updateReadingProgress)
  window.removeEventListener('frontend-auth-changed', handleFrontendAuthChanged)
  headingObserver?.disconnect()
  if (shareTimer) clearTimeout(shareTimer)
  document.body.style.overflow = ''
})
</script>

<style scoped>
.article-page {
  --detail-surface: #fff;
  --detail-surface-muted: #f5f5f5;
  --detail-ink: #1a1a1a;
  --detail-muted: #555;
  --detail-subtle: #9ca3af;
  --detail-line: #f0f0f0;
  --detail-accent: #10b981;
  --detail-accent-deep: #047857;
  --detail-accent-soft: #f0fdf4;
  --detail-warm: #d97706;
  --detail-code: #1e1e1e;
  --detail-code-ink: #d4d4d4;
  width: min(1248px, calc(100% - 48px));
  min-height: calc(100vh - 150px);
  margin: 0 auto;
  padding: 28px 0 92px;
  color: var(--detail-ink);
}

:global(.dark) .article-page {
  --detail-surface: #141414;
  --detail-surface-muted: #1a1a1a;
  --detail-ink: #e5e5e5;
  --detail-muted: #aaa;
  --detail-subtle: #737373;
  --detail-line: #222;
  --detail-accent-deep: #6ee7b7;
  --detail-accent-soft: rgba(16, 185, 129, .08);
  --detail-warm: #fbbf24;
}

.article-reading-progress { position: fixed; inset: 0 0 auto; z-index: 60; height: 3px; pointer-events: none; }
.article-reading-progress span { display: block; height: 100%; background: #10b981; transition: width 80ms linear; }
.article-state { display: flex; min-height: 55vh; align-items: center; justify-content: center; gap: 12px; color: var(--detail-muted); font-size: 14px; }
.article-state-spinner { width: 22px; height: 22px; border: 2px solid var(--detail-line); border-top-color: var(--detail-accent); border-radius: 50%; animation: article-spin 700ms linear infinite; }
.article-state-error { flex-direction: column; }
.article-state-link { padding: 7px 12px; color: var(--detail-accent-deep); background: var(--detail-accent-soft); border: 1px solid var(--detail-line); border-radius: 6px; font-size: 12px; }
@keyframes article-spin { to { transform: rotate(360deg); } }

.breadcrumb { display: flex; width: 840px; min-width: 0; align-items: center; gap: 10px; margin-left: 114px; margin-bottom: 34px; color: var(--detail-subtle); font-size: 12px; }
.breadcrumb a { flex: none; color: inherit; }
.breadcrumb a:hover { color: var(--detail-accent); }
.breadcrumb-separator { color: var(--detail-line); }
.breadcrumb-current { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.article-content-grid { display: grid; grid-template-columns: 70px minmax(0, 840px) minmax(220px, 250px); gap: 44px; align-items: start; }
.article-main { grid-column: 2; min-width: 0; }
.article-action-rail { position: fixed; top: 96px; left: max(24px, calc((100vw - 1248px) / 2)); z-index: 10; width: 70px; }
.article-action-rail-inner { display: grid; gap: 4px; padding: 9px; background: var(--detail-surface); border: 1px solid var(--detail-line); border-radius: 7px; }
.rail-action { display: grid; width: 50px; height: 64px; padding: 5px 0; place-items: center; align-content: center; gap: 4px; color: var(--detail-subtle); background: transparent; border: 0; border-radius: 5px; cursor: pointer; transition: color 160ms ease, background-color 160ms ease; }
.rail-action:hover, .rail-action.active { color: var(--detail-accent); background: var(--detail-accent-soft); }
.rail-action:disabled { cursor: wait; opacity: .6; }
.rail-action-icon { display: grid; width: 34px; height: 34px; place-items: center; color: var(--detail-muted); background: var(--detail-surface-muted); border: 1px solid transparent; border-radius: 50%; font-size: 17px; transition: color 160ms ease, background-color 160ms ease, border-color 160ms ease; }
.rail-action:hover .rail-action-icon { color: var(--detail-accent); border-color: var(--detail-accent); }
.rail-action.active .rail-action-icon { color: #fff; background: var(--detail-accent); border-color: var(--detail-accent); }
.rail-action-label { max-width: 50px; overflow: hidden; font-size: 10px; line-height: 14px; text-overflow: ellipsis; white-space: nowrap; }

.article-hero { margin-bottom: 12px; }
.article-kicker { margin-bottom: 17px; color: var(--detail-accent); font-size: 12px; font-weight: 700; }
.article-kicker a { color: inherit; }
.article-kicker a:hover { color: var(--detail-accent-deep); }
.article-hero h1 { max-width: 780px; margin: 0 0 18px; color: var(--detail-ink); overflow-wrap: anywhere; font-size: 52px; font-weight: 760; letter-spacing: 0; line-height: 1.14; }
.article-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 14px; color: var(--detail-muted); font-size: 12px; }
.author-meta, .meta-item { display: inline-flex; align-items: center; gap: 7px; }
.author-meta { gap: 9px; color: var(--detail-ink); font-weight: 600; }
.author-avatar, .author-avatar-fallback { display: inline-grid; width: 28px; height: 28px; flex: none; place-items: center; color: #fff; background: var(--detail-accent); border-radius: 50%; object-fit: cover; font-size: 11px; font-weight: 700; }
.meta-divider { width: 1px; height: 14px; background: var(--detail-line); }
.article-tags { display: flex; flex-wrap: wrap; gap: 7px; margin: 23px 0 0; padding: 0; list-style: none; }
.article-tags a { display: block; padding: 5px 9px; color: var(--detail-accent-deep); background: var(--detail-accent-soft); border-radius: 4px; font-size: 11px; font-weight: 600; }
.article-tags a:hover { color: #fff; background: var(--detail-accent); }

.ai-summary { margin: 0 0 12px; padding: 14px 16px; background: var(--detail-accent-soft); border: 1px solid var(--detail-line); border-left: 3px solid var(--detail-accent); border-radius: 0 7px 7px 0; box-shadow: 0 6px 18px rgba(16, 185, 129, .05); }
.ai-summary-header { display: flex; width: 100%; align-items: center; justify-content: space-between; gap: 12px; padding: 0; color: var(--detail-ink); background: transparent; border: 0; cursor: pointer; text-align: left; }
.ai-summary-title, .ai-summary-toggle { display: inline-flex; align-items: center; }
.ai-summary-title { gap: 9px; color: var(--detail-accent-deep); font-size: 12px; font-weight: 700; }
.ai-summary-icon { display: grid; width: 26px; height: 26px; place-items: center; color: var(--detail-accent); background: var(--detail-surface); border: 1px solid var(--detail-line); border-radius: 50%; }
.ai-summary-toggle { flex: none; gap: 4px; color: var(--detail-subtle); font-size: 11px; }
.ai-summary-header:hover .ai-summary-toggle { color: var(--detail-accent); }
.ai-summary-content { display: grid; grid-template-rows: 1fr; opacity: 1; transition: grid-template-rows 180ms ease, opacity 160ms ease; }
.ai-summary-content.collapsed { grid-template-rows: 0fr; opacity: 0; }
.ai-summary-content > div { overflow: hidden; }
.ai-summary-content p { margin: 10px 0 0; color: var(--detail-muted); font-size: 14px; line-height: 1.75; }
.article-section-divider { height: 1px; margin-bottom: 20px; background: var(--detail-line); }

.article-body { color: var(--detail-ink); overflow-wrap: anywhere; font-size: var(--article-body-size, 17px); line-height: 1.95; }
.article-body :deep(.article-lede) { margin-bottom: 28px; color: var(--detail-ink); font-size: calc(var(--article-body-size, 17px) + 3px); line-height: 1.85; }
.article-body :deep(p) { margin: 0 0 25px; color: var(--detail-muted); font-size: inherit; line-height: inherit; }
.article-body :deep(h2) { display: flex; align-items: baseline; gap: 12px; margin: 58px 0 20px; color: var(--detail-ink); border: 0; scroll-margin-top: 100px; font-size: 28px; font-weight: 730; line-height: 1.3; }
.article-body :deep(.article-heading-number) { flex: none; color: var(--detail-accent); font: 650 12px ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; }
.article-body :deep(h3) { margin: 34px 0 13px; color: var(--detail-ink); scroll-margin-top: 100px; font-size: 19px; font-weight: 650; line-height: 1.45; }
.article-body :deep(h4), .article-body :deep(h5), .article-body :deep(h6) { margin: 28px 0 12px; color: var(--detail-ink); font-weight: 650; }
.article-body :deep(strong) { color: var(--detail-ink); font-weight: 700; }
.article-body :deep(a) { color: var(--detail-accent); text-decoration: underline; text-decoration-color: rgba(16, 185, 129, .35); text-underline-offset: 4px; }
.article-body :deep(blockquote) { margin: 34px 0; padding: 5px 0 5px 24px; color: var(--detail-ink); background: transparent; border-left: 2px solid var(--detail-warm); border-radius: 0; font-size: 21px; font-weight: 600; line-height: 1.65; }
.article-body :deep(blockquote p) { margin: 0; color: inherit; font-size: inherit; }
.article-body :deep(ul), .article-body :deep(ol) { margin: 22px 0 26px; padding-left: 1.6em; color: var(--detail-muted); }
.article-body :deep(ul) { list-style-type: disc; }
.article-body :deep(ol) { list-style-type: decimal; }
.article-body :deep(li) { margin: 6px 0; padding-left: .25em; color: inherit; font-size: inherit; }
.article-body :deep(li::marker) { color: var(--detail-subtle); }
.article-body :deep(code:not(pre code)) { padding: 2px 6px; color: var(--detail-accent-deep); background: var(--detail-accent-soft); border-radius: 4px; font: .86em ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; }
.article-body :deep(pre) { position: relative; margin: 32px 0; padding: 47px 20px 20px; overflow: hidden; color: var(--detail-code-ink); background: var(--detail-code); border: 0; border-radius: 7px; }
.article-body :deep(pre::before) { position: absolute; top: 16px; left: 18px; width: 8px; height: 8px; background: #e56b5d; border-radius: 50%; box-shadow: 16px 0 #edb95c, 32px 0 #6cc58a; content: ''; }
.article-body :deep(pre code) { display: block; padding: 0; overflow-x: auto; color: var(--detail-code-ink); background: transparent; font: 13px/1.75 ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; }
.article-body :deep(.code-language) { position: absolute; top: 13px; right: 70px; color: #8fa69d; font-size: 10px; text-transform: uppercase; }
.article-body :deep(.copy-code-button) { position: absolute; top: 8px; right: 10px; min-width: 48px; height: 27px; padding: 0 8px; color: #8fa69d; background: rgba(255, 255, 255, .05); border: 1px solid rgba(255, 255, 255, .08); border-radius: 4px; cursor: pointer; opacity: 0; font-size: 11px; transition: color 160ms ease, opacity 160ms ease, background-color 160ms ease; }
.article-body :deep(pre:hover .copy-code-button), .article-body :deep(.copy-code-button:focus-visible) { opacity: 1; }
.article-body :deep(.copy-code-button:hover) { color: #d4d4d4; background: rgba(255, 255, 255, .1); }
.article-body :deep(img) { display: block; max-width: 100%; height: auto; margin: 28px auto; border-radius: 8px; }
.article-body :deep(table) { display: block; width: 100%; margin: 28px 0; overflow-x: auto; border-collapse: collapse; }
.article-body :deep(th), .article-body :deep(td) { min-width: 120px; padding: 10px 12px; color: var(--detail-muted); border: 1px solid var(--detail-line); text-align: left; }
.article-body :deep(th) { color: var(--detail-ink); background: var(--detail-surface-muted); font-weight: 650; }

.article-footer { margin-top: 60px; padding-top: 22px; border-top: 1px solid var(--detail-line); }
.footer-tools { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 14px; }
.footer-tags { display: flex; flex-wrap: wrap; gap: 7px; color: var(--detail-muted); font-size: 12px; }
.footer-tags a { color: inherit; }
.footer-tags a:hover { color: var(--detail-accent); }
.article-actions { display: none; gap: 6px; }
.action-button { display: inline-flex; min-height: 36px; align-items: center; justify-content: center; gap: 7px; padding: 0 12px; color: var(--detail-muted); background: transparent; border: 1px solid var(--detail-line); border-radius: 6px; cursor: pointer; font-size: 12px; transition: color 160ms ease, border-color 160ms ease, background-color 160ms ease; }
.action-button:hover, .action-button.active { color: var(--detail-accent); background: var(--detail-accent-soft); border-color: var(--detail-accent); }
.article-navigation { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 28px; margin-top: 36px; padding-top: 17px; border-top: 1px solid var(--detail-line); }
.article-navigation-item { min-width: 0; padding: 0; color: var(--detail-muted); background: transparent; border: 0; cursor: pointer; text-align: left; }
.article-navigation-item small { display: flex; align-items: center; gap: 7px; color: var(--detail-subtle); font-size: 10px; font-weight: 700; }
.article-navigation-item strong { display: block; max-width: 300px; margin-top: 5px; color: var(--detail-ink); font-size: 12px; font-weight: 600; line-height: 1.45; }
.article-navigation-item:hover small, .article-navigation-item:hover strong { color: var(--detail-accent); }
.article-navigation-next { text-align: right; }
.article-navigation-next small { justify-content: flex-end; }
.article-navigation-next strong { margin-left: auto; }

.article-sidebar { position: fixed; top: 96px; right: max(24px, calc((100vw - 1248px) / 2)); z-index: 10; grid-column: 3; width: 250px; max-height: calc(100vh - 120px); overflow-y: auto; scrollbar-width: thin; }
.article-sidebar-inner { display: grid; gap: 18px; }
.side-card { padding: 18px; background: var(--detail-surface); border: 1px solid var(--detail-line); border-radius: 7px; }
.side-card h2 { margin: 0 0 15px; color: var(--detail-ink); font-size: 12px; font-weight: 750; }
.reading-stat { display: flex; align-items: end; justify-content: space-between; gap: 8px; margin-bottom: 11px; }
.reading-stat strong { color: var(--detail-accent); font-size: 26px; line-height: 1; }
.reading-stat span { color: var(--detail-subtle); font-size: 11px; text-align: right; }
.local-progress { height: 4px; overflow: hidden; background: var(--detail-surface-muted); border-radius: 4px; }
.local-progress span { display: block; height: 100%; background: var(--detail-accent); border-radius: inherit; transition: width 80ms linear; }
.type-tools { display: flex; align-items: center; justify-content: space-between; gap: 6px; margin-top: 14px; }
.type-tools > span { color: var(--detail-subtle); font-size: 11px; }
.type-buttons { display: flex; gap: 4px; }
.type-buttons button { width: 31px; height: 27px; padding: 0; color: var(--detail-muted); background: var(--detail-surface-muted); border: 0; border-radius: 4px; cursor: pointer; font-size: 11px; }
.type-buttons button:hover { color: var(--detail-accent); }
.article-toc { display: grid; gap: 2px; margin: 0; padding: 0; list-style: none; }
.article-toc a { display: block; padding: 6px 8px; color: var(--detail-muted); border-left: 2px solid transparent; overflow-wrap: anywhere; font-size: 12px; line-height: 1.55; text-decoration: none; transition: color 160ms ease, border-color 160ms ease, background-color 160ms ease; }
.article-toc a:hover, .article-toc a.active { color: var(--detail-accent); background: var(--detail-accent-soft); border-left-color: var(--detail-accent); }
.article-toc li.sub a { padding-left: 24px; font-size: 11px; }
.author-card { display: grid; grid-template-columns: 42px minmax(0, 1fr); gap: 11px; align-items: center; }
.author-card-avatar { display: grid; width: 42px; height: 42px; place-items: center; color: #fff; background: var(--detail-accent); border-radius: 50%; object-fit: cover; font-size: 13px; font-weight: 700; }
.author-card strong { display: block; margin-bottom: 4px; color: var(--detail-ink); overflow-wrap: anywhere; font-size: 13px; }
.author-card p { margin: 0; color: var(--detail-muted); overflow-wrap: anywhere; font-size: 11px; line-height: 1.5; }
.mobile-toc-trigger, .toc-drawer, .toc-drawer-backdrop { display: none; }
.back-to-top-button { position: fixed; right: max(20px, calc((100vw - 1180px) / 2)); bottom: 28px; z-index: 45; display: inline-grid; width: 42px; height: 42px; place-items: center; color: #047857; background: #fff; border: 1px solid #d1fae5; border-radius: 6px; box-shadow: 0 8px 22px rgba(16, 185, 129, .14); cursor: pointer; transition: color 160ms ease, background-color 160ms ease, border-color 160ms ease, transform 160ms ease; }
.back-to-top-button:hover { color: #fff; background: #10b981; border-color: #10b981; transform: translateY(-2px); }
:global(.dark) .back-to-top-button { color: #6ee7b7; background: #1a1a1a; border-color: #2a3b35; box-shadow: 0 8px 22px rgba(0, 0, 0, .28); }
:global(.dark) .back-to-top-button:hover { color: #fff; background: #10b981; border-color: #10b981; }

@media (max-width: 1300px) {
  .article-page { width: min(1180px, calc(100% - 48px)); }
  .breadcrumb { width: auto; margin-left: 0; }
  .article-content-grid { grid-template-columns: minmax(0, 840px) minmax(220px, 250px); gap: 54px; justify-content: center; }
  .article-main { grid-column: 1; }
  .article-action-rail { display: none; }
  .article-actions { display: flex; }
  .article-sidebar { right: max(24px, calc((100vw - 1180px) / 2)); grid-column: 2; }
}
@media (max-width: 1050px) {
  .article-content-grid { grid-template-columns: minmax(0, 1fr) 230px; gap: 40px; }
  .article-sidebar { right: 24px; width: 230px; }
  .article-hero h1 { font-size: 46px; }
}
@media (max-width: 820px) {
  .article-page { width: min(calc(100% - 32px), 680px); padding-top: 22px; padding-bottom: 78px; }
  .breadcrumb { margin-bottom: 26px; }
  .article-content-grid { display: block; }
  .article-sidebar { display: none; }
  .article-hero h1 { font-size: 38px; }
  .ai-summary { padding: 13px 14px; }
  .article-body { font-size: min(var(--article-body-size, 17px), 17px); }
  .article-body :deep(h2) { margin-top: 46px; font-size: 25px; }
  .mobile-toc-trigger { position: fixed; right: 16px; bottom: 18px; z-index: 45; display: inline-flex; min-height: 40px; align-items: center; gap: 7px; padding: 0 14px; color: #fff; background: #10b981; border: 0; border-radius: 20px; box-shadow: 0 8px 20px rgba(16, 185, 129, .25); cursor: pointer; font-size: 12px; font-weight: 700; }
  .back-to-top-button { right: 16px; bottom: 18px; }
  .back-to-top-button.with-mobile-toc { bottom: 70px; }
  .toc-drawer-backdrop { position: fixed; inset: 0; z-index: 51; display: block; background: rgba(0, 0, 0, .36); }
  .toc-drawer { --detail-surface: #fff; --detail-ink: #1a1a1a; --detail-muted: #555; --detail-line: #f0f0f0; --detail-accent: #10b981; --detail-accent-soft: #f0fdf4; position: fixed; inset: auto 0 0; z-index: 52; display: block; max-height: 72vh; padding: 18px 18px 28px; overflow-y: auto; background: var(--detail-surface); border-radius: 14px 14px 0 0; box-shadow: 0 -12px 30px rgba(0, 0, 0, .18); transform: translateY(102%); transition: transform 220ms ease; }
  .toc-drawer.open { transform: translateY(0); }
  .toc-drawer-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
  .toc-drawer-header h2 { margin: 0; color: var(--detail-ink); font-size: 15px; }
  .toc-drawer-header button { display: inline-grid; width: 30px; height: 30px; place-items: center; color: var(--detail-muted); background: transparent; border: 0; cursor: pointer; }
  :global(.dark) .toc-drawer { --detail-surface: #141414; --detail-ink: #e5e5e5; --detail-muted: #aaa; --detail-line: #222; --detail-accent-soft: rgba(16, 185, 129, .08); }
  .article-navigation { gap: 16px; }
}
@media (max-width: 520px) {
  .article-page { width: calc(100% - 28px); }
  .article-hero h1 { font-size: 32px; }
  .article-meta { gap: 9px; }
  .article-body :deep(blockquote) { padding-left: 16px; font-size: 18px; }
  .article-actions { width: 100%; }
  .action-button { flex: 1; padding: 0 8px; }
  .article-navigation { grid-template-columns: 1fr; }
  .article-navigation > span { display: none; }
  .article-navigation-next, .article-navigation-next small { text-align: left; justify-content: flex-start; }
  .article-navigation-next strong { margin-left: 0; }
}
</style>
