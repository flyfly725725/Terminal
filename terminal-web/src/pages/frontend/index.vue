<template>
  <Header />

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-[minmax(0,1fr)_17rem] gap-10">

      <!-- 左侧：文章列表 -->
      <div>
        <div v-for="article in articles" :key="article.id" class="fade-in">
          <a @click="goArticleDetailPage(article.id)" class="article-item home-article-item cursor-pointer"
             :class="{ 'has-cover': article.cover }">
            <div class="home-article-copy">
              <div class="article-title">
                <span class="home-article-title-text">{{ article.title }}</span>
              </div>
              <div v-if="article.summary" class="article-summary">{{ article.summary }}</div>
              <div class="article-meta">
                <span v-if="article.createTime" class="article-date">{{ formatDate(article.createTime) }}</span>
                <span v-if="article.createTime" class="dot"></span>
                <span v-if="article.author" class="inline-flex items-center gap-0.5">
                  <el-icon><User /></el-icon>
                  {{ article.author }}
                </span>
                <span v-if="article.author" class="dot"></span>
                <!-- <span v-for="tag in article.tags" :key="tag.id" class="mini-tag">{{ tag.name }}</span> -->
                <span>{{ article.category?.name || '未分类' }}</span>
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
        <div v-if="!finished && !loading" class="flex justify-center py-10">
          <button @click="getArticles(current + 1)" class="px-5 py-2 text-sm text-gray-400 border border-gray-200 dark:border-gray-800 rounded-lg hover:border-accent hover:text-accent transition-all duration-300">
            加载更多
          </button>
        </div>
        <div v-if="finished && articles.length > 0" class="flex justify-center py-10 text-sm text-gray-400">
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
import Header from '@/layouts/frontend/components/Header.vue'
import ScrollToTopButton from '@/layouts/frontend/components/ScrollToTopButton.vue'
import { onMounted, onUnmounted, ref } from 'vue'
import { User } from '@element-plus/icons-vue'
import { getArticlePageList } from '@/api/frontend/article'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from "@/layouts/frontend/components/CategoryListCard.vue"
import TagListCard from "@/layouts/frontend/components/TagListCard.vue"
import CopyrightCard from "@/layouts/frontend/components/CopyrightCard.vue"
import router from "@/router"

// 加载状态
const loading = ref(false)
const finished = ref(false)

// 文章集合
const articles = ref([])
// 当前页码
const current = ref(1)
// 每页显示的文章数
const size = ref(10)
// 总文章数
const total = ref(0)
// 总共多少页
const pages = ref(0)

// 格式化日期（2026 / 06 / 20 格式）
function formatDate(dateStr) {
  if (!dateStr) return ''
  const parts = dateStr.split(/[-/\s]/)
  if (parts.length >= 3) {
    const year = parts[0]
    const month = parts[1].padStart(2, '0')
    const day = parts[2].padStart(2, '0')
    return `${year} / ${month} / ${day}`
  }
  return dateStr
}

// 获取文章分页数据
function getArticles(currentNo) {
  // 上下页是否能点击判断，当要跳转上一页且页码小于 1 时，则不允许跳转；当要跳转下一页且页码大于总页数时，则不允许跳转
  if (currentNo < 1 || (pages.value > 0 && currentNo > pages.value) || loading.value) return

  loading.value = true
  // 调用分页接口渲染数据
  getArticlePageList({ current: currentNo, size: size.value }).then((res) => {
    if (res.success) {
      if (currentNo === 1) {
        articles.value = res.data
      } else {
        // 追加新数据而不是替换
        articles.value = [...articles.value, ...res.data]
      }
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages

      // 检查是否加载完毕
      if (current.value >= pages.value) {
        finished.value = true
      }
    }
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

getArticles(current.value)

// 滚动监听，实现无限加载
function handleScroll() {
  if (loading.value || finished.value) return

  const scrollTop = document.documentElement.scrollTop || document.body.scrollTop
  const scrollHeight = document.documentElement.scrollHeight || document.body.scrollHeight
  const clientHeight = document.documentElement.clientHeight

  if (scrollTop + clientHeight >= scrollHeight - 200) {
    getArticles(current.value + 1)
  }
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})

// 跳转文章详情页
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

@media (max-width: 640px) {
  .home-article-item.has-cover { grid-template-columns: minmax(0, 1fr) 96px; gap: 12px; }
  .home-article-cover { width: 96px; height: 72px; }
}
</style>
