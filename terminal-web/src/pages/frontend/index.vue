<template>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-[minmax(0,1fr)_17rem] gap-10">

      <!-- 左侧：文章列表 -->
      <div>
        <div v-if="activeWord" class="mb-2 text-sm text-gray-500 dark:text-gray-400">
          搜索结果 · {{ total }} 篇
        </div>
        <div v-for="article in articles" :key="article.id" class="fade-in">
          <a @click="goArticleDetailPage(article.id)" class="article-item home-article-item cursor-pointer"
             :class="{ 'has-cover': article.cover }">
            <div class="home-article-copy">
              <div class="article-title">
                <span class="home-article-title-text">{{ article.title }}</span>
              </div>
              <div v-if="article.summary" class="article-summary">{{ article.summary }}</div>
              <div class="article-meta">
                <ArticleSourceInfo :source-type="article.sourceType" />
                <!-- <span v-if="article.createTime" class="article-date">{{ formatDate(article.createTime) }}</span> -->
                <!-- <span v-if="article.createTime" class="dot"></span> -->
                <span v-if="article.author" class="inline-flex items-center gap-1">
                  <el-avatar :size="20" :src="article.authorAvatar" :alt="article.author + '的头像'">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  {{ article.author }}
                </span>
                <span v-if="article.author" class="dot"></span>
                <!-- <span v-for="tag in article.tags" :key="tag.id" class="mini-tag">{{ tag.name }}</span> -->
                <span v-if="article.category">{{ article.category.name }}</span>
                <span v-if="article.wordCount" class="dot"></span>
                <span v-if="article.wordCount">{{ article.wordCount }} 字</span>
                <span v-if="article.readNum" class="dot"></span>
                <span v-if="article.readNum" class="inline-flex items-center gap-0.5">
                  <el-icon><View /></el-icon>
                  {{ article.readNum }}
                </span>
                <span v-if="article.isTop" class="ml-2 px-2 py-0.5 text-xs bg-red-500 text-white rounded">置顶</span>
              </div>
            </div>
            <img v-if="article.cover" class="home-article-cover" :src="article.cover" :alt="article.title + '封面'" />
          </a>
        </div>

        <!-- 加载更多 -->
        <div v-if="loading" class="flex justify-center py-10">
          <div class="w-6 h-6 border-2 border-gray-300 border-t-accent rounded-full animate-spin"></div>
        </div>
        <div v-else-if="loadError" class="py-10 text-center text-sm text-gray-500 dark:text-gray-400">
          {{ loadError }}
          <button type="button" class="ml-2 text-emerald-700 hover:underline dark:text-emerald-400" @click="retryLoad">重试</button>
        </div>
        <div v-else-if="finished && !articles.length" class="py-12 text-center text-sm text-gray-400">
          {{ activeWord ? '未找到相关文章' : '暂无文章' }}
        </div>
        <div v-else-if="!finished" class="flex justify-center py-10">
          <button @click="getArticles(current + 1)" class="px-5 py-2 text-sm text-gray-400 border border-gray-200 dark:border-gray-800 rounded-lg hover:border-accent hover:text-accent transition-all duration-300">
            加载更多
          </button>
        </div>
        <div v-else-if="articles.length" class="flex justify-center py-10 text-sm text-gray-400">
          已经到底了~
        </div>
      </div>

      <!-- 右侧边栏 -->
      <aside class="space-y-6">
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
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User } from '@element-plus/icons-vue'
import { getArticlePageList } from '@/api/frontend/article'
import { getArticleSearchPageList } from '@/api/frontend/search'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from "@/layouts/frontend/components/CategoryListCard.vue"
import TagListCard from "@/layouts/frontend/components/TagListCard.vue"
import CopyrightCard from "@/layouts/frontend/components/CopyrightCard.vue"

const route = useRoute()
const router = useRouter()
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
 * 页面滚动接近底部时继续加载当前模式的下一页。
 */
function handleScroll() {
  if (loading.value || finished.value || loadError.value) return

  const scrollTop = document.documentElement.scrollTop || document.body.scrollTop
  const scrollHeight = document.documentElement.scrollHeight || document.body.scrollHeight
  const clientHeight = document.documentElement.clientHeight

  if (scrollTop + clientHeight >= scrollHeight - 200) {
    getArticles(current.value + 1)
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

/**
 * 从首页文章条目进入详情页。
 */
const goArticleDetailPage = (articleId) => {
  router.push('/article/' + articleId)
}
</script>

<style scoped>
.home-article-item.has-cover {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 132px;
  align-items: start;
  gap: 20px;
}
.home-article-copy { min-width: 0; }
.home-article-copy .article-title { align-items: flex-start; }
.home-article-title-text { min-width: 0; overflow-wrap: anywhere; }
.home-article-copy .article-summary { max-width: none; }
.home-article-copy .article-meta { flex-wrap: wrap; gap: 6px 12px; }
.home-article-cover {
  width: 152px;
  height: 90px;
  border-radius: 5px;
  background: #f1f5f9;
  object-fit: contain;
}
:global(.dark .home-article-cover) { background: #202822; }

@media (max-width: 640px) {
  .home-article-item.has-cover { grid-template-columns: minmax(0, 1fr) 96px; gap: 12px; }
  .home-article-cover { width: 96px; height: 72px; }
}
</style>
