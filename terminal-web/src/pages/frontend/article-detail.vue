<template>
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
      <Breadcrumb class="breadcrumb" label="面包屑导航" :items="articleBreadcrumbs" @navigate="navigateBreadcrumb" />

      <div class="article-content-grid">
        <aside class="article-action-rail fade-in" aria-label="文章操作">
          <ArticleActions class="article-action-rail-inner" v-bind="articleActionProps" v-on="articleActionEvents" />
        </aside>

        <article ref="articleRef" class="article-main fade-in">
          <header class="article-hero">
            <div class="article-kicker">
              <button v-if="article.categoryName" type="button" @click="goCategoryArticleListPage">
                {{ article.categoryName }}
              </button>
              <span v-else>文章</span>
            </div>

            <TextReveal
              as="h1"
              class="article-title-reveal"
              :text="article.title || ''"
              split="char"
              :delay="reducedMotion ? 0 : 0.6"
              :stagger="reducedMotion ? 0 : 0.02"
              :blur="5"
              y-offset="24%"
            />

            <div class="article-meta">
              <ArticleSourceInfo v-if="!isAboutArticle" :source-type="article.sourceType" />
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
                <CalendarDays :size="16" aria-hidden="true" />
                {{ formatArticleDate(article.createTime) }}
              </span>

              <span v-if="article.readTime" class="meta-divider" aria-hidden="true"></span>
              <span v-if="article.readTime" class="meta-item">
                <AgentIcon name="Clock3" :size="16" />
                {{ article.readTime }}阅读
              </span>

              <span v-if="article.readNum !== null && article.readNum !== undefined" class="meta-divider"
                    aria-hidden="true"></span>
              <span v-if="article.readNum !== null && article.readNum !== undefined" class="meta-item">
                <Eye :size="16" aria-hidden="true" />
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

          <ArticleSourceInfo v-if="!isAboutArticle" :source-type="article.sourceType"
                             :source-url="article.sourceUrl" details />

          <section v-if="article.summary" class="ai-summary" aria-label="AI 总结">
            <button
              class="ai-summary-header"
              type="button"
              :aria-expanded="summaryExpanded"
              aria-controls="articleAiSummary"
              @click="summaryExpanded = !summaryExpanded"
            >
              <span class="ai-summary-title">
                <span class="ai-summary-icon"><AgentIcon name="Sparkles" :size="16" /></span>
                <span>AI 总结</span>
              </span>
              <span class="ai-summary-toggle">
                {{ summaryExpanded ? '收起' : '展开' }}
                <AgentIcon :name="summaryExpanded ? 'ChevronUp' : 'ChevronDown'" :size="16" />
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

          <div
            ref="articleContentRef"
            class="article-body"
            :style="{ '--article-body-size': `${bodyFontSize}px` }"
          >
            <MdPreview
              :model-value="article.markdownContent || ''"
              :theme="isDark ? 'dark' : 'light'"
              preview-theme="default"
              @onHtmlChanged="handleMarkdownRendered"
            />
          </div>

          <footer class="article-footer">
            <div class="footer-tools">
              <div class="footer-tags">
                <span>继续探索：</span>
                <button
                  v-for="tag in article.tags"
                  :key="tag.id"
                  class="footer-tag"
                  type="button"
                  @click="goTagArticleListPage(tag.id, tag.name)"
                >
                  #{{ tag.name }}
                </button>
                <ButtonBase
                    type="button"
                    variant="ghost"
                    size="sm"
                    :aria-busy="randomLoading"
                    :disabled="randomLoading"
                    @click="goRandomArticle(route.params.articleId)"
                >
                    <Dices :size="16" aria-hidden="true" :class="{ 'motion-safe:animate-spin': randomLoading }" />
                    随机漫步
                </ButtonBase>
              </div>

              <ArticleActions class="article-actions" v-bind="articleActionProps" v-on="articleActionEvents"
                              hide-comment />
            </div>

            <div v-if="!isAboutArticle && (article.preArticle || article.nextArticle)" class="article-navigation">
              <button
                v-if="article.preArticle"
                class="article-navigation-item"
                type="button"
                @click="goArticlePage(article.preArticle.articleId)"
              >
                <small><AgentIcon name="ArrowLeft" :size="14" />上一篇</small>
                <strong>{{ article.preArticle.articleTitle }}</strong>
              </button>
              <span v-else></span>

              <button
                v-if="article.nextArticle"
                class="article-navigation-item article-navigation-next"
                type="button"
                @click="goArticlePage(article.nextArticle.articleId)"
              >
                <small>下一篇<AgentIcon name="ArrowRight" :size="14" /></small>
                <strong>{{ article.nextArticle.articleTitle }}</strong>
              </button>
            </div>
          </footer>

          <div ref="commentSectionRef" class="article-comment-anchor">
            <CommentSection
              :article-id="route.params.articleId"
              :target-comment-id="route.query.commentId"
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
              <div class="author-card-details">
                <div class="author-card-heading">
                  <strong>{{ displayAuthor }}</strong>
                  <span v-if="article.sourceType === 2" class="article-publisher text-xs">发布者</span>
                  <span class="creator-badge" aria-label="创作者身份">
                    <AgentIcon name="SquarePen" :size="12" />
                    创作者
                  </span>
                </div>
                <p
                  v-if="article.authorOccupation || (article.authorGender && article.authorGender !== '未知')"
                  class="author-card-profile"
                >
                  <span
                    v-if="article.authorGender === '男' || article.authorGender === '女'"
                    class="author-gender"
                    role="img"
                    :aria-label="article.authorGender"
                    :title="article.authorGender"
                  >
                    <span aria-hidden="true">{{ article.authorGender === '男' ? '♂' : '♀' }}</span>
                  </span>
                  <span
                    v-else-if="article.authorGender && article.authorGender !== '未知'"
                    class="author-gender-other"
                  >{{ article.authorGender }}</span>
                  <BriefcaseBusiness v-if="article.authorOccupation" :size="14" aria-hidden="true" />
                  <span v-if="article.authorOccupation">{{ article.authorOccupation }}</span>
                </p>
                <p>{{ article.authorRemark || (article.sourceType === 2 ? '文章发布者' : '文章作者') }}</p>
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
    <AgentIcon name="ListTodo" :size="19" />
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
        <AgentIcon name="X" :size="18" />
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
    <AgentIcon name="ArrowUp" :size="18" />
  </button>

  <nav
    v-if="!loading && !errorMessage"
    v-show="!commentFocused && !tocDrawerOpen"
    class="mobile-action-bar"
    aria-label="文章互动"
  >
    <ArticleActions v-bind="articleActionProps" v-on="articleActionEvents" />
  </nav>

  <component
    :is="articleEditor"
    v-if="articleEditor && canEditArticle"
    :key="`${route.params.articleId}:${editPermissionUserUuid}`"
    ref="articleEditorRef"
    :scope="articleEditorScope"
    beui
    @saved="handleArticleSaved"
  />

  <Footer class="article-site-footer" />
  <div v-if="!loading && !errorMessage" class="mobile-action-spacer" aria-hidden="true"></div>
</template>

<script setup>
import { computed, defineAsyncComponent, inject, nextTick, onBeforeUnmount, onMounted, ref, shallowRef, watch } from 'vue'
import { useDark } from '@vueuse/core'
import { AgentIcon, Breadcrumb, ButtonBase, TextReveal, useReducedMotion } from 'beui-vue'
import { useRoute, useRouter } from 'vue-router'
import { BriefcaseBusiness, CalendarDays, Dices, Eye } from 'lucide-vue-next'
import 'md-editor-v3/lib/style.css'
import Footer from '@/layouts/frontend/components/Footer.vue'
import ArticleActions from '@/components/article/ArticleActions.vue'
import CommentSection from '@/components/article/CommentSection.vue'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import { getArticleDetail } from '@/api/frontend/article'
import { updateArticleFavorite, updateArticleLike } from '@/api/frontend/interaction'
import { useRandomArticle } from '@/composables/useRandomArticle'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useBlogSettingsStore } from '@/stores/blogsettings'

const route = useRoute()
const router = useRouter()
const { randomLoading, goRandomArticle } = useRandomArticle()
const MdPreview = defineAsyncComponent(() => import('md-editor-v3').then(module => module.MdPreview))
const isDark = useDark()
const reducedMotion = useReducedMotion()
const showMessage = inject('showFrontendToast')
const requestOptions = { notifyError: showMessage }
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
const authorAvatarBroken = ref(false)
const summaryExpanded = ref(true)
const showBackToTop = ref(false)
const commentFocused = ref(false)
const articleEditor = shallowRef(null)
const articleEditorRef = ref(null)
const articleEditorLoading = ref(false)
const editPermissionUserUuid = ref(null)

let headingObserver = null
let requestSequence = 0

const displayAuthor = computed(() => article.value.author || '匿名作者')
const canEditArticle = computed(() => frontendUserStore.isLoggedIn && article.value.canEdit === true
    && editPermissionUserUuid.value === frontendUserStore.userInfo.uuid)
const articleEditorScope = computed(() => frontendUserStore.isAdmin ? 'admin' : 'creator')
const articleActionProps = computed(() => ({
  liked: liked.value,
  saved: saved.value,
  loading: interactionLoading.value,
  canEdit: canEditArticle.value,
  editLoading: articleEditorLoading.value,
  likeCount: Number(article.value.likeNum || 0),
  favoriteCount: Number(article.value.favoriteNum || 0),
  commentCount: Number(article.value.commentNum || 0),
  shareValue: getArticleShareText
}))
const articleActionEvents = {
  'like-click': event => guardInteractionClick(event, '点赞'),
  'copy-error': () => showMessage('复制失败', 'error'),
  like: toggleLike,
  favorite: toggleFavorite,
  comment: scrollToComments,
  edit: openArticleEditor
}
const categoryArticleRoute = computed(() => ({
  path: '/category/article/list',
  query: { id: article.value.categoryId, name: article.value.categoryName }
}))
const articleBreadcrumbs = computed(() => [
  { label: '首页', href: router.resolve('/').href, to: '/' },
  ...(article.value.categoryName ? [{
    label: article.value.categoryName,
    href: router.resolve(categoryArticleRoute.value).href,
    to: categoryArticleRoute.value
  }] : []),
  { label: article.value.title || '文章' }
])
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
  interactionLoading.value = false
  authorAvatarBroken.value = false
  summaryExpanded.value = true
  showBackToTop.value = false
  commentFocused.value = false
  disconnectHeadingObserver()
}

/**
 * 加载文章正文，管理预览或编辑保存后的刷新不计入阅读量。
 */
async function refreshArticleDetail(articleId, preview = route.query.preview === '1') {
  const currentSequence = ++requestSequence
  const userUuid = frontendUserStore.userInfo.uuid
  resetArticleState()
  loading.value = true
  errorMessage.value = ''

  try {
    const res = await getArticleDetail(articleId, true, preview, requestOptions)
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
    editPermissionUserUuid.value = userUuid
    if (article.value.title) document.title = `${article.value.title} - 终端旁的碎语`
    saved.value = Boolean(res.data.isFavorited)
    liked.value = Boolean(res.data.isLiked)
    loading.value = false
    await nextTick()

    if (currentSequence !== requestSequence) return
    updateReadingProgress()
  } catch (error) {
    if (currentSequence !== requestSequence) return
    errorMessage.value = error?.message || '文章加载失败，请稍后重试'
  } finally {
    if (currentSequence === requestSequence) loading.value = false
  }
}

/**
 * 首次点击时加载共享编辑器，路由或登录账号已变化时放弃弹出。
 */
async function openArticleEditor() {
  if (!canEditArticle.value || articleEditorLoading.value) return

  const articleId = route.params.articleId
  const currentArticle = article.value
  const userUuid = frontendUserStore.userInfo.uuid
  articleEditorLoading.value = true
  try {
    if (!articleEditor.value) {
      const { default: editor } = await import('@/components/ArticleEditorDialog.vue')
      articleEditor.value = editor
      await nextTick()
    }
    if (!canEditArticle.value || article.value !== currentArticle || route.params.articleId !== articleId
        || frontendUserStore.userInfo.uuid !== userUuid) return
    await articleEditorRef.value?.openEdit(articleId)
  } catch {
    // 文章请求失败时由拦截器提示，组件加载失败时在当前页提示。
    if (!articleEditor.value) showMessage('编辑器加载失败，请重试', 'error')
  } finally {
    articleEditorLoading.value = false
  }
}

/**
 * 保存后按管理预览重新读取正文，转为草稿时同步预览路由。
 */
function handleArticleSaved(status) {
  if (status === 0 && route.query.preview !== '1') {
    return router.replace({ path: route.path, query: { ...route.query, preview: '1' } })
  }
  return refreshArticleDetail(route.params.articleId, true)
}

/**
 * Markdown 预览完成后重建文章目录和阅读进度。
 */
async function handleMarkdownRendered() {
  await nextTick()
  enhanceArticleContent()
  updateReadingProgress()
}

/**
 * 从预览结果提取标题，供侧栏目录和滚动定位使用。
 */
function enhanceArticleContent() {
  const container = articleContentRef.value
  if (!container) return

  const headings = [...container.querySelectorAll('h2, h3')]

  tocItems.value = headings.map((heading, index) => {
    const text = heading.textContent.trim()
    const level = Number(heading.tagName.substring(1))
    const id = heading.id || `article-section-${index + 1}`
    if (!heading.id) heading.id = id

    return { id, level, text }
  })

  activeHeadingId.value = tocItems.value[0]?.id || ''
  initHeadingObserver(headings)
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

/**
 * 点击分享时生成包含文章标题和当前地址的分享文案。
 */
function getArticleShareText() {
  return `终端碎语-${article.value.title || '文章'} 链接:${window.location.href}`
}

function requireLogin(action) {
  if (frontendUserStore.isLoggedIn) return false
  window.dispatchEvent(new CustomEvent('open-login-dialog', { detail: { action } }))
  return true
}

/**
 * 游客点击互动组件时打开登录弹窗，等待登录后再执行互动。
 */
function guardInteractionClick(event, action) {
  if (requireLogin(action)) event.preventDefault()
}

async function toggleLike() {
  if (requireLogin('点赞') || interactionLoading.value) return
  const sequence = requestSequence
  interactionLoading.value = true
  try {
    const res = await updateArticleLike(Number(route.params.articleId), !liked.value, requestOptions)
    if (sequence !== requestSequence || !res?.success || !res.data) return
    liked.value = Boolean(res.data.active)
    article.value.likeNum = res.data.count
  } catch {
    // 请求失败提示已由拦截器处理。
  } finally {
    if (sequence === requestSequence) interactionLoading.value = false
  }
}

async function toggleFavorite() {
  if (requireLogin('收藏') || interactionLoading.value) return
  const sequence = requestSequence
  interactionLoading.value = true
  try {
    const res = await updateArticleFavorite(Number(route.params.articleId), !saved.value, requestOptions)
    if (sequence !== requestSequence || !res?.success || !res.data) return
    saved.value = Boolean(res.data.active)
    article.value.favoriteNum = res.data.count
  } catch {
    // 请求失败提示已由拦截器处理。
  } finally {
    if (sequence === requestSequence) interactionLoading.value = false
  }
}

function changeCommentCount(delta) {
  article.value.commentNum = Math.max(0, Number(article.value.commentNum || 0) + delta)
}

/**
 * 登录状态变化后原位同步互动和编辑权限，保留当前阅读位置。
 */
async function handleAuthChanged() {
  const articleId = route.params.articleId
  if (!articleId) return
  if (loading.value || errorMessage.value) return refreshArticleDetail(articleId)

  const sequence = ++requestSequence
  const userUuid = frontendUserStore.userInfo.uuid
  interactionLoading.value = true
  try {
    const res = await getArticleDetail(articleId, true, route.query.preview === '1', requestOptions)
    if (sequence !== requestSequence || !res?.success || !res.data) return

    liked.value = Boolean(res.data.isLiked)
    saved.value = Boolean(res.data.isFavorited)
    article.value.likeNum = res.data.likeNum
    article.value.favoriteNum = res.data.favoriteNum
    article.value.canEdit = res.data.canEdit
    editPermissionUserUuid.value = userUuid
  } catch {
    // 请求失败提示已由拦截器处理。
  } finally {
    if (sequence === requestSequence) interactionLoading.value = false
  }
}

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
  router.push(categoryArticleRoute.value)
}

/**
 * 普通点击使用站内导航，组合键点击沿用链接自身的打开方式。
 */
function navigateBreadcrumb(item, _, event) {
  if (!item.to || event.defaultPrevented || event.metaKey || event.ctrlKey
    || event.shiftKey || event.altKey || event.button !== 0) return
  event.preventDefault()
  router.push(item.to)
}

function goTagArticleListPage(id, name) {
  router.push({ path: '/tag/article/list', query: { id, name } })
}

function goArticlePage(articleId) {
  router.push(`/article/${articleId}`)
}

watch(() => [route.params.articleId, route.query.preview], ([articleId, preview], [previousArticleId, previousPreview]) => {
  if (articleId && (articleId !== previousArticleId || preview !== previousPreview)) refreshArticleDetail(articleId)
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
})

refreshArticleDetail(route.params.articleId)
</script>

<style scoped>
:global(:root body:has(.article-page)) {
  background-color: var(--beui-background);
}

.article-page {
  --article-action-rail-width: 64px;
  --article-column-gap: 44px;
  width: min(1248px, calc(100% - 48px));
  min-height: calc(100vh - 150px);
  margin: 0 auto;
  padding: 28px 0 92px;
  color: var(--beui-foreground);
}


.article-state {
  display: flex;
  min-height: 55vh;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--beui-muted-foreground);
  font-size: 14px;
}

.article-state-spinner {
  width: 22px;
  height: 22px;
  border: 2px solid var(--beui-border-strong);
  border-top-color: var(--beui-accent-text);
  border-radius: 50%;
  animation: article-spin 700ms linear infinite;
}

.article-state-error {
  flex-direction: column;
}

.article-state-error button {
  padding: 7px 12px;
  color: var(--beui-accent-text);
  background: var(--beui-accent-soft);
  border: 1px solid var(--beui-border-strong);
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
  margin-left: calc(var(--article-action-rail-width) + var(--article-column-gap));
  margin-bottom: 34px;
  color: var(--beui-muted-foreground);
  font-size: 12px;
}

.breadcrumb :deep(.be-crumb-list) {
  flex-wrap: nowrap;
  max-width: 100%;
  font-size: inherit;
}

.breadcrumb :deep(.be-crumb-item:last-child .be-crumb-page) {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 2rem;
}

.article-content-grid {
  display: grid;
  grid-template-columns: minmax(var(--article-action-rail-width), max-content) minmax(0, 840px) minmax(220px, 250px);
  gap: var(--article-column-gap);
  align-items: start;
}

.article-main {
  grid-column: 2;
  min-width: 0;
}

.article-action-rail {
  position: sticky;
  top: 96px;
  z-index: 10;
}

.article-action-rail-inner {
  display: grid;
  gap: 4px;
  padding: 6px;
  background: var(--beui-background);
  border: 1px solid var(--beui-border);
  border-radius: 7px;
}

.article-hero {
  margin-bottom: 12px;
}

.article-kicker {
  margin-bottom: 17px;
  color: var(--beui-accent-text);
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
  color: var(--beui-accent-text);
}

.article-hero .article-title-reveal {
  max-width: 780px;
  margin: 0 0 18px;
  color: var(--beui-foreground);
  overflow-wrap: anywhere;
  font-size: 38px;
  font-weight: 760;
  letter-spacing: 0;
  line-height: 1.14;
}

.article-title-reveal :deep(.word) {
  display: inline;
  white-space: normal;
}

.ai-summary {
  margin: 0 0 6px;
  padding: 14px 16px;
  background: var(--beui-card);
  border: 1px solid var(--beui-border-strong);
  border-radius: 8px;
}

.ai-summary-header {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 0;
  color: var(--beui-foreground);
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
  color: var(--beui-foreground);
  font-size: 12px;
  font-weight: 700;
}

.ai-summary-icon {
  display: grid;
  width: 26px;
  height: 26px;
  place-items: center;
  color: var(--beui-primary);
  background: var(--beui-background);
  border: 1px solid var(--beui-border-strong);
  border-radius: 50%;
}

.ai-summary-toggle {
  flex: none;
  gap: 4px;
  color: var(--beui-muted-foreground);
  font-size: 11px;
}

.ai-summary-header:hover .ai-summary-toggle {
  color: var(--beui-foreground);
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
  color: var(--beui-muted-foreground);
  font-size: 14px;
  line-height: 1.75;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 14px;
  color: var(--beui-muted-foreground);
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
  color: var(--beui-foreground);
  font-weight: 600;
}

.author-avatar,
.author-avatar-fallback {
  display: inline-grid;
  width: 28px;
  height: 28px;
  flex: none;
  place-items: center;
  color: var(--beui-primary-foreground);
  background: var(--beui-primary);
  border-radius: 50%;
  object-fit: cover;
  font-size: 11px;
  font-weight: 700;
}

.meta-divider {
  width: 1px;
  height: 14px;
  background: var(--beui-border-strong);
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
  color: var(--beui-accent-text);
  background: var(--beui-accent-soft);
  border: 0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 11px;
  font-weight: 600;
}

.article-tags button:hover {
  color: var(--beui-primary-foreground);
  background: var(--beui-primary);
}

.article-body {
  isolation: isolate;
  margin-top: 0;
  min-width: 0;
  padding: 10px 36px 10px;
  color: var(--beui-foreground);
  background: var(--beui-background);
  border: 1px solid var(--beui-border-strong);
  border-radius: 8px;
  box-shadow: var(--beui-article-shadow);
  overflow-wrap: anywhere;
}

.article-body :deep(.md-editor) {
  --md-bk-color: var(--beui-background);
  --md-color: var(--beui-foreground);
  --md-hover-color: var(--beui-foreground);
  --md-bk-color-outstand: var(--beui-card);
  --md-bk-hover-color: var(--beui-muted);
  --md-border-color: var(--beui-border-strong);
  --md-border-hover-color: var(--beui-muted-foreground);
  --md-border-active-color: var(--beui-accent-text);
  --md-modal-mask: var(--beui-modal-backdrop);
  --md-modal-shadow: var(--beui-overlay-shadow);
  --md-scrollbar-bg-color: var(--beui-background);
  --md-scrollbar-thumb-color: var(--beui-border-strong);
  --md-scrollbar-thumb-hover-color: var(--beui-muted-foreground);
  --md-scrollbar-thumb-active-color: var(--beui-muted-foreground);
}


.article-body :deep(.md-editor-preview) {
  color: var(--beui-foreground);
  font-size: var(--article-body-size, 16px);
  line-height: 1.95;
}

.article-body :deep(.md-editor-preview a) { color: var(--beui-accent-text); }
.article-body :deep(.md-editor-preview a:hover) { color: var(--beui-primary); }
.article-body :deep(.md-editor-preview blockquote) {
  color: var(--beui-muted-foreground);
  background: var(--beui-accent-soft);
  border-inline-start-color: var(--beui-accent);
}

.article-body :deep(.md-editor-preview :is(pre, code, .hljs)) {
  color: var(--beui-foreground);
  background: var(--beui-card);
}

/* 登录弹窗的半透明面板会透出正文里的吸顶工具栏。 */
:global(body:has(.frontend-auth-panel) .article-body .md-editor-code-head) {
  visibility: hidden;
}

.article-body :deep(.md-editor-preview :is(th, td, hr)) { border-color: var(--beui-border-strong); }
.article-body :deep(.md-editor-preview table:not(.terminal-image-gallery) :is(th, tbody tr:nth-child(even) td)) {
  background: var(--beui-card);
}

.article-body :deep(.terminal-image-gallery td:has(> img[src=''])) {
  border-color: var(--beui-border-strong) !important;
  background: var(--beui-card) !important;
}

.article-body :deep(.terminal-image-gallery td:has(> img[src=''])::before) {
  color: var(--beui-muted-foreground);
}

.article-body :deep(.md-editor-preview .hljs-comment) { color: var(--beui-muted-foreground); }
.article-body :deep(.md-editor-preview :is(.hljs-string, .hljs-regexp)) { color: var(--beui-success); }
.article-body :deep(.md-editor-preview :is(.hljs-number, .hljs-literal)) { color: var(--beui-warning-text); }
.article-body :deep(.md-editor-preview :is(.hljs-keyword, .hljs-title, .hljs-built_in, .hljs-attr)) {
  color: var(--beui-accent-text);
}

.article-body :deep(.md-editor-preview > :first-child:is(h1, h2, h3, h4, h5, h6)) {
  margin-top: 0;
}

.article-body :deep(.md-editor-preview h2),
.article-body :deep(.md-editor-preview h3) {
  scroll-margin-top: 100px;
}


.article-page :deep(.article-source-badge.is-original) { color: var(--beui-accent-text); }
.article-page :deep(.article-source-badge.is-reprint) { color: var(--beui-warning-text); }
.article-publisher, .article-site-footer :deep(.text-xs) { color: var(--beui-muted-foreground); }
.article-site-footer { border-color: var(--beui-border-strong); }
.article-site-footer :deep(a:hover) { color: var(--beui-accent-text); }

.article-footer {
  margin-top: 60px;
  padding-top: 22px;
  border-top: 1px solid var(--beui-border-strong);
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
  align-items: center;
  gap: 7px;
  color: var(--beui-muted-foreground);
  font-size: 12px;
}

.footer-tag {
  padding: 0;
  color: inherit;
  background: transparent;
  border: 0;
  cursor: pointer;
  font-size: inherit;
}

.footer-tag:hover {
  color: var(--beui-accent-text);
}

.article-actions {
  display: none;
  flex-wrap: wrap;
  gap: 10px;
}


.article-navigation {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 28px;
  margin-top: 36px;
  padding-top: 17px;
  border-top: 1px solid var(--beui-border-strong);
}

.article-navigation-item {
  min-width: 0;
  padding: 0;
  color: var(--beui-muted-foreground);
  background: transparent;
  border: 0;
  cursor: pointer;
  text-align: left;
}

.article-navigation-item small {
  display: flex;
  align-items: center;
  gap: 7px;
  color: var(--beui-muted-foreground);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0;
}

.article-navigation-item strong {
  display: block;
  max-width: 300px;
  margin-top: 5px;
  color: var(--beui-foreground);
  font-size: 12px;
  font-weight: 600;
  line-height: 1.45;
}

.article-navigation-item:hover small,
.article-navigation-item:hover strong {
  color: var(--beui-accent-text);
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
  scrollbar-color: var(--beui-border-strong) transparent;
  scrollbar-width: thin;
}

.article-sidebar-inner {
  display: grid;
  gap: 18px;
}

.side-card {
  padding: 18px;
  background: var(--beui-background);
  border: 1px solid var(--beui-border-strong);
  border-radius: 7px;
}

.side-card h2 {
  margin: 0 0 15px;
  color: var(--beui-foreground);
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
  color: var(--beui-primary);
  font-size: 26px;
  line-height: 1;
}

.reading-stat span {
  color: var(--beui-muted-foreground);
  font-size: 11px;
  text-align: right;
}

.local-progress {
  height: 4px;
  overflow: hidden;
  background: var(--beui-muted);
  border-radius: 4px;
}

.local-progress span {
  display: block;
  height: 100%;
  background: var(--beui-primary);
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
  color: var(--beui-muted-foreground);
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
  color: var(--beui-muted-foreground);
  background: var(--beui-muted);
  border: 0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 11px;
}

.type-buttons button:hover {
  color: var(--beui-accent-text);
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
  color: var(--beui-muted-foreground);
  border-left: 2px solid transparent;
  overflow-wrap: anywhere;
  font-size: 12px;
  line-height: 1.55;
  text-decoration: none;
  transition: color 160ms ease, border-color 160ms ease, background-color 160ms ease;
}

.article-toc a:hover,
.article-toc a.active {
  color: var(--beui-foreground);
  background: var(--beui-muted);
  border-left-color: var(--beui-border-strong);
}

.article-toc a.active {
  border-left-color: var(--beui-primary);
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
  color: var(--beui-primary-foreground);
  background: var(--beui-primary);
  border-radius: 50%;
  object-fit: cover;
  font-size: 13px;
  font-weight: 700;
}

.author-card-details {
  min-width: 0;
}

.author-card-heading {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.author-card strong {
  color: var(--beui-foreground);
  overflow-wrap: anywhere;
  font-size: 13px;
  line-height: 1.5;
}

.author-gender {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  color: var(--beui-accent-text);
  font-size: 14px;
}

.author-gender-other {
  color: var(--beui-muted-foreground);
  font-size: 11px;
}

.creator-badge {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 3px;
  padding: 1px 6px;
  color: var(--beui-muted-foreground);
  background: var(--beui-muted);
  border: 1px solid var(--beui-border);
  border-radius: 4px;
  font-size: 10px;
  font-weight: 600;
  line-height: 16px;
}

.author-card p {
  margin: 0;
  color: var(--beui-muted-foreground);
  overflow-wrap: anywhere;
  font-size: 11px;
  line-height: 1.5;
}

.author-card p.author-card-profile {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 8px;
  margin-bottom: 4px;
}

.author-card-profile > svg {
  flex: 0 0 auto;
  margin-top: 2px;
  font-size: 12px;
}

.author-card-profile span {
  min-width: 0;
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
  color: var(--beui-accent-text);
  background: var(--beui-background);
  border: 1px solid var(--beui-border-strong);
  border-radius: 6px;
  box-shadow: var(--beui-overlay-shadow);
  cursor: pointer;
  transition: color 160ms ease, background-color 160ms ease, border-color 160ms ease, transform 160ms ease;
}

.back-to-top-button:hover {
  color: var(--beui-primary-foreground);
  background: var(--beui-primary);
  border-color: var(--beui-primary);
  transform: translateY(-2px);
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

  .article-hero .article-title-reveal {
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
    position: fixed;
    inset: auto 0 0;
    z-index: 44;
    display: flex;
    min-height: calc(56px + env(safe-area-inset-bottom, 0px));
    align-items: center;
    padding: 5px 12px calc(5px + env(safe-area-inset-bottom, 0px));
    background: var(--beui-background);
    border-top: 1px solid var(--beui-border-strong);
    box-shadow: var(--beui-overlay-shadow);
  }

  .mobile-action-bar .article-action-buttons {
    display: flex;
    width: 100%;
    align-items: center;
    justify-content: safe center;
    gap: 12px;
    padding-inline: 4px;
    overflow-x: auto;
  }

  .mobile-action-spacer {
    display: block;
    height: calc(56px + env(safe-area-inset-bottom, 0px));
  }

  .article-hero .article-title-reveal {
    font-size: 38px;
  }

  .ai-summary {
    margin-bottom: 6px;
    padding: 13px 14px;
  }

  .article-body {
    padding: 24px 22px 8px;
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
    color: var(--beui-primary-foreground);
    background: var(--beui-primary);
    border: 0;
    border-radius: 6px;
    box-shadow: var(--beui-overlay-shadow);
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
    background: var(--beui-modal-backdrop);
  }

  .toc-drawer {
    position: fixed;
    inset: auto 0 0;
    z-index: 52;
    display: block;
    max-height: 72vh;
    padding: 20px 20px calc(26px + env(safe-area-inset-bottom, 0px));
    overflow: auto;
    color: var(--beui-foreground);
    background: var(--beui-background);
    border-top: 1px solid var(--beui-border-strong);
    box-shadow: var(--beui-overlay-shadow);
    transform: translateY(100%);
    transition: transform 180ms ease;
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
    color: var(--beui-foreground);
    font-size: 13px;
    font-weight: 700;
  }

  .toc-drawer-header button {
    display: grid;
    width: 32px;
    height: 32px;
    place-items: center;
    color: var(--beui-muted-foreground);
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

  .article-hero .article-title-reveal {
    margin-bottom: 14px;
    font-size: 34px;
  }

  .article-meta {
    gap: 10px;
  }

  .meta-divider {
    display: none;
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

  .article-navigation {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .article-navigation > span {
    display: none;
  }

  .article-navigation-next {
    padding-top: 14px;
    border-top: 1px solid var(--beui-border-strong);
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
  .article-main.fade-in {
    opacity: 1;
    transform: none;
    animation: none;
  }

  .local-progress span,
  .toc-drawer,
  .article-tags button,
  .ai-summary-content {
    transition-duration: 0.01ms;
  }
}
</style>
