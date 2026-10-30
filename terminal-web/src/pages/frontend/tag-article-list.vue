<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">

      <!-- 左侧：文章列表 -->
      <div class="lg:col-span-2">
        <!-- 标签标题 -->
        <h2 class="text-lg font-semibold text-gray-900 dark:text-white mb-6"># {{ tagName }}</h2>

        <!-- 文章列表 -->
        <div v-for="article in articles" :key="article.id" class="fade-in">
          <a @click="goArticleDetailPage(article.id)" class="article-item cursor-pointer">
            <div class="article-date">{{ formatDate(article.createDate) }}</div>
            <div class="article-title">
              {{ article.title }}
              <svg class="article-arrow w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"/></svg>
            </div>
            <div class="article-meta">
              <ArticleSourceInfo :source-type="article.sourceType" />
              <span>{{ article.createDate }}</span>
            </div>
          </a>
        </div>

        <!-- 空状态 -->
        <div v-if="articles.length === 0" class="flex flex-col items-center justify-center py-20">
          <svg class="w-20 h-20 text-gray-300 dark:text-gray-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"/></svg>
          <p class="text-gray-400">此标签下还未发布文章哟~</p>
        </div>

        <!-- 分页 -->
        <nav v-if="pages > 1" class="mt-10 flex justify-center">
          <div class="flex items-center gap-2">
            <button @click="getTagArticles(current - 1)" :disabled="current <= 1"
                    class="px-3 py-1 text-sm text-gray-500 bg-white dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded hover:bg-gray-100 dark:hover:bg-gray-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors">
              上一页
            </button>
            <span class="text-sm text-gray-500">{{ current }} / {{ pages }}</span>
            <button @click="getTagArticles(current + 1)" :disabled="current >= pages"
                    class="px-3 py-1 text-sm text-gray-500 bg-white dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded hover:bg-gray-100 dark:hover:bg-gray-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors">
              下一页
            </button>
          </div>
        </nav>
      </div>

      <!-- 右侧边栏 -->
      <aside class="space-y-6">
        <UserInfoCard></UserInfoCard>
        <CategoryListCard></CategoryListCard>
        <TagListCard></TagListCard>
      </aside>
    </div>
  </main>

  <Footer></Footer>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import TagListCard from '@/layouts/frontend/components/TagListCard.vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getTagArticlePageList } from '@/api/frontend/tag'
import router from "@/router"

const route = useRoute()

const articles = ref([])
const tagName = ref(route.query.name)
const tagId = ref(route.query.id)

watch(route, (newRoute) => {
  tagName.value = newRoute.query.name
  tagId.value = newRoute.query.id
  getTagArticles(current.value)
})

const current = ref(1)
const size = ref(10)
const total = ref(0)
const pages = ref(0)

// 格式化日期（06 / 20 格式）
function formatDate(dateStr) {
  if (!dateStr) return ''
  const parts = dateStr.split(/[-/\s]/)
  if (parts.length >= 2) {
    const month = parts[1].padStart(2, '0')
    const day = parts[2] ? parts[2].padStart(2, '0') : '01'
    return `${month} / ${day}`
  }
  return dateStr
}

// 获取标签文章分页数据
function getTagArticles(currentNo) {
  // 上下页是否能点击判断
  if (currentNo < 1 || (pages.value > 0 && currentNo > pages.value)) return
  // 调用分页接口渲染数据
  getTagArticlePageList({ current: currentNo, size: size.value, id: tagId.value }).then((res) => {
    if (res.success) {
      articles.value = res.data
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages
    }
  })
}

getTagArticles(current.value)

const goArticleDetailPage = (articleId) => {
  router.push('/article/' + articleId)
}
</script>
