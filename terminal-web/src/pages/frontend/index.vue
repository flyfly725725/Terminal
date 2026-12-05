<template>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-[minmax(0,1fr)_17rem] gap-10">

      <!-- 左侧：文章列表 -->
      <div>
        <div v-if="activeWord" class="article-stream-caption mb-2 text-sm">
          搜索结果 · {{ total }} 篇
        </div>
        <!-- 分页由页面滚动驱动，文章位置和入场动效由 BeUI 管理。 -->
        <InfiniteMasonry
          v-show="articles.length > 0"
          class="home-article-stream"
          aria-label="文章列表"
          :items="articles"
          :get-item-key="article => article.id"
          :estimate-size="estimateArticleHeight"
          :max-columns="1"
          :gap="8"
          :has-more="false"
          :on-load-more="loadNextPage"
        >
          <template #default="{ item: article }">
            <TiltCard :max="3" :glare="false" class-name="home-article-tilt">
              <RouterLink
                :to="'/article/' + article.id"
                class="card home-article-item"
                :class="{ 'has-cover': article.cover }"
              >
                <span v-if="article.isTop" class="home-article-pinned-dot" title="置顶文章" aria-label="置顶文章"></span>
                <div class="home-article-copy">
                  <div class="article-title">
                    <span class="home-article-title-text">{{ article.title }}</span>
                  </div>
                  <div v-if="article.summary" class="article-summary">{{ article.summary }}</div>
                  <div class="article-meta">
                    <!-- <span v-if="article.createTime" class="article-date">{{ formatDate(article.createTime) }}</span> -->
                    <!-- <span v-if="article.createTime" class="dot"></span> -->
                    <span v-if="article.author" class="inline-flex items-center gap-1">
                      <span class="home-author-avatar">
                        <img v-if="article.authorAvatar && !article.avatarFailed"
                             :src="article.authorAvatar" :alt="article.author + '的头像'"
                             @error="article.avatarFailed = true" />
                        <UserRound v-else :size="12" aria-hidden="true" />
                      </span>
                      {{ article.author }}
                    </span>
                    <span v-if="article.author" class="dot"></span>
                    <!-- <span v-for="tag in article.tags" :key="tag.id" class="mini-tag">{{ tag.name }}</span> -->
                    <span v-if="article.category">{{ article.category.name }}</span>
                    <span v-if="article.wordCount" class="dot"></span>
                    <span v-if="article.wordCount">{{ article.wordCount }} 字</span>
                    <span v-if="article.readNum" class="dot"></span>
                    <span v-if="article.readNum" class="inline-flex items-center gap-1">
                      <Eye :size="13" aria-hidden="true" />
                      {{ article.readNum }}
                    </span>
                  </div>
                </div>
                <img v-if="article.cover" class="home-article-cover" :src="article.cover" :alt="article.title + '封面'" />
              </RouterLink>
            </TiltCard>
          </template>
        </InfiniteMasonry>

        <!-- 加载更多 -->
        <div v-if="loading" class="flex justify-center py-10">
          <Loader
            variant="comet"
            :size="24"
            :label="activeWord ? '正在搜索文章' : '正在加载文章'"
            class="article-stream-loader"
          />
        </div>
        <div v-else-if="loadError" class="article-stream-caption py-10 text-center text-sm">
          {{ loadError }}
          <button type="button" class="article-stream-retry ml-2 hover:underline" @click="retryLoad">重试</button>
        </div>
        <div v-else-if="finished && !articles.length" class="article-stream-caption py-12 text-center text-sm">
          {{ activeWord ? '未找到相关文章' : '暂无文章' }}
        </div>
        <div v-else-if="!finished" class="flex justify-center py-10">
          <button type="button" class="article-stream-more rounded-lg border px-5 py-2 text-sm transition-colors"
                  @click="loadNextPage">
            加载更多
          </button>
        </div>
        <div v-else-if="articles.length" class="article-stream-caption flex justify-center py-10 text-sm">
          已经到底了~
        </div>
      </div>

      <!-- 右侧边栏 -->
      <aside class="grid min-w-0 content-start gap-4" aria-label="站点信息">
        <!-- 博主信息 -->
        <UserInfoCard></UserInfoCard>
        <!-- 分类 -->
        <CategoryListCard></CategoryListCard>
        <!-- 标签 -->
        <TagListCard></TagListCard>
        <!-- 版权备案 -->
        <CopyrightCard></CopyrightCard>
      </aside>
    </div>
  </main>

  <!-- 返回顶部 -->
  <ScrollToTopButton></ScrollToTopButton>
</template>

<script setup>
import ScrollToTopButton from '@/layouts/frontend/components/ScrollToTopButton.vue'
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Eye, UserRound } from 'lucide-vue-next'
import { InfiniteMasonry, Loader, TiltCard } from 'beui-vue'
import { getArticlePageList } from '@/api/frontend/article'
import { getArticleSearchPageList } from '@/api/frontend/search'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from "@/layouts/frontend/components/CategoryListCard.vue"
import TagListCard from "@/layouts/frontend/components/TagListCard.vue"
import CopyrightCard from "@/layouts/frontend/components/CopyrightCard.vue"

const route = useRoute()
const activeWord = computed(() => typeof route.query.q === 'string' ? route.query.q.trim() : '')

// 加载状态
const loading = ref(false)
const finished = ref(false)
const loadError = ref('')
let listRequestId = 0

// 文章集合
const articles = ref([])
// 当前页码
const current = ref(1)
// 总文章数
const total = ref(0)
// 总共多少页
const pages = ref(0)

/**
 * 将文章日期统一展示为年、月、日。
 */
function formatDate(dateStr) {
  if (!dateStr) return ''
  const parts = String(dateStr).slice(0, 10).split(/[-/]/)
  if (parts.length >= 3) {
    const year = parts[0]
    const month = parts[1].padStart(2, '0')
    const day = parts[2].padStart(2, '0')
    return `${year} / ${month} / ${day}`
  }
  return dateStr
}

/**
 * 按当前搜索词读取文章页，并忽略切换关键词后的过期响应。
 */
async function getArticles(currentNo, reset = false) {
  if (currentNo < 1 || (!reset && (loading.value || finished.value))) return
  const requestId = ++listRequestId
  const word = activeWord.value
  if (reset) {
    articles.value = []
    current.value = 1
    pages.value = 0
    total.value = 0
    finished.value = false
  }
  loading.value = true
  loadError.value = ''
  try {
    const res = word
      ? await getArticleSearchPageList({ current: currentNo, size: 10, word })
      : await getArticlePageList({ current: currentNo, size: 10 })
    if (requestId !== listRequestId) return
    if (!res?.success) throw new Error('文章加载失败')
    const items = word ? (res.data || []).map(article => ({
      ...article,
      title: new DOMParser().parseFromString(article.title || '', 'text/html').body.textContent || '',
      createTime: article.createDate
    })) : (res.data || [])
    articles.value = currentNo === 1 ? items : [...articles.value, ...items]
    current.value = res.current || currentNo
    total.value = res.total || 0
    pages.value = res.pages || 0
    finished.value = current.value >= pages.value || items.length === 0
  } catch {
    if (requestId === listRequestId) loadError.value = '文章加载失败'
  } finally {
    if (requestId === listRequestId) loading.value = false
  }
}

/**
 * 在当前列表位置重新请求失败的文章页。
 */
function retryLoad() {
  getArticles(articles.value.length ? current.value + 1 : 1, !articles.value.length)
}

watch(activeWord, word => {
  getArticles(1, true)
}, { immediate: true })

/**
 * 为文章测量前的排版预留与封面和文字高度接近的空间。
 */
function estimateArticleHeight(article) {
  return article.cover ? 132 : 114
}

/**
 * 合并滚动和按钮的翻页入口，保留加载失败后的手动重试。
 */
function loadNextPage() {
  if (loadError.value) return
  return getArticles(current.value + 1)
}

/**
 * 页面滚动接近底部时继续加载当前模式的下一页。
 */
function handleScroll() {
  if (loading.value || finished.value || loadError.value) return

  const scrollTop = document.documentElement.scrollTop || document.body.scrollTop
  const scrollHeight = document.documentElement.scrollHeight || document.body.scrollHeight
  const clientHeight = document.documentElement.clientHeight

  if (scrollTop + clientHeight >= scrollHeight - 200) {
    loadNextPage()
  }
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
  window.addEventListener('frontend-search-refresh', refreshSearch)
})

onUnmounted(() => {
  listRequestId++
  window.removeEventListener('scroll', handleScroll)
  window.removeEventListener('frontend-search-refresh', refreshSearch)
})

/**
 * 再次提交当前搜索词时重新读取首页文章列表。
 */
function refreshSearch() {
  getArticles(1, true)
}
</script>

<style scoped>
.article-stream-caption, .article-stream-more { color: var(--beui-muted-foreground); }
.article-stream-loader, .article-stream-retry { color: var(--beui-primary); }
.article-stream-more { border-color: var(--beui-border); }
.article-stream-more:is(:hover, :focus-visible) {
  border-color: var(--beui-border-strong);
  color: var(--beui-primary);
}
.home-article-stream.be-masonry {
  padding: 0;
  border: 0;
  border-radius: 0;
  background: transparent;
  overflow: visible;
  contain: none;
  scrollbar-gutter: auto;
}
.home-article-stream :deep(.be-masonry-item),
.home-article-stream :deep(.masonry-reveal) {
  will-change: auto;
}
.home-article-stream :deep(.home-article-tilt) {
  overflow: visible;
  will-change: auto;
}
@media (hover: none), (pointer: coarse), (prefers-reduced-motion: reduce) {
  .home-article-stream :deep(.home-article-tilt) {
    transform: none !important;
  }
}
.home-article-item.card {
  position: relative;
  display: block;
  min-width: 0;
  overflow: hidden;
  padding: clamp(14px, 3vw, 20px);
  border-color: var(--beui-border-strong);
  background: var(--beui-article-background);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.home-article-item:focus-visible {
  outline: 2px solid var(--beui-foreground);
  outline-offset: 2px;
}
@media (hover: hover) and (pointer: fine) {
  .home-article-item.card:hover {
    border-color: color-mix(in srgb, var(--beui-accent) 48%, var(--beui-border-strong));
  }
}
@media (prefers-reduced-motion: reduce) {
  .home-article-item.card {
    transition: none;
  }
}
.home-article-item.card.has-cover {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 132px;
  align-items: start;
  gap: 20px;
}
.home-article-copy { min-width: 0; }
.home-article-copy .article-title { align-items: flex-start; color: var(--beui-foreground); }
.home-article-title-text { min-width: 0; overflow-wrap: anywhere; }
.home-article-copy .article-summary { max-width: none; color: var(--beui-muted-foreground); }
.home-article-copy .article-meta { flex-wrap: wrap; gap: 6px 12px; color: var(--beui-muted-foreground); }
.home-author-avatar {
  display: inline-flex;
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 50%;
  background: var(--beui-muted);
  color: var(--beui-muted-foreground);
}
.home-author-avatar img { width: 100%; height: 100%; object-fit: cover; }
.home-article-copy .article-meta .dot { background: var(--beui-border-strong); }
.home-article-pinned-dot {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 1;
  width: 8px;
  height: 8px;
  border-radius: 9999px;
  background: var(--beui-destructive);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--beui-destructive) 18%, transparent);
  pointer-events: none;
}
.home-article-cover {
  width: 100%;
  height: 90px;
  border-radius: 8px;
  background: var(--beui-article-cover);
  object-fit: contain;
}

@media (max-width: 640px) {
  .home-article-item.card.has-cover { grid-template-columns: minmax(0, 1fr) 96px; gap: 12px; }
  .home-article-cover { height: 72px; }
  .home-article-pinned-dot { top: 8px; right: 8px; width: 7px; height: 7px; }
}
</style>
