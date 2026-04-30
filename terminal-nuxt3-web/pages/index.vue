<template>
  <div>
    <Header></Header>
    <main class="max-w-screen-xl mx-auto px-4 py-6">
      <div class="flex flex-col lg:flex-row gap-6">
        <div class="flex-1 min-w-0">
          <div class="space-y-4">
            <div v-for="(article, index) in articles" :key="index"
                 @click="goArticleDetailPage(article.id)"
                 class="relative group flex gap-4 p-4 bg-white dark:bg-gray-800 rounded-lg cursor-pointer hover:shadow-md transition-shadow">
              <div v-if="article.isTop" class="absolute top-0 left-0 w-0 h-0 border-r-[20px] border-t-[20px] border-r-transparent border-t-red-500"></div>

              <div class="flex-1 min-w-0">
                <h3 class="text-base font-medium text-gray-900 dark:text-white group-hover:text-blue-600 line-clamp-1">
                  {{ article.title }}
                </h3>
                <p class="mt-1 text-sm text-gray-500 dark:text-gray-400 line-clamp-1">{{ article.summary }}</p>
                <div class="flex items-center gap-3 text-xs text-gray-400 mt-4">
                  <span class="flex items-center gap-1">
                    <el-icon><Folder /></el-icon>
                    {{ article.category?.name || '未分类' }}
                  </span>
                  <span v-for="(tag, tagIndex) in (article.tags || [])" :key="tagIndex"
                        class="flex items-center gap-1">
                    <el-icon><PriceTag /></el-icon>
                    {{ tag.name }}
                  </span>
                  <span class="flex items-center gap-1 ml-auto">
                    <el-icon><Clock /></el-icon>
                    {{ article.createTime }}
                  </span>
                </div>
              </div>

              <img v-if="article.cover" :src="article.cover" class="w-24 h-20 rounded object-cover shrink-0" />
            </div>
          </div>

          <div v-if="loading" class="flex justify-center py-8">
            <div class="w-6 h-6 border-2 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
          <div v-if="finished" class="text-center py-8 text-sm text-gray-400">
            已加载全部文章
          </div>
        </div>

        <aside class="w-full lg:w-64 shrink-0 space-y-4">
          <UserInfoCard></UserInfoCard>
          <CategoryListCard></CategoryListCard>
          <TagListCard></TagListCard>
        </aside>
      </div>
    </main>
    <Footer></Footer>
  </div>
</template>

<script setup lang="ts">
import Header from '~/components/Header.vue'
import Footer from '~/components/Footer.vue'
import UserInfoCard from '~/components/UserInfoCard.vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import TagListCard from '~/components/TagListCard.vue'
import { Folder, PriceTag, Clock } from '@element-plus/icons-vue'
import { getArticlePageList } from '~/composables/useArticle'

useSeoMeta({
  title: 'Terminal 博客 - 首页',
  description: '一个现代化的博客系统'
})

const loading = ref(false)
const finished = ref(false)
const articles = ref<any[]>([])
const current = ref(1)
const size = ref(10)
const pages = ref(0)

const router = useRouter()

const getArticles = (currentNo: number) => {
  if (currentNo < 1 || (pages.value > 0 && currentNo > pages.value) || loading.value) return

  loading.value = true
  getArticlePageList({ current: currentNo, size: size.value }).then((res: any) => {
    if (res.success && res.data) {
      if (currentNo === 1) {
        articles.value = res.data
      } else {
        articles.value = [...articles.value, ...res.data]
      }
      current.value = res.current
      pages.value = res.pages
      if (current.value >= pages.value) {
        finished.value = true
      }
    }
  }).finally(() => {
    loading.value = false
  })
}

const handleScroll = () => {
  if (loading.value || finished.value) return
  const scrollTop = document.documentElement.scrollTop || document.body.scrollTop
  const scrollHeight = document.documentElement.scrollHeight || document.body.scrollHeight
  const clientHeight = document.documentElement.clientHeight
  if (scrollTop + clientHeight >= scrollHeight - 200) {
    getArticles(current.value + 1)
  }
}

onMounted(() => {
  getArticles(1)
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})

const goArticleDetailPage = (articleId: number) => {
  router.push('/article/' + articleId)
}
</script>
