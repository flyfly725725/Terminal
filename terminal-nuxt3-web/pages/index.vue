<template>
  <div>
    <Header></Header>
    <main class="container max-w-screen-xl mx-auto p-4">
      <div class="grid grid-cols-4 gap-7">
        <div class="col-span-4 md:col-span-3 mb-3">
          <div class="space-y-4">
            <div v-for="(article, index) in articles" :key="index">
              <div class="relative flex bg-white hover:shadow-lg border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 overflow-hidden h-32">
                <div v-if="article.isTop" class="absolute top-0 left-0 w-0 h-0 border-r-[20px] border-t-[20px] border-r-transparent border-t-red-500"></div>
                <div class="flex-1 p-4 flex flex-col justify-between">
                  <div>
                    <a @click="goArticleDetailPage(article.id)" class="cursor-pointer">
                      <h3 class="text-lg font-bold text-gray-900 dark:text-white hover:text-blue-600 dark:hover:text-blue-400 line-clamp-1">
                        {{ article.title }}
                      </h3>
                    </a>
                    <p v-if="article.summary" class="mt-1 text-sm text-gray-500 dark:text-gray-400 line-clamp-2">{{ article.summary }}</p>
                  </div>
                  <div class="flex items-center gap-2 flex-wrap">
                    <span class="text-xs text-gray-400">{{ article.createTime }}</span>
                    <span class="text-gray-300">|</span>
                    <span class="text-xs text-gray-400 hover:underline cursor-pointer">{{ article.category?.name || '未分类' }}</span>
                    <span v-for="(tag, tagIndex) in (article.tags || [])" :key="tagIndex"
                          class="cursor-pointer bg-green-100 text-green-800 text-xs font-medium px-2 py-0.5 rounded hover:bg-green-200 hover:text-green-900 dark:bg-green-900 dark:text-green-300">
                      {{ tag.name }}
                    </span>
                  </div>
                </div>
                <a @click="goArticleDetailPage(article.id)" class="cursor-pointer shrink-0 h-full">
                  <img class="h-full w-32 object-cover" :src="article.cover || defaultImage" />
                </a>
              </div>
            </div>
          </div>
          <div v-if="loading" class="flex justify-center items-center py-8">
            <div class="w-8 h-8 border-4 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
          <div v-if="finished" class="flex justify-center items-center py-8 text-gray-500">
            已经到底了，Baby，别再拉了~(～￣▽￣)～
          </div>
        </div>

        <aside class="col-span-4 md:col-span-1">
          <div class="sticky top-20">
            <UserInfoCard></UserInfoCard>
            <CategoryListCard></CategoryListCard>
            <TagListCard></TagListCard>
            <div class="mt-6 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5">
              <div class="text-center">
                <p class="text-sm text-gray-500 dark:text-gray-400 mb-3">© 2026 <a href="#" class="hover:underline">ByFly</a>. All Rights Reserved.</p>
                <div class="flex flex-col items-center space-y-2">
                  <div class="flex items-center text-xs text-gray-500 dark:text-gray-400">
                    备案号：<a href="https://beian.miit.gov.cn" class="hover:underline ml-1">蜀ICP备2026002273号-1</a>
                  </div>
                  <div class="flex items-center text-xs text-gray-500 dark:text-gray-400">
                    <img :src="Filingicon" alt="公安备案" width="13" height="13" class="mr-1">
                    <a href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598" rel="noreferrer" target="_blank">川公网安备51012402001598号</a>
                  </div>
                </div>
              </div>
            </div>
          </div>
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
import { getArticlePageList } from '~/composables/useArticle'
import defaultImage from '~/assets/no-image.png'
import Filingicon from '~/assets/filingicon.png'

useSeoMeta({
  title: 'Terminal 博客 - 首页',
  description: '一个现代化的博客系统',
  ogTitle: 'Terminal 博客',
  ogDescription: '一个现代化的博客系统'
})

const loading = ref(false)
const finished = ref(false)
const articles = ref<any[]>([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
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
      size.value = res.size
      total.value = res.total
      pages.value = res.pages

      if (current.value >= pages.value) {
        finished.value = true
      }
    }
  }).catch(() => {
    // handle error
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
