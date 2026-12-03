<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">

      <!-- 左侧：归档时间线 -->
      <div class="lg:col-span-2">
        <div class="timeline">
          <div v-for="archive in archives" :key="archive.month" class="fade-in">
            <!-- 月份标题 -->
            <div class="tl-month">
              <div class="flex items-center gap-3">
                <h3 class="tl-month-title">{{ archive.month }}</h3>
                <span class="cat-count">{{ archive.articles.length }} 篇</span>
              </div>
            </div>

            <!-- 文章列表 -->
            <div v-for="article in archive.articles" :key="article.id">
              <a @click="goArticleDetailPage(article.id)" class="tl-article cursor-pointer">
                <span class="tl-article-date">{{ formatDay(article.createDate) }}</span>
                <span class="tl-article-dot"></span>
                <span class="tl-article-title">{{ article.title }}</span>
                <img v-if="article.cover" :src="article.cover" class="tl-article-thumb" alt="">
              </a>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="archives.length === 0" class="flex flex-col items-center justify-center py-20">
          <svg class="w-20 h-20 text-gray-300 dark:text-gray-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M5 8h14M5 8a2 2 0 110-4h14a2 2 0 110 4M5 8v10a2 2 0 002 2h10a2 2 0 002-2V8m-9 4h4"/></svg>
          <p class="text-gray-400">暂无归档</p>
        </div>

        <!-- 分页 -->
        <nav v-if="pages > 1" class="mt-10 flex justify-center">
          <div class="flex items-center gap-2">
            <button @click="getArchives(current - 1)" :disabled="current <= 1"
                    class="px-3 py-1 text-sm text-gray-500 bg-white dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded hover:bg-gray-100 dark:hover:bg-gray-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors">
              上一页
            </button>
            <span class="text-sm text-gray-500">{{ current }} / {{ pages }}</span>
            <button @click="getArchives(current + 1)" :disabled="current >= pages"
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
      </aside>
    </div>
  </main>

  <Footer></Footer>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import { getArchivePageList } from '@/api/frontend/archive'
import { ref } from 'vue'
import router from "@/router"

const archives = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const pages = ref(0)

// 格式化日期中的日（提取 dd）
function formatDay(dateStr) {
  if (!dateStr) return ''
  const parts = dateStr.split(/[-/\s]/)
  if (parts.length >= 3) {
    return parts[2].padStart(2, '0')
  }
  return dateStr
}

// 获取归档分页数据
function getArchives(currentNo) {
  // 上下页是否能点击判断
  if (currentNo < 1 || (pages.value > 0 && currentNo > pages.value)) return
  // 调用分页接口渲染数据
  getArchivePageList({ current: currentNo, size: size.value }).then((res) => {
    if (res.success) {
      archives.value = res.data
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages
    }
  }).catch(() => {
    // 请求提示和鉴权跳转由响应拦截器处理。
  })
}
getArchives(current.value)

const goArticleDetailPage = (articleId) => {
  router.push('/article/' + articleId)
}
</script>
