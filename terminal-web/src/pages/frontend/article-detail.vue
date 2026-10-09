<template>
  <Header />

  <div class="article-reading-progress" aria-hidden="true">
    <span :style="{ width: `${readingProgress}%` }"></span>
  </div>

  <main class="article-page">
    <div v-if="loading" class="article-state" aria-busy="true">
      <span class="article-state-spinner"></span>
      <span>正在加载文章</span>
    </div>

    <div v-else-if="errorMessage" class="article-state article-state-error">
      <span>{{ errorMessage }}</span>
      <button type="button" @click="refreshArticleDetail(route.params.articleId)">重新加载</button>
    </div>

    <template v-else>
      <nav class="breadcrumb fade-in" aria-label="面包屑导航">
        <button type="button" @click="router.push('/')">首页</button>
        <span class="breadcrumb-separator">/</span>
        <button v-if="article.categoryName" type="button" @click="goCategoryArticleListPage">
          {{ article.categoryName }}
        </button>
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
              <span class="rail-action-icon"><el-icon><ThumbsUp /></el-icon></span>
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
            <button class="rail-action" type="button" aria-label="查看评论" title="查看评论" @click="scrollToComments">
              <span class="rail-action-icon"><el-icon><MessageCircle /></el-icon></span>
              <span class="rail-action-label">{{ formatNumber(article.commentNum || 0) }}</span>
            </button>
            <button
              class="rail-action"
              type="button"
              aria-label="分享文章"
              title="复制分享内容"
              @click="shareArticle"
            >
              <span class="rail-action-icon"><el-icon><Share /></el-icon></span>
              <span class="rail-action-label">{{ shareLabel }}</span>
            </button>
          </div>
        </aside>

        <article ref="articleRef" class="article-main fade-in">
          <header class="article-hero">
            <div class="article-kicker">
              <button v-if="article.categoryName" type="button" @click="goCategoryArticleListPage">
                {{ article.categoryName }}
              </button>
              <span v-else>文章</span>
            </div>

            <h2>{{ article.title }}</h2>

            <div class="article-meta">
              <!-- <span class="author-meta">
                <img
                  v-if="article.authorAvatar && !authorAvatarBroken"
                  :src="article.authorAvatar"
                  :alt="`${displayAuthor}的头像`"
                  class="author-avatar"
                  @error="authorAvatarBroken = true"
                >
                <span v-else class="author-avatar-fallback">{{ authorInitial }}</span>
                <span>{{ displayAuthor }}</span>
              </span> -->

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

              <span v-if="article.readNum !== null && article.readNum !== undefined" class="meta-divider"
                    aria-hidden="true"></span>
              <span v-if="article.readNum !== null && article.readNum !== undefined" class="meta-item">
                <el-icon><View /></el-icon>
                {{ formatNumber(article.readNum) }} 次阅读
              </span>
            </div>

            <!-- 标签 -->
            <!-- <ul v-if="article.tags && article.tags.length" class="article-tags" aria-label="文章标签">
              <li v-for="tag in article.tags" :key="tag.id">
                <button type="button" @click="goTagArticleListPage(tag.id, tag.name)"># {{ tag.name }}</button>
              </li>
            </ul> -->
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
            <div
              id="articleAiSummary"
              class="ai-summary-content"
              :class="{ collapsed: !summaryExpanded }"
            >
              <div><p>{{ article.summary }}</p></div>
            </div>
          </section>

          <div class="article-section-divider" aria-hidden="true"></div>

          <div
            ref="articleContentRef"
            class="article-body"
            :style="{ '--article-body-size': `${bodyFontSize}px` }"
            v-viewer
            v-html="article.content"
          ></div>

          <footer class="article-footer">
            <div class="footer-tools">
              <div v-if="article.tags && article.tags.length" class="footer-tags">
                <span>继续探索：</span>
                <button
                  v-for="tag in article.tags"
                  :key="tag.id"
                  type="button"
                  @click="goTagArticleListPage(tag.id, tag.name)"
                >
                  #{{ tag.name }}
                </button>
              </div>

              <div class="article-actions">
                <button class="action-button" :class="{ active: liked }" type="button" :disabled="interactionLoading" @click="toggleLike">
                  <el-icon><ThumbsUp /></el-icon>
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
              <button
                v-if="article.preArticle"
                class="article-navigation-item"
                type="button"
                @click="goArticlePage(article.preArticle.articleId)"
              >
                <small><el-icon><ArrowLeft /></el-icon>上一篇</small>
                <strong>{{ article.preArticle.articleTitle }}</strong>
              </button>
              <span v-else></span>

              <button
                v-if="article.nextArticle"
                class="article-navigation-item article-navigation-next"
                type="button"
                @click="goArticlePage(article.nextArticle.articleId)"
              >
                <small>下一篇<el-icon><ArrowRight /></el-icon></small>
                <strong>{{ article.nextArticle.articleTitle }}</strong>
              </button>
            </div>
          </footer>

          <div ref="commentSectionRef" class="article-comment-anchor">
            <CommentSection
              :article-id="route.params.articleId"
              :comment-count="Number(article.commentNum || 0)"
              @count-change="changeCommentCount"
              @focus-change="commentFocused = $event"
            />
          </div>
        </article>

        <aside class="article-sidebar fade-in" aria-label="文章辅助信息">
          <div class="article-sidebar-inner">
            <section class="side-card">
              <h2>阅读进度</h2>
              <div class="reading-stat">
                <strong>{{ readingProgress }}%</strong>
                <span>{{ remainingReadTime }}</span>
              </div>
              <div class="local-progress" aria-hidden="true">
                <span :style="{ width: `${readingProgress}%` }"></span>
              </div>
              <div class="type-tools">
                <span>文字大小</span>
                <div class="type-buttons">
                  <button type="button" aria-label="减小正文字号" title="减小正文字号" @click="decreaseFontSize">
                    A-
                  </button>
                  <button type="button" aria-label="增大正文字号" title="增大正文字号" @click="increaseFontSize">
                    A+
                  </button>
                </div>
              </div>
            </section>

            <section v-if="tocItems.length" class="side-card">
              <h2>文章目录</h2>
              <ol class="article-toc">
                <li v-for="item in tocItems" :key="item.id" :class="{ sub: item.level === 3 }">
                  <a
                    :href="`#${item.id}`"
                    :class="{ active: activeHeadingId === item.id }"
                    @click.prevent="scrollToHeading(item.id)"
                  >
                    {{ item.text }}
                  </a>
                </li>
              </ol>
            </section>

            <section class="side-card author-card">
              <img
                v-if="article.authorAvatar && !authorAvatarBroken"
                :src="article.authorAvatar"
                :alt="`${displayAuthor}的头像`"
                class="author-card-avatar"
                @error="authorAvatarBroken = true"
              >
              <span v-else class="author-card-avatar author-avatar-fallback">{{ authorInitial }}</span>
              <div>
                <div class="author-card-heading">
                  <strong>{{ displayAuthor }}</strong>
                  <span class="creator-badge" aria-label="创作者身份">
                    <el-icon aria-hidden="true"><EditPen /></el-icon>
                    创作者
                  </span>
                </div>
                <p>{{ article.authorRemark || '文章作者' }}</p>
              </div>
            </section>
          </div>
        </aside>
      </div>
    </template>
  </main>

  <button
    v-if="tocItems.length && !loading"
    v-show="!commentFocused"
    class="mobile-toc-trigger"
    type="button"
    :aria-expanded="tocDrawerOpen"
    aria-controls="mobileArticleToc"
    aria-label="文章目录"
    title="文章目录"
    @click="tocDrawerOpen = true"
  >
    <el-icon><List /></el-icon>
  </button>

  <div v-if="tocDrawerOpen" class="toc-drawer-backdrop" @click="tocDrawerOpen = false"></div>
  <section
    id="mobileArticleToc"
    class="toc-drawer"
    :class="{ open: tocDrawerOpen }"
    aria-label="移动端文章目录"
  >
    <div class="toc-drawer-header">
      <h2>文章目录</h2>
      <button type="button" aria-label="关闭文章目录" title="关闭" @click="tocDrawerOpen = false">
        <el-icon><Close /></el-icon>
      </button>
    </div>
    <ol class="article-toc">
      <li v-for="item in tocItems" :key="item.id" :class="{ sub: item.level === 3 }">
        <a
          :href="`#${item.id}`"
          :class="{ active: activeHeadingId === item.id }"
          @click.prevent="scrollToHeading(item.id)"
        >
          {{ item.text }}
        </a>
      </li>
    </ol>
  </section>

  <button
    v-show="showBackToTop && !loading && !commentFocused"
    class="back-to-top-button"
    :class="{ 'with-mobile-toc': tocItems.length }"
    type="button"
    aria-label="返回顶部"
    title="返回顶部"
    @click="scrollToTop"
  >
    <el-icon><ArrowUp /></el-icon>
  </button>

  <nav
    v-if="!loading && !errorMessage"
    v-show="!commentFocused && !tocDrawerOpen"
    class="mobile-action-bar"
    aria-label="文章互动"
  >
    <button type="button" :class="{ active: liked }" :disabled="interactionLoading"
            :aria-pressed="liked" :aria-label="liked ? '取消点赞' : '点赞'" @click="toggleLike">
      <ThumbsUp :size="20" :stroke-width="1.8" aria-hidden="true" />
      <span class="mobile-action-name">{{ liked ? '已点赞' : '点赞' }}</span>
      <span class="mobile-action-count">{{ formatNumber(article.likeNum || 0) }}</span>
    </button>
    <button type="button" class="favorite-action" :class="{ active: saved }" :disabled="interactionLoading"
            :aria-pressed="saved" :aria-label="saved ? '取消收藏' : '收藏'" @click="toggleFavorite">
      <el-icon><Star /></el-icon>
      <span class="mobile-action-name">{{ saved ? '已收藏' : '收藏' }}</span>
      <span class="mobile-action-count">{{ formatNumber(article.favoriteNum || 0) }}</span>
    </button>
    <button type="button" aria-label="查看评论" @click="scrollToComments">
      <MessageCircle :size="20" :stroke-width="1.8" aria-hidden="true" />
      <span class="mobile-action-name">评论</span>
      <span class="mobile-action-count">{{ formatNumber(article.commentNum || 0) }}</span>
    </button>
    <button type="button" aria-label="分享文章" @click="shareArticle">
      <el-icon><Share /></el-icon>
      <span class="mobile-action-name">{{ shareLabel === '链接已复制' ? '已复制' : shareLabel }}</span>
      <span class="mobile-action-count" aria-hidden="true">&nbsp;</span>
    </button>
  </nav>

  <Footer />
  <div v-if="!loading && !errorMessage" class="mobile-action-spacer" aria-hidden="true"></div>
</template>

<script setup>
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
  Share,
  Star,
  Timer,
  View,
} from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { MessageCircle, ThumbsUp } from 'lucide-vue-next'
import hljs from 'highlight.js/lib/common'
import 'highlight.js/styles/atom-one-dark.css'
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import CommentSection from '@/components/article/CommentSection.vue'
import { getArticleDetail } from '@/api/frontend/article'
import { updateArticleFavorite, updateArticleLike } from '@/api/frontend/interaction'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useBlogSettingsStore } from '@/stores/blogsettings'

const route = useRoute()
const router = useRouter()
const frontendUserStore = useFrontendUserStore()
const blogSettingsStore = useBlogSettingsStore()

const article = ref({})
const articleRef = ref(null)
const articleContentRef = ref(null)
const commentSectionRef = ref(null)
const loading = ref(true)
const errorMessage = ref('')
const readingProgress = ref(0)
const bodyFontSize = ref(16)
const tocItems = ref([])
const activeHeadingId = ref('')
const tocDrawerOpen = ref(false)
const saved = ref(false)
const liked = ref(false)
const interactionLoading = ref(false)
const shareLabel = ref('分享')
const authorAvatarBroken = ref(false)
const summaryExpanded = ref(true)
const showBackToTop = ref(false)
const commentFocused = ref(false)

let headingObserver = null
let requestSequence = 0
let shareTimer = null

const displayAuthor = computed(() => article.value.author || '匿名作者')
const isAboutArticle = computed(() => blogSettingsStore.blogSettings.aboutId != null
  && Number(route.params.articleId) === blogSettingsStore.blogSettings.aboutId)
const authorInitial = computed(() => displayAuthor.value.slice(0, 1).toUpperCase())
const remainingReadTime = computed(() => {
  if (readingProgress.value >= 100) return '已读完'

  const readTime = article.value.readTime || ''
  const minuteMatch = readTime.match(/(\d+)\s*分钟/)
  if (!minuteMatch) return readTime

  const minutes = Number(minuteMatch[1])
  const remainingMinutes = Math.max(1, Math.ceil(minutes * (100 - readingProgress.value) / 100))
  return `约 ${remainingMinutes} 分钟剩余`
})

function resetArticleState() {
  article.value = {}
  readingProgress.value = 0
  bodyFontSize.value = 16
  tocItems.value = []
  activeHeadingId.value = ''
  tocDrawerOpen.value = false
  saved.value = false
  liked.value = false
  shareLabel.value = '分享'
  authorAvatarBroken.value = false
  summaryExpanded.value = true
  showBackToTop.value = false
  commentFocused.value = false
  disconnectHeadingObserver()
}

async function refreshArticleDetail(articleId) {
  const currentSequence = ++requestSequence
  resetArticleState()
  loading.value = true
  errorMessage.value = ''

  try {
    const res = await getArticleDetail(articleId)
    if (currentSequence !== requestSequence) return

    if (!res?.success) {
      if (String(res?.errorCode) === '20010') {
        router.push({ name: 'NotFound' })
        return
      }
      throw new Error(res?.message || '文章加载失败')
    }

    if (!res.data) throw new Error('文章内容为空')

    article.value = res.data
    if (article.value.title) document.title = `${article.value.title} - 终端旁的碎语`
    saved.value = Boolean(res.data.isFavorited)
    liked.value = Boolean(res.data.isLiked)
    loading.value = false
    await nextTick()

    if (currentSequence !== requestSequence) return
    enhanceArticleContent()
    updateReadingProgress()
  } catch (error) {
    if (currentSequence !== requestSequence) return
    errorMessage.value = error?.message || '文章加载失败，请稍后重试'
  } finally {
    if (currentSequence === requestSequence) loading.value = false
  }
}

function enhanceArticleContent() {
  const container = articleContentRef.value
  if (!container) return

  const firstParagraph = container.querySelector('p')
  if (firstParagraph) firstParagraph.classList.add('article-lede')

  const headings = [...container.querySelectorAll('h2, h3')]
  let sectionNumber = 0

  tocItems.value = headings.map((heading, index) => {
    const text = heading.textContent.trim()
    const level = Number(heading.tagName.substring(1))
    const id = `article-section-${index + 1}`
    heading.id = id

    if (level === 2) {
      sectionNumber += 1
      const number = document.createElement('span')
      number.className = 'article-heading-number'
      number.setAttribute('aria-hidden', 'true')
      number.textContent = String(sectionNumber).padStart(2, '0')
      heading.prepend(number)
    }

    return { id, level, text }
  })

  activeHeadingId.value = tocItems.value[0]?.id || ''
  initHeadingObserver(headings)

  container.querySelectorAll('pre').forEach((preElement) => {
    const codeElement = preElement.querySelector('code')
    if (!codeElement || preElement.dataset.enhanced === 'true') return

    const languageClass = [...codeElement.classList].find(className => className.startsWith('language-'))
    const language = languageClass ? languageClass.replace('language-', '') : ''
    hljs.highlightElement(codeElement)

    if (language) {
      const languageTag = document.createElement('span')
      languageTag.className = 'code-language'
      languageTag.textContent = language
      preElement.append(languageTag)
    }

    const copyButton = document.createElement('button')
    copyButton.className = 'copy-code-button'
    copyButton.type = 'button'
    copyButton.title = '复制代码'
    copyButton.setAttribute('aria-label', '复制代码')
    copyButton.textContent = '复制'
    copyButton.addEventListener('click', async () => {
      try {
        await copyToClipboard(codeElement.textContent || '')
        copyButton.textContent = '已复制'
      } catch (error) {
        copyButton.textContent = '复制失败'
      }
      window.setTimeout(() => {
        copyButton.textContent = '复制'
      }, 1500)
    })
    preElement.append(copyButton)
    preElement.dataset.enhanced = 'true'
  })
}

function initHeadingObserver(headings) {
  disconnectHeadingObserver()
  if (!headings.length || !('IntersectionObserver' in window)) return

  headingObserver = new IntersectionObserver((entries) => {
    const visibleHeadings = entries
      .filter(entry => entry.isIntersecting)
      .sort((left, right) => left.boundingClientRect.top - right.boundingClientRect.top)

    if (visibleHeadings.length) activeHeadingId.value = visibleHeadings[0].target.id
  }, { rootMargin: '-16% 0px -68% 0px', threshold: 0 })

  headings.forEach(heading => headingObserver.observe(heading))
}

function disconnectHeadingObserver() {
  if (!headingObserver) return
  headingObserver.disconnect()
  headingObserver = null
}

function updateReadingProgress() {
  const element = articleRef.value
  if (!element) {
    showBackToTop.value = false
    return
  }

  const articleTop = element.getBoundingClientRect().top + window.scrollY
  const articleHeight = element.offsetHeight
  if (!articleHeight) return

  showBackToTop.value = articleHeight > window.innerHeight * 1.5 && window.scrollY > 500

  const viewportBottom = window.scrollY + window.innerHeight
  const current = (viewportBottom - articleTop) / articleHeight * 100
  readingProgress.value = Math.round(Math.min(100, Math.max(0, current)))
  updateActiveHeading()
}

function updateActiveHeading() {
  if (!tocItems.value.length) return

  let activeId = tocItems.value[0].id
  for (const item of tocItems.value) {
    const heading = document.getElementById(item.id)
    if (!heading || heading.getBoundingClientRect().top > 120) break
    activeId = item.id
  }
  activeHeadingId.value = activeId
}

function handleResize() {
  if (window.innerWidth > 820) tocDrawerOpen.value = false
  updateReadingProgress()
}

function scrollToHeading(id) {
  const heading = document.getElementById(id)
  if (!heading) return

  const top = heading.getBoundingClientRect().top + window.scrollY - 88
  window.scrollTo({ top, behavior: 'smooth' })
  tocDrawerOpen.value = false
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

/**
 * 平滑滚动到当前文章的评论区域，并通过锚点样式避开固定页头。
 */
function scrollToComments() {
  commentSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function decreaseFontSize() {
  bodyFontSize.value = Math.max(15, bodyFontSize.value - 1)
}

function increaseFontSize() {
  bodyFontSize.value = Math.min(20, bodyFontSize.value + 1)
}

async function copyToClipboard(text) {
  if (navigator.clipboard && window.isSecureContext) {
    await navigator.clipboard.writeText(text)
    return
  }

  const textarea = document.createElement('textarea')
  textarea.value = text
  textarea.style.position = 'fixed'
  textarea.style.opacity = '0'
  document.body.appendChild(textarea)
  textarea.select()
  const copied = document.execCommand('copy')
  document.body.removeChild(textarea)
  if (!copied) throw new Error('复制失败')
}

/**
 * 复制包含站点名称、文章标题和当前地址的完整分享文案。
 */
async function shareArticle() {
  if (shareTimer) window.clearTimeout(shareTimer)

  try {
    const shareText = `终端旁的碎语-${article.value.title || '文章'} 链接:${window.location.href}`
    await copyToClipboard(shareText)
    shareLabel.value = '链接已复制'
  } catch (error) {
    shareLabel.value = '复制失败'
  }

  shareTimer = window.setTimeout(() => {
    shareLabel.value = '分享'
  }, 1500)
}

function requireLogin(action) {
  if (frontendUserStore.isLoggedIn) return false
  window.dispatchEvent(new CustomEvent('open-login-dialog', { detail: { action } }))
  return true
}

async function toggleLike() {
  if (requireLogin('点赞') || interactionLoading.value) return
  interactionLoading.value = true
  try {
    const res = await updateArticleLike(Number(route.params.articleId), !liked.value)
    liked.value = Boolean(res.data.active)
    article.value.likeNum = res.data.count
  } finally { interactionLoading.value = false }
}

async function toggleFavorite() {
  if (requireLogin('收藏') || interactionLoading.value) return
  interactionLoading.value = true
  try {
    const res = await updateArticleFavorite(Number(route.params.articleId), !saved.value)
    saved.value = Boolean(res.data.active)
    article.value.favoriteNum = res.data.count
  } finally { interactionLoading.value = false }
}

function changeCommentCount(delta) {
  article.value.commentNum = Math.max(0, Number(article.value.commentNum || 0) + delta)
}

function handleAuthChanged() { refreshArticleDetail(route.params.articleId) }

function formatArticleDate(dateValue) {
  const match = String(dateValue).match(/^(\d{4})[-/](\d{1,2})[-/](\d{1,2})/)
  if (!match) return dateValue
  return `${match[1]} 年 ${match[2].padStart(2, '0')} 月 ${match[3].padStart(2, '0')} 日`
}

function formatNumber(value) {
  const number = Number(value)
  return Number.isFinite(number) ? number.toLocaleString('zh-CN') : value
}

function goCategoryArticleListPage() {
  router.push({
    path: '/category/article/list',
    query: { id: article.value.categoryId, name: article.value.categoryName },
  })
}

function goTagArticleListPage(id, name) {
  router.push({ path: '/tag/article/list', query: { id, name } })
}

function goArticlePage(articleId) {
  router.push(`/article/${articleId}`)
}

watch(() => route.params.articleId, (articleId, previousArticleId) => {
  if (articleId && articleId !== previousArticleId) refreshArticleDetail(articleId)
})

watch(tocDrawerOpen, (open) => {
  document.body.style.overflow = open && window.innerWidth <= 820 ? 'hidden' : ''
})

onMounted(() => {
  window.addEventListener('scroll', updateReadingProgress, { passive: true })
  window.addEventListener('resize', handleResize)
  window.addEventListener('frontend-auth-changed', handleAuthChanged)
  updateReadingProgress()
})

onBeforeUnmount(() => {
  requestSequence += 1
  window.removeEventListener('scroll', updateReadingProgress)
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('frontend-auth-changed', handleAuthChanged)
  document.body.style.overflow = ''
  disconnectHeadingObserver()
  if (shareTimer) window.clearTimeout(shareTimer)
})

refreshArticleDetail(route.params.articleId)
</script>

<style scoped>
.article-page {
  --detail-surface: #ffffff;
  --detail-surface-muted: #f5f5f5;
  --detail-ink: #1a1a1a;
  --detail-muted: #555555;
  --detail-subtle: #9ca3af;
  --detail-line: #f0f0f0;
  --detail-accent: #10b981;
  --detail-accent-deep: #047857;
  --detail-accent-soft: #f0fdf4;
  --detail-quote-line: #86efac;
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
  --detail-muted: #aaaaaa;
  --detail-subtle: #737373;
  --detail-line: #222222;
  --detail-accent-deep: #6ee7b7;
  --detail-accent-soft: rgba(16, 185, 129, 0.08);
  --detail-quote-line: #34d399;
  --detail-warm: #fbbf24;
}

.article-reading-progress {
  position: fixed;
  inset: 0 0 auto;
  z-index: 60;
  height: 3px;
  pointer-events: none;
}

.article-reading-progress span {
  display: block;
  height: 100%;
  background: #10b981;
  transition: width 80ms linear;
}

.article-state {
  display: flex;
  min-height: 55vh;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--detail-muted);
  font-size: 14px;
}

.article-state-spinner {
  width: 22px;
  height: 22px;
  border: 2px solid var(--detail-line);
  border-top-color: var(--detail-accent);
  border-radius: 50%;
  animation: article-spin 700ms linear infinite;
}

.article-state-error {
  flex-direction: column;
}

.article-state-error button {
  padding: 7px 12px;
  color: var(--detail-accent-deep);
  background: var(--detail-accent-soft);
  border: 1px solid var(--detail-line);
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
}

@keyframes article-spin {
  to { transform: rotate(360deg); }
}

.breadcrumb {
  display: flex;
  width: 840px;
  min-width: 0;
  align-items: center;
  gap: 10px;
  margin-left: 114px;
  margin-bottom: 34px;
  color: var(--detail-subtle);
  font-size: 12px;
}

.breadcrumb button {
  flex: none;
  padding: 0;
  color: inherit;
  background: transparent;
  border: 0;
  cursor: pointer;
}

.breadcrumb button:hover {
  color: var(--detail-accent);
}

.breadcrumb-separator {
  color: var(--detail-line);
}

.breadcrumb-current {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-content-grid {
  display: grid;
  grid-template-columns: 70px minmax(0, 840px) minmax(220px, 250px);
  gap: 44px;
  align-items: start;
}

.article-main {
  grid-column: 2;
  min-width: 0;
}

.article-action-rail {
  position: fixed;
  top: 96px;
  left: max(24px, calc((100vw - 1248px) / 2));
  z-index: 10;
  width: 70px;
}

.article-action-rail-inner {
  display: grid;
  gap: 4px;
  padding: 9px;
  background: var(--detail-surface);
  border: 1px solid var(--detail-line);
  border-radius: 7px;
}

.rail-action {
  display: grid;
  width: 50px;
  height: 64px;
  padding: 5px 0;
  place-items: center;
  align-content: center;
  gap: 4px;
  color: var(--detail-subtle);
  background: transparent;
  border: 0;
  border-radius: 5px;
  cursor: pointer;
  transition: color 160ms ease, background-color 160ms ease;
}

.rail-action:hover,
.rail-action.active {
  color: var(--detail-accent);
  background: var(--detail-accent-soft);
}

.rail-action:disabled {
  cursor: wait;
  opacity: 0.6;
}

.rail-action-icon {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  color: var(--detail-muted);
  background: var(--detail-surface-muted);
  border: 1px solid transparent;
  border-radius: 50%;
  font-size: 17px;
  transition: color 160ms ease, background-color 160ms ease, border-color 160ms ease;
}

.rail-action:hover .rail-action-icon {
  color: var(--detail-accent);
  border-color: var(--detail-accent);
}

.rail-action.active .rail-action-icon {
  color: #ffffff;
  background: var(--detail-accent);
  border-color: var(--detail-accent);
}

.rail-action-label {
  max-width: 50px;
  overflow: hidden;
  font-size: 10px;
  line-height: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-hero {
  margin-bottom: 12px;
}

.article-kicker {
  margin-bottom: 17px;
  color: var(--detail-accent);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0;
}

.article-kicker button {
  padding: 0;
  color: inherit;
  background: transparent;
  border: 0;
  cursor: pointer;
  font: inherit;
}

.article-kicker button:hover {
  color: var(--detail-accent-deep);
}

.article-hero h2 {
  max-width: 780px;
  margin: 0 0 18px;
  color: var(--detail-ink);
  overflow-wrap: anywhere;
  font-size: 38px;
  font-weight: 760;
  letter-spacing: 0;
  line-height: 1.14;
}

.ai-summary {
  margin: 0 0 6px;
  padding: 14px 16px;
  background: var(--detail-accent-soft);
  border: 1px solid var(--detail-line);
  border-left: 3px solid var(--detail-accent);
  border-radius: 0 7px 7px 0;
  box-shadow: 0 6px 18px rgba(16, 185, 129, 0.05);
}

.article-section-divider {
  height: 1px;
  margin-bottom: 8px;
  background: var(--detail-line);
}

.ai-summary-header {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 0;
  color: var(--detail-ink);
  background: transparent;
  border: 0;
  cursor: pointer;
  text-align: left;
}

.ai-summary-title,
.ai-summary-toggle {
  display: inline-flex;
  align-items: center;
}

.ai-summary-title {
  gap: 9px;
  color: var(--detail-accent-deep);
  font-size: 12px;
  font-weight: 700;
}

.ai-summary-icon {
  display: grid;
  width: 26px;
  height: 26px;
  place-items: center;
  color: var(--detail-accent);
  background: var(--detail-surface);
  border: 1px solid var(--detail-line);
  border-radius: 50%;
}

.ai-summary-toggle {
  flex: none;
  gap: 4px;
  color: var(--detail-subtle);
  font-size: 11px;
}

.ai-summary-header:hover .ai-summary-toggle {
  color: var(--detail-accent);
}

.ai-summary-content {
  display: grid;
  grid-template-rows: 1fr;
  opacity: 1;
  transition: grid-template-rows 180ms ease, opacity 160ms ease;
}

.ai-summary-content.collapsed {
  grid-template-rows: 0fr;
  opacity: 0;
}

.ai-summary-content > div {
  overflow: hidden;
}

.ai-summary-content p {
  margin: 10px 0 0;
  color: var(--detail-muted);
  font-size: 14px;
  line-height: 1.75;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 14px;
  color: var(--detail-muted);
  font-size: 12px;
}

.author-meta,
.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}

.author-meta {
  gap: 9px;
  color: var(--detail-ink);
  font-weight: 600;
}

.author-avatar,
.author-avatar-fallback {
  display: inline-grid;
  width: 28px;
  height: 28px;
  flex: none;
  place-items: center;
  color: #ffffff;
  background: var(--detail-accent);
  border-radius: 50%;
  object-fit: cover;
  font-size: 11px;
  font-weight: 700;
}

.meta-divider {
  width: 1px;
  height: 14px;
  background: var(--detail-line);
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin: 23px 0 0;
  padding: 0;
  list-style: none;
}

.article-tags button {
  padding: 5px 9px;
  color: var(--detail-accent-deep);
  background: var(--detail-accent-soft);
  border: 0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 11px;
  font-weight: 600;
}

.article-tags button:hover {
  color: #ffffff;
  background: var(--detail-accent);
}

.article-body {
  margin-top: 0;
  padding: 30px 36px 10px;
  color: var(--detail-ink);
  background: var(--detail-surface);
  border: 1px solid var(--detail-line);
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.025);
  overflow-wrap: anywhere;
  font-size: var(--article-body-size, 16px);
  line-height: 1.95;
}

:global(.dark) .article-body {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.16);
}

.article-body :deep(.article-lede) {
  margin-bottom: 22px;
  color: var(--detail-ink);
  font-size: calc(var(--article-body-size, 16px) + 3px);
  line-height: 1.85;
}

.article-body :deep(p) {
  margin: 0 0 25px;
  color: var(--detail-muted);
  font-size: inherit;
  line-height: inherit;
}

.article-body :deep(h2) {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin: 36px 0 14px;
  padding: 0;
  color: var(--detail-ink);
  border: 0;
  scroll-margin-top: 100px;
  font-size: 28px;
  font-weight: 730;
  letter-spacing: 0;
  line-height: 1.3;
}

.article-body :deep(.article-heading-number) {
  flex: none;
  color: var(--detail-accent);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 12px;
  font-weight: 650;
  letter-spacing: 0;
}

.article-body :deep(h3) {
  margin: 26px 0 10px;
  color: var(--detail-ink);
  scroll-margin-top: 100px;
  font-size: 19px;
  font-weight: 650;
  letter-spacing: 0;
  line-height: 1.45;
}

.article-body :deep(h4),
.article-body :deep(h5),
.article-body :deep(h6) {
  margin: 22px 0 9px;
  color: var(--detail-ink);
  font-weight: 650;
  letter-spacing: 0;
}

.article-body :deep(strong) {
  color: var(--detail-ink);
  font-weight: 700;
}

.article-body :deep(a) {
  color: var(--detail-accent);
  border: 0;
  text-decoration: underline;
  text-decoration-color: rgba(16, 185, 129, 0.35);
  text-underline-offset: 4px;
}

.article-body :deep(blockquote) {
  margin: 20px 0;
  padding: 12px 16px;
  color: var(--detail-muted);
  background: var(--detail-accent-soft);
  border-left: 3px solid var(--detail-quote-line);
  border-radius: 0 7px 7px 0;
  font-size: inherit;
  font-style: normal;
  font-weight: 400;
  line-height: inherit;
}

.article-body :deep(blockquote p) {
  margin: 0;
  color: inherit;
  font-size: inherit;
}

.article-body :deep(ul),
.article-body :deep(ol) {
  margin: 22px 0 26px;
  padding-left: 1.6em;
  color: var(--detail-muted);
}

.article-body :deep(ul) {
  list-style-type: disc;
}

.article-body :deep(ol) {
  list-style-type: decimal;
}

.article-body :deep(li) {
  margin: 6px 0;
  padding-left: 0.25em;
  color: inherit;
  font-size: inherit;
}

.article-body :deep(li::marker) {
  color: var(--detail-subtle);
}

.article-body :deep(li > p) {
  margin: 0;
  color: inherit;
}

.article-body :deep(li > p + p) {
  margin-top: 8px;
}

.article-body :deep(li > ul),
.article-body :deep(li > ol) {
  margin: 8px 0;
}

.article-body :deep(code:not(pre code)) {
  padding: 2px 6px;
  color: var(--detail-accent-deep);
  background: var(--detail-accent-soft);
  border-radius: 4px;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.86em;
}

.article-body :deep(pre) {
  position: relative;
  margin: 20px 0;
  padding: 38px 16px 16px;
  overflow: hidden;
  color: var(--detail-code-ink);
  background: var(--detail-code);
  border: 0;
  border-radius: 7px;
}

.article-body :deep(pre::before) {
  position: absolute;
  top: 13px;
  left: 16px;
  width: 8px;
  height: 8px;
  background: #e56b5d;
  border-radius: 50%;
  box-shadow: 16px 0 #edb95c, 32px 0 #6cc58a;
  content: '';
}

.article-body :deep(pre code) {
  display: block;
  padding: 0;
  overflow-x: auto;
  color: var(--detail-code-ink);
  background: transparent;
  border-radius: 0;
  font: 13px/1.75 ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
}

.article-body :deep(.code-language) {
  position: absolute;
  top: 13px;
  right: 70px;
  color: #8fa69d;
  font-size: 10px;
  letter-spacing: 0;
  text-transform: uppercase;
}

.article-body :deep(.copy-code-button) {
  position: absolute;
  top: 8px;
  right: 10px;
  min-width: 48px;
  height: 27px;
  padding: 0 8px;
  color: #8fa69d;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 4px;
  cursor: pointer;
  opacity: 0;
  font-size: 11px;
  transition: color 160ms ease, opacity 160ms ease, background-color 160ms ease;
}

.article-body :deep(pre:hover .copy-code-button),
.article-body :deep(.copy-code-button:focus-visible) {
  opacity: 1;
}

.article-body :deep(.copy-code-button:hover) {
  color: #d4d4d4;
  background: rgba(255, 255, 255, 0.1);
}

.article-body :deep(img) {
  display: block;
  max-width: 100%;
  height: auto;
  margin: 28px auto;
  border-radius: 8px;
}

.article-body :deep(table) {
  display: block;
  width: 100%;
  margin: 28px 0;
  overflow-x: auto;
  border-collapse: collapse;
}

.article-body :deep(th),
.article-body :deep(td) {
  min-width: 120px;
  padding: 10px 12px;
  color: var(--detail-muted);
  border: 1px solid var(--detail-line);
  text-align: left;
}

.article-body :deep(th) {
  color: var(--detail-ink);
  background: var(--detail-surface-muted);
  font-weight: 650;
}

.article-footer {
  margin-top: 60px;
  padding-top: 22px;
  border-top: 1px solid var(--detail-line);
}

.footer-tools {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.footer-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  color: var(--detail-muted);
  font-size: 12px;
}

.footer-tags button {
  padding: 0;
  color: inherit;
  background: transparent;
  border: 0;
  cursor: pointer;
  font-size: inherit;
}

.footer-tags button:hover {
  color: var(--detail-accent);
}

.article-actions {
  display: none;
  gap: 6px;
}

.action-button {
  display: inline-flex;
  min-height: 36px;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding: 0 12px;
  color: var(--detail-muted);
  background: transparent;
  border: 1px solid var(--detail-line);
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  transition: color 160ms ease, border-color 160ms ease, background-color 160ms ease;
}

.action-button:hover,
.action-button.active {
  color: var(--detail-accent);
  background: var(--detail-accent-soft);
  border-color: var(--detail-accent);
}

.article-navigation {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 28px;
  margin-top: 36px;
  padding-top: 17px;
  border-top: 1px solid var(--detail-line);
}

.article-navigation-item {
  min-width: 0;
  padding: 0;
  color: var(--detail-muted);
  background: transparent;
  border: 0;
  cursor: pointer;
  text-align: left;
}

.article-navigation-item small {
  display: flex;
  align-items: center;
  gap: 7px;
  color: var(--detail-subtle);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0;
}

.article-navigation-item strong {
  display: block;
  max-width: 300px;
  margin-top: 5px;
  color: var(--detail-ink);
  font-size: 12px;
  font-weight: 600;
  line-height: 1.45;
}

.article-navigation-item:hover small,
.article-navigation-item:hover strong {
  color: var(--detail-accent);
}

.article-navigation-next {
  text-align: right;
}

.article-navigation-next small {
  justify-content: flex-end;
}

.article-navigation-next strong {
  margin-left: auto;
}

.article-sidebar {
  position: fixed;
  top: 96px;
  right: max(24px, calc((100vw - 1248px) / 2));
  z-index: 10;
  grid-column: 3;
  width: 250px;
  max-height: calc(100vh - 120px);
  overflow-y: auto;
  scrollbar-color: var(--detail-line) transparent;
  scrollbar-width: thin;
}

.article-sidebar-inner {
  display: grid;
  gap: 18px;
}

.side-card {
  padding: 18px;
  background: var(--detail-surface);
  border: 1px solid var(--detail-line);
  border-radius: 7px;
}

.side-card h2 {
  margin: 0 0 15px;
  color: var(--detail-ink);
  font-size: 12px;
  font-weight: 750;
  letter-spacing: 0;
}

.reading-stat {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 11px;
}

.reading-stat strong {
  color: var(--detail-accent);
  font-size: 26px;
  line-height: 1;
}

.reading-stat span {
  color: var(--detail-subtle);
  font-size: 11px;
  text-align: right;
}

.local-progress {
  height: 4px;
  overflow: hidden;
  background: var(--detail-surface-muted);
  border-radius: 4px;
}

.local-progress span {
  display: block;
  height: 100%;
  background: var(--detail-accent);
  border-radius: inherit;
  transition: width 80ms linear;
}

.type-tools {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  margin-top: 14px;
}

.type-tools > span {
  color: var(--detail-subtle);
  font-size: 11px;
}

.type-buttons {
  display: flex;
  gap: 4px;
}

.type-buttons button {
  width: 31px;
  height: 27px;
  padding: 0;
  color: var(--detail-muted);
  background: var(--detail-surface-muted);
  border: 0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 11px;
}

.type-buttons button:hover {
  color: var(--detail-accent);
}

.article-toc {
  display: grid;
  gap: 2px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.article-toc a {
  display: block;
  padding: 6px 8px;
  color: var(--detail-muted);
  border-left: 2px solid transparent;
  overflow-wrap: anywhere;
  font-size: 12px;
  line-height: 1.55;
  text-decoration: none;
  transition: color 160ms ease, border-color 160ms ease, background-color 160ms ease;
}

.article-toc a:hover,
.article-toc a.active {
  color: var(--detail-accent);
  background: var(--detail-accent-soft);
  border-left-color: var(--detail-accent);
}

.article-toc li.sub a {
  padding-left: 24px;
  font-size: 11px;
}

.author-card {
  display: grid;
  grid-template-columns: 42px minmax(0, 1fr);
  gap: 11px;
  align-items: center;
}

.author-card-avatar {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  color: #ffffff;
  background: var(--detail-accent);
  border-radius: 50%;
  object-fit: cover;
  font-size: 13px;
  font-weight: 700;
}

.author-card-heading {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.author-card strong {
  color: var(--detail-ink);
  overflow-wrap: anywhere;
  font-size: 13px;
  line-height: 1.5;
}

.creator-badge {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 3px;
  padding: 1px 6px;
  color: var(--detail-accent-deep);
  background: var(--detail-accent-soft);
  border: 1px solid var(--detail-accent);
  border-radius: 4px;
  font-size: 10px;
  font-weight: 600;
  line-height: 16px;
}

.creator-badge .el-icon {
  font-size: 11px;
}

.author-card p {
  margin: 0;
  color: var(--detail-muted);
  overflow-wrap: anywhere;
  font-size: 11px;
  line-height: 1.5;
}

.article-comment-anchor {
  scroll-margin-top: 88px;
}

.mobile-action-bar,
.mobile-action-spacer {
  display: none;
}

.mobile-toc-trigger,
.toc-drawer,
.toc-drawer-backdrop {
  display: none;
}

.back-to-top-button {
  position: fixed;
  right: max(20px, calc((100vw - 1180px) / 2));
  bottom: 28px;
  z-index: 45;
  display: inline-grid;
  width: 42px;
  height: 42px;
  place-items: center;
  color: #047857;
  background: #ffffff;
  border: 1px solid #d1fae5;
  border-radius: 6px;
  box-shadow: 0 8px 22px rgba(16, 185, 129, 0.14);
  cursor: pointer;
  transition: color 160ms ease, background-color 160ms ease, border-color 160ms ease, transform 160ms ease;
}

.back-to-top-button:hover {
  color: #ffffff;
  background: #10b981;
  border-color: #10b981;
  transform: translateY(-2px);
}

:global(.dark) .back-to-top-button {
  color: #6ee7b7;
  background: #1a1a1a;
  border-color: #2a3b35;
  box-shadow: 0 8px 22px rgba(0, 0, 0, 0.28);
}

:global(.dark) .back-to-top-button:hover {
  color: #ffffff;
  background: #10b981;
  border-color: #10b981;
}

@media (max-width: 1300px) {
  .article-page {
    width: min(1180px, calc(100% - 48px));
  }

  .breadcrumb {
    width: auto;
    margin-left: 0;
  }

  .article-content-grid {
    grid-template-columns: minmax(0, 840px) minmax(220px, 250px);
    gap: 54px;
    justify-content: center;
  }

  .article-main {
    grid-column: 1;
  }

  .article-action-rail {
    display: none;
  }

  .article-actions {
    display: flex;
  }

  .article-sidebar {
    right: max(24px, calc((100vw - 1180px) / 2));
    grid-column: 2;
  }
}

@media (max-width: 1050px) {
  .article-content-grid {
    grid-template-columns: minmax(0, 1fr) 230px;
    gap: 40px;
  }

  .article-sidebar {
    right: 24px;
    width: 230px;
  }

  .article-hero h2 {
    font-size: 46px;
  }
}

@media (max-width: 820px) {
  .article-page {
    width: min(100% - 32px, 680px);
    padding-top: 22px;
    padding-bottom: 64px;
  }

  .breadcrumb {
    margin-bottom: 26px;
  }

  .article-content-grid {
    display: block;
  }

  .article-sidebar {
    display: none;
  }

  .article-actions {
    display: none;
  }

  .mobile-action-bar {
    --detail-surface: #ffffff;
    --detail-ink: #1a1a1a;
    --detail-muted: #555555;
    --detail-line: #e5e7eb;
    position: fixed;
    inset: auto 0 0;
    z-index: 44;
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    min-height: calc(72px + env(safe-area-inset-bottom, 0px));
    padding: 5px 12px calc(5px + env(safe-area-inset-bottom, 0px));
    color: var(--detail-ink);
    background: var(--detail-surface);
    border-top: 1px solid var(--detail-line);
    box-shadow: 0 -8px 24px rgba(15, 23, 42, 0.07);
  }

  :global(.dark) .mobile-action-bar {
    --detail-surface: #141414;
    --detail-ink: #e5e5e5;
    --detail-muted: #aaaaaa;
    --detail-line: #2a2a2a;
    box-shadow: 0 -8px 24px rgba(0, 0, 0, 0.28);
  }

  .mobile-action-bar button {
    display: grid;
    min-width: 0;
    min-height: 60px;
    grid-template-rows: 22px 17px 14px;
    align-content: center;
    justify-items: center;
    gap: 1px;
    padding: 3px 2px;
    color: var(--detail-muted);
    background: transparent;
    border: 0;
    border-radius: 6px;
    touch-action: manipulation;
  }

  .mobile-action-bar button.active {
    color: #047857;
    background: #f0fdf4;
  }

  .mobile-action-bar .favorite-action.active {
    color: #a16207;
    background: #fffbeb;
  }

  :global(.dark) .mobile-action-bar button.active {
    color: #6ee7b7;
    background: rgba(16, 185, 129, 0.12);
  }

  :global(.dark) .mobile-action-bar .favorite-action.active {
    color: #fbbf24;
    background: rgba(251, 191, 36, 0.12);
  }

  .mobile-action-bar button:disabled {
    opacity: 0.55;
  }

  .mobile-action-bar .el-icon {
    font-size: 20px;
  }

  .mobile-action-name,
  .mobile-action-count {
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .mobile-action-name {
    font-size: 12px;
    font-weight: 600;
    line-height: 17px;
  }

  .mobile-action-count {
    font-size: 11px;
    line-height: 14px;
  }

  .mobile-action-spacer {
    display: block;
    height: calc(72px + env(safe-area-inset-bottom, 0px));
  }

  .article-hero h2 {
    font-size: 38px;
  }

  .ai-summary {
    margin-bottom: 6px;
    padding: 13px 14px;
  }

  .article-body {
    padding: 24px 22px 8px;
    font-size: min(var(--article-body-size, 16px), 17px);
  }

  .article-body :deep(h2) {
    margin-top: 30px;
    font-size: 25px;
  }

  .mobile-toc-trigger {
    position: fixed;
    right: 16px;
    bottom: calc(84px + env(safe-area-inset-bottom, 0px));
    z-index: 45;
    display: inline-flex;
    width: 44px;
    height: 44px;
    align-items: center;
    justify-content: center;
    padding: 0;
    color: #ffffff;
    background: #10b981;
    border: 0;
    border-radius: 6px;
    box-shadow: 0 8px 20px rgba(16, 185, 129, 0.25);
    cursor: pointer;
    font-size: 20px;
  }

  .back-to-top-button {
    right: 16px;
    bottom: calc(84px + env(safe-area-inset-bottom, 0px));
    width: 44px;
    height: 44px;
  }

  .back-to-top-button.with-mobile-toc {
    bottom: calc(140px + env(safe-area-inset-bottom, 0px));
  }

  .toc-drawer-backdrop {
    position: fixed;
    inset: 0;
    z-index: 51;
    display: block;
    background: rgba(0, 0, 0, 0.36);
  }

  .toc-drawer {
    --detail-surface: #ffffff;
    --detail-ink: #1a1a1a;
    --detail-muted: #555555;
    --detail-line: #f0f0f0;
    --detail-accent: #10b981;
    --detail-accent-soft: #f0fdf4;
    position: fixed;
    inset: auto 0 0;
    z-index: 52;
    display: block;
    max-height: 72vh;
    padding: 20px 20px calc(26px + env(safe-area-inset-bottom, 0px));
    overflow: auto;
    color: var(--detail-ink, #1a1a1a);
    background: var(--detail-surface, #ffffff);
    border-top: 1px solid var(--detail-line, #f0f0f0);
    box-shadow: 0 -14px 35px rgba(22, 42, 36, 0.14);
    transform: translateY(100%);
    transition: transform 180ms ease;
  }

  :global(.dark) .toc-drawer {
    --detail-surface: #141414;
    --detail-ink: #e5e5e5;
    --detail-muted: #aaaaaa;
    --detail-line: #222222;
    --detail-accent: #10b981;
    --detail-accent-soft: rgba(16, 185, 129, 0.08);
  }

  .toc-drawer.open {
    transform: translateY(0);
  }

  .toc-drawer-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }

  .toc-drawer-header h2 {
    margin: 0;
    color: var(--detail-ink);
    font-size: 13px;
    font-weight: 700;
  }

  .toc-drawer-header button {
    display: grid;
    width: 32px;
    height: 32px;
    place-items: center;
    color: var(--detail-muted);
    background: transparent;
    border: 0;
    border-radius: 6px;
    cursor: pointer;
  }
}

@media (max-width: 520px) {
  .article-page {
    width: min(100% - 28px, 680px);
  }

  .breadcrumb {
    overflow: hidden;
    white-space: nowrap;
  }

  .article-hero h2 {
    margin-bottom: 14px;
    font-size: 34px;
  }

  .article-meta {
    gap: 10px;
  }

  .meta-divider {
    display: none;
  }

  .article-body :deep(blockquote) {
    padding: 10px 13px;
  }

  .article-body {
    padding: 20px 16px 6px;
    border-radius: 7px;
    box-shadow: none;
  }

  .footer-tools {
    align-items: flex-start;
    flex-direction: column;
  }

  .article-actions {
    width: 100%;
  }

  .action-button {
    flex: 1;
  }

  .article-navigation {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .article-navigation > span {
    display: none;
  }

  .article-navigation-next {
    padding-top: 14px;
    border-top: 1px solid var(--detail-line);
    text-align: left;
  }

  .article-navigation-next small {
    justify-content: flex-start;
  }

  .article-navigation-next strong {
    margin-left: 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  .article-reading-progress span,
  .local-progress span,
  .toc-drawer,
  .action-button,
  .rail-action,
  .article-tags button,
  .ai-summary-content {
    transition-duration: 0.01ms;
  }
}
</style>
