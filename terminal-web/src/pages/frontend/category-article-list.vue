<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">

      <!-- 左侧：文章列表 -->
      <div class="lg:col-span-2">
        <!-- 分类标题 -->
        <h2 class="text-lg font-semibold text-gray-900 dark:text-white mb-6">{{ categoryName }}</h2>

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
          <svg class="w-20 h-20 text-gray-300 dark:text-gray-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z"/></svg>
          <p class="text-gray-400">此分类下还未发布文章呢~</p>
        </div>

        <!-- 分页 -->
        <nav v-if="pages > 1" class="mt-10 flex justify-center">
          <div class="flex items-center gap-2">
            <button @click="getCategoryArticles(current - 1)" :disabled="current <= 1"
                    class="px-3 py-1 text-sm text-gray-500 bg-white dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded hover:bg-gray-100 dark:hover:bg-gray-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors">
              上一页
            </button>
            <span class="text-sm text-gray-500">{{ current }} / {{ pages }}</span>
            <button @click="getCategoryArticles(current + 1)" :disabled="current >= pages"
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
import { getCategoryArticlePageList } from '@/api/frontend/category'
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import router from "@/router"

const route = useRoute()

const articles = ref([])
const categoryName = ref(route.query.name)
const categoryId = ref(route.query.id)

watch(route, (newRoute) => {
  categoryName.value = newRoute.query.name
  categoryId.value = newRoute.query.id
  getCategoryArticles(current.value)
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

// 获取分类文章分页数据
function getCategoryArticles(currentNo) {
  // 上下页是否能点击判断
  if (currentNo < 1 || (pages.value > 0 && currentNo > pages.value)) return
  // 调用分页接口渲染数据
  getCategoryArticlePageList({ current: currentNo, size: size.value, id: categoryId.value }).then((res) => {
    if (res.success) {
      articles.value = res.data
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages
    }
  })
}

getCategoryArticles(current.value)

const goArticleDetailPage = (articleId) => {
  router.push('/article/' + articleId)
}
</script>
